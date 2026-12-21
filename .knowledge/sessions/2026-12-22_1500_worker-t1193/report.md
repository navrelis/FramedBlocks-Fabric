# t1193: 1.20.1 take-over (tank, hopper, release prep)
Branch claude/upbeat-haslett-a24d8a-1201 (from claude/happy-bartik-fcbdbb). Commits: d422e5c8b tank compiles, 002f70d4b hopper + tank tests, 20274a2e6 tests/legacy stairs fix/light override, 01c303846 release prep.
## Done
- Tank: FluidStorageUtil import is net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil; ItemRenderer.renderModelLists via InvokerItemRenderer mixin. Recipe advancement JSON fixed (items must be an array, was failing the client test).
- Hopper (block, BE, FramedHopperGeometry, Hopper conn/skip preds, MixinHopperBlockEntity, AW tickedGameTime + isFullContainer, TransferSetup, resources, lang). Codegen entries for hopper and tank added; Tube/CornerTube skip preds regenerated (hopper cases). 267 types. getLightEmission override needed (foreign-default test).
- Vertical stairs legacy values: StairsTypeProperty reads top_corner/bottom_corner as top_both/bottom_both (NbtUtils path); test legacyVerticalStairsValuesAreMigrated.
- Tests (TankAndHopperTests, registered in gametest fabric.mod.json): tank transactions, bucket interaction, save/load + update tag, break/place round trip, hopper cooldown + save/load.
- Gate: codegen rerun = zero diff (ignoring EOL); quickTest Indigo: GAMETEST PASS 975/1001, CLIENT PASS; -Pcompat_runtime=sodium: same lines.
- Release: mod_version 2.0.0+mc1.20.1, minecraft "1.20.1" unchanged, LICENSE/LICENSE.GPL/NOTICE.md in jar, NOTICE/README/mod.json texts as 1.21.1. assemble: build/libs/FramedBlocksFabric-2.0.0+mc1.20.1.jar; javap check of FramedHopperBlock: getLightEmission/getSoundType/getFriction overridden.
## Open points
- Not visually inspected in game (client smoke test passes only). No docs/curseforge or docs/listing on this branch, so no store text changes.
- The 26 skipped gametests were already skipped before.
