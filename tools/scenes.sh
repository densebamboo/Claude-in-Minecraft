#!/bin/bash
# Scenes with his real mind (test/MindTrials.java, stage 2989, scenes 20 to 25: the play of 12-22): from the root of a worktree, tools/scenes.sh [scenes, as 20,23]; BODY=old tools/scenes.sh for the old body.
# The game runs here, one lane; his mind sits on the server, as in play, by a tunnel on 127.0.0.1 there. One run at a time, 1 to 4 minutes a scene, plan usage. A new home for each scene: nothing learnt in one helps in the next.
# 2601 to 2610 are ten rounds of scene 26 (26 to 28: the deaths of 12-23).
# What he said and did, his own view of it last: build/scenes/<scene>.log.
N=${1:-20,21,22,23,24,25}; [[ $N =~ ^[0-9]+(,[0-9]+)*$ ]] || { echo "scenes as 20,23"; exit 2; }
P=24582 D=.claude-player/scenes OUT=build/scenes F=run/claude-mind-session.json
far() { ssh -o BatchMode=yes -o ConnectTimeout=8 server "$@"; }
off() { far "p=\$(cat $D/pid 2>/dev/null); case \$(readlink /proc/\$p/cwd) in */$D/*) kill \$p;; esac; rm -f $D/pid $D/seat.json"; }
ssh -qN -o BatchMode=yes -o ExitOnForwardFailure=yes -o ServerAliveInterval=15 -R 127.0.0.1:$P:127.0.0.1:$P server & W=$!; sleep 4
kill -0 $W 2>/dev/null || { echo "no tunnel: someone's scenes are running already, or the server can't be reached"; exit 1; } # (one at a time: the port is the lock)
trap 'off; kill $W 2>/dev/null' EXIT; rm -rf $OUT; mkdir -p $OUT; rm -f $F
tr -d '\r' < tools/mind/play.mjs | far "umask 077; mkdir -p $D && cat > $D/play.mjs" || exit 1
JAVA_TOOL_OPTIONS="-Dclaude.stages=2989 -Dclaude.startStage=2989 -Dclaude.body=${BODY:-new} -Dclaude.mindTrial=session:claude-sonnet-5-6:medium -Dclaude.mindScenes=$N" ./gradlew runGameTestServer --no-configuration-cache --offline --no-daemon --priority low > $OUT/game.out 2>&1 & G=$!
for s in ${N//,/ }; do
  while [ ! -s $F ] && kill -0 $G 2>/dev/null; do sleep 1; done; kill -0 $G 2>/dev/null || break
  far "umask 077; rm -rf $D/$s; mkdir -p $D/$s && cat > $D/seat.json" < $F; rm -f $F # (the next scene writes its own)
  far "cd $D/$s && echo \$\$ > ../pid && exec env MIND_HOME=\$PWD timeout 600 node ../play.mjs ../seat.json" > $OUT/$s.log 2>&1 &
  until grep -aq "RESULT .* scene $s " $OUT/game.out || ! kill -0 $G 2>/dev/null; do sleep 0.5; done
  for i in $(seq 180); do sed -n '/\[builder\]/,$p' $OUT/$s.log | grep -q "turn over" && break; kill -0 $G 2>/dev/null || break; sleep 0.5; done; off # (his closing words)
done
wait $G; grep -a "Claude trial\] RESULT" $OUT/game.out | sed 's/.*RESULT //' | awk '!s[$0]++' | grep . || { echo "no result:"; grep -aE "error:|FAIL|What went wrong" $OUT/game.out | tail -5; exit 1; }
