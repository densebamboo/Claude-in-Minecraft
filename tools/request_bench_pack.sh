#!/bin/bash
# request_bench_pack.sh <pack copy dir> <scenario file> "<request ids>" [chat]: the request benchmark (stage 1965) inside a modpack.
# The pack copy is a gradle harness with no source of its own: the pack's mods, config and scripts under run/, and his jar, built
# here, dropped into run/mods like any other mod (tools/request_bench.md, "In a modpack"). One launch for all the ids; prints each
# "[Claude bench] request ..." line. "chat" sends the words through his real planner (his API key in the copy's config, his budget).
C=$1; F="$(cd "$(dirname "$2")" && (pwd -W 2>/dev/null || pwd))/$(basename "$2")"; SRC="$(cd "$(dirname "$0")/.." && pwd)"; OPT=""; [ "$4" = "chat" ] && OPT=" -Dclaude.reqChat=true"
GW=./gradlew; OFF=""; [ "$OS" = "Windows_NT" ] && GW=./gradlew.bat && OFF=--offline
ERR=$(cd "$SRC" && $GW jar --no-configuration-cache $OFF -q 2>&1 | grep "error:" | head -5); if [ -n "$ERR" ]; then echo "COMPILE: $ERR"; exit 1; fi
cp "$SRC"/build/libs/claude-*.jar "$C/run/mods/" && rm -rf "$C/run/world"
python "$SRC/tools/pack_test_world.py" "$C" # (every dimension the pack's mods define, as a real world has)
(cd "$C" && JAVA_TOOL_OPTIONS="-Dclaude.startStage=1965 -Dclaude.stages=1965 -Dclaude.req=${3// /,} -Dclaude.reqFile=$F$OPT" timeout 3000 $GW runGameTestServer --no-configuration-cache $OFF -q > "$C/launch.out" 2>&1)
cp "$C/run/logs/latest.log" "$C/run/logs/requests-$(date +%H%M%S).log" 2>/dev/null
grep -a "Claude bench\] request" "$C/run/logs/latest.log" | sed 's/.*\[Claude bench\] //' || echo "no result line (see $C/launch.out and $C/run/logs/latest.log)"
