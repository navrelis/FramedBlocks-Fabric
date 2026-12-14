# fabric-12110: steps 1-4 (MC 1.21.10 port, before the merge of mc/1.21.11)
- Commit e1d801f13: build setup, sources ported (ResourceLocation, Util, RenderType, int[] BakedQuad vertices in BakedQuadHelper, no PartCache, Fabric renderer 7.2.3).
- Evidence: `fb-gradle.sh compileJava -q` exit 0; `runServer` "Done (2.270s)!", 0 ERROR lines; server process stopped.
- Versions: fapi 0.138.4+1.21.10, fcap 21.10.1, Parchment 2025.10.12, JEI 26.3.0.31, Jade 20.1.0, Sodium 0.7.3, DiagBlocks 21.10.0, Searchables 1.0.2, AtlasViewer 14.0.2, AdditionalPlacements 3.0.1.1; jspecify 1.0.0 added as compileOnly.
- Already set: mod_version 1.1.6+mc1.21.10, fabric.mod.json ">=1.21.9 <=1.21.10".
## Open / unverified
- Gametest source set not compiled; client never started (client mixins, ghost renderer samplers, outline line width, tank item, fluid model unverified).
- mezz_config_version 0.6.6 not checked for 1.21.10 (compat_runtime only; the JEI 26.3.0.31 pom does not list it).
- compat_runtime integrations only compiled against, not run.
- Comments in gradle.properties may still name 1.21.11-era details.
- run/server.properties (untracked) uses port 25610.

# fabric-12110: 1.21.10 after merging mc/1.21.11
- Changed: merge 28d03d20f; 9e0e46695 (gametest sources to 1.21.10); 4deb87355 (saw screen NPE: Screen.minecraft is null in constructor, FramingSawScreen/PoweredFramingSawScreen; Sodium ghost-vertex perf hint marked benign in ClientTestReport.java); range set to "1.21.10".
- Evidence: runClientTest Indigo PASS, -Pcompat_runtime=sodium PASS; runGameTest "All 712 required tests passed", 27 optional failed (26 occlusion light, 1 interaction_tests_test_sign_dying "Sign should not be waxed"); assemble exit 0; production 1.21.10 server with the built jar "Done", 0 ERROR.
- OPEN, needs lead decision: 1.21.9 NOT supported. Fabric API 1.21.9 (max 0.134.1) has no recipe sync (server crashes NoClassDefFoundError RecipeSynchronization, FramingSawRecipeCache.java:137) and no client.rendering.v1.world events (WorldRenderBridge); compileJava against it: 23 errors. Also forgeconfigapiport is per version (21.10.1 is >=1.21.10 only): needs 21.9.8 nested too via remapJar nestedJars.from(<extra configuration>) (worked).
- Unverified: shared-code saw screen fix is 1.21.10 only concern (1.21.11 worker had its own saw fix 115d5a6aa); block set compared by blockstate files against mc/1.21.1, see commit message.
- All background processes and servers stopped.

# fabric-12110: merge of mc/1.21.11 5445a389d
- Merge 8e0f2640b (one comment conflict in ClientTestReport.java). quickTest: exit 0, 712 required pass (27 optional fail), client PASS. quickTest -Pcompat_runtime=sodium: second run exit 0, PASS; first run FAILED only "beacon_beam_through_framed_glass: the client beacon has no beam sections" (BehaviorChecks.java:446, 60 tick wait), looks flaky.
- All background processes stopped.
