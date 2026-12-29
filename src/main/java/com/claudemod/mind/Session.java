package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.mind.Mind.Call;
import java.util.ArrayList;
import java.util.List;

/**
 * His mind is a Claude Code session: it calls his tools through Door and is told everything in their results. Nothing can be pushed to it while it works
 * (a line typed to Claude Code waits for the open calls to end), so something he has to hear ends them: they come back "running", with the news behind them.
 * A turn of his that has ended is begun again by the program that runs him (tools/mind/play.mjs), with the news it fetches from Door.
 */
final class Session implements Mind.Talk {
    /** The longest he goes on writing one answer, in ticks: when its end was never heard of, it's taken for ended after this. */
    private static final int WRITING = 20 * 20;
    /** It has been open for as long as whoever called waits. */
    private boolean late(Call c) { return m.g.tickCount - c.at > 20 * c.open.patience(); }
    private final Mind m; private final Door door; private int asks, toldAt = -999; private String toldBy; private boolean diedTold; // (the call whose result last held something he has to hear; null: a new turn began with it)
    /** What he was told last. His next call, or the end of his turn, shows he read it; a session that dies first leaves it to the next one. */
    private final List<String> unsure = new ArrayList<>();
    Session(Mind m) { this.m = m; door = Door.of(m.g.getGameProfile().getName()); door.diary = com.claudemod.body.Hud.diary(m.g); door.drop("You were away from the game while this was open."); }

    @Override public void tick() {
        door.tick(m.g.getServer()); int t = m.g.tickCount;
        if (door.fresh()) { m.wake |= !unsure.isEmpty() || door.notes(); m.news.addAll(0, unsure); unsure.clear(); m.anew("You've just come into this body."); }
        String late = door.late(); if (!late.isEmpty()) m.event("[session] " + late.substring(2).trim(), false);
        if (door.shortened()) { m.blank(); m.worn = null; String l = door.knows() ? "" : m.list(); if (java.nio.file.Files.exists(door.diary)) l = " What you did in all the days before is in your diary (`look`)." + l; if (!l.isEmpty()) m.event("[session] Your conversation was shortened." + l, false); } // (its keeper, play.mjs, gives it to him right behind the summary: 13,200 tokens, 20 times in a night, had come twice)
        if (m.owed.isEmpty() && door.waiting()) unsure.clear();
        for (String s : door.asked()) { m.stir(); m.event("[builder] " + s, true); }
        for (Door.In in; (in = door.next()) != null; ) take(in);
        m.next(); // (a `wait` for what's over already, unread, isn't cut short by the news of it)
        for (Call c : List.copyOf(m.owed.values())) if (c.open.cut()) { m.owed.remove(c.id); c.told = true; } // (he stopped waiting for it: its end comes as a line)
        if (m.resting()) { for (Call c : List.copyOf(m.owed.values())) if (still(c) && (!c.open.guest || c.name.equals("say") || late(c))) reply(c, Mind.nobody() + ". " + c.open.rest("End your turn: you'll be woken when someone is back."), false); return; }
        if (m.wake && !m.owed.isEmpty() && !soon()) { m.cut(); m.running(); for (Call c : List.copyOf(m.owed.values())) m.answer(c, c.name.equals("wait") ? "Something happened." : "Said.", null); return; }
        for (Call c : List.copyOf(m.owed.values())) {
            if (c.name.equals("wait")) { c.after |= after(c); if (m.over(c) || before(c.id) || back(c)) { m.cut(); m.answer(c, "Nothing more than you've just been told.", null); } else if (late(c)) m.answer(c, "No news in " + c.open.patience() + " seconds.", null); }
            else if (c.behind != null && m.owed.containsKey(c.behind.id)) continue;
            else if (c.name.equals("say")) { var with = door.with(c.id); if (before(c.id) || (with == null ? t - c.at > WRITING : late(c)) || with != null && !with.values().stream().allMatch("say"::equals)) { if (m.line.contains(c)) m.running(c); else m.answer(c, "Said.", null); } } // (words alone are no reason to ask him again: open till there is one)
            else if (before(c.id) || late(c)) m.running(c);
        }
        if (m.wake && m.owed.isEmpty() && door.waiting() && door.wake(news() + "\n" + (where ? Mind.esc(you()) + "\n" : "") + Tools.clock(m.g))) { where = false; said(null); }
    }
    /** All he has open is over in a moment: he reads what's new with how that went. Cut off, its own end broke into his next call, and that one's into the one after it, each back at 0 s and he one result behind (main, 12-24, 01:28:20 to :24, five in a row). */
    private boolean soon() { return m.hands != null && m.owed.values().stream().allMatch(c -> !c.name.equals("wait") && (Tools.brief(c.name) || c.name.equals("use")) && m.g.tickCount - c.at < 20); }
    /** Where his job's end leaves him: once an answer, behind the last of its results, not in each. */
    private boolean where; String where() { where = true; return ""; }
    private String you() { String s = Tools.you(m.g); ClaudeMod.LOGGER.info("[Claude mind] where that leaves him: {}", s); return s; }
    /** One call of his. While one before it still has his hands and is open, it is the next line of the same answer: it waits its turn, whatever it is. */
    private void take(Door.In in) {
        if (m.bad != null) { var with = door.with(m.bad.id); if (with != null && !with.containsKey(in.id)) m.bad = null; } // (his next answer: he has read what failed, stage 3506)
        Call c = new Call(in.id, in.name, in.args); c.open = in; c.behind = c.name.equals("wait") || c.name.equals("stop") ? null : m.owed.values().stream().filter(o -> o.name.equals("wait") && o.in.has("timeout_seconds")).findFirst().orElse(null); m.came(c); { boolean news = m.wake; int was = toldAt; String by = toldBy; if (m.now(c) && !news) { toldAt = was; toldBy = by; } } asks++; if (!before(c.id)) unsure.clear();
        boolean script = c.behind != null || m.owed.values().stream().anyMatch(o -> Tools.hands(o.name)) || m.line.stream().anyMatch(o -> !o.told && !o.loose) || c.name.equals("say") && java.util.stream.Stream.concat(java.util.stream.Stream.ofNullable(m.hands), m.line.stream()).anyMatch(o -> Tools.hands(o.name) && same(o, c)); m.owed.put(c.id, c);
        if (m.resting()) { if (!still(c)) reply(c, "failed: " + Mind.nobody() + ", so you rest till someone is back. " + c.open.rest("End your turn: you'll be woken then."), true); return; }
        ClaudeMod.LOGGER.info("[Claude mind] call {}: {}", asks, c.says());
        if (c.name.equals("stop")) { boolean news = m.wake; int was = toldAt; String by = toldBy; m.stop(c); if (!news) { toldAt = was; toldBy = by; } } // (how his own stop ended things is nothing to break in with: what he calls next in that answer stays open)
        else if (c.name.equals("wait")) { if (m.owed.values().stream().anyMatch(o -> o != c && o.name.equals("wait"))) reply(c, "You're waiting already: one `wait` is enough.", false); return; } // (each came back with the same words, and his next answer held one more: up to six at a time)
        else if (m.bad != null && c.name.equals("say") && c.at - m.bad.at < WRITING && door.with(m.bad.id) == door.with(c.id)) m.unsaid(c); // (of the same answer as the call that failed)
        else if (c.name.equals("say") && !script) { for (Call x : List.copyOf(m.line)) if (x.name.equals("say") && x.in.equals(c.in)) { m.line.remove(x); m.answer(x, "Said.", null); } /* (the same words still waiting behind his job: once is enough) */ String r = Tools.run(m, c); if (!"Said.".equals(r)) m.answer(c, r, r.startsWith("failed") ? "failed" : null); }
        else if (Tools.hands(c.name) && (m.died || diedTold && before(c.id))) m.tooLate(c);
        else if (script || Tools.hands(m, c) && (m.hands != null || !m.line.isEmpty())) { m.line.add(c); if (!script && !m.nearly()) m.running(c); }
        else if (!m.begin(c)) m.fall(c);
    }
    /** A call from the answer he was writing when he was last told something: he reads that once all of its calls are back, so none of them is held open. */
    private boolean before(String id) { if (toldBy == null) return false; var with = door.with(toldBy); return with == null ? m.g.tickCount - toldAt < WRITING : with.containsKey(id); }
    /** Of one answer, though the first is back already ("running", as something was new): what the session says of it, and till it has, close behind. (main, 12-26, 13:15:18: he called a build of three minutes finished 0.2 s into it. Stage 3563) */
    private boolean same(Call a, Call c) { var with = door.with(a.id); return with != null ? with.containsKey(c.id) : door.with(c.id) == null && c.at - a.at < 20; }
    private boolean after(Call wait) { var with = door.with(wait.id); return with != null && with.entrySet().stream().takeWhile(e -> !e.getKey().equals(wait.id)).anyMatch(e -> !e.getValue().equals("say") && !e.getValue().equals("wait")); }
    /** All he asked for in the same answer has come back, and one of it failed or he said no time: he reads it once this wait is over. While one of them is open he reads nothing of it, and "job 869 goes on" was nine seconds old when he did (the speedrun, 12-25 23:57:27). */
    private boolean back(Call wait) {
        var with = door.with(wait.id); if (with == null || m.owed.values().stream().anyMatch(o -> o != wait && o.behind != wait && with.containsKey(o.id))) return false;
        return m.bad != null && with.containsKey(m.bad.id) || !wait.in.has("timeout_seconds") && with.values().stream().anyMatch(n -> !n.equals("say") && !n.equals("wait"));
    }
    private static boolean still(Call c) { return c.name.equals("wait") || c.name.equals("say"); }

    @Override public void answer(Call c, String text, String status) {
        if (c.told && !"running".equals(status) && !c.name.equals("wait")) { if (!c.name.equals("say") || "failed".equals(status)) m.event("[body] " + text, !m.rides(c)); return; } // (words that waited: only that they weren't said is news)
        reply(c, text, "failed".equals(status));
    }
    /** It goes back, with what he hasn't heard behind the last one still open: only then does he read any of it. */
    private void reply(Call c, String text, boolean failed) {
        if (Tools.hands(c.name)) unsure.add("[body] " + text); m.owed.remove(c.id); door.list = Mind.esc(m.list().strip().replace('\n', ' ')); /* (its keeper marks it as one line) */ boolean last = m.owed.isEmpty(); String all = Mind.esc(text); if (last) { all += (where && !text.startsWith("You're at ") ? "\n" + Mind.esc(you()) : "") + "\n\n" + Tools.clock(m.g); where = false; } if (last && !m.news.isEmpty()) { all += "\n" + news(); said(c.id); }
        else if (last) { if (m.wake && c.name.equals("wait")) ClaudeMod.LOGGER.info("[Claude mind] that wait ended with nothing to tell but {} (Session.reply)", m.bad == null ? "what isn't known here" : "how " + m.bad.says() + " failed"); m.wake = m.unheard = false; } // (he has his answer: left on, it ended every `wait` after it too)
        c.open.reply(all, failed);
    }
    private String news() { return String.join("\n", m.news); }
    private int read, older; private String readBy;
    @Override public int read(Call c) { return one(readBy, c.id) ? older : read; }
    /** Both of the same answer of his. */
    private boolean one(String a, String b) { var with = a == null || b == null ? null : door.with(a); return with != null && with.containsKey(b); }
    private void said(String by) { if (!one(readBy, by)) older = read; read = m.g.tickCount; readBy = by; if (m.wake) { toldAt = m.g.tickCount; toldBy = by; diedTold = m.died; m.died = false; } unsure.addAll(m.news); m.news.clear(); m.wake = false; m.late = false; m.person = false; m.unheard = false; }

    @Override public boolean hears() { return m.owed.isEmpty() ? door.waiting() : m.owed.keySet().stream().anyMatch(i -> door.with(i) != null); }
    @Override public boolean busy() { return !quiet(); }
    @Override public boolean quiet() { return m.owed.isEmpty() ? door.waiting() || gone() != null : m.owed.values().stream().allMatch(Session::still); }
    @Override public String gone() { return door.gone(); }
    @Override public void close() { door.drop("Another mind has your body now."); door.leave(); }
    @Override public int asks() { return asks; }
}
