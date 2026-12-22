package com.claudemod.director;

import java.util.ArrayList;
import java.util.List;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Decide;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Enchanting and the anvil as an expert uses them (the user 12-12: a fully competent player; World 19's dragon took 31 h
 * against a good player's 2). The table and its ring of bookshelves set down like a player's (the shelves two out, the cells
 * between kept clear so the game counts them); its three offers read as a player reads them, hovering each button: the level
 * it needs, the levels and lapis it takes, the one enchantment it shows. Each is priced in seconds of his time (what it saves
 * him on the road ahead against the XP those levels took to earn and the lapis), the best taken, none when none pays. Books
 * and spare gear go on at an anvil. Nothing here names another mod's enchantment: one he doesn't know is worth the default,
 * and the game's own sets say what the table can give. Priced into the dragon run (side), never a forced row.
 */
public final class Enchanting {
    private Enchanting() {}

    static double w(String n, double d) { return com.claudemod.entity.life.Weights.w(n, d); }
    static String id(Holder<Enchantment> e) { return e.unwrapKey().map(k -> k.location().getPath()).orElse("an enchantment"); }
    static boolean dragon(ClaudeEntity g) { return g.playerGoal != null && g.playerGoal.toLowerCase().contains("dragon"); }

    // ------------------------------------------------------------------ what an enchantment is worth to him
    /**
     * Seconds this enchantment at this level on that item saves him on the road ahead (a trip's digs, fights, hits and falls, as
     * Kit.worth prices gear): Efficiency by the digs it shortens, Sharpness by the swings, Protection by the hits through his
     * armor, Feather Falling by the falls (the End's above all), Fortune while diamonds are still wanted, Looting while blaze rods
     * and pearls are, Power and Infinity for the crystals and the dragon, Mending most of all; curses below nothing.
     */
    public static double worth(ClaudeEntity g, ItemStack on, Holder<Enchantment> e, int lvl) {
        String n = id(e); boolean dragon = dragon(g); double hpS = w("kit.hp_s", 6), dmg = Decide.hitHp(), taken = Decide.throughArmor(g, dmg) / Math.max(0.1, dmg);
        switch (n) {
            case "protection": return w("kit.trip_hits", 60) * dmg * taken * Math.min(0.8, 0.04 * lvl) * hpS; // (4% of every hit a level, all pieces together to 80%)
            case "fire_protection": return w("enchant.fire_hp", 30) * Math.min(0.8, 0.08 * lvl) * hpS; // (the Nether's burns, a blaze's fireballs)
            case "blast_protection": return w("enchant.blast_hp", 10) * Math.min(0.8, 0.08 * lvl) * hpS;
            case "projectile_protection": return w("enchant.arrow_hp", 30) * Math.min(0.8, 0.08 * lvl) * hpS; // (skeletons, blazes, ghasts)
            case "feather_falling": return w(dragon ? "enchant.fall_hp_dragon" : "enchant.fall_hp", dragon ? 40 : 15) * Math.min(0.8, 0.12 * lvl) * hpS; // (the End: the dragon's knock up, the pillars)
            case "efficiency": return digsSaved(on, lvl);
            case "fortune": return diamondsWanted(g) ? w("enchant.fortune_s", 120) * lvl : w("enchant.fortune_late_s", 15) * lvl; // (a diamond ore 1 -> ~2.2 at III: the armor comes sooner)
            case "silk_touch": return w("enchant.silk_s", 10); // (nothing on the dragon path wants a block whole)
            case "unbreaking": return w("enchant.unbreaking_s", 30) * lvl;
            case "mending": return w("enchant.mending_s", 400);
            case "sharpness": return swingsSaved(g, on, 0.5 * lvl + 0.5, 1.0);
            case "smite": return swingsSaved(g, on, 2.5 * lvl, w("enchant.undead_share", 0.3));
            case "bane_of_arthropods": return swingsSaved(g, on, 2.5 * lvl, w("enchant.arthropod_share", 0.1));
            case "looting": return looting(g, lvl);
            case "power": return w(dragon ? "enchant.power_dragon_s" : "enchant.power_s", dragon ? 90 : 20) * lvl; // (the crystals and the dragon go down in fewer arrows)
            case "infinity": return dragon ? w("enchant.infinity_s", 300) : 40; // (no arrow hunts: one arrow does)
            case "binding_curse": return -w("enchant.binding_s", 2000);
            case "vanishing_curse": return -w("enchant.vanishing_s", 300);
            case "knockback": case "punch": return 0; // (a blaze or an enderman knocked out of reach is a fight drawn out)
            default: return w("enchant.other_s", 10) * lvl; // (respiration, depth strider, sweeping, flame, fire aspect, thorns; another mod's)
        }
    }
    /** Seconds a trip's digs save with Efficiency at lvl: the game's own dig time on stone, deepslate, a log, dirt, for those this tool is fast on. */
    static double digsSaved(ItemStack on, int lvl) {
        double saved = 0; int kinds = 0;
        for (BlockState s : new BlockState[] {Blocks.STONE.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), Blocks.DIRT.defaultBlockState()}) {
            float speed = on.getDestroySpeed(s); if (speed <= 1.5f) continue;
            float hard = s.getBlock().defaultDestroyTime(); kinds++;
            saved += (Math.ceil(30 * hard / speed) - Math.ceil(30 * hard / (speed + lvl * lvl + 1))) / 20.0; } // (a tick's work is speed / hardness / 30 of the block; Efficiency adds lvl^2 + 1 to the speed)
        return kinds == 0 ? 0 : saved / kinds * w("kit.trip_digs", 2000);
    }
    /** Seconds a trip's fights save with extra damage a hit on that weapon (share: of the trip's kills it counts on). */
    static double swingsSaved(ClaudeEntity g, ItemStack on, double extra, double share) {
        double base = on.getItem() instanceof net.minecraft.world.item.SwordItem sw ? 4 + sw.getTier().getAttackDamageBonus() : on.getItem() instanceof net.minecraft.world.item.AxeItem ax ? 7 + ax.getTier().getAttackDamageBonus() : 1;
        double mob = w("kit.mob_hp", 20), swing = com.claudemod.entity.goals.WorkGoal.hitS(com.claudemod.entity.goals.WorkGoal.weaponSpeed(g, on)), hpS = w("kit.hp_s", 6), dmg = Decide.hitHp();
        double saved = share * w("kit.trip_kills", 15) * Math.max(0, (Math.ceil(mob / base) - Math.ceil(mob / (base + extra))) * swing);
        return saved + saved * w("kit.fight_hits_per_s", 0.4) * Decide.throughArmor(g, dmg) * hpS; // (fewer swings, fewer hits taken: Kit.worth's sword)
    }
    /** Looting: blaze rods and pearls still to get on the run come off fewer kills (0-1 a kill, up to lvl more). */
    static double looting(ClaudeEntity g, int lvl) {
        if (!dragon(g) || !(g.level() instanceof ServerLevel level)) return w("enchant.looting_s", 20) * lvl;
        var st = ClaudeLife.stored(g, level); int eyes = g.inventory.count(s -> s.is(Items.ENDER_EYE)) + st.getOrDefault(Items.ENDER_EYE, 0);
        int rods = Math.max(0, (12 - eyes + 1) / 2 - g.inventory.count(s -> s.is(Items.BLAZE_ROD)) - st.getOrDefault(Items.BLAZE_ROD, 0));
        int pearls = Math.max(0, 12 - eyes - g.inventory.count(s -> s.is(Items.ENDER_PEARL)) - st.getOrDefault(Items.ENDER_PEARL, 0));
        double per = 0.5, with = 0.5 + lvl / 2.0; // (the drop's average without and with it)
        return rods * (1 / per - 1 / with) * w("enchant.blaze_kill_s", 25) + pearls * (1 / per - 1 / with) * w("enchant.enderman_kill_s", 40);
    }
    /** Diamonds still wanted: a diamond piece of his kit not made yet. */
    static boolean diamondsWanted(ClaudeEntity g) { for (Item i : Kit.missing(g, true).keySet()) if (Knowledge.id(i).contains("diamond")) return true; return g.inventory.count(s -> s.is(Items.DIAMOND_PICKAXE)) == 0; }

    // ------------------------------------------------------------------ levels and offers
    /** XP points from level l to l + 1, the game's curve. */
    static int xpFor(int l) { return l >= 30 ? 112 + (l - 30) * 9 : l >= 15 ? 37 + (l - 15) * 5 : 7 + l * 2; }
    /** Seconds his top k levels took to earn, from level l (what spending them gives up: the top of the curve is dear). */
    static double levelsS(int l, int k) { double p = 0; for (int i = 1; i <= k && l - i >= 0; i++) p += xpFor(l - i); return p * w("enchant.s_per_xp", 0.4); }
    /** The enchantments the table can give that item at that power, with the game's weights. */
    static List<EnchantmentInstance> pool(ServerLevel level, ItemStack item, int power) {
        var tag = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        return tag.isEmpty() ? List.of() : EnchantmentHelper.getAvailableEnchantmentResults(power, item, tag.get().stream());
    }
    /** What an enchant at that power is worth on average: the pool's weighted worth, once for the first and again for the others the game adds (another while random(50) <= its power, the power halved each time). */
    static double expected(ClaudeEntity g, ItemStack item, int power, boolean shown) {
        var pool = pool((ServerLevel) g.level(), item, power); if (pool.isEmpty()) return 0;
        double sum = 0, wt = 0; for (var ei : pool) { sum += ei.getWeight().asInt() * worth(g, item, ei.enchantment, ei.level); wt += ei.getWeight().asInt(); }
        double more = 0, p = 1; for (int c = power; c > 0; c /= 2) { p *= Math.min(1, (c + 1) / 50.0); more += p; }
        return sum / Math.max(1, wt) * ((shown ? 0 : 1) + more);
    }
    /** One button as a player reads it: the level it needs, the one enchantment it shows, what it's worth, what it costs. */
    public record Offer(int button, int needs, String shows, int lvl, double worth, double price) { public double net() { return worth - price; } }
    static List<Offer> read(ClaudeEntity g, EnchantmentMenu m, ItemStack item) {
        var ids = g.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).asHolderIdMap(); List<Offer> out = new ArrayList<>();
        for (int i = 0; i < 3; i++) { if (m.costs[i] <= 0 || m.enchantClue[i] < 0) continue; Holder<Enchantment> h = ids.byId(m.enchantClue[i]); if (h == null) continue;
            out.add(new Offer(i, m.costs[i], id(h), m.levelClue[i], worth(g, item, h, m.levelClue[i]) + expected(g, item, m.costs[i], true), levelsS(g.experienceLevel, i + 1) + (i + 1) * w("enchant.lapis_s", 4))); }
        return out;
    }
    /** The offer to take: the best net he can pay for (its level reached, the lapis there), or null when none pays. */
    static Offer pick(List<Offer> offers, int level, int lapis) {
        Offer best = null; for (Offer o : offers) if (o.needs() <= level && o.button() + 1 <= lapis && o.net() > 0 && (best == null || o.net() > best.net())) best = o;
        return best;
    }
    static String said(List<Offer> offers) { List<String> s = new ArrayList<>(); for (Offer o : offers) s.add("button " + o.button() + ": needs level " + o.needs() + ", shows " + o.shows() + " " + o.lvl() + ", worth ~" + Math.round(o.worth()) + " s for ~" + Math.round(o.price()) + " s of levels and lapis"); return String.join("; ", s); }

    // ------------------------------------------------------------------ the table and its shelves
    /** His enchanting table: one of his stations, else one he sees within 24. */
    static BlockPos table(ClaudeEntity g, ServerLevel level) {
        for (BlockPos p : g.myStations) if (level.isLoaded(p) && level.getBlockState(p).is(Blocks.ENCHANTING_TABLE) && p.distSqr(g.blockPosition()) <= 96 * 96) return p;
        List<BlockPos> seen = Hands.seen(g, level, Blocks.ENCHANTING_TABLE, 24, 1); return seen.isEmpty() ? null : seen.get(0);
    }
    /** Bookshelves the game counts for that table (in the ring two out, the cell between clear). */
    public static int shelves(ServerLevel level, BlockPos table) { int n = 0; for (BlockPos o : EnchantingTableBlock.BOOKSHELF_OFFSETS) if (EnchantingTableBlock.isValidBookShelf(level, table, o)) n++; return n; }
    /** The top offer's level a table with n shelves gives on average (the game: the third button max(base, 2n), base ~ 1-8 + n/2 + 0..n). */
    static int topFor(int n) { return Math.min(30, (int) Math.max(4.5 + n, 2 * n)); }
    static boolean open(ServerLevel level, BlockPos p) { BlockState s = level.getBlockState(p); return s.canBeReplaced() && level.getFluidState(p).isEmpty(); }
    /** A spot for a table and its full ring: 5 by 5 of floor, two clear above it, nothing of his builds in it; nearest him. */
    static BlockPos site(ClaudeEntity g, ServerLevel level) {
        BlockPos me = g.blockPosition(), best = null; double bd = Double.MAX_VALUE;
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = -1; dy <= 1; dy++) { BlockPos c = me.offset(dx, dy, dz); double d = c.distSqr(me);
            if (d >= bd || Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && dy == 0) continue; // (not on his own head)
            boolean ok = true;
            for (int x = -2; x <= 2 && ok; x++) for (int z = -2; z <= 2 && ok; z++) { BlockPos q = c.offset(x, 0, z);
                ok = open(level, q) && open(level, q.above()) && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP) && !com.claudemod.entity.life.TempLedger.hisBuild(g, level, q); }
            if (ok) { bd = d; best = c.immutable(); } }
        if (best == null) for (int r = 2; r <= 4 && best == null; r++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = me.relative(d, r); // (no room for a ring: the table alone, its shelves where they fit later)
            if (best == null && open(level, q) && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP) && !com.claudemod.entity.life.TempLedger.hisBuild(g, level, q)) best = q.immutable(); }
        return best;
    }
    /** Bookshelves he carries set into the free cells of the table's ring (the cell nearest him left as the way in), each kept as his build. */
    static int ringShelves(ClaudeEntity g, ServerLevel level, BlockPos table, int carried) {
        List<BlockPos> free = new ArrayList<>(); int now = shelves(level, table);
        for (BlockPos o : EnchantingTableBlock.BOOKSHELF_OFFSETS) { if (o.getY() != 0) continue; BlockPos q = table.offset(o), mid = table.offset(o.getX() / 2, 0, o.getZ() / 2); // (the ring at the table's own level: 16 cells, 15 count; the one left is his way in)
            if (open(level, q) && open(level, mid) && !level.getBlockState(q.below()).isAir()) free.add(q.immutable()); }
        free.sort(java.util.Comparator.comparingDouble(q -> -q.distSqr(g.blockPosition()))); // (far side first: the near gap is his way in)
        int n = Math.max(0, Math.min(Math.min(carried, 15 - now), free.size() - (now == 0 && free.size() == 16 ? 1 : 0)));
        for (int i = 0; i < n; i++) { com.claudemod.entity.life.TempLedger.planBuild(g, free.get(i), "Enchanting.ringShelves"); g.tasks.add(new Task.Place(free.get(i), Items.BOOKSHELF)); }
        return n;
    }

    // ------------------------------------------------------------------ the skills
    /** The thing to enchant: the one named on him (worn too), not enchanted yet; "best": the piece of his gear the table does most for. */
    static ItemStack which(ClaudeEntity g, String target) {
        List<ItemStack> mine = new ArrayList<>(); for (ItemStack s : g.getInventory().items) if (!s.isEmpty() && s.isEnchantable()) mine.add(s);
        for (EquipmentSlot sl : EquipmentSlot.values()) { ItemStack s = g.getItemBySlot(sl); if (!s.isEmpty() && s.isEnchantable() && !mine.contains(s)) mine.add(s); }
        String t = target == null ? "" : target.trim().toLowerCase().replace(' ', '_');
        if (t.isEmpty() || t.equals("best") || t.equals("gear")) { ItemStack best = null; double bv = 0; int pw = Math.min(30, Math.max(1, g.experienceLevel));
            for (ItemStack s : mine) { if (s.is(Items.BOOK)) continue; double v = expected(g, s, pw, false); if (v > bv) { bv = v; best = s; } } return best; } // (a book only when named: its enchantment goes on later, at an anvil)
        Item it = ClaudeLife.item(t);
        for (ItemStack s : mine) if (it != null ? s.is(it) : Knowledge.id(s.getItem()).contains(t)) return s;
        return null;
    }
    static int lapis(ClaudeEntity g) { return g.inventory.count(s -> s.is(Items.LAPIS_LAZULI)); }

    /**
     * enchant <item | best>: at his enchanting table (made and set down with the bookshelves he carries round it when he has
     * none), the item and lapis in, the offers read and priced, the best taken. Each round does the next thing the world
     * shows is missing and comes back: the table, its shelves, lapis, the walk and the window, the click.
     */
    public static String enchant(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level();
        if (g.containerMenu instanceof EnchantmentMenu m) return atTable(g, m, st);
        ItemStack item = which(g, st.target());
        if (item == null) return Hands.refuse("enchant", "enchant " + st.target(), "nothing of that on me the table can take (it takes gear and books that aren't enchanted yet)");
        BlockPos table = table(g, level); int carried = g.inventory.count(s -> s.is(Items.BOOKSHELF));
        if (table == null) {
            if (g.inventory.count(s -> s.is(Items.ENCHANTING_TABLE)) == 0) {
                g.skillQueue.addFirst(st); g.skillQueue.addFirst(new Skills.Step("obtain", "enchanting_table", 1, st.where()));
                ClaudeMod.LOGGER.info("[Claude enchant] no enchanting table of his or in sight: one made first (4 obsidian, 2 diamonds, a book: paper from sugar cane, leather) (Enchanting.enchant)");
                return "an enchanting table first: 4 obsidian, 2 diamonds and a book (3 paper from sugar cane, a leather)";
            }
            BlockPos site = site(g, level);
            if (site == null) return Hands.refuse("enchant", "enchant " + st.target(), "no flat 5 by 5 spot by me for the table and its bookshelf ring");
            com.claudemod.entity.life.TempLedger.planBuild(g, site, "Enchanting.enchant"); g.tasks.add(new Task.Place(site, Items.ENCHANTING_TABLE)); g.myStations.add(site);
            g.skillQueue.addFirst(st);
            ClaudeMod.LOGGER.info("[Claude enchant] his enchanting table set down at {}, room for 15 bookshelves round it ({} on him) (Enchanting.enchant)", site.toShortString(), carried);
            return "setting my enchanting table down at " + site.toShortString() + " (room round it for the bookshelves)";
        }
        g.myStations.add(table.immutable());
        int shelves = shelves(level, table);
        if (carried > 0 && shelves < 15) { int n = ringShelves(g, level, table, carried);
            if (n > 0) { g.skillQueue.addFirst(st); ClaudeMod.LOGGER.info("[Claude enchant] {} bookshelves into the ring round his table at {} ({} counted now) (Enchanting.enchant)", n, table.toShortString(), shelves); return "setting " + n + " bookshelves round my table (" + shelves + " counted now, 15 is the most it uses)"; } }
        if (lapis(g) == 0) { g.skillQueue.addFirst(st); g.skillQueue.addFirst(new Skills.Step("obtain", "lapis_lazuli", 3, st.where())); return "lapis first: the table takes 1-3 a go"; }
        if (g.experienceLevel < 1) return Hands.refuse("enchant", "enchant " + Knowledge.id(item.getItem()), "no levels to spend (level 0): mining ore, smelting and fights give the XP");
        g.skillQueue.addFirst(st); Hands.fresh(g); g.tasks.add(new Task.Use(table.immutable(), null, null, 1));
        return "to my enchanting table at " + table.toShortString() + " (" + shelves + " bookshelves count; level " + g.experienceLevel + ", " + lapis(g) + " lapis)";
    }

    private static java.util.Map<java.util.UUID, Integer> reading; // when he began reading the open table's offers (static: fields added live start null)
    /** At the open table: the item and lapis in, its three offers read and priced, the best taken (or none), the item back on him, the window closed. */
    static String atTable(ClaudeEntity g, EnchantmentMenu m, Skills.Step st) {
        ItemStack item0 = m.getSlot(0).getItem().isEmpty() ? which(g, st.target()) : m.getSlot(0).getItem();
        if (item0 == null) { g.closeContainer(); return Hands.refuse("enchant", "enchant " + st.target(), "nothing of that on me the table can take"); }
        EquipmentSlot worn = null; for (EquipmentSlot sl : EquipmentSlot.values()) if (sl.isArmor() && g.getItemBySlot(sl) == item0) worn = sl;
        if (worn != null) { ItemStack off = item0.copy(); g.setItemSlot(worn, ItemStack.EMPTY); g.getInventory().add(off.copy()); item0 = g.inventory.find(s -> s.isEnchantable() && ItemStack.isSameItemSameComponents(s, off)); } // (worn: off, as a player takes it off to put it on the table; the pack holds a copy of it)
        final ItemStack item = item0;
        String nm = Knowledge.id(item.getItem());
        if (m.getSlot(0).getItem().isEmpty()) { int at = -1; for (int i = 0; i < m.slots.size(); i++) if (m.getSlot(i).container == g.getInventory() && m.getSlot(i).getItem() == item) at = i;
            if (at < 0) { g.closeContainer(); return Hands.refuse("enchant", "enchant " + nm, "lost track of it in my pack"); }
            m.clicked(at, 0, net.minecraft.world.inventory.ClickType.PICKUP, g); m.clicked(0, 0, net.minecraft.world.inventory.ClickType.PICKUP, g); Hands.stow(g, m); }
        if (m.getSlot(1).getItem().isEmpty()) Hands.put(g, m, Items.LAPIS_LAZULI, 1, Math.min(3, lapis(g)));
        ItemStack in = m.getSlot(0).getItem(); int lapis = m.getSlot(1).getItem().getCount();
        List<Offer> offers = read(g, m, in); Offer best = pick(offers, g.experienceLevel, lapis);
        if (reading == null) reading = new java.util.HashMap<>(); Integer at0 = reading.get(g.getUUID()); // (a player hovers each button before clicking: a second with the window open)
        if (at0 == null || g.tickCount - at0 > 20 * 10 || g.tickCount < at0) { reading.put(g.getUUID(), g.tickCount); g.skillQueue.addFirst(st); g.tasks.add(new Task.Wait(20, false)); Hands.s(g).guiTick = g.tickCount; return "reading the table's offers for my " + nm + " (" + offers.size() + " shown)"; }
        reading.remove(g.getUUID());
        ClaudeMod.LOGGER.info("[Claude enchant] the table's offers for his {} (level {}, {} lapis in): {}; {} (Enchanting.atTable)", nm, g.experienceLevel, lapis, offers.isEmpty() ? "none" : said(offers), best == null ? "none pays: levels kept" : "button " + best.button() + " (" + best.shows() + ")");
        String did;
        if (best != null && m.clickMenuButton(g, best.button())) { var got = m.getSlot(0).getItem().getEnchantments(); List<String> e = new ArrayList<>(); for (var x : got.entrySet()) e.add(id(x.getKey()) + " " + x.getIntValue());
            did = "enchanted my " + nm + ": " + String.join(", ", e) + " (button " + best.button() + ", " + (best.button() + 1) + " level(s) and lapis; level " + g.experienceLevel + " now)"; }
        else did = best == null ? "kept my levels: no offer pays for its levels and lapis now (" + (offers.isEmpty() ? "none" : said(offers)) + ")" : "failed: the table didn't take button " + best.button();
        for (int i = 0; i < 2; i++) if (!m.getSlot(i).getItem().isEmpty()) m.clicked(i, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, g);
        m.broadcastChanges(); g.closeContainer();
        if (worn != null) { final ItemStack back = g.inventory.find(s -> s.getItem() == item.getItem()); if (!back.isEmpty() && g.getItemBySlot(worn).isEmpty()) { g.setItemSlot(worn, back.copy()); back.setCount(0); } }
        ClaudeMod.LOGGER.info("[Claude enchant] {} (Enchanting.atTable)", did);
        return did;
    }

    /**
     * anvil <item>: an enchanted book of his onto it, else a spare of the same onto it, else its repair stuff (a diamond for a
     * diamond tool), at his anvil (set down from his pack, or one made when asked). The cost read off the window and taken only
     * when what it adds pays for the levels.
     */
    public static String anvil(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level();
        if (g.containerMenu instanceof AnvilMenu am) return atAnvil(g, am, st);
        String t = st.target().trim().toLowerCase().replace(' ', '_'); Item it = ClaudeLife.item(t);
        ItemStack item = it == null ? ItemStack.EMPTY : g.inventory.find(s -> s.is(it));
        if (item.isEmpty()) return Hands.refuse("anvil", "anvil " + t, "no " + t + " on me");
        if (other(g, item) == null) return Hands.refuse("anvil", "anvil " + t, "nothing to put with it: no book that goes on it, no spare one, nothing to mend it with" + (item.isDamaged() ? "" : " (and it isn't worn)"));
        BlockPos anv = null; for (BlockPos p : g.myStations) if (level.isLoaded(p) && level.getBlockState(p).is(net.minecraft.tags.BlockTags.ANVIL) && p.distSqr(g.blockPosition()) <= 96 * 96) anv = p;
        if (anv == null) { var s0 = Hands.seen(g, level, Blocks.ANVIL, 24, 1); if (s0.isEmpty()) s0 = Hands.seen(g, level, Blocks.CHIPPED_ANVIL, 24, 1); if (s0.isEmpty()) s0 = Hands.seen(g, level, Blocks.DAMAGED_ANVIL, 24, 1); if (!s0.isEmpty()) anv = s0.get(0); }
        if (anv == null) {
            if (g.inventory.count(s -> s.is(Items.ANVIL)) == 0) { g.skillQueue.addFirst(st); g.skillQueue.addFirst(new Skills.Step("obtain", "anvil", 1, st.where())); return "an anvil first (3 iron blocks and 4 ingots)"; }
            BlockPos spot = null; for (int r = 1; r <= 3 && spot == null; r++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = g.blockPosition().relative(d, r); if (spot == null && open(level, q) && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP)) spot = q.immutable(); }
            if (spot == null) return Hands.refuse("anvil", "anvil " + t, "no floor beside me to set my anvil on");
            com.claudemod.entity.life.TempLedger.planBuild(g, spot, "Enchanting.anvil"); g.tasks.add(new Task.Place(spot, Items.ANVIL)); g.myStations.add(spot); g.skillQueue.addFirst(st);
            return "setting my anvil down at " + spot.toShortString();
        }
        g.skillQueue.addFirst(st); Hands.fresh(g); g.tasks.add(new Task.Use(anv.immutable(), null, null, 1));
        return "to the anvil at " + anv.toShortString();
    }
    /** What goes with it on the anvil: the book whose enchantments on it are worth most, else a spare of it, else what mends it (worn only). */
    static ItemStack other(ClaudeEntity g, ItemStack item) {
        ItemStack best = null; double bv = 0;
        for (ItemStack b : g.getInventory().items) { var st = b.get(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS); if (!b.is(Items.ENCHANTED_BOOK) || st == null) continue;
            double v = 0; for (var e : st.entrySet()) if (item.supportsEnchantment(e.getKey()) && item.getEnchantments().getLevel(e.getKey()) < e.getIntValue() && EnchantmentHelper.isEnchantmentCompatible(item.getEnchantments().keySet().stream().filter(k -> !k.equals(e.getKey())).toList(), e.getKey())) v += worth(g, item, e.getKey(), e.getIntValue()) - worth(g, item, e.getKey(), item.getEnchantments().getLevel(e.getKey()));
            if (v > bv) { bv = v; best = b; } }
        if (best != null) return best;
        for (ItemStack s : g.getInventory().items) if (s != item && s.is(item.getItem()) && (item.isDamaged() || !s.getEnchantments().isEmpty())) return s;
        if (item.isDamaged()) for (ItemStack s : g.getInventory().items) if (!s.isEmpty() && item.getItem().isValidRepairItem(item, s)) return s;
        return null;
    }
    /** At the open anvil: the item and its other in, the cost read, the result taken if it pays, the window closed. */
    static String atAnvil(ClaudeEntity g, AnvilMenu am, Skills.Step st) {
        String t = st.target().trim().toLowerCase().replace(' ', '_'); Item it = ClaudeLife.item(t);
        ItemStack item = !am.getSlot(0).getItem().isEmpty() ? am.getSlot(0).getItem() : it == null ? ItemStack.EMPTY : g.inventory.find(s -> s.is(it)); // (already in from the read before: as it lies)
        ItemStack with = !am.getSlot(1).getItem().isEmpty() ? am.getSlot(1).getItem() : item.isEmpty() ? null : other(g, item);
        if (item.isEmpty() || with == null) { g.closeContainer(); return Hands.refuse("anvil", "anvil " + t, "the item or what goes with it isn't on me any more"); }
        double before = 0; for (var e : item.getEnchantments().entrySet()) before += worth(g, item, e.getKey(), e.getIntValue());
        int wear = item.getDamageValue();
        for (ItemStack s : new ItemStack[] {item, with}) { int at = -1; for (int i = 0; i < am.slots.size(); i++) if (am.getSlot(i).container == g.getInventory() && am.getSlot(i).getItem() == s) at = i;
            int to = s == item ? 0 : 1; if (at < 0) continue; am.clicked(at, 0, net.minecraft.world.inventory.ClickType.PICKUP, g); am.clicked(to, 0, net.minecraft.world.inventory.ClickType.PICKUP, g); Hands.stow(g, am); }
        am.createResult(); ItemStack out = am.getSlot(2).getItem().copy(); int cost = am.getCost();
        if (reading == null) reading = new java.util.HashMap<>(); Integer at0 = reading.get(g.getUUID()); // (the cost read off the window before the take, as a player does)
        if (!out.isEmpty() && (at0 == null || g.tickCount - at0 > 20 * 10 || g.tickCount < at0)) { reading.put(g.getUUID(), g.tickCount); g.skillQueue.addFirst(st); g.tasks.add(new Task.Wait(20, false)); Hands.s(g).guiTick = g.tickCount; return "reading the anvil: " + cost + " level(s) for it"; }
        reading.remove(g.getUUID());
        double after = 0; for (var e : out.getEnchantments().entrySet()) after += worth(g, out, e.getKey(), e.getIntValue());
        double gain = after - before + (out.isEmpty() ? 0 : Math.max(0, wear - out.getDamageValue()) / (double) Math.max(1, item.getMaxDamage()) * w("enchant.repair_s", 300));
        double price = levelsS(g.experienceLevel, cost);
        String did;
        if (out.isEmpty()) did = "failed: the anvil makes nothing of " + Knowledge.id(item.getItem()) + " and " + Knowledge.id(with.getItem());
        else if (cost >= 40) did = "failed: too expensive for the anvil (" + cost + " levels: an item worked on too often)";
        else if (cost > g.experienceLevel) did = "failed: it costs " + cost + " levels, I have " + g.experienceLevel;
        else if (gain <= price) did = "kept my levels: it adds ~" + Math.round(gain) + " s for ~" + Math.round(price) + " s of levels (" + cost + ")";
        else { String r = Hands.take(g, am, 2, 1); List<String> e = new ArrayList<>(); for (var x : out.getEnchantments().entrySet()) e.add(id(x.getKey()) + " " + x.getIntValue());
            did = r.startsWith("took") ? "anvil: my " + Knowledge.id(out.getItem()) + " now " + (e.isEmpty() ? "mended" : String.join(", ", e)) + (out.getDamageValue() < wear ? ", mended" : "") + " (" + cost + " levels; level " + g.experienceLevel + " now)" : "failed: " + r; }
        for (int i = 0; i < 2; i++) if (!am.getSlot(i).getItem().isEmpty()) am.clicked(i, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, g);
        am.broadcastChanges(); g.closeContainer();
        ClaudeMod.LOGGER.info("[Claude enchant] anvil {} with {}: cost {}, worth ~{} s, levels ~{} s: {} (Enchanting.atAnvil)", Knowledge.id(item.getItem()), Knowledge.id(with.getItem()), cost, Math.round(gain), Math.round(price), did);
        return did;
    }

    // ------------------------------------------------------------------ priced on the dragon path
    /**
     * Enchanting as a priced side step on the run (never a row of its own): his unenchanted gear, what the table would do for
     * the best piece at the levels he has and the shelves his table has, against the walk to it, the lapis, the levels, the
     * table itself when he has none (its book and its obsidian and diamonds from his pack or chests only: no trip is made for a
     * table). The [Claude decide] line says every price. Null: carrying on pays better, or nothing to price.
     */
    public static Skills.Step side(ClaudeEntity g, ServerLevel level, boolean say) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD || g.experienceLevel < w("enchant.min_level", 5)) return null;
        ItemStack item = which(g, "best"); if (item == null) return null;
        BlockPos table = table(g, level); int shelves = table == null ? 0 : shelves(level, table) + g.inventory.count(s -> s.is(Items.BOOKSHELF));
        int power = Math.min(Math.min(15, shelves) <= 0 ? topFor(0) : topFor(Math.min(15, shelves)), g.experienceLevel);
        double gain = expected(g, item, power, false);
        double walk = table == null ? 0 : Math.sqrt(table.distSqr(g.blockPosition())) * 2 / Decide.sprint();
        var st = ClaudeLife.stored(g, level); java.util.function.ToIntFunction<Item> have = i -> g.inventory.count(s -> s.is(i)) + st.getOrDefault(i, 0);
        boolean tableMats = have.applyAsInt(Items.ENCHANTING_TABLE) > 0 || have.applyAsInt(Items.OBSIDIAN) >= 4 && have.applyAsInt(Items.DIAMOND) >= 2 + (diamondsWanted(g) ? w("enchant.diamonds_kept", 3) : 0) && (have.applyAsInt(Items.BOOK) > 0 || have.applyAsInt(Items.LEATHER) > 0);
        String no = table == null && !tableMats ? "no table, and no obsidian, diamonds and a book's leather to spare for one" : have.applyAsInt(Items.LAPIS_LAZULI) == 0 ? "no lapis on me or in my chests" : null;
        double price = walk + (table == null ? w("enchant.table_make_s", 120) : 0) + w("enchant.window_s", 6) + levelsS(g.experienceLevel, 3) + 3 * w("enchant.lapis_s", 4);
        String what = Knowledge.id(item.getItem());
        var pick = Decide.choose(g, "enchant.now", "level " + g.experienceLevel + ", " + (table == null ? "no table yet" : "his table " + (int) Math.sqrt(table.distSqr(g.blockPosition())) + " off with " + shelves + " shelves") + ", top offer ~level " + power, say, List.of(
            no != null ? Decide.Option.out("enchant my " + what, no) : Decide.Option.of("enchant my " + what, price - gain, "worth ~" + Math.round(gain) + " s on the road ahead for ~" + Math.round(price) + " s (walk, " + (table == null ? "a table made, " : "") + "levels, lapis)"),
            Decide.Option.of("carry on", 0, "levels kept for later")));
        return pick == null || !pick.name().startsWith("enchant") ? null : new Skills.Step("enchant", what, 1);
    }
}
