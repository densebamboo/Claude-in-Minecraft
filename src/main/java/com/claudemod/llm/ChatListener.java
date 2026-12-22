package com.claudemod.llm;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import com.claudemod.ClaudeMod;
import com.claudemod.Config;
import com.claudemod.director.ClaudeChat;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.server.level.ServerPlayer;

/** Player chat -> Claude's reply, and whatever the reply says to do. */
public final class ChatListener {
    private static final Map<UUID, Long> NEXT_ALLOWED_AT = new ConcurrentHashMap<>();
    private static final Map<UUID, String> PENDING = new ConcurrentHashMap<>();

    private ChatListener() {}

    public static void tryRespond(ServerPlayer player, String rawMessage) {
        respond(player, rawMessage, false);
    }

    /** directed = /claude ask. Chat counts when it says his name, he is near, or they are answering him. */
    public static void respond(ServerPlayer player, String rawMessage, boolean directed) {
        com.claudemod.entity.life.Whereabouts.heardChat(player, rawMessage); // "i'm at 120 64 -30": where they are, told
        com.claudemod.director.Primitives.heard(player, rawMessage); // "the diamonds are at 10 -58 4": a spot he was told of (dig_at / place_at may aim there)
        var heard = ClaudeEntity.activeFor(player); // "it despawned": his own clock on his things answers that, exactly (gone: he agrees and stops; time left: he says how much)
        if (heard.isPresent()) com.claudemod.entity.life.ExactSpot.heardEnd(heard.get(), rawMessage);
        var mine = com.claudemod.entity.life.Whereabouts.claudeOf(player); // (activeFor is empty while they spectate)
        if (mine != null && rawMessage.matches("(?is).*\\b(skip|leave|forget|abandon|ditch|never ?mind)\\b.*\\b(drops?|piles?|stuff|things|items|loot)\\b.*")) // they said so: his pending death piles are given up
            for (var d : com.claudemod.entity.life.DeathLog.of(mine)) if (d.pending()) com.claudemod.entity.life.DeathLog.abandon(mine, d, "they said to leave it");
        if (heard.isPresent()) com.claudemod.entity.life.ExactSpot.heardStart(heard.get(), rawMessage); // ("treat this as a lesson": the lesson opens on their word, not the chat model's goal) // ("lesson over": the lesson he's in ends)
        if (heard.isPresent() && com.claudemod.entity.life.Consent.heard(heard.get(), player, rawMessage)) return; // "yes break it": their go-ahead for the hold he just said
        if (heard.isPresent() && com.claudemod.entity.life.Clocks.heardDespawn(heard.get(), player, rawMessage) != null) return;
        if (heard.isPresent() && com.claudemod.entity.life.CopyMode.heard(heard.get(), player, rawMessage)) return; // "watch me", "now you", "your turn": showing him, his go, his turn
        if (heard.isPresent() && com.claudemod.entity.life.ExactSpot.heard(heard.get(), player, rawMessage)) return; // "stand right where im standing": their exact feet cell, now (with more asked, the cell is kept and the chat plans the rest)
        if (heard.isPresent() && com.claudemod.entity.life.WatchBuild.heard(heard.get(), player, rawMessage)) return; // "watch what i build", "done", "build that again here": his watching and his learned builds answer that
        if (heard.isPresent() && com.claudemod.entity.life.OwnEvents.heardLeftover(heard.get(), player, rawMessage)) return; // "you didnt grab all your diamonds": his own book answers that, and he goes back for it
        if (heard.isPresent() && com.claudemod.entity.life.FarSight.heard(heard.get(), player, rawMessage)) return; // "im looking at one": his own eyes on where they look; "do you see any fortresses?": a careful look first, the chat answers
        if (!ClaudeEntity.brainDriven()) return;
        var claude = ClaudeEntity.activeFor(player);
        if (claude.isEmpty()) return;
        // chat is global in Minecraft: whatever they type, he read it, however far off he is (the 64-block rule dropped "go back to mining" twice tonight while he was 70-95 blocks away)

        UUID id = player.getUUID();
        long wait = NEXT_ALLOWED_AT.getOrDefault(id, 0L) - System.currentTimeMillis();
        if (wait > 0) {
            // answer once the cooldown ends (the latest message; he sees the rest in memory)
            if (PENDING.put(id, rawMessage) == null) {
                CompletableFuture.delayedExecutor(wait + 200, TimeUnit.MILLISECONDS).execute(() -> player.server.execute(() -> {
                    String latest = PENDING.remove(id);
                    if (latest != null && !player.hasDisconnected()) respond(player, latest, directed);
                }));
            }
            return;
        }
        NEXT_ALLOWED_AT.put(id, System.currentTimeMillis() + Config.CHAT_COOLDOWN_SECONDS.get() * 1000L);

        if (directed) ClaudeApi.remember(player, player.getGameProfile().getName() + " (to you)", rawMessage);
        String context = ClaudeChat.truthFor(player, rawMessage); // (the ask: "ready for the nether?" brings the expert's nether check)
        if (mine != null) { mine.answeringUntil = mine.tickCount + 20 * 15; // (a message that got this far is one he answers)
            if (rawMessage.toLowerCase(java.util.Locale.ROOT).matches("(?s).*(\\b(keep going|keep working|carry on|keep at it|don'?t stop|work on)\\b.{0,60}\\b(dark|night)\\b|\\b(dark|night)\\b.{0,60}\\b(keep going|keep working|carry on|keep at it|don'?t stop|work on)\\b|through the night|even (at|in the) (night|dark)).*")) {
                mine.prefs.put("night_work", "yes"); com.claudemod.ClaudeMod.LOGGER.info("[Claude chat] their word to work on in the dark (\"{}\"): night_work yes while their job stands (ChatListener)", rawMessage); } }
        ClaudeApi.conversation(player, rawMessage, context, directed).whenComplete((reply, err) -> player.server.execute(() -> { if (mine != null) mine.answeringUntil = 0;
            if (err != null) {
                Throwable cause = err.getCause() != null ? err.getCause() : err;
                ClaudeMod.LOGGER.warn("[Claude] reply failed: {} (his status line answers instead)", cause.getMessage());
            }
            String text = err != null ? null : reply.get("text").getAsString(); // (a failed call answers like a blank one: the question never just vanishes)
            if (text == null || text.isBlank() || text.trim().equals("...")) { // no words from the model (three in a row to "where you headed now claude"): his own status line answers instead
                String truth = ClaudeChat.truthFor(player);
                int i = truth.indexOf("WHAT YOUR BODY IS DOING RIGHT NOW: ");
                String doing = i < 0 ? "" : truth.substring(i + "WHAT YOUR BODY IS DOING RIGHT NOW: ".length());
                if (doing.indexOf('\n') >= 0) doing = doing.substring(0, doing.indexOf('\n'));
                ClaudeMod.LOGGER.info("[Claude] the reply to \"{}\" had no text: answering from his status instead", rawMessage);
                text = doing.isBlank() ? "here, carrying on" : doing;
            }
            handle(player, reply, text, rawMessage);
        }));
    }

    /** Something happened with the person he's with, and nobody said a word (News): put to his brain as their chat is, at once, so he can speak, act, both or neither. No rule acts for him. */
    public static void happened(ServerPlayer player, String what) {
        if (!ClaudeLife.brain() || ClaudeEntity.activeFor(player).isEmpty()) return;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude news] {}: his brain is asked (ChatListener.happened)", what);
        final UUID id = player.getUUID();
        ClaudeApi.happened(player, what, ClaudeChat.truthFor(player, what)).whenComplete((reply, err) -> player.server.execute(() -> {
            if (err != null) { ClaudeMod.LOGGER.warn("[Claude news] no answer from his brain ({}): it stays a line for his next step (ChatListener.happened)", err.getMessage()); return; }
            ServerPlayer now = player.server.getPlayerList().getPlayer(id); // (back from their death by now: a new player object)
            handle(now == null ? player : now, reply, reply.get("text").getAsString(), "");
        }));
    }

    /**
     * The reply applied, then its line said: act() first (the steps queued, their errand expanded), then the line checked against
     * what really got queued and his state (ClaudeChat.replyTruth), then said. (15:50 "ok, i'm in the water now, mining the
     * obsidian from here" went out before the errand turned the ask into "give 10 of the 11 on me": nothing was mined.) Returns
     * the line said (null: nothing).
     */
    public static String handle(ServerPlayer player, JsonObject reply, String text, String rawMessage) {
        String line = text, said = null;
        var g0 = ClaudeEntity.activeFor(player);
        try {
            if (g0.isPresent()) { act(g0.get(), player, reply, rawMessage); if (reply != null && reply.has("steps")) text = com.claudemod.entity.life.JobSpec.truth(g0.get(), text, reply.getAsJsonArray("steps").size() > 0 || reply.has("standing") && reply.getAsJsonArray("standing").size() > com.claudemod.entity.life.JobSpec.refusedCount(g0.get())); line = ClaudeChat.moveTruth(g0.get(), player, ClaudeChat.replyTruth(g0.get(), player, text, reply, rawMessage), reply != null && reply.has("action") ? reply.get("action").getAsString() : "none"); } // (the checked line: possession claims only, rewrites that stay sentences, patch_reply_truth3)
            if (g0.isPresent() && line != null && line.toLowerCase().replace('\u2019', '\'').matches("(?s).*\\bbeds?('s| is| are)? (right )?(here|by me|next to me|beside me|right there)\\b.*") && !ClaudeLife.usableBedNear(g0.get(), 4)) { String kept = ClaudeChat.dropClauses(line, ".*\\bbeds?\\b.*"); com.claudemod.ClaudeMod.LOGGER.info("[Claude reply truth] a bed claimed by him with none by him he can lie in: \"{}\" said as \"{}\" (ChatListener.handle)", line, kept); line = kept.isBlank() ? null : kept; } // (rr-audit 02:29:37 12-20: "ok, turning in. bed's right here by me", then "no bed to sleep in")
            if (g0.isPresent()) { String hr = ClaudeLife.heldReply(g0.get()); if (hr != null) { com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] their ask is held for first light: \"{}\" said as \"{}\" (ChatListener.handle)", line, hr); line = hr.isEmpty() ? null : hr; } } // (no "moving now" from his cover)
            if (g0.isPresent() && line != null && ClaudeLife.ackOnly(rawMessage)) { String kept = ClaudeChat.dropClauses(line, ".*\\b(stay|staying|sticking|following|follow|coming|on it|on my way|heading)\\b.*"); if (!kept.equals(line)) com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] acknowledgment: \"{}\" said as \"{}\" (ChatListener.handle)", line, kept); line = kept.isBlank() ? null : kept; }
            if (g0.isPresent() && line != null) { String ahead = ClaudeLife.ruleAhead(g0.get(), player); if (ahead != null) { com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] a rule runs before their order: \"{}\" said first (ChatListener.handle)", ahead); line = ahead + ", then " + (line.length() > 1 ? Character.toLowerCase(line.charAt(0)) + line.substring(1) : line); } }
        } finally { said = ClaudeChat.say(player, line, "chat: " + rawMessage); }
        return said;
    }

    /** Applies what the reply says to do: a job, standing instructions, the shared goal, follow/stay/come/fight. */
    private static void act(ClaudeEntity g, ServerPlayer player, JsonObject reply, String rawMessage) {
        if (ClaudeLife.ackOnly(rawMessage) && ClaudeChat.offerOpen(player.server)) { com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] \"{}\" answers his offer \"{}\": an order, its steps kept (ChatListener.act)", rawMessage, ClaudeChat.lastOffer); ClaudeChat.answeredOffer = ClaudeChat.lastOffer; ClaudeChat.answeredAt = player.server.getTickCount(); ClaudeChat.lastOffer = ""; }
        else if (ClaudeLife.ackOnly(rawMessage) && (java.util.Set.of("stay", "follow", "come").contains(reply.get("action").getAsString()) || reply.getAsJsonArray("steps").size() > 0 || !reply.get("new_goal").getAsString().isBlank())) { // (00:22 "valid" -> "staying where i am")
            com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] \"{}\" is an acknowledgment, not an order: action {} / goal \"{}\" / {} step(s) dropped (ChatListener.act)", rawMessage, reply.get("action").getAsString(), reply.get("new_goal").getAsString(), reply.getAsJsonArray("steps").size());
            reply.addProperty("action", "none"); reply.addProperty("new_goal", ""); reply.add("steps", new JsonArray()); if (reply.has("standing")) reply.add("standing", new JsonArray());
        }
        String goal = reply.get("new_goal").getAsString();
        String action = reply.get("action").getAsString();
        com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] action={} change={} goal=\"{}\" steps={}", action, reply.get("plan_change").getAsString(), goal, reply.getAsJsonArray("steps"));
        g.awaitingAnswerUntil = 0; // they said something back ("good", "sure"): that's the answer, carry on
        boolean specOnly = action.equals("none") && reply.getAsJsonArray("steps").size() == 0 && (reply.has("standing") && reply.getAsJsonArray("standing").size() > 0 || rawMessage.toLowerCase().matches("(?s).*\\b(from now on|should (always )?be|every time|whenever you|going forward|in (the )?future|always make)\\b.*"));
        if (specOnly && !goal.isBlank()) { com.claudemod.ClaudeMod.LOGGER.info("[Claude command] \"{}\" is their standing word on how a job is done, no job now: goal \"{}\" not taken (ChatListener.act)", rawMessage, goal); goal = ""; } // (bench 40/41 12-13: "make the highway 3 wide" set as a goal, his planner went for logs)
        if (!goal.isBlank() && !action.equals("fight")) { ClaudeLife.theirGoal(g, goal); g.prefs.remove("diamonds_for"); if (action.equals("none") && reply.getAsJsonArray("steps").size() == 0) ClaudeLife.openAsk(g, goal); } // (whose diamonds is per order: the new one's standing says it again, or it's unset)
        if (reply.getAsJsonArray("standing").size() > 0) ClaudeLife.standing(g, reply.getAsJsonArray("standing"));
        if (action.equals("resume") && ClaudeLife.resume(g, player)) { // (the job set aside, on again where it stood: steps of the reply's own would start it over)
            if (reply.getAsJsonArray("steps").size() > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] action=resume: the job set aside goes on as it stood, the reply's own {} step(s) dropped (ChatListener.act)", reply.getAsJsonArray("steps").size());
            reply.add("steps", new JsonArray()); }
        switch (action) {
            case "follow" -> ClaudeLife.follow(g, player);
            case "stay" -> ClaudeLife.stay(g);
            case "come" -> { if (player.isSpectator() && !rawMessage.toLowerCase().matches(".*\\b(come|here|over here|to me|with me|follow)\\b.*")) com.claudemod.ClaudeMod.LOGGER.info("[Claude reply] \"come\" for a spectator who didn't ask him over (\"{}\"): not walking to them", rawMessage); else ClaudeLife.come(g, player); } // ("beat the ender dragon" came back as action=come: 98 blocks at night toward a spectator, a creeper on the way)
            case "fight" -> ClaudeLife.fightNear(g, player, goal);
            case "stop" -> ClaudeLife.theyStopped(g, rawMessage); // (stop clears the ask; his own work resumes, nothing made up about them)
            default -> { }
        }
        // "this is your mine" / "you're in it" / "the one I'm standing at": that staircase (where they are) is his mine now
        if (rawMessage.toLowerCase().matches(".*(this is your mine|that'?s your mine|you'?re in it|use this mine|this one is yours|the one i'?m (standing|at)).*")) {
            net.minecraft.core.BlockPos at = com.claudemod.entity.life.Whereabouts.aware(g, player) ? com.claudemod.director.ClaudeLife.theirSpot(g, player) : null; // (where he sees them, or just heard them)
            if (at != null) { g.adoptMineAt = at.immutable(); g.prefs.put("new_mine", "yes"); }
            else ClaudeChat.say(player, "which one? i can't see you from here, send me its coords", "adopt mine: can't see them");
        }
        // "break the chests that aren't in your storage": done, not discussed
        String low = rawMessage.toLowerCase();
        if (low.matches(".*(break|get rid of|pick up|remove|take).*chests?.*(aren'?t|not in|outside|other|extra|stray).*")
                || low.matches(".*(break|get rid of|pick up|remove|take).*(other|extra|stray|random|leftover).*chests?.*")) {
            com.claudemod.ClaudeMod.LOGGER.info("[Claude command] {}", ClaudeLife.breakStrayChests(g, player));
            return;
        }
        if (g.prefs.containsKey("storage_at") && low.matches(".*(fill|finish|complete|add|place|put|another|3rd|third|more).*(chest|row|layer|storage|stack|it in).*")
                && !low.matches(".*(break|get rid of|remove|take).*") && !low.matches(".*-?[0-9]+[ ,]+-?[0-9]+[ ,]+-?[0-9]+.*")) { // filling in his storage (not a new spot): done, not discussed
            com.claudemod.ClaudeMod.LOGGER.info("[Claude command] {}", ClaudeLife.fillStorageNow(g, player));
            return;
        }
        // "put your storage chests at x y z": that's where his storage goes, set up there now (not a chest dropped next to them)
        var storage = java.util.regex.Pattern.compile("(?:storage|chests?)[^0-9-]*?(-?[0-9]+)[ ,]+(-?[0-9]+)[ ,]+(-?[0-9]+)").matcher(rawMessage.toLowerCase());
        if (storage.find()) {
            ClaudeLife.setUpStorageNow(g, player, new net.minecraft.core.BlockPos(Integer.parseInt(storage.group(1)), Integer.parseInt(storage.group(2)), Integer.parseInt(storage.group(3))));
            return;
        }
        if (ClaudeLife.bedtimeWords(rawMessage) && !action.equals("stop")) { // "go to bed claude": the sleep step (the reply made it go_to home, his unfinished door, for 10 minutes)
            boolean has = false; for (var el : reply.getAsJsonArray("steps")) if (el.getAsJsonObject().get("skill").getAsString().equals("sleep")) has = true;
            if (!has) {
                com.claudemod.ClaudeMod.LOGGER.info("[Claude command] \"{}\" is bedtime: the sleep step (the reply had {})", rawMessage, reply.getAsJsonArray("steps"));
                ClaudeLife.command(g, player, ClaudeLife.sleepSteps(), goal.isBlank() ? "go to bed (their words: \"" + rawMessage + "\")" : goal, "replace");
                return;
            }
        }
        if (reply.getAsJsonArray("steps").size() > 0) {
            ClaudeLife.command(g, player, reply.getAsJsonArray("steps"), goal.isBlank() || rawMessage.isEmpty() ? goal : goal + " (their words: \"" + rawMessage + "\")", !rawMessage.isEmpty() && ClaudeLife.ownWork(g) ? "replace" : reply.get("plan_change").getAsString()); // (their own words kept with the goal: "a stack of copper" lost "from your chest", and his own planning went back to mining it)
        } else if (action.equals("none") && rawMessage.toLowerCase().matches(".*\\b(help|save me|hurry)\\b.*")) {
            ClaudeLife.helpThem(g, player); // a cry for help is an order even if the reply forgot to make it one
        } else if (action.equals("none") && rawMessage.toLowerCase().trim().matches("(ok |okay |yeah |yes )?(continue|keep going|carry on|resume|go on|back to it|keep at it)[^a-z]*") && ClaudeLife.resume(g, player)) { // ("continue" with a job set aside: that job, where it stood)
        } else if (action.equals("none") && rawMessage.toLowerCase().trim().matches("(ok |okay |yeah |yes )?(continue|keep going|carry on|resume|go on|back to it|keep at it)[^a-z]*")
                && (!g.playerGoal.isBlank() && !g.playerGoal.startsWith("done") || !g.pausedGoal.isBlank())) {
            String job = !g.playerGoal.isBlank() && !g.playerGoal.startsWith("done") ? g.playerGoal : g.pausedGoal;
            g.pausedGoal = "";
            ClaudeLife.orderFromWords(g, player, job); // "continue": the job they gave him before, picked back up
        } else if (action.equals("none") && rawMessage.toLowerCase().trim().matches("(ok |okay |no |nah )?(stop|stop it|stop that|stop everything|cancel|cancel that|cancel it|nvm|never ?mind|nevermind)[^a-z]*")) {
            com.claudemod.ClaudeMod.LOGGER.info("[Claude command] \"{}\" is a plain stop and the reply gave no action: stopping (ChatListener.act)", rawMessage);
            ClaudeLife.theyStopped(g, rawMessage);
        } else if (action.equals("none") && !specOnly && !ClaudeLife.giveIfAsked(g, player, rawMessage) && looksLikeOrder(rawMessage)) {
            // an order ("go back to mining") but the reply only said "ok": drop what he's doing and plan from their words
            ClaudeLife.orderFromWords(g, player, goal.isBlank() ? rawMessage : goal + " (their words: \"" + rawMessage + "\")");
        }
    }

    public static boolean looksLikeOrder(String raw) {
        String m = raw.toLowerCase().trim();
        if (m.endsWith("?")) return false;
        return m.matches(".*\\b(go|get|make|mine|mining|dig|chop|cut|build|kill|beat|defeat|slay|hunt|fight|bring|craft|find|put|place|light|keep|collect|smelt|cook|gather|start|go back|head|explore|gear|prepare|prep|clear|take|grab|farm|plant|harvest|store|give|hand)\\b.*"); // (\\b: a word boundary; the old \b was a backspace, so this never matched)
    }
}
