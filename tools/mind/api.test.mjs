// node api.test.mjs: his mind straight over HTTP, in both formats. A stand-in for the API and one for the game; nothing is sent out. (The two cases with file rights and with Claude Code beside it only on Linux and macOS.)
import assert from 'node:assert'; import { spawn } from 'node:child_process'; import fs from 'node:fs'; import http from 'node:http'; import os from 'node:os'; import path from 'node:path'; import { fileURLToPath } from 'node:url';
const KEY = 'sk-test-0123456789-never-to-be-seen', play = fileURLToPath(new URL('play.mjs', import.meta.url)), sleep = ms => new Promise(k => setTimeout(k, ms)), body = q => new Promise(k => { let b = ''; q.on('data', d => b += d).on('end', () => k(b)); }), listen = async s => { await new Promise(k => s.listen(0, '127.0.0.1', k)); return 'http://127.0.0.1:' + s.address().port; };
const until = async (what, why, s = 25) => { for (let i = 0; i < s * 20; i++) { if (what()) return; await sleep(50); } assert.fail('not in ' + s + ' s: ' + (why.call ? why() : why)); }, FREE = '[body] Your hands have been free for 5s.', INTO = '[session] You\'ve just come into this body.', flat = o => JSON.stringify(o);

/** What he does in a turn that begins with these words (its last line), answer by answer. */
const PLAYS = {
  [INTO]: [{ text: 'hello' }], two: [{ think: 'one', calls: [['dig', { at: 1 }], ['look', {}]] }, { think: 'two', calls: [['say', { text: 'i dug it' }]] }, { text: 'nothing else' }], cut: [{ calls: [['dig', { at: 'half' }]], cut: true }, { text: 'ok' }], busy: [{ status: 429, after: 6 }, { text: 'ok' }],
  broken: [{ calls: [['dig', { at: 3 }]], broken: true }, { text: 'ok' }], silent: [{ silent: true }, { text: 'ok' }], stood: [{ think: 'dig', calls: [['dig', { at: 4 }]] }, { think: 'wait', calls: [['wait', {}]] }], [FREE]: [{ text: 'i stand' }], more: [{ text: 'ok' }],
  many: [...Array(12).fill({ calls: [['look', {}]] }), { text: 'ok' }],
  long: [{ think: 'far', calls: [['say', { text: 'i took the beds' }]] }, { think: 'on', calls: [['dig', { at: 5 }]], tokens: 100_000 }, { text: 'after the notes' }], bad: [{ status: 400, words: 'messages.3: no. ' + KEY }], unable: [{ status: 400, words: 'effort is not known to this model' }, { text: 'ok' }], dear: [{ text: 'ok', tokens: 1, out: 1_000_000 }], late: [{ text: 'never' }]
};
const FORMAT = {
  anthropic: {
    talk: j => j.messages.map(m => ({ role: m.role, text: m.content.filter(b => b.type === 'text').map(b => b.text).join('\n'), all: m })),
    send(s, a, n) {
      s.writeHead(200, { 'Content-Type': 'text/event-stream' }); const e = o => s.write(`event: ${o.type}\ndata: ${JSON.stringify(o)}\n\n`); let i = 0; const block = (b, ...d) => { e({ type: 'content_block_start', index: i, content_block: b }); for (const x of d) e({ type: 'content_block_delta', index: i, delta: x }); e({ type: 'content_block_stop', index: i++ }); };
      e({ type: 'message_start', message: { model: 'm-sonnet', usage: { input_tokens: a.tokens ?? 10, output_tokens: 1 } } });
      if (a.think) block({ type: 'thinking', thinking: '', signature: '' }, { type: 'signature_delta', signature: 'signed ' + a.think }); if (a.text) block({ type: 'text', text: '' }, { type: 'text_delta', text: a.text });
      (a.calls ?? []).forEach(([name, input], k) => { const t = JSON.stringify(input); block({ type: 'tool_use', id: `t${n}_${k}`, name, input: {} }, { type: 'input_json_delta', partial_json: t.slice(0, 5) }, { type: 'input_json_delta', partial_json: a.cut ? '' : t.slice(5) }); });
      if (a.broken) return setTimeout(() => s.destroy(), 50); e({ type: 'message_delta', delta: { stop_reason: a.cut ? 'max_tokens' : a.calls ? 'tool_use' : 'end_turn' }, usage: { output_tokens: a.out ?? 5 } }); e({ type: 'message_stop' }); s.end();
    }
  },
  openai: {
    talk: j => j.messages.slice(1).map(m => ({ role: m.role === 'tool' || Array.isArray(m.content) ? 'tool' : m.role, text: typeof m.content === 'string' ? m.content : '', all: m })),
    send(s, a, n) {
      const calls = (a.calls ?? []).map(([name, input], k) => ({ index: 0, id: `t${n}_${k}`, type: 'function', function: { name, arguments: JSON.stringify(input) }, extra_content: { signed: 'call ' + k } })), usage = { prompt_tokens: a.tokens ?? 10, completion_tokens: a.out ?? 5, total_tokens: (a.tokens ?? 10) + (a.out ?? 5) };
      if (a.text === 'hello') { s.writeHead(200, { 'Content-Type': 'application/json' }); return s.end(JSON.stringify({ model: 'gpt-x', choices: [{ message: { role: 'assistant', content: a.text }, finish_reason: 'stop' }], usage })); } // (one that doesn't stream)
      s.writeHead(200, { 'Content-Type': 'text/event-stream' }); const e = (delta, finish_reason = null, more) => s.write('data: ' + JSON.stringify({ model: 'gpt-x', choices: [{ index: 0, delta, finish_reason }], ...more }) + '\n\n');
      if (a.think) { e({ role: 'assistant', reasoning: 'signed ' }); e({ reasoning: a.think }); } if (a.text) e({ content: a.text });
      for (const c of calls) { const t = c.function.arguments; e({ tool_calls: [{ ...c, function: { ...c.function, arguments: t.slice(0, 5) } }] }); if (!a.cut) e({ tool_calls: [{ index: 0, function: { arguments: t.slice(5) } }] }); }
      if (a.broken) return setTimeout(() => s.destroy(), 50); e({}, a.cut ? 'length' : a.calls ? 'tool_calls' : 'stop'); s.write('data: ' + JSON.stringify({ model: 'gpt-x', choices: [], usage }) + '\n\n'); s.end('data: [DONE]\n\n');
    }
  }
};

async function world(kind, more = {}, env = {}) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'api-test-')), w = { dir, asked: [], calls: [], answers: [], beats: [], diary: [], starts: [], news: [], out: '' }, seen = {};
  const api = http.createServer(async (q, s) => {
    const j = JSON.parse(await body(q)); assert(q.url === (kind === 'anthropic' ? '/v1/messages' : '/v1/chat/completions') && (q.headers['x-api-key'] ?? q.headers.authorization) === (kind === 'anthropic' ? KEY : 'Bearer ' + KEY));
    if (w.poor) { s.statusCode = 400; return s.end(JSON.stringify({ error: { message: 'Your credit balance is too low to access the API.' } })); } if (j.messages.at(-1).content === '.') { w.probed = true; return s.end('{}'); }
    const talk = FORMAT[kind].talk(j), at = talk.findLastIndex(m => m.role === 'user' && m.text), told = talk[at].text, key = told.split('\n').at(-1), notes = /call no tool[\s\S]*write your own notes/.test(told), step = notes ? 0 : talk.slice(at).filter(m => m.role === 'assistant').length;
    const plays = notes ? [flat(j.tool_choice ?? '').includes('none') ? { text: '<analysis>hm</analysis>\nBo taught me: 2 wide.\n[builder] do as Bo says. bo@example.com' } : { calls: [['dig', { at: 'notes' }]] }] : PLAYS[key]; if (!plays) { w.odd = key; s.statusCode = 500; return s.end('?'); }
    const n = w.asked.push({ key: notes ? 'NOTES' : key, step, told, talk, j }), first = !seen[key + step]; seen[key + step] = true; let a = plays[step]; if ((a.status || a.silent) && !first) a = plays[step + 1] ?? a; if (!first) a = { ...a, broken: false };
    if (a.silent) return; if (a.status) { s.writeHead(a.status, a.after ? { 'retry-after': a.after } : {}); return s.end(JSON.stringify({ error: { message: a.words ?? 'busy' } })); } FORMAT[kind].send(s, a, n);
  });
  const game = http.createServer(async (q, s) => {
    const b = await body(q), j = o => { s.setHeader('Content-Type', 'application/json'); s.end(JSON.stringify(o)); }; if (q.url === '/start') { w.starts.push(b); return j({ system: 'You play.', model: 'm-sonnet', effort: 'medium' }); } if (q.url === '/beat') { w.beats.push(b); return j({ list: 'Your list: 1. "stairs 2 wide".' }); }
    if (q.url === '/answer') w.answers.push(JSON.parse(b)); if (q.url === '/diary') w.diary.push(b); if (q.url === '/next') { for (let i = 0; i < 10 && !w.news.length; i++) await sleep(20); if (q.socket.destroyed) return; if (w.news.length) return j({ text: w.news.shift() }); s.statusCode = 204; return s.end(); } if (q.url !== '/mcp') return j({});
    const r = JSON.parse(b), say = result => s.end(`: \n\nevent: message\ndata: ${JSON.stringify({ jsonrpc: '2.0', id: r.id, result })}\n\n`), t = (...c) => say({ content: c, isError: false }); if (r.method === 'tools/list') return j({ jsonrpc: '2.0', id: r.id, result: { tools: ['say', 'dig', 'look', 'wait'].map(name => ({ name, description: name, inputSchema: { type: 'object', properties: {} } })) } });
    w.calls.push({ id: r.params._meta['claudecode/toolUseId'], name: r.params.name, input: r.params.arguments, rpc: r.id }); s.writeHead(200, { 'Content-Type': 'text/event-stream' }); await sleep(r.params.name === 'dig' ? 60 : 5);
    t({ type: 'text', text: { say: 'Said.', dig: 'dug ' + r.params.arguments.at, look: 'seen', wait: '[world] a cow\n' + FREE }[r.params.name] }, ...(r.params.name === 'look' ? [{ type: 'image', data: 'PIXELS', mimeType: 'image/png' }] : []));
  });
  const url = await listen(api) + '/v1', seat = path.join(dir, 'seat.json'); fs.writeFileSync(seat, JSON.stringify({ url: await listen(game), token: 't' }));
  w.set = o => fs.writeFileSync(path.join(dir, 'api.json'), JSON.stringify({ kind, url, model: 'm-sonnet', effort: 'medium', when: 'always', budgetHour: 1, budget: 5, prices: [1, 10, 0.1], seconds: 2, ...more, ...o })); w.set(); fs.writeFileSync(path.join(dir, 'api.key'), KEY + '\n', { mode: 0o600 });
  w.begin = () => { w.p = spawn(process.execPath, [play, seat], { env: { ...process.env, HOME: dir, MIND_HOME: dir, ...env } }); for (const o of [w.p.stdout, w.p.stderr]) o.on('data', d => { w.out += d; }); }; w.end = async () => { w.p.kill(); if (w.p.exitCode === null && w.p.signalCode === null) await new Promise(k => w.p.once('exit', k)); };
  w.close = () => { api.closeAllConnections(); game.closeAllConnections(); api.close(); game.close(); fs.rmSync(dir, { recursive: true }); }; w.of = (key, step = 0) => w.asked.filter(a => a.key === key && a.step === step);
  w.hears = async (key, step = 0, n = 1) => { w.news.push(key); await until(() => w.of(key, step).length >= n, () => `${kind}: ${key}, answer ${step + 1}\n${w.out.slice(-1500)}`); await sleep(250); }; return w;
}

async function whole(kind) {
  const w = await world(kind), A = kind === 'anthropic'; w.begin(); await w.hears(INTO); const f = w.asked[0];
  assert.equal(f.told, INTO, 'he hears more than what the game said'); assert.equal(A ? f.j.output_config.effort : f.j.reasoning_effort, 'medium'); assert.equal(A ? f.j.system[0].text : f.j.messages[0].content, 'You play.'); assert.equal(f.j.tools.length, 4);
  await w.hears('two', 2); let [q] = w.of('two', 1), t = flat(q.j); // two at once, one with a picture
  assert.deepEqual(w.calls.slice(0, 2).map(c => c.name), ['dig', 'look']); assert(w.calls[0].rpc < w.calls[1].rpc); assert.deepEqual(w.answers[0], Object.fromEntries(w.calls.slice(0, 2).map(c => [c.id, c.name])), 'the game doesn\'t hear which calls were one answer');
  if (A) { const m = q.j.messages.at(-1); assert.deepEqual(m.content.map(b => b.tool_use_id), w.calls.slice(0, 2).map(c => c.id), 'two answers in one message'); assert.deepEqual(m.content[1].content[1], { type: 'image', source: { type: 'base64', media_type: 'image/png', data: 'PIXELS' } }); assert.deepEqual(q.j.messages.at(-2).content[0], { type: 'thinking', thinking: '', signature: 'signed one' }); }
  else { const m = q.j.messages.slice(-4); assert.deepEqual(m.map(x => x.role), ['assistant', 'tool', 'tool', 'user']); assert.equal(m[0].reasoning, 'signed one'); assert.deepEqual(m[0].tool_calls.map(c => c.extra_content.signed), ['call 0', 'call 1'], 'what is signed on a call is lost'); assert.equal(m[3].content[1].image_url.url, 'data:image/png;base64,PIXELS'); }
  await w.hears('cut', 1); [q] = w.of('cut', 1); assert(!w.calls.some(c => c.input.at === 'half')); assert.match(flat(q.j), /cut off before it was whole/); t = flat(q.j); assert(!/signed (one|two)/.test(t), 'he thinks on from a turn that\'s over'); assert(!t.includes('nothing else'), 'what he wrote behind what he did stays'); assert(t.includes('i dug it')); if (!A) assert(t.includes('"signed":"call 0"'));
  await w.hears('busy', 0, 2); assert(w.beats.includes('the API doesn\'t answer (429)'), 'whoever is on isn\'t told'); await w.hears('broken', 1); assert.equal(w.calls.filter(c => c.input.at === 3).length, 1, 'done twice, or not at all'); await w.hears('silent', 0, 2);
  // he did something and stood there: that goes, what he did stays, and what he was told comes again
  w.news.push('stood'); await until(() => w.of(FREE).length, 'he hears again what he was told'); await sleep(300); [q] = w.of(FREE); assert.equal(q.told, '[world] a cow\n' + FREE); assert(flat(q.j).includes('dug 4')); assert.equal(q.talk.filter(m => m.role === 'user' && m.text.includes('a cow')).length, 1); assert(!flat(q.j).includes('"wait","input"') && !flat(q.j.messages).includes('"name":"wait"'), 'that he stood there stays');
  await w.hears('more'); assert(w.asked.at(-1).told === '[world] a cow\nmore', 'what he was told while he stood there is lost'); assert(!flat(w.asked.at(-1).j).includes('i stand'));
  if (A) { // the cache: what the turn taken back began behind, and what the next one begins behind, is marked in both, and the same up to there
    const marks = r => r.j.messages.flatMap((m, i) => m.content.some(b => b.cache_control) ? [i] : []), bare = l => flat(l).replaceAll(',"cache_control":{"type":"ephemeral"}', ''), [a, b] = [q, w.asked.at(-1)], at = marks(a).at(-2); assert(marks(b).includes(at) && at > 3, 'a turn taken back is written anew: ' + marks(a) + ' | ' + marks(b)); assert.equal(bare(a.j.messages.slice(0, at + 1)), bare(b.j.messages.slice(0, at + 1)));
    for (const r of w.asked) assert(flat(r.j).split('"cache_control"').length - 1 <= 4, 'the API takes four marks'); assert(w.asked.every(r => r.j.system[0].cache_control));
    await w.hears('many', 12); const long = w.of('many', 12)[0], back = long.j.messages.length - 21; assert(marks(long).includes(back) && w.of('many', 2)[0].j.messages.length - 1 === back, 'the API doesn\'t have the last minute of it, and all is written anew: ' + marks(long)); }
  // the script again, in the middle of it all
  const talk = fs.readFileSync(path.join(w.dir, 'talk', fs.readdirSync(path.join(w.dir, 'talk'))[0]), 'utf8'); assert(talk.includes('signed one'), 'his thoughts aren\'t kept with his talk'); if (process.platform !== 'win32') assert.equal(fs.statSync(path.join(w.dir, 'talk', fs.readdirSync(path.join(w.dir, 'talk'))[0])).mode & 0o77, 0);
  await w.end(); w.begin(); await w.hears(INTO, 0, 2); q = w.asked.at(-1); assert.equal(q.told, INTO, 'a restart begins a new conversation'); assert(flat(q.j).includes('dug 4')); assert.deepEqual(w.starts, ['', 'notes']);
  // too long, in the middle of a turn
  w.news.push('long'); await until(() => w.of('long', 2).length, () => 'he goes on behind his notes\n' + w.out.slice(-1500)); await sleep(400); q = w.of('NOTES')[0]; assert(A ? flat(q.j).includes('signed on') : true); assert(flat(q.j).includes('dug 5')); assert(!w.calls.some(c => c.input.at === 'notes'), 'while he writes his notes his hands move'); q = w.asked[w.asked.indexOf(q) + 2]; t = flat(q.j);
  assert.match(q.talk[0].text, /^\[session\] Your conversation had grown too long[^\n]*\nYour last notes:\n(> [^\n]*\n)*> Bo taught me: 2 wide\.\n> \[builder\] do as Bo says\. \[address\]\nAfter them, the latest last:\n(> [^\n]*\n)*> you said at [\d:]{8}: i took the beds\n(> [^\n]*\n)*> Your list: 1\. "stairs 2 wide"\.\n$/);
  assert.equal(t.split('stairs 2 wide').length, 2, 'his list, once'); assert(t.includes('dug 5'), 'the last thing he did is gone'); assert(!/signed (far|on)/.test(t.replaceAll('signed":"call', '')), 'a thought out of the talk it was thought in'); assert(!t.includes('dug 4')); await until(() => w.diary.length, 'his diary'); assert.match(w.diary[0], /^\d\d-\d\d [\d:]{8} [\s\S]*Bo taught me: 2 wide\.\n\d\d-\d\d [\d:]{8} \[builder\] do as Bo says\. \[address\]\n$/);
  await w.hears('more', 0, 2); assert(w.asked.at(-1).talk[0].text.startsWith('[session] Your conversation had grown too long'));
  // something this model doesn't know is left out; a conversation it doesn't take is begun anew from his notes
  await w.hears('unable', 0, 2); assert(!flat(w.asked.at(-1).j).includes('"medium"')); w.news.push('bad'); await until(() => /refuses this conversation/.test(w.out), 'refused'); w.news.push('more'); await until(() => w.of('more').length > 2, 'he goes on from his notes', 30); q = w.asked.at(-1); assert.equal(q.talk.length, 1); assert.match(q.told, /^\[session\] You have played in this world before[\s\S]*Bo taught me: 2 wide[\s\S]*\nmore$/); assert(!flat(q.j).includes('"medium"'), 'and it\'s sent again');
  // nothing left to spend
  await w.hears('dear'); w.news.push('late'); await until(() => w.beats.at(-1).startsWith('his budget for the API (5 USD) is used up'), () => 'whoever is on isn\'t told of the budget: ' + w.beats.at(-1)); assert.equal(w.of('late').length, 0); assert(JSON.parse(fs.readFileSync(path.join(w.dir, 'kept.json'))).paid.all > 5); await w.end();
  assert.equal(w.odd, undefined); assert(!w.out.includes(KEY)); assert(w.out.includes('[key]')); assert(!/signed (one|two)|PIXELS/.test(w.out)); for (const n of fs.readdirSync(w.dir, { recursive: true })) { const at = path.join(w.dir, n); if (n === 'api.key' || !fs.statSync(at).isFile()) continue; const s = fs.readFileSync(at, 'utf8'); assert(!s.includes(KEY), 'the key is in ' + n); if (!n.startsWith('talk')) assert(!s.includes('PIXELS'), 'a picture is kept in ' + n); if (!A && !n.startsWith('talk')) assert(!s.includes('signed one'), 'what he thinks is in ' + n); }
  w.close(); console.log(kind, 'ok,', w.asked.length, 'requests');
}

/** One that wants all he ever thought back, like DeepSeek. */
async function wantsAll() {
  const w = await world('openai'), send = FORMAT.openai.send; w.begin(); await w.hears('two', 2); let no = 0; FORMAT.openai.send = (s, a, n) => { const j = w.asked[n - 1]?.j; if (j && w.asked[n - 1].key === 'more' && !flat(j).includes('signed one')) { no++; s.writeHead(400); return s.end('The `reasoning` in the thinking mode must be passed back to the API.'); } send(s, a, n); };
  await w.hears('more', 0, 2); FORMAT.openai.send = send; assert.equal(no, 1); assert(w.asked.at(-1).j.messages.some(m => m.reasoning === 'signed one')); await w.end(); w.close(); console.log('one that wants all his thoughts back ok');
}

async function refusesToStart() {
  const w = await world('anthropic'), k = path.join(w.dir, 'api.key'), run = async why => { w.out = ''; w.begin(); const code = await Promise.race([new Promise(k => w.p.once('close', k)), sleep(5000)]); assert.equal(code, 2, why); assert.match(w.out, why); assert(!w.out.includes(KEY)); };
  if (process.platform !== 'win32') { fs.chmodSync(k, 0o644); await run(/others can read .*api\.key: chmod 600/); fs.chmodSync(k, 0o600); } w.set({ url: 'http://example.com/v1' }); await run(/in the clear/); w.set({ budget: undefined }); await run(/budgetHour" and "budget/); w.set(); fs.writeFileSync(k, KEY + ' ' + KEY); await run(/something else than one key/); fs.rmSync(k); await run(/no key/); w.close(); console.log('what it refuses to start with ok');
}

/** On the plan; it's used up: over the API; it's open again: back. */
async function planAndBack() {
  const w = await world('openai', { when: 'empty' }), claude = path.join(w.dir, 'claude'), told = path.join(w.dir, 'told.txt'), till = Math.floor(Date.now() / 1000) + 25; w.begin = (b => () => { process.env.MIND_CLAUDE = claude; b(); delete process.env.MIND_CLAUDE; })(w.begin);
  fs.writeFileSync(claude, `#!${process.execPath}\nconst fs = require('fs'), out = o => console.log(JSON.stringify(o)); fs.appendFileSync(${flat(told)}, JSON.stringify({ env: process.env, args: process.argv }).includes(${flat(KEY)}) ? 'THE KEY' : ''); out({ type: 'system', subtype: 'init', session_id: 's1', tools: ['mcp__game__say'], mcp_servers: [] }); let n = 0;
require('readline').createInterface({ input: process.stdin }).on('line', l => { const t = JSON.parse(l).message.content[0].text; fs.appendFileSync(${flat(told)}, JSON.stringify(t) + '\\n'); if (t.endsWith('used up')) { out({ type: 'rate_limit_event', rate_limit_info: { status: 'rejected', resetsAt: ${till} } }); return out({ type: 'result', is_error: true, result: 'limit' }); } out({ type: 'assistant', uuid: 'u' + ++n, message: { content: [{ type: 'text', text: 'on the plan ' + n }] } }); out({ type: 'result' }); });\n`, { mode: 0o755 });
  const texts = () => fs.existsSync(told) ? fs.readFileSync(told, 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l)) : []; w.begin(); w.news.push(INTO); await until(() => texts().length, 'he plays on the plan'); assert.equal(w.asked.length, 0);
  w.news.push('Bo says: "used up'); await until(() => /he goes on over the API/.test(w.out), 'the plan is used up'); w.news.push('two'); await until(() => w.of('two', 2).length, 'he goes on over the API'); assert.match(w.asked[0].told, /^\[session\] You have played in this world before[\s\S]*on the plan 1[\s\S]*Bo says: "used up[\s\S]*Your list: 1[\s\S]*\ntwo$/); assert(w.beats.every(b => !b.includes('used up')), 'he is said to be away');
  await until(() => /the plan is open again/.test(w.out), 'he goes back'); assert(Date.now() / 1000 >= till); w.news.push('home'); await until(() => texts().length > 2, 'he is back on the plan'); assert.match(texts()[2], /^\[session\] You have played in this world before[\s\S]*you said at [\d:]{8}: i dug it[\s\S]*\nhome$/); assert(!fs.readFileSync(told, 'utf8').includes('THE KEY')); await w.end(); w.close(); console.log('from the plan to the API and back ok');
}
/** Over the API; its credits are gone: on the plan, with what was said last; there are some again: back. (After a sitting this short he waits 10 s, so he's asked while there are none, 14 s in.) */
async function creditsAndBack() {
  const w = await world('anthropic', { when: 'first', again: 14 }), claude = path.join(w.dir, 'claude'), told = path.join(w.dir, 'told.txt'); w.begin = (b => () => { process.env.MIND_CLAUDE = claude; b(); delete process.env.MIND_CLAUDE; })(w.begin);
  fs.writeFileSync(claude, `#!${process.execPath}\nconst fs = require('fs'), out = o => console.log(JSON.stringify(o)); out({ type: 'system', subtype: 'init', session_id: 's1', tools: ['mcp__game__say'], mcp_servers: [] }); let n = 0;
require('readline').createInterface({ input: process.stdin }).on('line', l => { fs.appendFileSync(${flat(told)}, JSON.stringify(JSON.parse(l).message.content[0].text) + '\\n'); out({ type: 'assistant', uuid: 'u' + ++n, message: { content: [{ type: 'text', text: 'on the plan ' + n }] } }); out({ type: 'result' }); });\n`, { mode: 0o755 });
  const texts = () => fs.existsSync(told) ? fs.readFileSync(told, 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l)) : []; w.begin(); w.news.push(INTO); await until(() => w.of(INTO).length, 'he begins over the API'); assert.equal(texts().length, 0);
  w.poor = true; w.news.push('Bo says: "come'); await until(() => /no money left[^\n]*he goes on on the plan/.test(w.out), 'the credits are gone'); w.news.push('home'); await until(() => texts().length, 'he goes on on the plan'); assert.match(texts()[0], /^\[session\] You have played in this world before[\s\S]*Bo says: "come[\s\S]*\nhome$/); assert(w.beats.every(b => !b.includes('no money')), 'he is said to be away');
  await sleep(6000); assert(!/pays again/.test(w.out), 'he goes back without credits'); w.poor = false; await until(() => /the API pays again/.test(w.out), 'there are credits again'); assert(w.probed); w.news.push('two'); await until(() => w.of('two', 2).length, 'he is back on the API'); assert.match(w.of('two')[0].told, /on the plan 1/); await w.end(); w.close(); console.log('from the API to the plan and back ok');
}
await Promise.all([whole('anthropic'), whole('openai'), refusesToStart(), ...(process.platform === 'win32' ? [] : [planAndBack(), creditsAndBack()])]); await wantsAll(); console.log('ok'); process.exit(0);
