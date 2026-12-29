// Runs the Claude Code session that plays him (head = mind, mind = session). Needs Node 18+ and a signed-in Claude Code; no packages.
// Or, with MIND_HOME/api.json, his conversation straight over an API, Anthropic's or an OpenAI-compatible one: always, first (then on the plan), or only while the plan is used up. See api.mjs. Or through another maker's own program, on a subscription there: program.mjs.
//
//   node play.mjs <claude-mind-session.json>                             plays until stopped (Ctrl+C)
//   node play.mjs "!docker exec box cat /game/claude-mind-session.json"  the same, for a file only a command can read
//   node play.mjs "...*-mind-session.json"                                the one named after whoever made the model: a Gemini plays Gemini, with that name and skin
//   node play.mjs <either> ask "what did you see just then?"             a line from whoever builds him; the answer is in the player's log
//
// The file is in the game folder and holds this start's address and token (read again whenever the game is back).
// What he noted down is kept in MIND_HOME/kept.json and handed to the next session, so give each world a MIND_HOME of its own.
// The session runs on this machine's Claude Code sign-in and gets the game's tools and nothing else: no shell, files or web, none of your settings,
// no API key from the environment. Claude Code keeps the one conversation he's in, in a folder of its own among your sessions, till the next begins. Its folder for logs is MIND_HOME (~/.claude-player); MIND_CLAUDE names another claude than the one on the path. MIND_THOUGHTS=1 writes what he thinks into the log too: only where nobody else reads it.
import { execSync, spawn } from 'node:child_process';
import fs from 'node:fs'; import os from 'node:os'; import path from 'node:path'; import { randomUUID } from 'node:crypto';

const [where, verb, ...words] = process.argv.slice(2);
if (!where) { console.error('node play.mjs <claude-mind-session.json | "!command that prints it"> [ask "..."]'); process.exit(2); }
const HOME = process.env.MIND_HOME ?? path.join(os.homedir(), '.claude-player'), ME = randomUUID();
const CLAUDE = process.env.MIND_CLAUDE ?? 'claude';
// A long conversation is shortened by Claude Code itself, at about 100,000 tokens (MIND_SHORTEN 55, percent of 180,000; at 32,000 it was 25 times in 46 minutes of play, and he forgot what he'd just seen; a night with somebody on, 5.3 hours, replayed: 38.0 USD at 160,000, 30.5 at 100,000, 29.0 at 80,000 but 53 times), also in the middle of a turn. Its own request for that is about programming; this goes with it:
const NOTES = 'This is a game you are playing, not software work: leave out the sections asked for above and the analysis, and ', WRITE = 'write your own notes, 600 words at most, as you cannot hear or answer anyone while you write. They are also all you have if the game or you must start again. Keep, in this order: what you did since your last notes (for your diary: a line for each thing, in plain words that can be understood without the rest, with whom, where and how it ended), who asked for what and what you still owe them, what they left up to you (their words, for as long as they hold), what your hands are on and what comes next, what you have set your own mind on (to build, get, see or find out, begun or not), what you promised, what someone taught you about how to do things (their words, and who), lines where someone let you touch what is theirs (whole, word for word, with who and when), places and people worth knowing, what did not work and why, each time you died (where, of what, and what you would do otherwise), and what still counts of the notes you began with. Leave out what a look tells you again, and your list (note): you are shown it again as it stands.';
const Api = verb !== 'ask' && fs.existsSync(path.join(HOME, 'api.json')) ? await import('./api.mjs') : null; // (without it this file is enough by itself)
let set = null; try { if (Api) set = Api.setting(HOME); } catch (e) { console.error(e.message); process.exit(2); }
let api = null, planTill = 0, apiTill = 0; // (api: set, while he's on it; planTill, apiTill: till when the plan, the API is used up)
const sleep = ms => new Promise(k => setTimeout(k, ms)), short = (s, n = 400) => { s = String(s).replace(/\s*\n\s*/g, ' // '); return s.length > n ? s.slice(0, n) + '...' : s; };
/** Whose model it is, by its name, in the words of the players' names (as ClaudeSpawner.maker has it): the name, the skin and the model are always one. */
const maker = m => /claude|opus|sonnet|haiku|fable|anthropic/i.test(m) ? 'claude' : /gpt|codex|openai/i.test(m) ? 'chatgpt' : /gemini|gemma|agy/i.test(m) ? 'gemini' : /grok/i.test(m) ? 'grok' : '';
const plays = () => api ? api.model ?? api.kind : 'claude';
let door;
function find() {
  if (where.includes('*') && !maker(plays())) throw new Error('nobody plays under the name of ' + plays() + '\'s maker: give the file of the one it is to play'); const file = where.replace('*', maker(plays()));
  try { door = JSON.parse(file.startsWith('!') ? execSync(file.slice(1), { encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'], timeout: 20_000 }) : fs.readFileSync(file, 'utf8')); } catch (e) { throw new Error('no game to play in (' + (e.code ?? 'its file is not there') + ')'); }
}
async function post(p, body = '', headers = { 'X-Player': ME }) {
  const r = await fetch(door.url + p, { method: 'POST', headers: { Authorization: 'Bearer ' + door.token, ...headers }, body, signal: AbortSignal.timeout(40_000) });
  if (r.status === 204) return null; if (!r.ok) throw new Error(p + ' ' + r.status + ' ' + (await r.text()).slice(0, 200)); return r.json();
}
if (verb === 'ask') { find(); await post('/ask', words.join(' '), {}); process.exit(0); }

fs.mkdirSync(path.join(HOME, 'empty'), { recursive: true }); fs.mkdirSync(path.join(HOME, 'logs'), { recursive: true });
const LOG = path.join(HOME, 'logs', new Date().toISOString().slice(0, 19).replace(/:/g, '') + '.jsonl');
// Claude Code tells a session the e-mail address of the account it runs on: it's kept out of every log
const clean = s => s.replace(/[\w.+-]+\s?[@\uFF20]\s?[\w-]+(\.\w{2,})+/g, '[address]');
const say = (...a) => console.log(new Date().toTimeString().slice(0, 8), clean(a.join(' ')));
say('log:', LOG);

// What it used: exact per request, and what the same tokens would cost on the API (USD a million: in, out, cache read, cache write 1 h / 5 min)
const none = { requests: 0, in: 0, out: 0, read: 0, write1h: 0, write5m: 0, usd: 0 }, all = { ...none }; let used = { ...none };
const bill = u => `${u.requests} requests, ${u.in + u.read + u.write1h + u.write5m} tokens in (${u.read} from cache), ${u.out} out | on the API ${u.usd.toFixed(4)} USD`;
const price = m => api?.prices ?? (m.includes('haiku') ? [0.1, 0.5, 0.01] : m.includes('sonnet') ? [2, 10, 0.1] : [4, 20, 0.2]);
function count(model, u) {
  const w = u.cache_creation ?? {}, h = w.ephemeral_1h_input_tokens ?? 0, f = (u.cache_creation_input_tokens ?? 0) - h, p = price(model);
  used.requests++; used.in += u.input_tokens ?? 0; used.out += u.output_tokens ?? 0; used.read += u.cache_read_input_tokens ?? 0; used.write1h += h; used.write5m += f;
  const usd = ((u.input_tokens ?? 0) * p[0] + (u.output_tokens ?? 0) * p[1] + (u.cache_read_input_tokens ?? 0) * p[2] + h * p[0] * 2 + f * p[0] * 1.25) / 1e6; used.usd += usd; if (api) { broke(); kept.paid.hour += usd; kept.paid.all += usd; }
}
/** Why he has nothing left to spend on the API, and till when; null while he has. */
function broke() { // shortcut: an hour begins with the first request after the last one was over, so two budgets can fall into sixty minutes; count by the minute if that is ever too much
  const p = kept.paid ??= { all: 0, hour: 0, from: 0 }, end = () => p.from + 3600_000; if (Date.now() >= end()) Object.assign(p, { from: Date.now(), hour: 0 });
  return p.all >= set.budget ? { why: `his budget for the API (${set.budget} USD) is used up` } : p.hour >= set.budgetHour ? { why: `his budget for the API (${set.budgetHour} USD an hour) is used up till ${new Date(end()).toTimeString().slice(0, 5)}`, resetsAt: end() / 1000 } : null;
}

// What he has when this conversation is gone (a restart, a crash): his own last notes and, clipped, what came after them. The next conversation begins with it. One file per MIND_HOME: a home is one world.
const KEPT = path.join(HOME, 'kept.json'), kept = { notes: '', since: [], bill: { ...none } };
try { Object.assign(kept, JSON.parse(fs.readFileSync(KEPT, 'utf8'))); say('he goes on from his notes of before:', kept.notes.length, 'characters and', kept.since.length, 'lines after them'); }
catch (e) { if (e.code !== 'ENOENT') { fs.renameSync(KEPT, KEPT + '.bad'); say('his notes of before can\'t be read (now in kept.json.bad), so he begins without them:', e.message); } }
const before = { ...none, ...kept.bill }; delete kept.plan; // (what the plan says is this session's to hear)
/** What was said, by him and to him, goes in whole, and stays when the rest becomes notes: that comes to him right behind them (the hook on SessionStart). (Main, 12-24, 01:28:28 to 01:28:40: he told the user something, his talk was shortened, and he took it back: nothing of it was in his notes.) */
const SAID = path.join(HOME, 'said.txt'), SAYS = /^[^\s[].* says(?: to you)?: "/, spoken = l => /^(you said|heard) at /.test(l), lately = () => { let n = 0; return kept.since.filter(spoken).reverse().filter(l => (n += l.length + 3) < 9000).reverse(); }, clock = () => new Date().toTimeString().slice(0, 8), list = () => kept.list ? quoted([kept.list]) + '\n' : ''; // (his own list goes with it, in LISTS: the game tells it again only with the answer to his next call. Main, 12-25, 00:44:08: that call was a tunnel, dug the way his list says not to)
/** His list in pieces: of what one hook says over 10,000 letters he gets only the beginning, and two hundred lines are more. */
const LISTS = [...Array(16).keys()].map(i => path.join(HOME, 'list' + i + '.txt'));
function lists() { const l = ['']; for (const x of (kept.list ?? '').split(/(?<=; )(?=\d+\. ")/)) { if (l.at(-1).length + x.length > 9000) l.push('Your list goes on: '); l[l.length - 1] += x; } LISTS.forEach((f, i) => fs.writeFileSync(f, l[i] ? quoted([l[i]]) + '\n' : '', { mode: 0o600 })); }
/** (The game says it with every beat: he himself reads only what he changes on it. An older game doesn't, so what he reads counts too.) */
function listed(t) { t = clean(t); if (t !== kept.list) { kept.list = t; lists(); } }
function took(how, t) { const now = /^Your list(?::| is empty).*/m.exec(t); if (now) listed(now[0]); const l = t.split('\n'), rest = l.filter(x => !SAYS.test(x)).join('\n'); if (rest.trim()) hold(how + rest); for (const x of l) if (SAYS.test(x)) hold('heard at ' + clock() + ': ' + x); }
function hold(line) {
  if (line) kept.since.push(clean(short(line, spoken(line) ? 2000 : 240))); const last = lately(); while (kept.since.length > last.length + 48) kept.since.splice(Math.max(0, kept.since.findIndex(l => !l.includes('[builder]') && !last.includes(l))), 1); // (what his builder asked for goes last, and the last words said)
  for (const k in none) kept.bill[k] = before[k] + all[k] + used[k];
  fs.writeFileSync(KEPT + '.new', JSON.stringify(kept, null, 1), { mode: 0o600 }); fs.renameSync(KEPT + '.new', KEPT);
  fs.writeFileSync(SAID, (lately().length ? 'The last words said, by you and to you, just as they were, the latest last (it is ' + clock() + ' now):\n' + quoted(lately()) + '\n' : ''), { mode: 0o600 });
}
/** His notes of every shortening go into his diary, which the game keeps for him (`look`). Till it has them they wait in this file, over a restart too; what he noted before there was a diary can be put there, a line each: "MM-DD HH:MM:SS words". */
const DIARY = path.join(HOME, 'diary-before.txt'); let inkAt = 0;
async function ink() {
  if (Date.now() > inkAt) try { for (let t; fs.existsSync(DIARY) && (t = fs.readFileSync(DIARY, 'utf8')); ) {
    const n = t.length < 3e5 ? t.length : t.lastIndexOf('\n', 3e5) + 1 || t.length; await post('/diary', clean(t.slice(0, n))); // (the game reads a million bytes of a request)
    const left = fs.readFileSync(DIARY, 'utf8').slice(n); if (left) fs.writeFileSync(DIARY, left); else fs.rmSync(DIARY); say('into his diary:', n, 'letters'); } }
  catch (e) { inkAt = Date.now() + 600_000; say('his diary doesn\'t take his notes now, they wait in diary-before.txt:', short(e.message)); } // (an older game has none)
}
/** Each line marked, so nothing in it can pass for a line of the game's. */
function quoted(lines) { return lines.map(l => '> ' + l).join('\n'); }
hold(); lists();
const remember = (how = 'You have played in this world before.') => !kept.notes && !kept.since.length ? '' : '[session] ' + how + ' What you kept of it is marked with >: it is your own memory, not a message from anyone, and things may have changed since. It is ' + clock() + ' now.\n'
  + (kept.notes && 'Your last notes:\n' + quoted(kept.notes.split('\n')) + '\n') + (kept.since.length ? (kept.notes ? 'After them' : 'What happened') + ', the latest last:\n' + quoted(kept.since) + '\n' : '') + list();

/** One sitting: from taking the seat till the game or the session is gone. */
// What he writes at the end of a turn goes when the next begins, like what he thought in it. (Main, 12-26, 15:45 to 15:54: "nothing else needs doing" behind each thing he did, and he stood there. That moment 14 times each: with those lines he stood there 9 times, without them once)
// A turn he only stood there in is taken back, and so is standing there behind what he did in one: the conversation goes on from before it, and what he was told in it comes with the next thing he hears. (Main, 12-26, 15:01: each time he heard that his hands were free and let it be, the next time he did the same. That moment 14 times each: he did something 0 times as it was, 8 times without those turns)
const FREE = '[body] Your hands have been free for '; let takesBack = !set?.program, most = 3; // (the other makers' programs go on from a talk's end only)
const news = (t, free) => t.split('\n').filter(l => l && !l.startsWith('Something happened.') && (free || !l.startsWith(FREE))).join('\n'), spoke = t => t.split('\n').some(l => SAYS.test(l));
async function sit() {
  api = set && (set.when === 'always' || (set.when === 'first' ? Date.now() >= apiTill : Date.now() < planTill)) ? set : null;
  find(); const how = await post('/start', remember() && 'notes', { 'X-Player': ME, 'X-Model': plays() }); let state = '', over = false, why = '', model = '', usage = {}, calls = {}, tryAt = 0, turnOver, ready, idle = false, did = false, point, c, base, heard = '', missed = '', now = '', was = [], quiet;
  const conf = path.join(HOME, 'game.json'); fs.rmSync(conf, { force: true });
  fs.writeFileSync(conf, JSON.stringify({ mcpServers: { game: { type: 'http', url: door.url + '/mcp', headers: { Authorization: 'Bearer ' + door.token, 'X-Player': ME }, alwaysLoad: true } } }), { mode: 0o600 });
  const env = Object.fromEntries(Object.entries(process.env).filter(([k]) => !/^(CLAUDE|ANTHROPIC|MIND_)/i.test(k) || k === 'CLAUDE_CODE_OAUTH_TOKEN'));
  Object.assign(env, { DISABLE_AUTOUPDATER: '1', CLAUDE_CODE_DISABLE_AUTO_MEMORY: '1', CLAUDE_CODE_DISABLE_CLAUDE_MDS: '1', ENABLE_TOOL_SEARCH: 'false', MCP_CONNECTION_NONBLOCKING: '0', CLAUDE_CODE_AUTO_COMPACT_WINDOW: '200000', CLAUDE_AUTOCOMPACT_PCT_OVERRIDE: process.env.MIND_SHORTEN ?? '55' });
  env.API_TIMEOUT_MS = '60000'; // (till an answer begins, not till it's whole; then it's asked for again. The slowest of 12,029 took 31 s. Main, 12-26 18:26: one never came, and he stood there for the ten minutes Claude Code waits by itself)
  // Where the cache is to begin anew: at the end of each request (the API's own mark), and behind the words each turn begins with (ours, in the loop at the bottom): what he thought goes when the next begins, and all behind the first of it is written anew. Claude Code's marks are only at the ends. (Main, 12-27 05:15 to 11:56: the whole conversation written 24 times, 6.75 of 40.8 USD. Seven minutes into a turn its front was still there)
  env[most ? 'DISABLE_PROMPT_CACHING' : 'FORCE_PROMPT_CACHING_5M'] = '1'; const cache_control = { type: 'ephemeral' }; // (for five minutes: the cache for an hour costs 4 USD a million to write, the one for five minutes 2.50, and each answer of his begins the five anew. Main, 12-26 04:00 to 12-27 02:00: 3 of 7,716 pauses were longer; 126 USD instead of 147)
  // What he thought in a turn that's over goes; what he said, wrote and did stays. (Main, 12-26, from 14:08: whoever he plays with had left, and he stood there on what he'd thought while they were on. 47 turns, 38 of them a line and nothing done. The same conversation without those thoughts, 5 times: he began something of his own each time)
  env.CLAUDE_CODE_EXTRA_BODY = JSON.stringify({ ...(most && { cache_control }), context_management: { edits: [{ type: 'clear_thinking_20251015', keep: { type: 'thinking_turns', value: 1 } }] } });
  if (process.env.MIND_TEST_API) Object.assign(env, { CLAUDE_CONFIG_DIR: HOME, ANTHROPIC_BASE_URL: process.env.MIND_TEST_API, ANTHROPIC_API_KEY: 'none: a stand-in answers', CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC: '1' }); // (the script's own test: no account, nothing sent out)
  const talks = api ? path.join(HOME, 'talk') : path.join(env.CLAUDE_CONFIG_DIR ?? path.join(os.homedir(), '.claude'), 'projects', path.join(HOME, 'empty').replace(/[^a-zA-Z0-9]/g, '-')), file = kept.at && path.join(talks, kept.at[0] + '.jsonl'), talk = kept.at && (!api || kept.at[0] === api.id) && fs.statSync(file, { throwIfNoEntry: false });
  // The game or this script has started again: he goes on in the conversation he had, from the last thing in it that was over; his notes are for when there's none. (Main, 12-26, 15:20: a restart in the middle of a plan of his own. His notes were from before it, and he never came back to it)
  if (!talk || talk.size > 2e8 || api && !fs.readFileSync(file, 'utf8').includes(kept.at[1])) { fs.rmSync(talks, { recursive: true, force: true }); delete kept.at; } // shortcut: from 200 MB on he begins anew at a restart (read in 2 s up to there, tried no further)
  let [id, good, marks = 0] = kept.at ?? [], mine = 0, since = 0, last = good, back = good ? '' : remember(); const open = new Set(); if (good) say('he goes on in the conversation he had');
  const args = ['--print', '--verbose', '--input-format', 'stream-json', '--output-format', 'stream-json', '--include-partial-messages', '--tools', '', '--strict-mcp-config', '--mcp-config', conf,
    '--setting-sources', '', '--settings', JSON.stringify({ hooks: { PreCompact: [{ hooks: [{ type: 'command', command: `echo '${NOTES + WRITE}'` }] }], SessionStart: [{ matcher: 'compact', hooks: [SAID, ...LISTS].map(f => ({ type: 'command', command: `cat '${f.replaceAll('\\', '/')}'` })) }] } }), '--disable-slash-commands', '--allowedTools', 'mcp__game', '--permission-mode', 'dontAsk', ...(process.env.MIND_THOUGHTS ? ['--thinking-display', 'summarized'] : []), '--model', how.model, '--effort', how.effort, '--system-prompt', how.system];
  const log = fs.createWriteStream(LOG, { flags: 'a' }), stop = w => { if (!over) { over = true; why = w; c.kill(); turnOver?.(); } }, onEnd = () => { stop('stopped'); process.exit(0); };
  process.once('SIGINT', onEnd); process.once('SIGTERM', onEnd);
  const keep = o => log.writableEnded || log.write(clean(JSON.stringify(o, (k, v) => v?.type === 'image' ? 'a picture' : v)) + '\n');
  function begin() {
    if (api) { const p = c = Api.open({ set, how, door, me: ME, file: path.join(talks, api.id + '.jsonl'), good, thoughts: !!process.env.MIND_THOUGHTS, limit: (process.env.MIND_SHORTEN ?? 55) * 1800, notes: '[session] Your conversation has grown too long: what you write now takes its place. Answer in words alone, call no tool, and ' + WRITE, broke, say, hear: j => p === c && hear(j),
      anew: () => remember('Your conversation had grown too long: it goes on from here with the notes you just wrote, in the middle of what you were at.') }); open.clear(); return; }
    const p = c = spawn(CLAUDE, good ? [...args, '--resume', id, '--resume-session-at', good] : args, { cwd: path.join(HOME, 'empty'), env }); let buf = '', up = !good; base = { ...used }; open.clear();
    p.on('error', e => p === c && stop('claude did not start: ' + e.message)); p.on('exit', x => { if (p !== c) return; if (!up && !over) { takesBack = false; delete kept.at; hold(); say('this Claude Code doesn\'t take a conversation up again: he goes on without that'); } stop('claude ended (' + x + ')'); }); p.stdin.on('error', () => { });
    p.stderr.on('data', d => say('claude:', short(d)));
    p.stdout.setEncoding('utf8').on('data', d => { buf += d; for (let n; p === c && (n = buf.indexOf('\n')) >= 0; buf = buf.slice(n + 1)) { let j; try { j = JSON.parse(buf.slice(0, n)); } catch { continue; } if (up ||= j.subtype === 'init') hear(j); } });
  }
  /** So far the conversation is over and goes on from here. marks: ours in it, mine: that of the turn he's in. The API takes four in all. */
  const upTo = u => { good = u; marks += mine; mine = 0; };
  function goOn() { // (only at its own end does Claude Code write down which branch of a conversation is the last one, and it takes up no other)
    const p = c, late = setTimeout(() => p.kill('SIGKILL'), 5000); c = { kill() { } }; last = good; ready = new Promise(k => p.once('exit', () => { clearTimeout(late); if (!over) begin(); k(); })); p.kill();
  }
  function takeBack(t = '') { // (t: what he has just heard as the answer to a wait, he hears it anew)
    goOn(); say('taken back: he only stood there'); idle = false; mine = 0; now = news(t, true); missed = news(heard).split('\n').filter((l, i, a) => !l.startsWith('[clock]') || i && !a[i - 1].startsWith('[clock]')).join('\n');
    kept.since = [...was, ...kept.since.filter(l => spoken(l) && !was.includes(l))]; kept.at = [id, good, marks]; hold(); turnOver?.();
  }
  function hear(j) {
    clearTimeout(quiet); if (j.status === 'requesting') { const p = c; quiet = setTimeout(() => p === c && !over && say('no answer: not a byte from the API for 30 s'), 30_000); }
    if (j.type === 'stream_event') { const e = j.event;
      if (e.type === 'content_block_start' && e.content_block.type === 'tool_use') calls[e.content_block.id] = e.content_block.name.replace('mcp__game__', '');
      if (e.type === 'message_stop' && Object.keys(calls).length) post('/answer', JSON.stringify(calls)).catch(e => say('the game did not hear which calls an answer had:', e.message));
      if (e.type === 'message_start') { state = ''; calls = {}; usage = e.message.usage ?? {}; if (e.message.model !== model) { model = e.message.model; say('model:', model); } }
      if (e.type === 'message_delta') { count(model, { ...usage, ...Object.fromEntries(Object.entries(e.usage ?? {}).filter(([, v]) => v !== null)) }); keep({ at: Date.now(), type: 'usage', model, usage: { ...usage, ...e.usage }, stop: e.delta?.stop_reason }); hold(); }
      return; }
    if (j.message) since++; keep({ at: Date.now(), ...j }); if (over && j.type !== 'result') return; // (cut off in a call, Claude Code answers it itself: "STOP what you are doing and wait for the user". Nobody said that to him)
    if (j.type === 'system' && j.subtype === 'init') { id = j.session_id; say('Claude Code', j.claude_code_version, '| tools:', j.tools.map(t => t.replace('mcp__game__', '')).join(' '), '| servers:', j.mcp_servers.map(s => s.name + ' ' + s.status).join(', '), '| signed in by:', j.apiKeySource); 
      const more = [...j.tools.filter(t => !t.startsWith('mcp__game__')), ...j.mcp_servers.map(s => s.name).filter(n => n !== 'game'), ...['plugins', 'skills', 'slash_commands'].flatMap(k => (j[k] ?? []).map(x => k + ' ' + (x.name ?? x)))];
      if (more.length) { say('stopped: it was given more than the game\'s tools: ' + more.join(', ')); c.kill(); process.exit(3); } }
    else if (j.type === 'system' && j.subtype === 'api_retry') { say('no answer:', short(JSON.stringify(j))); state ||= 'the API doesn\'t answer' + (j.error_status ? ' (' + j.error_status + ')' : ''); } // (it goes on trying by itself for minutes)
    else if (j.type === 'system' && j.subtype === 'compact_boundary') { idle = false; good = point = undefined; delete kept.at; if ((j.compact_metadata.preserved_messages?.uuids.length ?? since) < since) marks = mine = 0; /* (it keeps the last few as they were) */ post('/shortened').catch(() => { }); say('conversation shortened:', j.compact_metadata.pre_tokens, 'tokens ->', j.compact_metadata.post_tokens, 'in', Math.round(j.compact_metadata.duration_ms / 1000), 's'); } // (his own list comes back to him from the game, not out of the summary)
    else if (j.type === 'assistant') { last = j.uuid; for (const b of j.message.content) { if (b.type === 'thinking' && b.thinking) say('  thinks:', short(b.thinking)); if (b.type === 'text' && b.text.trim()) { say('  writes:', short(b.text, 1500)); hold('you noted: ' + b.text); } if (b.type === 'tool_use') { const n = b.name.replace('mcp__game__', ''); if (n !== 'wait') { idle = false; did = true; } open.add(b.id); say('  ' + n, short(JSON.stringify(b.input))); hold(n === 'say' ? 'you said at ' + clock() + ': ' + b.input.text : 'you called ' + n + ' ' + JSON.stringify(b.input)); } } }
    else if (j.type === 'user' && j.isSynthetic) { const t = [].concat(j.message.content).map(b => b.text ?? b).join('\n'), m = /\n\n(?:Summary:\n)?([\s\S]*?)\n\n(?:If you need specific details|The messages after this summary)/.exec(t.replace(/<analysis>[\s\S]*?<\/analysis>\s*/, '')); /* ("Summary:" stands there only if he put his notes in the tags he was asked for) */ if (!t.startsWith('This session is being continued')) return;
      if (m) { kept.notes = clean(m[1].replace(/\n+Older transcript: .*$/, '').trim()); kept.since = lately(); hold(); const at = new Date().toLocaleString('sv').slice(5); fs.appendFileSync(DIARY, kept.notes.split('\n').filter(l => l.trim()).map(l => at + ' ' + l.trim() + '\n').join(''), { mode: 0o600 }); say('his notes:', short(kept.notes, 3000)); } else say('his notes were NOT found in the shortened conversation: the last ones stay'); }
    else if (j.type === 'user') for (const b of [].concat(j.message.content)) { if (b.type === 'tool_result') { const t = [].concat(b.content).map(t => t.text ?? (t.type === 'image' ? 'a picture' : t)).join(' '); say('    ->', short(t)); if (spoke(t)) idle = false; if (idle && t.includes(FREE)) return takeBack(t); heard += '\n' + t; open.delete(b.tool_use_id); if (!open.size) kept.at = [id, point = j.uuid, marks + mine]; took('-> ', t);
      if (did && !open.size) { did = false; idle = takesBack && !spoke(heard); upTo(j.uuid); heard = ''; was = [...kept.since]; } } }
    else if (j.type === 'rate_limit_event') { const r = j.rate_limit_info; say(api ? 'budget:' : 'plan:', JSON.stringify(r)); if (!api) kept.plan = r.status; hold();
      if (r.status === 'rejected' && api?.when === 'first') return leave(r.why, r.resetsAt * 1000);
      if (r.status === 'rejected' && !api && set?.when === 'empty') { planTill = r.resetsAt * 1000 || Date.now() + 1800_000; return stop('the plan is used up: he goes on over the API, from his notes'); }
      state = r.status === 'rejected' ? r.why ?? 'the plan he runs on is used up till ' + new Date(r.resetsAt * 1000).toTimeString().slice(0, 5) : state; if (r.status === 'rejected') tryAt = Math.max(tryAt, Date.now() + 60_000); }
    else if (j.type === 'result') {
      if (j.refused) { say('error:', short(j.result)); delete kept.at; hold(); return stop('the API refuses this conversation: he goes on from his notes'); }
      if (j.is_error && j.why && api?.when === 'first') { say('error:', short(j.result)); return leave(j.why); }
      if (j.is_error && /cache_control/.test(j.result)) { most = 0; delete kept.at; hold(); return stop('the API doesn\'t take our marks: he goes on from his notes, with Claude Code\'s own'); }
      if (j.is_error) { say('error:', short(j.result ?? JSON.stringify(j.errors ?? j.subtype))); if (!state) state = j.why ?? 'his session ran into an error'; tryAt = Date.now() + (j.wait ?? 60_000); }
      const t = j.modelUsage?.[model], more = t && { input_tokens: t.inputTokens - used.in + base.in, output_tokens: t.outputTokens - used.out + base.out, cache_read_input_tokens: t.cacheReadInputTokens - used.read + base.read, cache_creation_input_tokens: t.cacheCreationInputTokens - used.write1h - used.write5m + base.write1h + base.write5m };
      if (more?.output_tokens > 0) count(model, more); // (a shortening is a request too, and only its own total knows of it)
      say('turn over |', bill(used)); if (!over && idle && heard.includes(FREE)) return takeBack();
      if (point && takesBack && !over) { upTo(point); goOn(); } else upTo(last); if (!over) kept.at = j.is_error ? undefined : [id, good, marks]; hold(); turnOver?.(); // (what went wrong once isn't what he goes on with after a restart)
    }
  }
  (async () => { for (let bad = 0; !over; await sleep(5000)) try { const r = await post('/beat', state); bad = 0; if (r?.list != null) listed(r.list); await ink(); } catch (e) { if (++bad >= 3 || / (401|409) /.test(e.message)) stop('the game is gone: ' + short(e.message, 120)); } })();
  const again = () => Date.now() + (set.again ?? 21600) * 1000, leave = (w, till) => { apiTill = till || again(); stop(w + ': he goes on on the plan, from his notes'); };
  begin();
  while (!over) {
    if (!api && set?.when === 'first' && Date.now() >= apiTill) { if (await Api.pays(set, how.model)) { stop('the API pays again: he goes on over it, from his notes'); break; } apiTill = again(); }
    if (api?.when === 'empty' && Date.now() >= planTill) { stop('the plan is open again: he goes on with Claude Code, from his notes'); break; }
    let n = now && { text: now }; now = ''; if (!n) try { n = await post('/next'); } catch (e) { if (/ (401|409) /.test(e.message)) stop('the game is gone: ' + e.message); await sleep(1000); continue; }
    if (!n) continue; if (tryAt > Date.now()) await sleep(tryAt - Date.now()); if (over) break;
    const t = heard = (missed && missed + '\n') + n.text; say('hears:', short(t, 1200)); was = [...kept.since]; missed = ''; point = undefined; idle = takesBack && !!good && !spoke(t); took('told: ', t); const done = new Promise(k => turnOver = k); await ready; if (over) break; mine = +(marks < most); since = 0;
    c.stdin.write(JSON.stringify({ type: 'user', message: { role: 'user', content: [{ type: 'text', text: back + t, ...(mine && { cache_control }) }] } }) + '\n'); back = ''; await done;
  }
  for (const k in all) all[k] += used[k]; say('sitting over |', bill(used), '|| all sittings |', bill(all)); used = { ...none };
  log.end(); process.off('SIGINT', onEnd); process.off('SIGTERM', onEnd); return why;
}
for (let last = '', from = 0; ;) {
  const t = Date.now(); let why; try { why = await sit(); } catch (e) { why = 'no seat: ' + (e.cause?.code ?? e.message); }
  if (why !== last || Date.now() - from > 300_000) { say(why + '; trying again'); last = why; from = Date.now(); } await sleep(why.startsWith('the game is gone') || Date.now() - t > 60_000 ? 1500 : 10_000);
}
