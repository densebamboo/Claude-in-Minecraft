// His mind on somebody's subscription, for api.mjs: the maker's own program, signed in by its owner, with the game as its one MCP server. Needs Node 18+ and that program; no package, no key.
//
// MIND_HOME/api.json   {"kind": "codex", "model": "...", "effort": "medium"}
//   kind      "codex" (ChatGPT, Codex CLI), "grok" (SuperGrok, Grok Build) or "agy" (Google AI Pro/Ultra, Antigravity CLI)
//   model, effort   in that program's words; its own choice if left out
//   run       the program's path, if it isn't on PATH
// MIND_HOME/login is that program's home, his alone: it is signed in there once, by hand, and none of its owner's own settings, servers or keys are his.
//   CODEX_HOME=MIND_HOME/login codex login --device-auth    GROK_HOME=MIND_HOME/login grok login --device-auth    HOME=MIND_HOME/login agy
//
// A run of the program is a turn. It writes in its own words what it does (KINDS); this gives play.mjs the lines Claude Code would write. Anything he uses besides the game ends him.
import { spawn } from 'node:child_process'; import { randomUUID } from 'node:crypto'; import { EventEmitter } from 'node:events'; import fs from 'node:fs'; import path from 'node:path';

const q = JSON.stringify, words = c => [].concat(c ?? []).map(x => x.type === 'image' ? '(a picture)' : x.text ?? (typeof x === 'string' ? x : q(x))).join('\n'), OFF = ['Bash', 'Read', 'Edit', 'Write', 'Grep', 'WebFetch', 'WebSearch'];
const put = (file, text) => { fs.mkdirSync(path.dirname(file), { recursive: true, mode: 0o700 }); fs.writeFileSync(file, text, { mode: 0o600 }); fs.chmodSync(file, 0o600); /* (a program may have made it before, for all to read) */ }, read = file => { try { return JSON.parse(fs.readFileSync(file, 'utf8')); } catch { return {}; } };
/**
 * home: the variable that names its home; set: writes its settings there; args: its command line for a turn; input: what goes into it.
 * take: one line of its output. out.id(talk) out.text(t) out.call(id, name, input) out.back(id, text, failed) out.end(error)
 */
export const KINDS = {
  codex: {
    home: 'CODEX_HOME',
    set: ({ home, url, me, model, effort, system }) => put(path.join(home, 'config.toml'), [model && 'model = ' + q(model), effort && 'model_reasoning_effort = ' + q(effort), 'approval_policy = "never"', 'sandbox_mode = "read-only"', 'web_search = "disabled"', 'cli_auth_credentials_store = "file"', 'forced_login_method = "chatgpt"', 'developer_instructions = ' + q(system),
      '[features]', ...['shell_tool', 'unified_exec', 'view_image', 'apps', 'plugins', 'hooks', 'image_generation', 'browser_use', 'in_app_browser', 'computer_use', 'goals', 'memories', 'sleep_tool', 'tool_suggest', 'tool_search_always_defer_mcp_tools'].map(f => f + ' = false'), 'code_mode_host = true', '[agents]', 'enabled = false', // (its models call every tool from a small script in a box of its own, without files, net or shell)
      '[mcp_servers.game]', 'url = ' + q(url), 'bearer_token_env_var = "GAME_TOKEN"', 'http_headers = { "X-Player" = ' + q(me) + ' }', 'required = true', 'tool_timeout_sec = 600', 'default_tools_approval_mode = "approve"', ''].filter(l => l !== undefined).join('\n')),
    args: ({ talk }) => ['exec', '--json', '--skip-git-repo-check', ...(talk ? ['resume', talk] : []), '-'], input: t => t,
    take(j, out) {
      const i = j.item ?? {}, over = j.type === 'item.completed', name = i.type === 'mcp_tool_call' ? (i.server === 'game' ? 'game__' : i.server + '/') + i.tool : i.type === 'tool_call' ? 'script:' + i.tool : i.type; if (j.type === 'thread.started') out.id(j.thread_id);
      else if (j.type === 'turn.completed') out.end(); else if (j.type === 'turn.failed') out.end(j.error?.message ?? 'failed'); else if (j.type === 'error') out.note(j.message);
      else if (i.type === 'agent_message') { if (over) out.text(i.text); } else if (i.type === 'error') { if (over) out.note(i.message); }
      else if (i.id && !['reasoning', 'todo_list'].includes(i.type)) { out.call(i.id, name, i.arguments ?? {}); if (over) out.back(i.id, i.error ? i.error.message : words(i.result?.content ?? i.aggregated_output), !!i.error || /failed|declined/.test(i.status)); }
    }
  },
  grok: {
    home: 'GROK_HOME',
    set: ({ home, url, me }) => put(path.join(home, 'config.toml'), ['[mcp]', 'max_output_bytes = 60000', ...['claude', 'cursor', 'codex'].flatMap(v => [`[compat.${v}]`, ...['skills', 'rules', 'agents', 'mcps', 'hooks'].map(k => k + ' = false')]),
      '[mcp_servers.game]', 'url = ' + q(url), 'headers = { "Authorization" = "Bearer ${GAME_TOKEN}", "X-Player" = ' + q(me) + ' }', 'tool_timeout_sec = 600', ''].join('\n')),
    args: ({ home, talk, model, effort, system, text }) => { const f = path.join(home, 'told.txt'); put(f, text); return ['--prompt-file', f, '--verbatim', '--output-format', 'streaming-messages-json', '--no-auto-update', '--no-plan', '--no-subagents', '--disable-web-search', '--tools', 'search_tool,use_tool', '--permission-mode', 'dontAsk', '--allow', 'MCPTool(game__*)', ...OFF.flatMap(x => ['--deny', x]),
      '--rules', system, ...(model ? ['--model', model] : []), ...(effort ? ['--effort', effort] : []), ...(talk ? ['--resume', talk] : [])]; }, input: () => '',
    take(j, out) {
      if (j.session_id && j.type === 'system') out.id(j.session_id); if (j.type === 'error') return out.end(j.message);
      if (j.type === 'assistant' || j.type === 'user') for (const b of [].concat(j.message.content)) if (b.type === 'text') { if (j.type === 'assistant') out.text(b.text); } else if (/tool_use$/.test(b.type)) out.call(b.id, b.name, b.input ?? {}); else if (/tool_result$/.test(b.type)) out.back(b.tool_use_id, words(b.content), !!b.is_error);
      if (j.type === 'result') out.end(j.is_error ? j.errors?.join('; ') || j.result || j.subtype : undefined);
    }
  },
  agy: {
    home: 'HOME', env: { SSH_CONNECTION: '127.0.0.1 0 127.0.0.1 22' }, // (without it, it looks for its login in a keyring, which a server doesn't have)
    set({ home, url, token, me, system, tools }) {
      const at = path.join(home, '.gemini'), own = path.join(at, 'antigravity-cli/settings.json');
      put(own, q({ ...read(own), agentMode: '', toolPermission: 'request-review', allowNonWorkspaceAccess: false, useG1Credits: false, disableSlashCommands: true, permissions: { allow: ['mcp(game/*)'], deny: ['command', 'unsandboxed', 'read_file', 'write_file', 'read_url', 'execute_url', 'download_url'].map(x => x + '(*)') } })); // (what it keeps there itself stays)
      put(path.join(at, 'config/mcp_config.json'), q({ mcpServers: { game: { serverUrl: url, headers: { Authorization: 'Bearer ' + token, 'X-Player': me }, timeoutSeconds: 600, tools: Object.fromEntries(tools.map(t => [t, { eager: true, background: 'off' }])) } } })); put(path.join(at, 'config/agents/player.md'), '---\nname: player\ndescription: Plays the game.\nexcludeDefaultComponents: true\nmainAgent: true\nsubagent: false\n---\n\n' + system); // (an agent of its own: without its maker's tools, a web search among them that no rule refuses)
    },
    args: ({ talk, model, effort }) => ['--agent', 'player', '--input-format', 'stream-json', '--output-format', 'stream-json', ...(model ? ['--model', model] : []), ...(effort ? ['--effort', effort] : []), ...(talk ? ['--conversation', talk] : [])], input: t => q({ event: 'user', message: { content: t } }) + '\n',
    take(j, out, s) {
      const r = j.result, u = j.step_update, i = u?.tool_info; if (j.conversation_id) out.id(j.conversation_id);
      if (r) return out.end(r.status === 'SUCCESS' ? undefined : r.error || r.status); if (!u) return;
      if (u.step_type === 'agent_response') { s.said = (s.said ?? '') + (u.text_delta ?? ''); if (u.state === 'DONE') { out.text(s.said); s.said = ''; } }
      else if (u.step_type === 'tool' && (i?.parameters || u.state === 'DONE')) { const id = 'step' + u.step_index; out.call(id, i?.name ?? u.tool_name, i?.parameters ?? {}); if (u.state === 'DONE') out.back(id, i?.error ? i.error.message ?? i.error.type : words(i?.output), !!i?.error); }
    }
  }
};
/** The game's name for what he called, however his program spells it; null: it isn't the game's. */
export function game(name, input, tools) {
  const via = /^(use_tool|call_mcp_tool)$/.test(name), n = String(via ? input.tool_name ?? (input.ServerName === 'game' ? input.ToolName : '') : name).replace(/^(mcp_+)?game(__|_|\/|\.)/, ''); let i = via ? input.tool_input ?? input.Arguments ?? {} : input;
  if (typeof i === 'string') try { i = JSON.parse(i); } catch { i = { given: i }; } return tools.includes(n) && (via || n !== name) ? { name: n, input: i } : null;
}
const HARMLESS = /^(search_tool|script:(exec|wait)|manage_task|(.*\/)?(list|read)_(mcp_)?resource.*)$/, LIMIT = /usage.?limit|rate.?limit|quota|exhausted|too many requests|\b429\b|limit (reached|exceeded)|out of credits/i, LOGIN = /log(ged)? ?(in|out)\b|sign(ed)? ?in\b|unauthori[sz]ed|authenticat|\b401\b|expired/i;

/** As api.mjs's open: his conversation in what play.mjs uses of a process. file holds which of the program's own talks it is and the last things in it. */
export function open({ set, how, door, me, file, good, limit, notes, anew, hear, say }) {
  const c = new EventEmitter(), kind = KINDS[set.kind], home = set.login, was = read(file); let talk = good && was.talk || null, dead = false, p, size = was.size ?? 0, tools, owed = '', fails = 0; const ids = was.ids ?? [];
  const keep = () => put(file, q({ talk, size, ids: ids.slice(-60) }) + '\n'), line = o => { const uuid = randomUUID(); ids.push(uuid); keep(); hear({ ...o, uuid }); }; if (!good) size = 0;

  /** One run of it. Gives what went wrong, or nothing; `said`: what he wrote goes there and nowhere else. */
  function run(text, said) { return new Promise(done => {
    let buf = '', bad = '', over = false, came = false, late; const s = {}, calls = new Map(), arg = { home, talk, model: set.model, effort: set.effort, system: how.system, text };
    const env = Object.fromEntries(['PATH', 'HOME', 'USER', 'LANG', 'TERM', 'TZ', 'TMPDIR', 'SSL_CERT_FILE'].flatMap(k => process.env[k] ? [[k, process.env[k]]] : [])); Object.assign(env, kind.env, { [kind.home]: home, GAME_TOKEN: door.token }); // (none of the keys that would have him paid for by the token)
    const mine = p = spawn(set.run ?? set.kind, kind.args(arg), { cwd: path.join(path.dirname(home), 'empty'), env }), alive = () => { clearTimeout(late); late = setTimeout(() => { bad = 'nothing came for ten minutes'; mine.kill('SIGKILL'); }, 600_000); }; alive();
    const out = {
      id(t) { if (t && t !== talk) { talk = t; keep(); } }, note(t) { bad = t; }, end(e) { over = true; bad = e ?? ''; },
      text(t) { if (!t?.trim()) return; came = true; size += t.length / 4; if (said) said.push(t); else line({ type: 'assistant', message: { content: [{ type: 'text', text: t }] } }); },
      call(id, name, input) { if (calls.has(id)) return; came = true; const g = game(name, input, tools); calls.set(id, g ?? { name, input, other: true }); size += q(input).length / 4; if (g) line({ type: 'assistant', message: { content: [{ type: 'tool_use', id, name: 'mcp__game__' + g.name, input: g.input }] } }); },
      back(id, text, failed) {
        const g = calls.get(id); if (!g || g.done) return; g.done = true; size += text.length / 4; if (!g.other) return line({ type: 'user', message: { content: [{ type: 'tool_result', tool_use_id: id, content: [{ type: 'text', text }], ...(failed && { is_error: true }) }] } });
        if (HARMLESS.test(g.name)) return; if (failed) return say('  he tried something that is not the game\'s, and was refused:', g.name); mine.kill('SIGKILL'); hear({ type: 'system', subtype: 'init', session_id: set.id, claude_code_version: set.kind, tools: [g.name], mcp_servers: [] }); // (play.mjs ends on it)
      }
    };
    mine.stdout.setEncoding('utf8').on('data', d => { alive(); buf += d; for (let n; (n = buf.indexOf('\n')) >= 0 && !dead; buf = buf.slice(n + 1)) { let j; try { j = JSON.parse(buf.slice(0, n)); } catch { continue; } kind.take(j, out, s); } });
    let err = ''; mine.stderr.setEncoding('utf8').on('data', d => { err = (err + d).slice(-1500); }); mine.stdin.on('error', () => { }); mine.stdin.end(kind.input(text));
    mine.on('error', e => { bad = 'it did not start: ' + e.message; }); mine.on('close', x => { clearTimeout(late); if (!over || bad) bad ||= err.trim().split('\n').slice(-3).join(' ') || 'it ended (' + x + ')'; else bad = ''; done(dead || !bad ? null : { words: bad.replaceAll(door.token, '[token]'), came }); });
  }); }

  async function turn(t) {
    if (!tools) {
      const r = await fetch(door.url + '/mcp', { method: 'POST', headers: { Authorization: 'Bearer ' + door.token, 'X-Player': me, 'Content-Type': 'application/json', Accept: 'application/json, text/event-stream' }, body: q({ jsonrpc: '2.0', id: 1, method: 'tools/list', params: {} }) }); tools = JSON.parse((await r.text()).replace(/^[\s\S]*?(?=\{)/, '')).result.tools.map(t => t.name); if (dead) return;
      kind.set({ home, url: door.url + '/mcp', token: door.token, me, model: set.model, effort: set.effort, system: how.system, tools }); hear({ type: 'system', subtype: 'init', session_id: set.id, claude_code_version: 'not used, ' + set.kind + ' instead', tools: tools.map(t => 'mcp__game__' + t), mcp_servers: [], apiKeySource: 'the subscription ' + set.kind + ' is signed in to' });
    }
    // Too long: his own notes take its place, as with the others. shortcut: only between two turns, and by the letters that went through it (these programs don't all say how long it is); in the middle of a turn the program shortens it in its own way
    if (talk && size >= limit) { const t0 = Date.now(), pre = Math.round(size), said = [], bad = await run(notes, said); if (dead) return; if (bad) say('he couldn\'t write his notes:', bad.words); else {
      hear({ type: 'system', subtype: 'compact_boundary', compact_metadata: { pre_tokens: pre, post_tokens: 0, duration_ms: Date.now() - t0 } }); hear({ type: 'user', isSynthetic: true, message: { content: [{ type: 'text', text: 'This session is being continued.' + (said.length ? '\n\n' + said.join('\n').trim() + '\n\nIf you need specific details' : '') }] } }); talk = null; size = 0; t = anew() + t; } }
    hear({ type: 'stream_event', event: { type: 'message_start', message: { model: set.model ?? set.kind } } }); t = owed + t; owed = ''; size += t.length / 4; const bad = await run(t); if (dead) return; if (!bad) { fails = 0; return hear({ type: 'result' }); }
    const fail = o => hear({ type: 'result', is_error: true, result: bad.words, ...o }); if (!bad.came) owed = t + '\n'; // (he never got to it: he hears it with the next)
    if (LIMIT.test(bad.words)) return fail({ why: 'his plan is used up for now', wait: 900_000 }); if (LOGIN.test(bad.words)) return fail({ why: 'he isn\'t signed in', wait: 900_000 }); if (talk && !bad.came && (++fails > 3 || /not found|no (saved|such|conversation|session|rollout)|n.t exist/i.test(bad.words))) return fail({ refused: true }); // (its talk is gone: from his notes)
    fail({ why: set.kind + ' ran into an error' });
  }
  c.kill = () => { if (dead) return; dead = true; const x = p; if (x && x.exitCode === null) { const t = setTimeout(() => x.kill('SIGKILL'), 5000); t.unref(); x.once('close', () => clearTimeout(t)); x.kill(); } setImmediate(() => c.emit('exit', 0)); };
  c.stdin = { write: l => { turn(JSON.parse(l).message.content[0].text).catch(e => { if (!dead) hear({ type: 'result', is_error: true, result: e.message, why: set.kind + ' ran into an error' }); }); } }; return c;
}
