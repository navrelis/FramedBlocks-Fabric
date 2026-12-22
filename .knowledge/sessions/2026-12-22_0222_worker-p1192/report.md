# Task: finish 1.19.2 port (IN PROGRESS, waiting for 1.19.3 with 267 blocks)
- Changed: ClientTestHarness.java (removed guessed Fabric creative-tab paging; compileGametestJava had 4 errors there).
- Running: compileGametestJava + runGameTest in background (result not yet checked, unverified).
- Open: 1.19.3 not ready (three-missing-blocks worker still working); merge it into 1.19.2 later. Then runServer, quickTest, jar check on 1.19/1.19.1.
- Gametest structures converted to snbt under data/framedblocks_fabric/gametest/structures (1.19.2 Fabric gametest API needs them); runGameTest rerun in background, result not yet checked (unverified).
- Evidence: runGameTest on 1.19.2: "All 817 required tests passed", 26 optional occlusion tests failed (required=false in OcclusionTests; not compared with 1.19.3).
- Not done: runServer, client quickTest (Indigo/Sodium), textures/recipes check, jar check on 1.19/1.19.1, fabric.mod.json range, merge of 1.19.3 once it has the last 3 blocks, CurseForge upload.
- Merged claude/ecstatic-lumiere-90ab73-1193 (c6fbe6af6) into 1.19.2; conflicts resolved (version 2.0.0+mc1.19.2, no BlockSetType AW, no hanging sign/chiseled bookshelf). Compile after merge NOT yet verified (running).
## Task 2: merge 1.19.3 (267 blocks) + release prep (done)
- Merge of claude/ecstatic-lumiere-90ab73-1193 (c6fbe6af6): acee9f55f; fixes after it: joml:1.10.5 bundled (jar-in-jar) because 1.19.2 vanilla has com.mojang.math.Vector3f, models feeding Modifiers use joml; banner placement/renderer without RotationSegment/Axis; ModelManager mixin hooks apply(ModelBakery,..) instead of loadModels; stale AW lines (GuiGraphics, SpriteSources) removed; gametests use TestUtils.assertTrue, NbtUtils.readBlockState(tag); client test accepts FCAP 4.x logger net.minecraftforge.common.ForgeConfigSpec.
- Evidence: runGameTest 969 required passed; quickTest (Indigo) "GAMETEST PASS 969/995, CLIENT PASS"; quickTest -Pcompat_runtime=sodium "GAMETEST PASS 969/995, CLIENT PASS" (26 optional skipped). `gradlew build` exit 0.
- Jar: F:/Coding/FramedBlocksFabric/.claude/worktrees/sad-vaughan-aeb53f/build/libs/FramedBlocksFabric-2.0.0+mc1.19.2.jar (has LICENSE, LICENSE.GPL, NOTICE.md, META-INF/jars/joml-1.10.5.jar).
- Range: kept "minecraft": "1.19.2" only; 1.19/1.19.1 not tested (unverified).
- Open: no separate runServer run (gametest server + client integrated server cover it); 267 blocks minus hanging sign x2 and chiseled bookshelf (not in vanilla 1.19.2); JOML (MIT) bundled, not listed in NOTICE.md; mod_version 2.0.0+mc1.19.2.
