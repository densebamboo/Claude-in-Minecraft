// His mind straight over HTTP, for play.mjs: used instead of Claude Code when MIND_HOME/api.json says so. Needs Node 18+, no package.
//
// MIND_HOME/api.json   {"kind": "anthropic", "model": "claude-sonnet-5-6", "effort": "medium", "when": "always", "budgetHour": 1, "budget": 20}
//   kind       "anthropic" (Messages API) or "openai" (chat completions with tools: OpenAI, Google, xAI, OpenRouter, local servers)
//              or one of the makers' own programs, on a subscription and without a key: see program.mjs, which takes no more than kind, model and effort
//   url        what comes before /messages or /chat/completions, e.g. "https://openrouter.ai/api/v1"; Anthropic's own if left out
//   effort     how long he thinks, in that maker's word for it; leave it out for a model that has none
//   when       "always"; "first": here while it pays (credits, budget, key), else on the plan through Claude Code; or "empty": on the plan, and here only while that is used up
//   again      seconds till "first" asks whether it pays again, 6 hours if left out
//   budgetHour, budget   USD in an hour and in all; then he rests and says so. The count is in kept.json (paid)
//   prices     [in, out, in from the cache], USD a million tokens; needed for a model that isn't Claude, or he is counted as dear as Opus
//   seconds    how long nothing may come before he asks again, 60 if left out (a slow local model needs more)
// MIND_HOME/api.key    the key and nothing else, readable by nobody else (chmod 600). It stays in this process: in no log, no error, no other program.
//
// What he hears, says, keeps, shortens and takes back is play.mjs's, for both ways: this gives it the same lines Claude Code writes. His talk is in MIND_HOME/talk, a line a message.
import { randomUUID } from 'node:crypto'; import { EventEmitter } from 'node:events'; import fs from 'node:fs'; import path from 'node:path'; import * as Program from './program.mjs';

/** What api.json and api.key say; null when there is no api.json. Throws a line for whoever set it up, without anything out of the two files in it. */
export function setting(HOME) {
  const file = path.join(HOME, 'api.json'), keyAt = path.join(HOME, 'api.key'), no = why => { throw new Error('api.json: ' + why); }, usd = x => typeof x === 'number' && x >= 0; if (!fs.existsSync(file)) return null;
  let s; try { s = JSON.parse(fs.readFileSync(file, 'utf8')); } catch { no('not readable as JSON'); }
  if (Program.KINDS[s?.kind]) return { ...s, when: 'always', program: true, login: path.join(HOME, 'login'), id: ['program', s.kind, s.model ?? ''].join('-').replace(/[^\w.-]+/g, '-') };
  if (!WIRES[s?.kind]) no('"kind" is "anthropic", "openai", "codex", "grok" or "agy"'); if (!['always', 'first', 'empty'].includes(s.when)) no('"when" is "always", "first" or "empty"');
  if (!usd(s.budgetHour) || !usd(s.budget)) no('"budgetHour" and "budget" are needed, in USD'); if (s.prices && !(s.prices.length === 3 && s.prices.every(usd))) no('"prices" is [in, out, in from the cache]');
  if (s.kind === 'openai' && !(s.url && s.model)) no('"openai" needs "url" and "model"');
  let url; try { url = new URL(s.url ?? 'https://api.anthropic.com/v1'); } catch { no('"url" is no address'); }
  const has = fs.statSync(keyAt, { throwIfNoEntry: false }), key = has ? fs.readFileSync(keyAt, 'utf8').trim() : '';
  if (has && process.platform !== 'win32' && has.mode & 0o077) no('others can read ' + keyAt + ': chmod 600 it (and make a new key, if anyone else is on this machine)');
  if (has && !/^[\x21-\x7e]+$/.test(key)) no(keyAt + ' holds something else than one key'); if (!key && s.kind === 'anthropic') no('there is no key in ' + keyAt);
  if (key && url.protocol !== 'https:' && !['127.0.0.1', 'localhost', '[::1]'].includes(url.hostname)) no('over http the key would be sent in the clear: https, or no key');
  return { ...s, url: url.href.replace(/\/+$/, ''), key, lacks: new Set(), id: ['api', s.kind, url.hostname, s.model ?? ''].join('-').replace(/[^\w.-]+/g, '-') }; // (id: a talk belongs to who it was held with)
}

const text = b => b.type === 'text', thought = b => /thinking$/.test(b.type), begins = m => m.role === 'user' && m.content.some(text);
/** The two formats. body: our list of messages as a request; take: one event of the stream; may: what can be left out if this model doesn't know it, and how a refusal names it. */
const WIRES = {
  anthropic: {
    path: '/messages', headers: key => ({ 'x-api-key': key, 'anthropic-version': '2026-10-21' }), may: { thinking: /thinking/, output_config: /effort|output_config/, cache_control: /cache_control/ },
    // Four marks for the cache: his system text; where this turn and the one before it began, before the words they began with; the end. So a turn taken back costs nothing of what was before it, a new one only the last turn (its thoughts go, so it is another text), and a shortened talk not his system text.
    // In a turn longer than that, the one before it gives way to one 20 messages before the end, and what's free stands 40 before it: a mark finds what was written 20 blocks before it, no further, and once in a hundred requests the API doesn't have the last minute yet. (Main, 12-29 15:20 to 12-30 04:47: 55 times, all but his system text written anew 37 of them, 6.60 of 102 USD. A mark that was over 100 s old it always had)
    body({ model, effort, system, tools, list, thoughts, lacks, silent }) {
      const mark = lacks.has('cache_control') ? {} : { cache_control: { type: 'ephemeral' } }, end = list.length - 1, [now, was] = list.flatMap((m, i) => begins(m) ? [i - 1] : []).reverse(), at = new Set([end, now, end - 20 > now ? end - 20 : -1, was, end - 40].filter(i => i >= 0).slice(0, 3));
      return { model, max_tokens: 32000, stream: true, ...(!lacks.has('thinking') && { thinking: { type: 'adaptive', ...(thoughts && { display: 'summarized' }) } }), ...(effort && !lacks.has('output_config') && { output_config: { effort } }),
        ...(silent && { tool_choice: { type: 'none' } }), system: [{ type: 'text', text: system, ...mark }], tools, messages: list.map((m, i) => ({ role: m.role, content: m.content.map((b, j) => at.has(i) && j === m.content.length - 1 ? { ...b, ...mark } : b) })) };
    },
    take(e, s, out) {
      const d = e.delta; switch (e.type) {
        case 'message_start': out.start(e.message.model, e.message.usage); break;
        case 'content_block_start': s.block = e.content_block; s.json = ''; break;
        case 'content_block_delta': if (d.type === 'text_delta') s.block.text += d.text; else if (d.type === 'thinking_delta') s.block.thinking += d.thinking; else if (d.type === 'signature_delta') s.block.signature = d.signature; else if (d.type === 'input_json_delta') s.json += d.partial_json; break;
        case 'content_block_stop': if (s.block.type === 'tool_use') out.call(s.block, s.json); else if (s.block.type === 'thinking' ? s.block.signature : s.block.text !== '') out.block(s.block); break;
        case 'message_delta': out.stop = d.stop_reason; out.usage(e.usage); break;
        case 'error': throw Object.assign(new Error(e.error?.type), { status: e.error?.type === 'overloaded_error' ? 529 : 500 });
      }
    },
    end() { }
  },
  openai: {
    path: '/chat/completions', headers: key => key ? { Authorization: 'Bearer ' + key } : {}, may: { reasoning_effort: /reasoning|effort/, stream_options: /stream_options/, pictures: /image|vision|multimodal/i },
    body({ model, effort, system, tools, list, lacks, silent }) {
      const own = o => Object.fromEntries(Object.entries(o ?? {}).filter(([k]) => !lacks.has(k)));
      return { model, stream: true, ...(!lacks.has('stream_options') && { stream_options: { include_usage: true } }), ...(effort && !lacks.has('reasoning_effort') && { reasoning_effort: effort }), ...(silent && { tool_choice: 'none' }),
        tools: tools.map(t => ({ type: 'function', function: { name: t.name, description: t.description, parameters: t.input_schema } })), messages: [{ role: 'system', content: system }, ...list.flatMap((m, i) => {
          const words = m.content.filter(text).map(b => b.text).join('\n');
          if (m.role === 'assistant') { const calls = m.content.filter(b => b.type === 'tool_use'); return [{ role: 'assistant', content: words || null, ...own(m.content.find(thought)?.own), ...(calls.length && { tool_calls: calls.map(b => ({ id: b.id, type: 'function', function: { name: b.name, arguments: JSON.stringify(b.input) }, ...b.own })) }) }]; }
          const answers = m.content.filter(b => b.type === 'tool_result'), seen = lacks.has('pictures') ? [] : answers.flatMap(b => b.content.filter(x => x.type === 'image').flatMap(x => [{ type: 'text', text: `[session] The picture your ${list[i - 1]?.content.find(c => c.id === b.tool_use_id)?.name ?? 'call'} gave you:` }, { type: 'image_url', image_url: { url: `data:${x.source.media_type};base64,${x.source.data}` } }]));
          return [...answers.map(b => ({ role: 'tool', tool_call_id: b.tool_use_id, content: b.content.map(x => x.text ?? (seen.length ? '(The picture comes right behind this.)' : '(There was a picture with it, but you can\'t see pictures.)')).join('\n') })), ...(seen.length ? [{ role: 'user', content: seen }] : []), ...(words ? [{ role: 'user', content: words }] : [])]; // (a picture is taken only from a user)
        })] };
    },
    // Whatever a maker calls his thoughts (reasoning, reasoning_content, reasoning_details ...) and their signatures (on the message or on a call) is kept as it came, and goes back as it came.
    take(e, s, out) {
      if (e.error) throw Object.assign(new Error(typeof e.error === 'string' ? e.error : e.error.message), { status: +(e.error.code ?? e.error.status) || 500 });
      if (!s.calls) { Object.assign(s, { calls: [], own: {}, text: '' }); out.start(e.model ?? '', {}); } const c = e.choices?.[0], d = c?.delta ?? c?.message ?? {};
      for (const [k, v] of Object.entries(d)) if (v !== null && v !== '' && !['role', 'content', 'tool_calls', 'refusal', 'function_call', 'annotations', 'audio'].includes(k)) s.own[k] = typeof v === 'string' ? (s.own[k] ?? '') + v : Array.isArray(v) ? [...(s.own[k] ?? []), ...v] : v;
      s.text += d.content ?? '';
      (d.tool_calls ?? []).forEach((t, i) => {
        let x = s.calls.findLast(x => x.index === (t.index ?? i)); if (!x || t.id && t.id !== x.id) { this.end(s, out); s.calls.push(x = { index: t.index ?? i, id: t.id || 'call_' + randomUUID(), name: '', json: '', own: {} }); } // (some give each call the number 0)
        x.name ||= t.function?.name ?? ''; const a = t.function?.arguments ?? ''; x.json += typeof a === 'string' ? a : JSON.stringify(a); for (const [k, v] of Object.entries(t)) if (!['index', 'id', 'type', 'function'].includes(k)) x.own[k] = v;
      });
      if (e.usage) { const u = e.usage, read = u.prompt_tokens_details?.cached_tokens ?? 0; s.usage = { input_tokens: (u.prompt_tokens ?? 0) - read, cache_read_input_tokens: read, output_tokens: Math.max(u.completion_tokens ?? 0, (u.total_tokens ?? 0) - (u.prompt_tokens ?? 0)) }; } // (some leave his thoughts out of the one and count them in the other)
      if (c?.finish_reason) out.stop = c.finish_reason;
    },
    /** What is whole so far: his thoughts and words, then the calls. */
    end(s, out, over) {
      if (!s.calls) return; if (Object.keys(s.own).length) out.block({ type: 'thinking', thinking: [s.own.reasoning, s.own.reasoning_content].find(x => typeof x === 'string') ?? '', own: s.own }); if (s.text) out.block({ type: 'text', text: s.text }); s.own = {}; s.text = '';
      for (const x of s.calls) if (!x.done) { x.done = true; out.call({ type: 'tool_use', id: x.id, name: x.name, input: {}, ...(Object.keys(x.own).length && { own: x.own }) }, x.json); }
      if (over && s.usage) out.usage(s.usage);
    }
  }
};

/** Whether his account pays (again): the smallest question there is. */
export async function pays(set, model) {
  try { const w = WIRES[set.kind], r = await fetch(set.url + w.path, { method: 'POST', redirect: 'error', signal: AbortSignal.timeout(30_000), headers: { 'Content-Type': 'application/json', ...w.headers(set.key) }, body: JSON.stringify({ model: set.model ?? model, ...(set.kind === 'anthropic' && { max_tokens: 1 }), messages: [{ role: 'user', content: '.' }] }) }); await r.body?.cancel(); return r.ok; } catch { return false; }
}

/** What the answer's body brings, one JSON after the other: a stream's, or the one of a server that doesn't stream. */
async function* events(r, alive) {
  if (/json/.test(r.headers.get('content-type'))) { yield await r.json(); return; } let buf = ''; const read = new TextDecoder();
  for await (const d of r.body) { alive(); buf += read.decode(d, { stream: true }); for (let n; (n = buf.indexOf('\n')) >= 0; buf = buf.slice(n + 1)) { const l = buf.slice(0, n).trim(); if (l.startsWith('data:') && l.slice(5).trim() !== '[DONE]') yield JSON.parse(l.slice(5)); } }
}
let asked = 0; // (the game takes his calls in the order of their numbers)

/**
 * His conversation, from the message `good` on (or a new one), in what play.mjs uses of a process: stdin.write, kill, 'exit'. hear gets the lines Claude Code would write.
 * set: what setting() gave; how: his system text, model and effort (his tools are put there too); limit: tokens at which it's shortened with `notes`; anew(): what it goes on with then; broke(): why he has nothing left to spend, or null.
 */
export function open({ set, how, door, me, file, good, thoughts, limit, notes, anew, broke, hear, say }) {
  if (set.program) return Program.open({ set, how, door, me, file, good, limit, notes, anew, hear, say });
  const c = new EventEmitter(), off = new AbortController(), wire = WIRES[set.kind], model = set.model ?? how.model, effort = set.effort ?? (set.kind === 'anthropic' ? how.effort : undefined); let dead = false, total = 0, talk = [], cut = () => { };
  const hide = s => { s = String(s).replace(/\s+/g, ' '); return (set.key ? s.replaceAll(set.key, '[key]') : s).slice(0, 400); }, event = e => hear({ type: 'stream_event', event: e });
  const write = () => { fs.mkdirSync(path.dirname(file), { recursive: true }); fs.writeFileSync(file + '.new', talk.map(m => JSON.stringify(m) + '\n').join(''), { mode: 0o600 }); fs.renameSync(file + '.new', file); };
  const add = m => { talk.push(m); fs.appendFileSync(file, JSON.stringify(m) + '\n'); }, fail = (result, more) => { if (!dead) hear({ type: 'result', is_error: true, result, ...more }); };
  const pause = ms => new Promise(k => { const t = setTimeout(k, ms); cut = () => { clearTimeout(t); k(); }; });
  if (good) { talk = fs.readFileSync(file, 'utf8').split('\n').filter(Boolean).map(l => { try { return JSON.parse(l); } catch { return {}; } }); talk.length = talk.findIndex(m => m.uuid === good) + 1; } write();

  /** The game's tools are plain MCP; of the protocol our own door asks for nothing before a call. */
  async function mcp(method, params) {
    const r = await fetch(door.url + '/mcp', { method: 'POST', signal: off.signal, headers: { Authorization: 'Bearer ' + door.token, 'X-Player': me, 'Content-Type': 'application/json', Accept: 'application/json, text/event-stream' }, body: JSON.stringify({ jsonrpc: '2.0', id: ++asked, method, params }) }); if (!r.ok) throw new Error('the game says ' + r.status);
    for await (const o of events(r, () => { })) if (o.error) throw new Error(o.error.message); else if (o.result) return o.result; throw new Error('the game gave no answer');
  }
  const result = (id, content, bad) => ({ type: 'tool_result', tool_use_id: id, content, ...(bad && { is_error: true }) }), said = t => [{ type: 'text', text: t }];
  async function run(b) {
    try { const r = await mcp('tools/call', { name: b.name, arguments: b.input, _meta: { 'claudecode/toolUseId': b.id } }); return result(b.id, r.content.map(x => x.type === 'image' ? { type: 'image', source: { type: 'base64', media_type: x.mimeType, data: x.data } } : { type: 'text', text: x.text || '(nothing)' }), r.isError); }
    catch (e) { return result(b.id, said('failed: ' + e.message), true); }
  }

  /** What he thought in a turn that's over goes; what he said, wrote and did stays (why: play.mjs). One maker wants all of it back, always: `whole`. */
  const view = l => { const now = l.findLastIndex(begins); return set.lacks.has('whole') ? l : l.map((m, i) => i < now && m.role === 'assistant' ? { ...m, content: m.content.filter(b => !thought(b)) } : m).filter(m => m.content.length); };
  /** Turned away with a 400: what can be left out or done otherwise, in words; nothing, and it's the conversation or the setting. */
  function mend(t) {
    if (/signature|bound to a different/.test(t) && talk.some(m => m.content.some(thought))) { for (const m of talk) m.content = m.content.filter(b => !thought(b)); talk = talk.filter(m => m.content.length); return 'his thoughts up to here'; }
    const name = talk.flatMap(m => m.content.flatMap(b => thought(b) ? Object.keys(b.own ?? {}) : [])).find(k => t.includes(k)), k = name ? ['whole', name].find(k => !set.lacks.has(k)) : Object.keys(wire.may).find(k => !set.lacks.has(k) && wire.may[k].test(t)); if (k) set.lacks.add(k);
    return k === 'whole' ? 'a talk without his older thoughts' : k;
  }

  /** One answer of his, asked for till it comes: {content, calls}, the calls already under way (they begin while he still writes the rest, as with Claude Code). Nothing, when there's none to be had: whoever hears has been told. act: his calls are carried out; silent: he can make none. */
  async function answer(list, act = true, silent = false) {
    for (let tries = 1; !dead;) {
      const poor = broke(); if (poor) { hear({ type: 'rate_limit_event', rate_limit_info: { status: 'rejected', ...poor } }); return fail(poor.why); }
      const slow = new AbortController(); cut = () => slow.abort(); let timer, status, after, words = '', begun = false, u = {}; const alive = () => { clearTimeout(timer); timer = setTimeout(() => slow.abort(), (set.seconds ?? 60) * 1000); }, content = [], calls = [], s = {};
      const out = { stop: undefined, start(m, usage) { begun = true; u = usage ?? {}; event({ type: 'message_start', message: { model: m || model, usage: u } }); }, usage(x) { u = { ...u, ...Object.fromEntries(Object.entries(x ?? {}).filter(([, v]) => v !== null)) }; }, block(b) { content.push(b); },
        call(b, json) { let input; try { input = JSON.parse(json || '{}'); } catch { /* cut off */ } const whole = input && typeof input === 'object' && !Array.isArray(input); b.input = whole ? input : {}; content.push(b); if (!act) return;
          if (whole) event({ type: 'content_block_start', content_block: { type: 'tool_use', id: b.id, name: b.name } }); calls.push(whole ? run(b) : Promise.resolve(result(b.id, said('This call was cut off before it was whole: nothing was done. Make it again.'), true))); } };
      try {
        alive(); hear({ type: 'system', status: 'requesting' });
        const r = await fetch(set.url + wire.path, { method: 'POST', redirect: 'error', signal: slow.signal, headers: { 'Content-Type': 'application/json', ...wire.headers(set.key) }, body: JSON.stringify(wire.body({ model, effort, system: how.system, tools: how.tools, list: list(), thoughts, lacks: set.lacks, silent })) });
        if (r.ok) { for await (const e of events(r, alive)) wire.take(e, s, out); if (out.stop) wire.end(s, out, true); else words = 'the answer broke off'; }
        else { status = r.status; const h = r.headers.get('retry-after'); after = h && (+h || (Date.parse(h) - Date.now()) / 1000); words = hide(await r.text()); }
      } catch (e) { status ??= e.status; words = slow.signal.aborted ? 'nothing came for ' + (set.seconds ?? 60) + ' s' : hide([e.message, e.cause?.code ?? e.cause?.message].filter(Boolean).join(': ')); }
      clearTimeout(timer); if (dead) return;
      if (begun) { event({ type: 'message_delta', delta: { stop_reason: out.stop ?? 'broken off' }, usage: u }); event({ type: 'message_stop' }); }
      if (/refusal|content_filter/.test(out.stop) && !calls.length) return fail('the API didn\'t let him answer (' + out.stop + ')', { refused: true });
      if (!words || calls.length) { total = (u.input_tokens ?? 0) + (u.cache_read_input_tokens ?? 0) + (u.cache_creation_input_tokens ?? 0) + (u.output_tokens ?? 0) || JSON.stringify(list()).length / 4; return { content, calls }; } // (broken off behind a call: what was whole of it was done, and counts)
      if (status === 402 || /enforced_spend_limit|usage limits|credit balance|insufficient_quota/.test(words)) return fail(status + ' ' + words, { why: 'his account at the API has no money left, or is at its limit' });
      if (status === 401 || status === 403) return fail(status + ': the key is not taken', { why: 'the API doesn\'t take his key (' + status + ')' }); // (some write a part of the key into their answer)
      if (status >= 400 && status < 500 && ![408, 409, 429].includes(status)) {
        const less = mend(words); say('the API says ' + status + ': ' + words + (less ? ' | he goes on without: ' + less : '')); if (less) continue;
        return fail(status + ' ' + words, talk.some(m => m.role === 'assistant') ? { refused: true } : { why: 'the API turned him away (' + status + ')' }); }
      if (tries > 10) return fail('no answer in ' + tries + ' tries: ' + words, { why: 'the API doesn\'t answer' });
      const wait = after > 0 ? after : Math.min(60, 2 ** tries++ / 2); if (after > 0) tries++; hear({ type: 'system', subtype: 'api_retry', attempt: tries - 1, error_status: status, error: words, seconds: Math.round(wait) }); await pause(wait * 1000);
    }
  }

  /** It has grown too long: he writes his notes, and it goes on from them, the words not answered yet and the last few things he did, word for word (without what he thought there: a thought holds only in the talk it was thought in). False: not now. */
  async function shorten() {
    const t0 = Date.now(), pre = total, told = begins(talk.at(-1)) ? [talk.at(-1)] : [], rest = talk.slice(0, talk.length - told.length), ask = silent => answer(() => [...view(rest), { role: 'user', content: said(notes) }], false, silent); let a = await ask(); if (a && !a.content.some(text)) a = await ask(true); /* (he called something instead; without tools from the first the cache would be written anew) */ if (dead || !a) return false;
    const his = rest.flatMap((m, i) => m.role === 'assistant' ? [i] : []), tail = told.length ? [] : [3, 2, 1].map(n => rest.slice(his.at(-n) ?? his[0]).map(m => ({ ...m, content: m.content.filter(b => set.lacks.has('whole') || !thought(b)) })).filter(m => m.content.length)).find(t => JSON.stringify(t).length < 40_000) ?? [], t = a.content.filter(text).map(b => b.text).join('\n').trim();
    hear({ type: 'system', subtype: 'compact_boundary', compact_metadata: { pre_tokens: pre, post_tokens: Math.round(JSON.stringify(tail).length / 4 + t.length / 4), duration_ms: Date.now() - t0, preserved_messages: { uuids: tail.map(m => m.uuid) } } });
    hear({ type: 'user', isSynthetic: true, message: { content: said('This session is being continued.' + (t && '\n\n' + t + '\n\nIf you need specific details')) } }); if (dead) return false; // (without a word of his, his last notes stay)
    talk = [{ uuid: randomUUID(), role: 'user', content: said(anew()) }, ...tail, ...told]; write(); total = 0; return true;
  }

  async function turn(t) {
    add({ uuid: randomUUID(), role: 'user', content: said(t) });
    if (!how.tools) { how.tools = (await mcp('tools/list', {})).tools.map(t => ({ name: t.name, description: t.description, input_schema: t.inputSchema })); hear({ type: 'system', subtype: 'init', session_id: set.id, claude_code_version: 'not used, straight to ' + new URL(set.url).host, tools: how.tools.map(t => 'mcp__game__' + t.name), mcp_servers: [], apiKeySource: set.key ? 'api.key' : 'nothing' }); }
    while (!dead) {
      if (total >= limit && !await shorten()) return; const a = await answer(() => view(talk)); if (dead || !a) return;
      if (a.content.length) { const uuid = randomUUID(); add({ uuid, role: 'assistant', content: a.content }); hear({ type: 'assistant', uuid, message: { content: a.content.filter(b => thoughts || !thought(b)) } }); }
      if (!a.calls.length) return hear({ type: 'result' });
      const uuid = randomUUID(), got = []; let n = 0; await Promise.all(a.calls.map(async (p, i) => { const b = got[i] = await p; if (dead) return; if (++n === a.calls.length) add({ uuid, role: 'user', content: got }); hear({ type: 'user', uuid, message: { content: [b] } }); }));
    }
  }
  c.kill = () => { if (dead) return; dead = true; off.abort(); cut(); setImmediate(() => c.emit('exit', 0)); };
  c.stdin = { write: l => { turn(JSON.parse(l).message.content[0].text).catch(e => { if (dead) throw e; fail(hide(e.message)); }); } }; // (dead: whoever hears went wrong over the last line and waits for nothing more: better he falls over, loudly, and is begun again)
  return c;
}
