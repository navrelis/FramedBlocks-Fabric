# Task: Fabric port for 1.19.3 (mc/1.19.3) - in progress
- Done: build setup retargeted to 1.19.3 (gradle.properties, build.gradle, fabric.mod.json, pack_format 12). Unverified: first compileJava still running (background task bsepads78).
- Dropped: Supplementaries integration (no Fabric build for 1.19.3), SupplementariesCompat stays inactive.
- Open: compile main and gametest, merge 2bb04fbb0, resources, server, quickTest (Indigo, Sodium), missing-block list.
## Result: done (supersedes the "in progress" section above)
- Compiles since c8f651b56 (1.19.2 port can start there); merged mc/1.20.1 2bb04fbb0.
- Evidence: assemble exit 0; runServer "Done (14.093s)"; quickTest exit 0 with Indigo and with -Pcompat_runtime=sodium: "GAMETEST PASS 797/797", "CLIENT PASS".
- runClientTest -Pcompat_runtime=jei,rei,emi,jade: loads and runs to the end, result FAIL only for EMI's "Untranslated tag #framedblocks_fabric:disable_intangible" (same as 1.19.4).
- Blocks missing vs mc/1.19.4: none (BlockType and FBContent unchanged).
- Dropped: Supplementaries (no Fabric 1.19.3 build; class kept, inactive), Diagonal Windows and Porting Lib dev runtime (as in 1.19.4).
- Behaviour notes: item frame name tags/sign text use the 1.19.3 boolean font API (no polygon offset); modded axes/pickaxes matched through c:axes/c:pickaxes (vanilla 1.19.3 has no item tags for them); ambient occlusion can only be forced off (old renderer API).
- Stand-ins for the 1.19.2 worker: platform/net (FabricPacket, PacketType), platform/block/BlockSetType; rendering layer (ModelBridge, QuadCapturer, RendererMaterials, ModelEventsBridge, OverlayLoader) comes from refs/backup/mc-1.19.2 merged with current code. That backup's copies are older than current: merge, don't overwrite (it lacks AuxLight glow handling).
- Loader trap: forgeconfigapiport 5.x and REI 10 POMs pull fabric-loader 0.14.11, excluded in build.gradle.
- Unverified: sign editor, saw/storage screens and HUD overlays (GUI calls ported, not opened by a test; GuiGraphics now renders items via the model-view stack); visual look in game; Diagonal Fences integration beyond compile.
- No background tasks left running.
