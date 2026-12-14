# Task: Fabric port for 1.19.4 (mc/1.19.4) - in progress
- Done: build setup retargeted to 1.19.4 (gradle.properties, build.gradle, fabric.mod.json). Unverified: first compileJava still running (background task bbyhij73n).
- Dropped: Diagonal Windows (no 1.19.4 build), Porting Lib dev runtime (no Create Fabric 1.19.4).
- Open: steps 2-6 (common code, client code, resources/server/gametests, client smoke test, version 1.1.6+mc1.19.4).
## Result: done (supersedes the "in progress" section above), head 5bf143458
- Evidence: assemble exit 0 (build/libs/FramedBlocksFabric-1.1.6+mc1.19.4.jar); runGameTest "All 823 required tests passed", 26 optional occlusion failures (same as 1.20.1); runServer "Done (4.699s)"; runClientTest PASS with Indigo and with sodium,continuity (Indium). Background server stopped (PID I started); no tasks left running.
- Blocks missing vs mc/1.20.1: none (double-sided signs, waxing, hanging signs kept; vanilla 1.20 SignText/GuiGraphics replaced by own stand-ins common/data/SignText, platform/client/GuiGraphics).
- Dropped: Diagonal Windows integration (no 1.19.4 build), Porting Lib dev runtime (no Create Fabric 1.19.4).
- Open: runClientTest with jei,rei,emi,jade is FAIL only because EMI logs "Untranslated tag #framedblocks_fabric:disable_intangible" (plugins load, no exceptions; not checked on 1.20.1). No compile/run check of Supplementaries or Diagonal Fences integrations beyond compile.
- Unverified: sign editor, saw/storage screens and HUD overlays (ported GUI calls, not opened by any test); sign text rendering; light after world reload.
- For 1.19.3 worker: key spots are Material block properties, light mixins (MixinChunkAccess/MixinChunkLights/MixinLevelChunk), FramedDoorBlock.IRON_WOOD, fabric-loader pulled old by energy (transitive=false).
- 1.1.0 shapes from shapes-1201 not merged (waiting for the lead).
