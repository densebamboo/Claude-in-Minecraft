#!/bin/bash
# The course against the clock (test/Course.java): from the root of a worktree, tools/course.sh [legs, as 1,7,8]; BODY=old tools/course.sh for the old body. About five minutes for all 16, at the game's real speed: one lane.
# Two things at once (test/Cross.java): tools/course.sh cross [jobs, as go,dig] [what breaks in, as stop,creeper]. About eight minutes for all.
n=3130 p="${1:+-Dclaude.course=$1}" tag=course; [ "$1" = cross ] && n=3131 p="-Dclaude.cross=$2:$3" tag=cross
mkdir -p build; JAVA_TOOL_OPTIONS="-Dclaude.stages=$n -Dclaude.startStage=$n -Dclaude.body=${BODY:-new} $p" ./gradlew runGameTestServer --no-configuration-cache --offline --no-daemon --priority low > build/$tag.out 2>&1
grep -a "\[$tag\] |" build/$tag.out | sed "s/.*\[$tag\] | \?//" | grep . || { echo "it never got to the end:"; grep -aE "error:|FAIL|What went wrong|\[$tag\]" build/$tag.out | tail -8; exit 1; }
