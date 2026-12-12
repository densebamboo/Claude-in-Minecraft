#!/bin/bash
# request_bench.sh <test copy dir> "<request ids>" [chat]: the request benchmark (stage 1965), one launch a request;
# prints each "[Claude bench] request ..." line. "chat" sends the words through his real planner (his API key must be in
# the copy's config, and it spends his budget); default is the scripted plan. Scenarios: tools/request_bench.md.
# RQ_TIMEOUT=<seconds>: a launch's wall-clock cap (default 900), for the long scenarios. RQ_LIMIT=<seconds>: a scenario's
# own limit cut short (it says NOT DONE at that many game seconds, with where it stood). RQ_SELF=1: a scenario's check
# checked against the finished thing built by hand (scenario 10 has one).
C=$1; LOG=$C/run/logs/latest.log; OPT=""; [ "$3" = "chat" ] && OPT=" -Dclaude.reqChat=true"; [ -n "$RQ_LIMIT" ] && OPT="$OPT -Dclaude.reqLimit=$RQ_LIMIT"; [ -n "$RQ_SELF" ] && OPT="$OPT -Dclaude.reqSelf=true"
for id in $2; do
  CLAUDE_TEST_COPY=$C JAVA_TOOL_OPTIONS="-Dclaude.startStage=1965 -Dclaude.stages=1965 -Dclaude.req=$id$OPT" timeout ${RQ_TIMEOUT:-900} bash tools/test_in_copy.sh > $HOME/x-$(basename $C).out 2>&1
  if grep -q "error:" $HOME/x-$(basename $C).out; then echo "$id COMPILE: $(grep 'error:' $HOME/x-$(basename $C).out | head -5)"; exit 1; fi
  cp $LOG $C/run/logs/request-$id.log 2>/dev/null
  l=$(grep -a "Claude bench\] request" $LOG | tail -1 | sed 's/.*\[Claude bench\] //'); echo "${l:-request $id: no result line (see $LOG)}"
done
