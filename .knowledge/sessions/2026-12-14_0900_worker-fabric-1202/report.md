# fabric-1202: 1.20.2 port (branch mc/1.20.2)
Done: build setup, common/client/gametest code, resources, version 1.1.6+mc1.20.2 (`minecraft ~1.20.2 <1.20.3`), faster tests merged (2bb04fbb0).
Commits: f55b21c3b (build), then code/test/resource commits up to the merge; 008bee013 = step 3 handed to the lead.
Changed: recipes on RecipeHolder + Codec; screen background/scroll; waterlogging and sprite source signatures; MixinCamel removed (vanilla camel no longer reads the block sound type); pack_format 18.
Dropped (no 1.20.2 build): Supplementaries, Diagonal Fences/Windows, Porting Lib dev runtime.
Evidence:
- `assemble quickTest` after the merge: "All 797 required tests passed", "Client smoke test finished with result PASS" (Indigo), BUILD SUCCESSFUL.
- Before the merge: gametests 823 required passed, 26 optional failed (same counts as 1.20.1 in project.md).
- runServer: "Done (12.321s)!", then stopped with `stop`.
- runClientTest sodium 0.5.5 + indium 1.0.28 + continuity 3.0.0: PASS (pre-merge), mixin audit on, no ERROR lines.
- Block set: FBContent and src/generated unchanged against mc/1.20.1 (git diff empty).
Open points:
- runClientTest -Pcompat_runtime=true (JEI, REI, EMI, Jade): all phases run, result FAIL on one line: "[EMI] Untranslated tag #framedblocks_fabric:disable_intangible". No lang file has a key for it, on 1.20.1 either; not fixed.
- Same run: EMI logs ClassCastExceptions inside JEI 16.0.0.2 for vanilla recipes (JEI+EMI together, third party).
- Not verified: saw/sign/storage screens and recipe viewer categories by eye (the smoke test takes no screenshot of them).
- shapes 1.1.0 from mc/1.20.1 not merged yet (waiting for the lead).
- Indium: 1.0.28+mc1.20.4 is the build for Sodium 0.5.5 (tagged 1.20.2).
- TEMPORARY audit commit 317bd2fcf and its revert 81596c8ff net to zero.
No background tasks running.
