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
## Done (final)
- 37358d884: fabric-262's fe0c1ade4 merged, stale client mixins updated (ClientPacketListener lambda, particle pass, getLightCoords, RenderSectionRegion level type), BlockPictureInPictureRenderer fetches the feature dispatcher lazily.
- runClientTest Indigo: "Client smoke test finished with result PASS" (F:/wt/f264-client.log, exit 0).
- runClientTest -Pcompat_runtime=sodium (sodium 0.9.4+mc26.1.2): PASS (F:/wt/f264-sodium.log, exit 0).
## Open points
- Screenshots not looked at; ghost preview after particles and block preview transparency (dropped force_solid) not checked visually.
- AccessorWrapperBlockStateModel was listed as stale by fabric-262 but unchanged: the client starts and passes with it.
- Server and server gametests: fabric-262's part, not run here. No background tasks running.
