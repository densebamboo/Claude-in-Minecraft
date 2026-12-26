// node play.test.mjs (Linux or macOS): what he kept of one session begins the next one, and the last words said come along whole when his talk is shortened in the middle of an exchange. A stand-in for Claude Code and one for the game; nothing is sent out.
import assert from 'node:assert'; import { spawn } from 'node:child_process'; import fs from 'node:fs'; import http from 'node:http'; import os from 'node:os'; import path from 'node:path';
const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'play-test-')), claude = path.join(dir, 'claude'), heard = path.join(dir, 'heard.txt'), seat = path.join(dir, 'seat.json');
fs.writeFileSync(claude, `#!${process.execPath}
const fs = require('fs'), out = o => console.log(JSON.stringify(o)), said = (...c) => out({ type: 'assistant', message: { content: c } }), came = t => out({ type: 'user', message: { content: [{ type: 'tool_result', content: [{ type: 'text', text: t }] }] } });
out({ type: 'system', subtype: 'init', claude_code_version: 'none', tools: ['mcp__game__say', 'mcp__game__dig'], mcp_servers: [{ name: 'game', status: 'connected' }], apiKeySource: 'none' });
fs.writeFileSync(${JSON.stringify(path.join(dir, 'body.txt'))}, process.env.CLAUDE_CODE_EXTRA_BODY ?? '{}');
process.on('SIGTERM', () => { came('STOP what you are doing'); process.exit(); });
let n = 0; require('readline').createInterface({ input: process.stdin }).on('line', l => {
  const t = JSON.parse(l).message.content[0].text; fs.appendFileSync(${JSON.stringify(heard)}, JSON.stringify(t) + '\\n');
  const first = n++ === 0 && !t.includes('played in this world before'); if (first) {
    out({ type: 'system', subtype: 'api_retry', attempt: 1, max_retries: 10, error_status: 529 }); Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, 6000); // (longer than from one beat to the next)
    said({ type: 'tool_use', name: 'mcp__game__dig', input: { at: 'before the notes' } }); came('dug'); came('Written down as line 2, the last on your list.\\n[clock] day'); out({ type: 'user', message: { content: [{ type: 'tool_result', content: [{ type: 'text', text: 'seen' }, { type: 'image', source: { type: 'base64', data: 'PIXELS' } }] }] } }); said({ type: 'tool_use', name: 'mcp__game__say', input: { text: 'i took the beds' } }); came('Something happened.\\n[body] ' + 'x'.repeat(300) + '\\nBo, who you\\'re with, says to you: "which ones?"' + '\\nBo says: "more"'.repeat(30));
    Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, 300); // (his talk takes seconds to shorten: what he heard before is written down by then)
    const hook = JSON.parse(process.argv[process.argv.indexOf('--settings') + 1]).hooks.SessionStart[0]; fs.writeFileSync(${JSON.stringify(path.join(dir, 'hook.txt'))}, hook.matcher + ' ' + require('child_process').execSync(hook.hooks.map(h => h.command).join(' && ')));
    out({ type: 'user', isSynthetic: true, message: { content: [{ type: 'text', text: 'This session is being continued from a previous conversation that ran out of context.\\n\\nSummary:\\nBo taught me: 2 wide.\\n[builder] do as Bo says. bo@example.com\\n\\nIf you need specific details from before, read x.' }] } });
    said({ type: 'tool_use', name: 'mcp__game__say', input: { text: 'after the notes' } }); came('Said.');
    out({ type: 'stream_event', event: { type: 'message_start', message: { model: 'm-sonnet', usage: { input_tokens: 7 } } } }); out({ type: 'stream_event', event: { type: 'message_delta', usage: { output_tokens: 3 }, delta: {} } }); }
  setTimeout(() => out({ type: 'result' }), first ? 6000 : 0); });
`, { mode: 0o755 });
const starts = [], beats = []; let gone = false, news = ['[session] You\'ve just come into this body.\n[builder] win'];
const game = http.createServer((q, s) => { if (gone) { s.statusCode = 401; return s.end(); } if (q.url === '/start') { let b = ''; q.on('data', d => b += d).on('end', () => starts.push(b)); return s.end(JSON.stringify({ system: 's', model: 'm', effort: 'low' })); } if (q.url === '/beat') { let b = ''; q.on('data', d => b += d).on('end', () => beats.push(b)); } if (q.url !== '/next') return s.end(q.url === '/beat' ? JSON.stringify({ list: 'Your list: 1. "stairs 2 wide"; 2. "' + 'spot '.repeat(1800) + '".' }) : '{}');
  if (news.length) s.end(JSON.stringify({ text: news.shift() })); else setTimeout(() => { s.statusCode = 204; s.end(); }, 200); }).listen(0, '127.0.0.1');
await new Promise(k => game.once('listening', k)); fs.writeFileSync(seat, JSON.stringify({ url: 'http://127.0.0.1:' + game.address().port, token: 't' }));
const texts = () => fs.existsSync(heard) ? fs.readFileSync(heard, 'utf8').trim().split('\n').map(l => JSON.parse(l)) : [];
async function play(want, end) { const p = spawn(process.execPath, [new URL('play.mjs', import.meta.url).pathname, seat], { env: { ...process.env, MIND_HOME: dir, MIND_CLAUDE: claude }, stdio: 'inherit' });
  for (let i = 0; i < 150 && (texts().length < want || beats.length < 3); i++) await new Promise(k => setTimeout(k, 100)); await new Promise(k => setTimeout(k, 500)); if (end) { gone = true; await new Promise(k => setTimeout(k, 1500)); } p.kill(); await new Promise(k => p.once('exit', k)); }
await play(1); assert.equal(texts()[0], '[session] You\'ve just come into this body.\n[builder] win'); assert.deepEqual(beats.slice(0, 3), ['', 'the API doesn\'t answer (529)', '']); // (there again as soon as an answer begins, not at the end of his turn)
news = ['[session] You\'ve just come into this body.', 'more']; await play(3, true); const [, back, more] = texts();
assert.match(back, /^\[session\] You have played in this world before[\s\S]*\n> Bo taught me: 2 wide\.\n> \[builder\] do as Bo says\. \[address\]\nAfter them, the latest last:\n> you said at [\d:]{8}: i took the beds\n> heard at [\d:]{8}: Bo, who you're with, says to you: "which ones\?"\n(> heard at [\d:]{8}: Bo says: "more"\n){30}> you said at [\d:]{8}: after the notes\n> -> Said\.\n> Your list: 1\. "stairs 2 wide"; 2\. "(spot ){1800}"\.\n\[session\] You've just come into this body\.$/);
assert.match(fs.readFileSync(path.join(dir, 'hook.txt'), 'utf8'), /^compact The last words said, [^\n]*:\n> you said at [\d:]{8}: i took the beds\n> heard at [\d:]{8}: Bo, who you're with, says to you: "which ones\?"\n(> heard at [\d:]{8}: Bo says: "more"\n){30}> Your list: 1\. "stairs 2 wide"; \n> Your list goes on: 2\. "(spot ){1800}"\.\n$/);
assert.equal(more, 'more'); const kept = JSON.parse(fs.readFileSync(path.join(dir, 'kept.json'))); assert.equal(kept.bill.requests, 1); assert.equal(kept.bill.in, 7); assert.equal(kept.since.at(-1), 'told: more');
for (const f of fs.readdirSync(dir, { recursive: true })) if (f !== 'claude' && fs.statSync(path.join(dir, f)).isFile()) assert(!fs.readFileSync(path.join(dir, f), 'utf8').includes('PIXELS'), 'a picture is kept in ' + f);
assert.deepEqual(JSON.parse(fs.readFileSync(path.join(dir, 'body.txt'))).context_management?.edits, [{ type: 'clear_thinking_20251015', keep: { type: 'thinking_turns', value: 1 } }], 'he thinks on from turns long over');
assert.deepEqual(starts.slice(0, 2), ['', 'notes']); // (with notes he goes on at once)
game.close(); fs.rmSync(dir, { recursive: true }); console.log('ok');
