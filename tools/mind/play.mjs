// Runs the Claude Code session that plays him (head = mind, mind = session). Needs Node 18+ and a signed-in Claude Code; no packages.
//
//   node play.mjs <claude-mind-session.json | http://host:port>          plays until stopped (Ctrl+C)
//   node play.mjs <same> ask "what did you see just then?"               a line from whoever builds him; the answer is in the player's log
//
// The file is in the game folder and holds this start's address and token. With an address instead (a tunnel), the token is in MIND_TOKEN,
// or MIND_FILE names a copy of the file to read it from.
// The session gets the game's tools and nothing else: no shell, files or web, none of your settings, its own Claude Code folder (MIND_HOME,
// ~/.claude-player: sign in there once with CLAUDE_CONFIG_DIR set to it), and no API key from the environment, so it runs on the plan it is signed in to.
import { spawn } from 'node:child_process';
import fs from 'node:fs'; import os from 'node:os'; import path from 'node:path'; import { randomUUID } from 'node:crypto';

const [where, verb, ...words] = process.argv.slice(2);
if (!where) { console.error('node play.mjs <claude-mind-session.json | http://host:port> [ask "..."]'); process.exit(2); }
const HOME = process.env.MIND_HOME ?? path.join(os.homedir(), '.claude-player'), ME = randomUUID();
const own = path.join(os.homedir(), '.local', 'bin', process.platform === 'win32' ? 'claude.exe' : 'claude'), CLAUDE = process.env.MIND_CLAUDE ?? (fs.existsSync(own) ? own : 'claude');
const sleep = ms => new Promise(k => setTimeout(k, ms)), short = (s, n = 400) => { s = String(s).replace(/\s*\n\s*/g, ' // '); return s.length > n ? s.slice(0, n) + '...' : s; };
let door;
function find() {
  const file = where.startsWith('http') ? process.env.MIND_FILE : where, j = file ? JSON.parse(fs.readFileSync(file, 'utf8')) : { token: process.env.MIND_TOKEN };
  door = { url: where.startsWith('http') ? where.replace(/\/$/, '') : j.url, token: j.token };
}
async function post(p, body = '', headers = { 'X-Player': ME }) {
  const r = await fetch(door.url + p, { method: 'POST', headers: { Authorization: 'Bearer ' + door.token, ...headers }, body, signal: AbortSignal.timeout(40_000) });
  if (r.status === 204) return null; if (!r.ok) throw new Error(p + ' ' + r.status + ' ' + (await r.text()).slice(0, 200)); return r.json();
}
if (verb === 'ask') { find(); await post('/ask', words.join(' '), {}); process.exit(0); }

fs.mkdirSync(path.join(HOME, 'empty'), { recursive: true }); fs.mkdirSync(path.join(HOME, 'logs'), { recursive: true });
const LOG = path.join(HOME, 'logs', new Date().toISOString().slice(0, 19).replace(/:/g, '') + '.jsonl');
const say = (...a) => console.log(new Date().toTimeString().slice(0, 8), ...a);
say('log:', LOG);

// What it used: exact per request, and what the same tokens would cost on the API (USD a million: in, out, cache read, cache write 1 h / 5 min)
const none = { requests: 0, in: 0, out: 0, read: 0, write1h: 0, write5m: 0, usd: 0 }, all = { ...none }; let used = { ...none };
const bill = u => `${u.requests} requests, ${u.in + u.read + u.write1h + u.write5m} tokens in (${u.read} from cache), ${u.out} out | on the API ${u.usd.toFixed(4)} USD`;
const price = m => m.includes('haiku') ? [0.1, 0.5, 0.01] : m.includes('sonnet') ? [2, 10, 0.1] : [4, 20, 0.2];
function count(model, u) {
  const w = u.cache_creation ?? {}, h = w.ephemeral_1h_input_tokens ?? 0, f = (u.cache_creation_input_tokens ?? 0) - h, p = price(model);
  used.requests++; used.in += u.input_tokens ?? 0; used.out += u.output_tokens ?? 0; used.read += u.cache_read_input_tokens ?? 0; used.write1h += h; used.write5m += f;
  used.usd += ((u.input_tokens ?? 0) * p[0] + (u.output_tokens ?? 0) * p[1] + (u.cache_read_input_tokens ?? 0) * p[2] + h * p[0] * 2 + f * p[0] * 1.25) / 1e6;
}

/** One sitting: from taking the seat till the game or the session is gone. */
async function sit() {
  find(); const how = await post('/start'); let state = '', over = false, why = '', model = '', usage = {}, tryAt = 0, turnOver;
  const conf = path.join(HOME, 'game.json'); fs.rmSync(conf, { force: true });
  fs.writeFileSync(conf, JSON.stringify({ mcpServers: { game: { type: 'http', url: door.url + '/mcp', headers: { Authorization: 'Bearer ' + door.token, 'X-Player': ME }, alwaysLoad: true } } }), { mode: 0o600 });
  const env = Object.fromEntries(Object.entries(process.env).filter(([k]) => !/^(CLAUDE|ANTHROPIC|MIND_)/i.test(k) || k === 'CLAUDE_CODE_OAUTH_TOKEN'));
  Object.assign(env, { CLAUDE_CONFIG_DIR: HOME, DISABLE_AUTOUPDATER: '1', CLAUDE_CODE_DISABLE_AUTO_MEMORY: '1', CLAUDE_CODE_DISABLE_CLAUDE_MDS: '1', ENABLE_TOOL_SEARCH: 'false', MCP_CONNECTION_NONBLOCKING: '0' });
  if (process.env.MIND_TEST_API) Object.assign(env, { ANTHROPIC_BASE_URL: process.env.MIND_TEST_API, ANTHROPIC_API_KEY: 'none: a stand-in answers', CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC: '1' }); // (the script's own test: no account, nothing sent out)
  const c = spawn(CLAUDE, ['--print', '--verbose', '--input-format', 'stream-json', '--output-format', 'stream-json', '--include-partial-messages', '--tools', '', '--strict-mcp-config', '--mcp-config', conf,
    '--setting-sources', '', '--disable-slash-commands', '--allowedTools', 'mcp__game', '--permission-mode', 'dontAsk', '--model', how.model, '--effort', how.effort, '--system-prompt', how.system], { cwd: path.join(HOME, 'empty'), env });
  const log = fs.createWriteStream(LOG, { flags: 'a' }), stop = w => { if (!over) { over = true; why = w; c.kill(); turnOver?.(); } }, onEnd = () => { stop('stopped'); process.exit(0); };
  process.once('SIGINT', onEnd); process.once('SIGTERM', onEnd);
  c.on('error', e => stop('claude did not start: ' + e.message)); c.on('exit', x => stop('claude ended (' + x + ')')); c.stdin.on('error', () => { });
  c.stderr.on('data', d => say('claude:', short(d)));
  let buf = ''; c.stdout.setEncoding('utf8').on('data', d => { buf += d; for (let n; (n = buf.indexOf('\n')) >= 0; buf = buf.slice(n + 1)) { let j; try { j = JSON.parse(buf.slice(0, n)); } catch { continue; } hear(j); } });
  function hear(j) {
    if (j.type === 'stream_event') { const e = j.event;
      if (e.type === 'message_start') { usage = e.message.usage ?? {}; if (e.message.model !== model) { model = e.message.model; say('model:', model); } }
      if (e.type === 'message_delta') { count(model, { ...usage, ...Object.fromEntries(Object.entries(e.usage ?? {}).filter(([, v]) => v !== null)) }); log.write(JSON.stringify({ at: Date.now(), type: 'usage', model, usage: { ...usage, ...e.usage }, stop: e.delta?.stop_reason }) + '\n'); }
      return; }
    log.write(JSON.stringify({ at: Date.now(), ...j }) + '\n');
    if (j.type === 'system' && j.subtype === 'init') { say('tools:', j.tools.map(t => t.replace('mcp__game__', '')).join(' '), '| servers:', j.mcp_servers.map(s => s.name + ' ' + s.status).join(', '), '| signed in by:', j.apiKeySource); if (j.tools.some(t => !t.startsWith('mcp__game__'))) stop('it has a tool that is not the game\'s'); }
    else if (j.type === 'assistant') for (const b of j.message.content) { if (b.type === 'thinking' && b.thinking) say('  thinks:', short(b.thinking)); if (b.type === 'text' && b.text.trim()) say('  writes:', short(b.text, 1500)); if (b.type === 'tool_use') say('  ' + b.name.replace('mcp__game__', ''), short(JSON.stringify(b.input))); }
    else if (j.type === 'user') for (const b of [].concat(j.message.content)) { if (b.type === 'tool_result') say('    ->', short([].concat(b.content).map(t => t.text ?? t).join(' '))); }
    else if (j.type === 'rate_limit_event') { const r = j.rate_limit_info; say('plan:', JSON.stringify(r)); state = r.status === 'rejected' ? 'the plan he runs on is used up till ' + new Date(r.resetsAt * 1000).toTimeString().slice(0, 5) : state; if (r.status === 'rejected') tryAt = Math.max(tryAt, Date.now() + 60_000); }
    else if (j.type === 'result') {
      if (j.is_error) { say('error:', short(j.result ?? JSON.stringify(j.errors ?? j.subtype))); if (!state) state = 'his session ran into an error'; tryAt = Date.now() + 60_000; } else state = '';
      say('turn over |', bill(used)); turnOver?.();
    }
  }
  (async () => { for (let bad = 0; !over; await sleep(5000)) try { await post('/beat', state); bad = 0; } catch (e) { if (++bad >= 3 || / (401|409) /.test(e.message)) stop('the game is gone: ' + short(e.message, 120)); } })();
  while (!over) {
    let n = null; try { n = await post('/next'); } catch (e) { if (/ (401|409) /.test(e.message)) stop('the game is gone: ' + e.message); await sleep(1000); continue; }
    if (!n) continue; if (tryAt > Date.now()) await sleep(tryAt - Date.now()); if (over) break;
    say('hears:', short(n.text, 1200)); const done = new Promise(k => turnOver = k);
    c.stdin.write(JSON.stringify({ type: 'user', message: { role: 'user', content: [{ type: 'text', text: n.text }] } }) + '\n'); await done;
  }
  for (const k in all) all[k] += used[k]; say('sitting over |', bill(used), '|| all sittings |', bill(all)); used = { ...none };
  log.end(); process.off('SIGINT', onEnd); process.off('SIGTERM', onEnd); return why;
}
for (let last = '', from = 0; ;) {
  const t = Date.now(); let why; try { why = await sit(); } catch (e) { why = 'no seat: ' + (e.cause?.code ?? e.message); }
  if (why !== last || Date.now() - from > 300_000) { say(why + '; trying again'); last = why; from = Date.now(); } await sleep(why.startsWith('the game is gone') || Date.now() - t > 60_000 ? 1500 : 10_000);
}
