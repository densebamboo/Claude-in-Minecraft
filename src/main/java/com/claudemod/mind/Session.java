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
    /** An answer of his arrives call by call. One that comes this soon after he was told something (ticks) is still from the answer before: it isn't held open, or his next thought would wait for it. */
    private static final int SAME = 30;
    /** The longest a call stays open, in ticks: Claude Code 2.1.216 may give up on one after five minutes. */
    private static final int OPEN = 20 * 240;
    private final Mind m; private int asks, toldAt = -999;
    /** What he was told last. His next call, or the end of his turn, shows he read it; a session that dies first leaves it to the next one. */
    private final List<String> unsure = new ArrayList<>();
    Session(Mind m) { this.m = m; Door.drop("You were away from the game while this was open."); }

    @Override public void tick() {
        Door.tick(m.g.getServer()); int t = m.g.tickCount;
        if (Door.fresh()) { m.wake |= !unsure.isEmpty(); m.news.addAll(0, unsure); unsure.clear(); m.anew("You've just come into this body."); }
        if (m.owed.isEmpty() && Door.waiting()) unsure.clear();
        for (String s : Door.asked()) m.event("[builder] " + s, true);
        for (Door.In in; (in = Door.next()) != null; ) take(in);
        for (Call c : List.copyOf(m.owed.values())) if (c.open.cut()) { m.owed.remove(c.id); c.told = true; } // (he stopped waiting for it: its end comes as a line)
        boolean busy = m.hands != null || !m.line.isEmpty();
        if (m.resting()) { for (Call c : List.copyOf(m.owed.values())) if (still(c)) reply(c, "Nobody else is on. End your turn: you'll be woken when someone is back.", false); return; }
        if (m.wake && !m.owed.isEmpty()) { m.running(); for (Call c : List.copyOf(m.owed.values())) m.answer(c, c.name.equals("wait") ? "Something happened." : "Said.", null); return; }
        for (Call c : List.copyOf(m.owed.values())) {
            if (c.name.equals("wait")) { if (!busy && c.told || t - toldAt < SAME) m.answer(c, "Nothing more than you've just been told.", null); else if (t - c.at > OPEN) m.answer(c, "No news in " + OPEN / 20 + " seconds. If nothing is running, end your turn: you'll be woken when there's something.", null); else if (busy) c.told = true; } // (told, for a wait: his hands were on something when it began)
            else if (c.name.equals("say")) { if (t - toldAt < SAME || m.owed.size() > 1 || t - c.at > OPEN) m.answer(c, "Said.", null); }
            else if (t - toldAt < SAME || t - c.at > OPEN) m.running(c);
        }
        if (m.wake && m.owed.isEmpty() && Door.wake(news())) { said(); toldAt = -999; } // (a new turn: nothing of an answer before it can still come in)
    }
    /** One call of his. While one before it still has his hands and is open, it is the next line of the same answer: it waits its turn, whatever it is. */
    private void take(Door.In in) {
        Call c = new Call(in.id, in.name, in.args); c.open = in; c.at = m.g.tickCount; asks++; unsure.clear();
        boolean script = m.owed.values().stream().anyMatch(o -> Tools.hands(o.name)) || m.line.stream().anyMatch(o -> !o.told && !o.loose); m.owed.put(c.id, c);
        if (m.resting()) { if (!still(c)) reply(c, "failed: nobody else is on, so you rest till someone is back. End your turn: you'll be woken then.", true); return; }
        ClaudeMod.LOGGER.info("[Claude mind] call {}: {}", asks, c.says());
        if (c.name.equals("stop")) { boolean news = m.wake; int was = toldAt; m.answer(c, m.stop(), null); if (!news) toldAt = was; } // (how his own stop ended things is nothing to break in with: what he calls next in that answer stays open)
        else if (c.name.equals("wait")) return;
        else if (c.name.equals("say") && !script) { String r = Tools.run(m, c); if (!"Said.".equals(r)) m.answer(c, r, r.startsWith("failed") ? "failed" : null); } // (words alone are no reason to ask him again: held till there is one, or another call shows there was more to the answer)
        else if (script || Tools.hands(c.name) && (m.hands != null || !m.line.isEmpty())) { m.line.add(c); if (!script) m.running(c); }
        else m.begin(c);
    }
    private static boolean still(Call c) { return c.name.equals("wait") || c.name.equals("say"); }

    @Override public void answer(Call c, String text, String status) {
        if (c.told && !"running".equals(status) && !still(c)) { m.event("[body] " + text, true); return; }
        reply(c, text, "failed".equals(status));
    }
    /** It goes back, with what he hasn't heard behind the last one still open: only then does he read any of it. */
    private void reply(Call c, String text, boolean failed) {
        if (Tools.hands(c.name)) unsure.add("[body] " + text); m.owed.remove(c.id); boolean last = m.owed.isEmpty(); String all = Mind.esc(text); if (last && !m.news.isEmpty()) { all += "\n\n" + news(); said(); }
        c.open.reply(all, failed);
    }
    private String news() { return String.join("\n", m.news); }
    private void said() { if (m.wake) toldAt = m.g.tickCount; unsure.addAll(m.news); m.news.clear(); m.wake = false; m.late = false; m.person = false; }

    @Override public boolean busy() { return !quiet(); }
    @Override public boolean quiet() { return m.owed.isEmpty() ? Door.waiting() || gone() != null : m.owed.values().stream().allMatch(Session::still); }
    @Override public String gone() { return Door.gone(); }
    @Override public void close() { Door.drop("Another mind has your body now."); Door.shut(); }
    @Override public int asks() { return asks; }
}
