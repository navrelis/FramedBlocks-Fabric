# fabric-264: 26.1 client half (branch claude/fabric-264-client-261, from bc2601031)
## Done
- 1f5414807: client folders have 0 compile errors (compileJava log F:/wt/f264-build.log: 318 javac errors left, none in client folders; DiagonalBlocksCompat excluded by init script F:/wt/f264-maxerr.gradle).
## Left / UNVERIFIED
- src/gametest/**/clienttest not compiled (needs main to compile), client start and runClientTest not run: waiting for fabric-262's common commits.
## Open points
- git reset --hard was refused by the permission check, so the work is on the new branch claude/fabric-264-client-261; the old worktree branch is unchanged.
- No background tasks running.
## Update
- 2b0c2ad29: fabric-262's 101b6aa59 merged, compileJava green (one-line fix in FramedFancyPoweredRailBlock). fcb70be0f: compileGametestJava green (log F:/wt/f264-build.log, exit 0).
- runClientTest FAILED (F:/wt/f264-client.log): common mixin MixinChorusFlowerBlock framedblocks$growOnFramedBlock matches 0 targets; reported to fabric-262, waiting. Client smoke test UNVERIFIED.
