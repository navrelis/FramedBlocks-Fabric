# test-speed (lead local_cb979049)

## Task: faster automatic test (done)
Branches: 1.21.1 commits 43c67703f, fc974bce9, 97133e19c on claude/gallant-austin-31bf1e; 1.20.1 port on test-speed-1201.
Changed: build.gradle, gametest FramedBlocksTestMod, clienttest (Config, Harness, PreLaunch, SawChecks, BehaviorChecks), 1.20.1 TestUtils.

New commands (via bash F:/wt/fb-gradle.sh):
- quickTest (add -Pcompat_runtime=sodium), runGameTest, runClientTest
- -Pperf=true: mesh/frame benchmarks, /fbtest modelperf, all close-up screenshots
- -Pall_tests=true: also the known failing gametests
- build / check: no game any more

Evidence (1.21.1):
- quickTest: GAMETEST PASS 975/975, CLIENT PASS, 1m46s
- runGameTest 52 s wall (before 3m19s); runClientTest BUILD 1m22s, 109 s wall with slot wait (before 5m26s)
- quickTest -Pperf -Pall_tests -Pcompat_runtime=sodium: PASS, 975/1002
- broken framed_chest texture: runClientTest FAIL exit 1 (reverted)
- build --dry-run lists no runGameTest

Dropped from the default run (only with -Pperf): baseline/warm/cold-cache meshing, frame times, modelperf, extra close-up screenshots.
Fewer waits: stable time 0.25 s, behaviour minimum 5 ticks, saw actions also per frame.

Evidence (1.20.1, branch test-speed-1201 at 2bb04fbb0):
- quickTest: GAMETEST PASS 797/797, CLIENT PASS, BUILD 1m13s; broken framed_chest texture: CLIENT FAIL with the missing textures listed (reverted, not committed)

Open points:
- runGameTest/runClientTest not timed separately on 1.20.1; -Pcompat_runtime=sodium not run there.
- "Larger batches" not done: on 1.21.1 the batches take about 1 s.
- 1.20.1 slow cause: each failing light test waited 10 s; now 2 s and skipped by default (no waitForPendingTasks on 1.20.1).
- The known failing list is in FramedBlocksTestMod; other versions may need other names (TestFunction uses isRequired/getTestName on 1.20.1).
- No background tasks left running.
