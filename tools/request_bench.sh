#!/bin/bash
# request_bench.sh <test copy dir> "<request ids>" [chat]: the request benchmark (stage 1965), one launch a request;
# prints each "[Claude bench] request ..." line. "chat" sends the words through his real planner (his API key must be in
# the copy's config, and it spends his budget); default is the scripted plan. Scenarios: tools/request_bench.md.
C=$1; LOG=$C/run/logs/latest.log; OPT=""; [ "$3" = "chat" ] && OPT=" -Dclaude.reqChat=true"
for id in $2; do
  CLAUDE_TEST_COPY=$C JAVA_TOOL_OPTIONS="-Dclaude.startStage=1965 -Dclaude.stages=1965 -Dclaude.req=$id$OPT" timeout 900 bash tools/test_in_copy.sh > $HOME/x-$(basename $C).out 2>&1
  if grep -q "error:" $HOME/x-$(basename $C).out; then echo "$id COMPILE: $(grep 'error:' $HOME/x-$(basename $C).out | head -5)"; exit 1; fi
  cp $LOG $C/run/logs/request-$id.log 2>/dev/null
  l=$(grep -a "Claude bench\] request" $LOG | tail -1 | sed 's/.*\[Claude bench\] //'); echo "${l:-request $id: no result line (see $LOG)}"
done
