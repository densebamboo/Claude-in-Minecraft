"""What his brain costs and who picks his steps, off a game log: python tools/brain_cost.py <log or .gz> ...

Calls, dollars and dollars an hour by model, and how many of his steps the brain picked against the rules.
Only time he was up counts as hours: a gap of 5+ minutes between lines is the game closed.
Prices per million tokens (input, cache read, 1 h cache write, output), Anthropic's list 2026-12-10; the mod caches for an hour.
"""
import gzip, re, sys
from collections import Counter

PRICE = {"claude-haiku-5-5": (0.10, 0.01, 0.20, 0.50), "claude-opus-5-5": (4, 0.20, 8, 20), "claude-opus-5-6": (4, 0.20, 8, 20),
         "claude-sonnet-5-5": (2, 0.10, 4, 10), "claude-sonnet-5-6": (2, 0.10, 4, 10)}
TOK = re.compile(r'\[Claude\] tokens \("([^"]+)"\): in=(\d+) cached=(\d+) cache_write=(\d+) out=(\d+)')
CLOCK = re.compile(r"^\[(?:\d+\w+\d+ )?(\d\d):(\d\d):(\d\d)")
WHO = [("brain", "[Claude plan] goal:"), ("brain", "[Claude reply] action="),
       ("rules", "[Claude plan] by the rules"), ("rules", "[Claude plan] rules:"), ("rules", "[Claude plan] thinking: meanwhile"),
       ("rules", "own work by the rules"), ("rules", "the run back first, by the rules"), ("rules", "the clock holds his step (")]


def cost(model, tokens):
    return sum(n * p for n, p in zip(tokens, PRICE[model])) / 1e6


def read(path):
    calls, spent, who, up, last = Counter(), Counter(), Counter(), 0, None
    with (gzip.open if path.endswith(".gz") else open)(path, "rt", encoding="utf-8", errors="replace") as f:
        for line in f:
            c = CLOCK.match(line)
            if not c:
                continue
            now = int(c[1]) * 3600 + int(c[2]) * 60 + int(c[3])
            if last is not None and 0 <= (now - last) % 86400 < 300:
                up += (now - last) % 86400
            last = now
            t = TOK.search(line)
            if t:
                calls[t[1]] += 1
                spent[t[1]] += cost(t[1], [int(x) for x in t.groups()[1:]])
            for name, mark in WHO:
                if mark in line:
                    who[name] += 1
                    break
    return calls, spent, who, up / 3600


if __name__ == "__main__":
    assert abs(cost("claude-opus-5-5", (11485, 0, 27535, 789)) - 0.282) < 0.001  # the 18:13:34 think, 12-21
    for path in sys.argv[1:]:
        calls, spent, who, h = read(path)
        h = h or 1e-9
        print(f"{path}: {h:.2f} h up, {sum(calls.values())} calls ({sum(calls.values()) / h:.0f}/h), ${sum(spent.values()):.3f} (${sum(spent.values()) / h:.3f}/h)")
        for m in calls:
            print(f"  {m}: {calls[m]} calls, ${spent[m]:.3f}, {100 * spent[m] / calls[m]:.2f} c a call")
        print(f"  steps picked: brain {who['brain']}, rules {who['rules']}")
