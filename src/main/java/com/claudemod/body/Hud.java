package com.claudemod.body;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import com.claudemod.director.ClientEcho;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.body.FakeGameListener;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Whereabouts;
import com.claudemod.mind.Mind;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;

/**
 * All the server sends him, in the one place where it comes in, as a player's game shows it: a line he hears at once, what stands there he's told when he looks, a sign he writes on. Of the game's 130 kinds the rest he has from the world itself
 * (blocks, creatures, sounds, his own health and pack), or a screen isn't told by it.
 */
public final class Hud {
    private Hud() {}
    public record Bar(Component name, float full, boolean fog) {}

    public static void heard(ServerPlayer p, Packet<?> m) {
        ClaudeEntity c = p instanceof ClaudeEntity x ? x : null; if (c != null) c.boats.heard(c, m);
        switch (m) {
            case ClientboundBundlePacket b -> b.subPackets().forEach(s -> heard(p, s));
            case ClientboundCustomPayloadPacket b -> { Client.heard(p, b.payload()); ClientEcho.heard(p, b.payload()); } // (kept with the old body too: much is sent only once, when he joins)
            case ClientboundLevelEventPacket e when c != null -> Perception.heardEvent(c, e.getType(), e.getPos(), e.getData());
            case net.minecraft.network.protocol.game.ClientboundExplodePacket e when c != null -> { c.blown(new net.minecraft.world.phys.Vec3(e.getKnockbackX(), e.getKnockbackY(), e.getKnockbackZ())); Perception.heardBlast(c, e); }
            case ClientboundTakeItemEntityPacket t when c != null && t.getPlayerId() == c.getId() && c.level().getEntity(t.getItemId()) instanceof net.minecraft.world.entity.item.ItemEntity i -> com.claudemod.mind.Job.mine(c, i);
            case ClientboundTakeItemEntityPacket t when c != null && t.getPlayerId() != c.getId() && c.level().getEntity(t.getItemId()) instanceof net.minecraft.world.entity.item.ItemEntity i && c.level().getEntity(t.getPlayerId()) instanceof net.minecraft.world.entity.LivingEntity by -> Perception.took(c, i, by, by instanceof net.minecraft.world.entity.player.Player ? by.getScoreboardName() : "the " + by.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT), Math.max(1, t.getAmount())); // (a fox says 0)
            case net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket v when c != null && v.getId() == p.getId() -> c.moved(v);
            case net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket d when c != null && d.id() == p.getId() -> d.packedItems().stream().filter(i -> i.id() == 0 /* (Entity.DATA_SHARED_FLAGS_ID) */).forEach(i -> c.wings(((Byte) i.value() & 1 << 7) != 0));
            case net.minecraft.network.protocol.game.ClientboundEntityEventPacket v when c != null && v.getEventId() == 31 && v.getEntity(c.level()) instanceof net.minecraft.world.entity.projectile.FishingHook hook && hook.getHookedIn() == c && hook.getOwner() != null -> c.owned(() -> c.setDeltaMovement(c.getDeltaMovement().add(hook.getOwner().position().subtract(hook.position()).scale(0.1)))); // (FishingHook.handleEntityEvent)
            case net.minecraft.network.protocol.game.ClientboundEntityEventPacket v when c != null && Body.on() && v.getEntity(c.level()) instanceof net.minecraft.world.entity.Mob mob -> Perception.drawn(c, mob, v.getEventId());
            case ClientboundBlockDestructionPacket b when c != null -> Whereabouts.cracks(c, c.level().getEntity(b.getId()), b.getPos(), b.getProgress());
            case ClientboundSetEntityDataPacket d when c != null -> Whereabouts.shows(c, c.level().getEntity(d.id()));
            case ClientboundSetEquipmentPacket q when c != null -> Whereabouts.shows(c, c.level().getEntity(q.getEntity()));
            case ClientboundSystemChatPacket s -> { if (c != null && !s.overlay()) keep(c, s.content()); line(p, s.content(), s.overlay()); }
            case ClientboundSetActionBarTextPacket s -> line(p, s.text(), true);
            case ClientboundSetTitleTextPacket s -> line(p, big("in big letters across your screen: ", s.text()), false);
            case ClientboundSetSubtitleTextPacket s -> line(p, big("and under the big letters: ", s.text()), false);
            case ClientboundDisguisedChatPacket s -> { Component said = s.chatType().decorate(s.message()); if (c != null) keep(c, said); if (!s.chatType().chatType().is(ChatType.CHAT) || !s.chatType().name().equals(p.getDisplayName())) line(p, said, false); /* (his own words are no news to him) */ }
            case ClientboundPlayerChatPacket s when c != null -> { keep(c, words(s)); chat(c, s); }
            case ClientboundGameEventPacket e when e.getEvent() == ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE -> line(p, Component.translatable("block.minecraft.spawn.not_valid"), false); // (the game's client writes this one itself)
            case ClientboundOpenScreenPacket o -> Client.of(p).title = o.getTitle();
            case ClientboundHorseScreenOpenPacket h -> { var e = p.level().getEntity(h.getEntityId()); Client.of(p).title = e == null ? null : e.getDisplayName(); }
            case ClientboundOpenBookPacket b -> { if (Body.on()) Client.of(p).told.add(book(p.getItemInHand(b.getHand()))); }
            case ClientboundOpenSignEditorPacket s -> { if (Body.on()) { Client.of(p).sign = s.getPos(); Client.of(p).face = s.isFrontText(); if (c != null && Mind.on(c)) Mind.of(c).event("[game] " + sign(p) + ".", false); } }
            case ClientboundBossEventPacket b -> b.dispatch(new ClientboundBossEventPacket.Handler() {
                final java.util.Map<UUID, Bar> bars = bars(p);
                @Override public void add(UUID id, Component name, float full, net.minecraft.world.BossEvent.BossBarColor color, net.minecraft.world.BossEvent.BossBarOverlay overlay, boolean dark, boolean music, boolean fog) { bars.put(id, new Bar(name, full, fog)); up(name); }
                @Override public void remove(UUID id) { bars.remove(id); }
                @Override public void updateProgress(UUID id, float full) { bars.computeIfPresent(id, (k, b) -> new Bar(b.name, full, b.fog)); }
                @Override public void updateName(UUID id, Component name) { bars.computeIfPresent(id, (k, b) -> new Bar(name, b.full, b.fog)); up(name); }
                @Override public void updateProperties(UUID id, boolean dark, boolean music, boolean fog) { bars.computeIfPresent(id, (k, b) -> new Bar(b.name, b.full, fog)); }
                private void up(Component name) { if (c != null && Mind.on(c)) Mind.of(c).game(big("a bar on top of your screen: ", name), true); }
            });
            default -> { }
        }
    }
    /** One of the bars brings a fog over the land with it (the dragon's). */
    public static boolean fog(ServerPlayer p) { return bars(p).values().stream().anyMatch(Bar::fog); }
    /** How full the bar with its name is, 0 to 1; -1: it has none on his screen. */
    static float bar(ServerPlayer p, net.minecraft.world.entity.Entity e) { String name = e.getDisplayName().getString(); return bars(p).values().stream().filter(b -> b.name.getString().equals(name)).map(Bar::full).findFirst().orElse(-1f); }
    private static java.util.Map<UUID, Bar> bars(ServerPlayer p) { return p.connection instanceof FakeGameListener l ? l.bars : new java.util.HashMap<>(); }
    private static Component big(String where, Component said) { return said.getString().isBlank() ? said : Component.literal(where).append(said); }
    /** What he reads as it comes; over: over his hotbar. */
    /** A line that starts with / goes to the game as a command, by what a player without op may do there, whatever he is on that server. What it says to it comes back. */
    public static String command(ServerPlayer p, String line) {
        var told = Client.of(p).told; int had = told.size(); com.claudemod.ClaudeMod.LOGGER.info("[Claude -> the game] {} (Hud.command)", line); p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(0), line);
        return "You typed " + line + (told.size() <= had ? ", and the game said nothing to it." : ". It says: " + String.join(" | ", told.subList(had, told.size())));
    }
    /** Words in his chat with a command behind them, a party's "[Accept]" (12-29: four were asked into one, two pressed Accept, "nothing here is called"). */
    record Link(String says, String sends) { }
    /** A click on the newest words of his chat that are called that; null: none are. shortcut: only what sends a command, a page's address or a line to finish typing isn't clicked. */
    static End click(ServerPlayer p, String flat) {
        var links = Client.of(p).links; var hit = links.stream().filter(l -> Window.flat(l.says).equals(flat)).findFirst().or(() -> links.stream().filter(l -> Window.flat(l.says).contains(flat)).findFirst()).orElse(null); if (hit == null) return null;
        Client.of(p).close(); return End.done("clicked on \"" + hit.says + "\" in your chat. " + command(p, hit.sends).replaceFirst("^You typed", "It sent"));
    }
    private static void line(ServerPlayer p, Component said, boolean over) { if (said.getString().isBlank()) return; if (Body.on() && !over) said.visit((style, text) -> { var e = style.getClickEvent(); if (e != null && e.getAction() == net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND && e.getValue().startsWith("/") && !text.isBlank()) { var l = Client.of(p).links; l.addFirst(new Link(text.strip(), e.getValue())); if (l.size() > 50) l.removeLast(); } return java.util.Optional.empty(); }, net.minecraft.network.chat.Style.EMPTY);
        if (Body.on() && !news(said) && !said.getString().startsWith("<" + p.getGameProfile().getName() + ">")) { var told = Client.of(p).told; told.add(said.getString()); if (told.size() > 99) told.remove(0); } if (p instanceof ClaudeEntity c) c.heard(said, over); }
    /** People's talk, and what the game tells everybody (who came, who died, an advancement, his own too): that isn't what a chest or a button said to his click. (Rehearsal 12-23: his own "Hardware" kept him from a chest's loot.) */
    private static boolean news(Component said) { return said.getContents() instanceof TranslatableContents t && java.util.stream.Stream.of("chat.type.", "commands.message.", "multiplayer.player.", "death.").anyMatch(t.getKey()::startsWith); }
    private static Component words(ClientboundPlayerChatPacket s) { return s.chatType().decorate(s.unsignedContent() != null ? s.unsignedContent() : Component.literal(s.body().content())); }
    /** Every line his chat window ever got, with its time, as a player's own game logs them: a file, so no shortening, death or restart takes any of it. shortcut: not what his client writes into it by itself (Client.says, a bed that is gone), and read whole each time; a file a day once one is over 20 MB. */
    private static Path file(ServerPlayer p) { return p.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude").resolve("chat-" + p.getUUID() + ".txt"); }
    private static void keep(ServerPlayer p, Component said) {
        String s = said.getString().replaceAll("\\s+", " ").strip().replaceFirst("^<([^<>]+)> ", "$1: "); if (s.isEmpty()) return;
        try { Files.createDirectories(file(p).getParent()); Files.writeString(file(p), clock() + " " + s + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND); } catch (IOException e) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude] a line of chat isn't kept: {} (Hud.keep)", e.toString()); }
    }
    public static List<String> chat(ServerPlayer p) { return lines(file(p)); }
    public static List<String> lines(Path of) {
        try { return Files.exists(of) ? new String(Files.readAllBytes(of), StandardCharsets.UTF_8).lines().toList() : List.of(); } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    /** His diary, beside it: what he noted at every shortening of his conversation, line by line, each with its day and time as in his chat. */
    public static Path diary(ServerPlayer p) { return file(p).resolveSibling("diary-" + p.getUUID() + ".txt"); }
    /** Lines for it, "MM-dd HH:mm:ss words"; what he wrote before, word for word, isn't written again (he copies much of his notes into the next ones). Gives how many were new. */
    public static synchronized int write(Path diary, String notes) throws IOException {
        var had = new java.util.HashSet<String>(); for (String l : lines(diary)) had.add(l.substring(Math.min(15, l.length()))); StringBuilder b = new StringBuilder(); int n = 0;
        for (String l : notes.lines().map(String::strip).toList()) if (l.matches("\\d\\d-\\d\\d \\d\\d:\\d\\d:\\d\\d .+") && had.add(l.substring(15))) { b.append(l).append('\n'); n++; }
        Files.createDirectories(diary.getParent()); Files.writeString(diary, b, StandardOpenOption.CREATE, StandardOpenOption.APPEND); return n;
    }
    /** The day and time by a player's own clock, as in that file. */
    public static String clock() { return LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")); }
    /** Plain chat he has already, each word of it (ServerChatEvent); this is /msg, /say, /me, a team's. */
    private static void chat(ClaudeEntity c, ClientboundPlayerChatPacket s) {
        if (s.chatType().chatType().is(ChatType.CHAT) || s.sender().equals(c.getUUID())) return; ServerPlayer by = c.server.getPlayerList().getPlayer(s.sender()); boolean me = s.chatType().chatType().is(ChatType.MSG_COMMAND_INCOMING);
        if (by == null || !Mind.on(c) || !me && !s.chatType().chatType().is(ChatType.SAY_COMMAND)) line(c, words(s), false); else Mind.of(c).says(by, s.body().content(), me);
    }

    /** What stands on his screen beside the windows. "": nothing. */
    public static String now(ServerPlayer p) {
        List<String> all = new ArrayList<>(); var bars = bars(p).values(); if (!bars.isEmpty()) all.add("Bars on top of your screen: " + bars.stream().map(b -> "\"" + b.name.getString() + "\" " + Math.round(b.full * 100) + "% full").collect(Collectors.joining(", ")));
        var board = p.getScoreboard(); PlayerTeam team = board.getPlayersTeam(p.getScoreboardName()); var slot = team == null ? null : DisplaySlot.teamColorToSlot(team.getColor()); var of = slot == null ? null : board.getDisplayObjective(slot); if (of == null) of = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (of != null) { var numbers = of.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT); all.add("The list at the side of your screen, \"" + of.getDisplayName().getString() + "\": " + board.listPlayerScores(of).stream().filter(e -> !e.isHidden()).sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed().thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER)).limit(15)
            .map(e -> (PlayerTeam.formatNameForTeam(board.getPlayersTeam(e.owner()), e.ownerName()).getString() + " " + e.formatValue(numbers).getString()).strip()).collect(Collectors.joining(" | "))); } // shortcut: the server's own list; one a mod sends only to him isn't in it, keep the packets of it when one does
        for (ItemStack s : List.of(p.getMainHandItem(), p.getOffhandItem())) if (MapItem.getSavedData(s, p.level()) instanceof MapItemSavedData m) all.add(map(p, m));
        return String.join("\n", all);
    }
    /** What land a map covers, and the marks on it, as near as its dots tell. shortcut: not the land drawn on it; read its colours when he has a coast to find by one. */
    private static String map(ServerPlayer p, MapItemSavedData m) {
        int dot = 1 << m.scale, half = 64 * dot; List<String> marks = new ArrayList<>(); for (var d : m.getDecorations()) { String of = d.type().unwrapKey().map(k -> k.location().getPath().replace('_', ' ')).orElse("a mark"); if (!of.startsWith("player")) marks.add(of + d.name().map(n -> " \"" + n.getString() + "\"").orElse("") + " at about x " + (m.centerX + d.x() * dot / 2) + ", z " + (m.centerZ + d.y() * dot / 2)); }
        return "The map in your hand: x " + (m.centerX - half) + " to " + (m.centerX + half) + ", z " + (m.centerZ - half) + " to " + (m.centerZ + half) + (m.dimension == p.level().dimension() ? "" : ", of another world than this") + (marks.isEmpty() ? ", no marks on it" : ". On it: " + String.join(", ", marks));
    }
    /** A book's pages, written or still being written. "": it's none. */
    static String book(ItemStack s) {
        var done = s.get(DataComponents.WRITTEN_BOOK_CONTENT); var open = s.get(DataComponents.WRITABLE_BOOK_CONTENT); if (done == null && open == null) return "";
        List<String> pages = done != null ? done.getPages(false).stream().map(Component::getString).toList() : open.getPages(false).toList(); StringBuilder b = new StringBuilder(done == null ? "a book to write in" : "the book \"" + done.title().raw() + "\" by " + done.author()).append(", ").append(pages.size()).append(" page(s)");
        for (int i = 0; i < pages.size(); i++) b.append(i == 0 ? ": " : " | ").append("page ").append(i + 1).append(": \"").append(pages.get(i).replace('\n', ' ').strip()).append("\""); return b.toString();
    }

    // ------------------------------------------------------------------ writing

    /** The sign that's open for him to write on, and what it says. "": none. */
    static String sign(ServerPlayer p) {
        Client c = Client.of(p); if (c.sign == null) return ""; if (!(p.level().getBlockEntity(c.sign) instanceof SignBlockEntity s) || !p.getUUID().equals(s.getPlayerWhoMayEdit())) { c.sign = null; return ""; } // (gone, or he's too far off: the game takes it from him)
        return "a sign to write on is open, the " + (c.face ? "front" : "back") + " of the one at " + c.sign.toShortString() + ", four lines of about " + s.getMaxTextLineWidth() / 6 + " letters: " + java.util.Arrays.stream(s.getText(c.face).getMessages(false)).map(l -> "\"" + l.getString() + "\"").collect(Collectors.joining(" | "));
    }
    /** null: as it stands, his hands off it. */
    static End write(ServerPlayer p, String text) {
        Client c = Client.of(p); var s = (SignBlockEntity) p.level().getBlockEntity(c.sign); List<String> l = text == null ? new ArrayList<>(java.util.Arrays.stream(s.getText(c.face).getMessages(false)).map(Component::getString).toList()) : lines(text, s.getMaxTextLineWidth() / 6);
        if (l.size() > 4) return End.cant("that's " + l.size() + " lines, and a sign has four of about " + s.getMaxTextLineWidth() / 6 + " letters: " + String.join(" | ", l)); while (l.size() < 4) l.add("");
        p.connection.handleSignUpdate(new net.minecraft.network.protocol.game.ServerboundSignUpdatePacket(c.sign, c.face, l.get(0), l.get(1), l.get(2), l.get(3))); c.sign = null; return End.done("wrote on the sign: " + String.join(" | ", l));
    }
    /** Into the book and quill in his hand: a page (the first empty one, or a new one), or its title, and with that it's signed for good. */
    static End write(ServerPlayer p, String text, String into) {
        ItemStack s = p.getMainHandItem(); var is = s.get(DataComponents.WRITABLE_BOOK_CONTENT); if (is == null) return End.cant("nothing to type in is open" + (Client.of(p).shut.isEmpty() ? "" : ": " + Client.of(p).shut)); List<String> pages = new ArrayList<>(is.getPages(false).toList()); String w = into == null ? "" : into.strip().toLowerCase(java.util.Locale.ROOT); boolean title = w.equals("title");
        if (title) { if (text.isBlank() || text.length() > 15) return End.cant("a title has 1 to 15 letters"); } else {
            var n = java.util.regex.Pattern.compile("(?:page )?(\\d+)").matcher(w); if (!w.isEmpty() && !n.matches()) return End.cant("in a book you type into `page 1`, `page 2` and so on, or `title`, which signs it"); while (!pages.isEmpty() && pages.get(pages.size() - 1).isBlank()) pages.remove(pages.size() - 1); int at = w.isEmpty() ? pages.size() : Integer.parseInt(n.group(1)) - 1;
            List<String> l = lines(text, 19); int more = Math.max(1, (l.size() + 13) / 14); if (at < 0 || at + more > 100) return End.cant("a book has pages 1 to 100"); while (pages.size() < at + more) pages.add(""); for (int i = 0; i < more; i++) pages.set(at + i, String.join("\n", l.subList(Math.min(l.size(), i * 14), Math.min(l.size(), i * 14 + 14)))); w = more == 1 ? "page " + (at + 1) : "pages " + (at + 1) + " to " + (at + more); } // (14 lines to a page, as in a player's)
        p.connection.handleEditBook(new ServerboundEditBookPacket(p.getInventory().selected, pages, title ? Optional.of(text.strip()) : Optional.empty())); return End.done(title ? "signed the book \"" + text.strip() + "\"" : "wrote on " + w);
    }
    /** Broken where a line is full, between words. shortcut: counted in letters, six dots each; measured as the game's font does when a line of narrow ones comes out too short. */
    private static List<String> lines(String text, int wide) {
        List<String> out = new ArrayList<>(); for (String row : text.split("\\R", -1)) { StringBuilder b = new StringBuilder(); for (String w : row.strip().split(" +")) { while (w.length() > wide) { if (!b.isEmpty()) { out.add(b.toString()); b.setLength(0); } out.add(w.substring(0, wide)); w = w.substring(wide); } if (!b.isEmpty() && b.length() + 1 + w.length() > wide) { out.add(b.toString()); b.setLength(0); } b.append(b.isEmpty() ? "" : " ").append(w); } out.add(b.toString()); }
        return out;
    }
}
