#!/bin/bash
# The course against the clock (test/Course.java): from the root of a worktree, tools/course.sh [legs, as 1,7,8]; BODY=old tools/course.sh for the old body. About five minutes for all 16, at the game's real speed: one lane.
mkdir -p build; JAVA_TOOL_OPTIONS="-Dclaude.stages=3130 -Dclaude.startStage=3130 -Dclaude.body=${BODY:-new}${1:+ -Dclaude.course=$1}" ./gradlew runGameTestServer --no-configuration-cache --offline --no-daemon --priority low > build/course.out 2>&1
grep -a '\[course\] |' build/course.out | sed 's/.*\[course\] | //' | grep . || { echo "it never got to the end:"; grep -aE "error:|FAIL|What went wrong|\[course\]" build/course.out | tail -8; exit 1; }
