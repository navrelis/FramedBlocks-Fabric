# p263: FramedBlocks Fabric 2.0.0+mc26.3 (branch claude/great-tesla-84220f, on port/26.3)

## Done (commit / result)
- 418d7a134 merge mc/26.2 (3016e1181); b78e9776a main compiles.
- Loot tables + recipe advancements converted to the 26.3 format (536 files, no datagen in the repo); runServer "Done (1.911s)!".
- Gametest sources ported; runGameTest: "All 756 required tests passed", 27 optional failed (26.2: 729/756 the same).
- Client fix: ClientLevel.addBreakingBlockEffects; hit sound hook moved there (MixinMultiPlayerGameModeHitSound removed).
- runClientTest Indigo PASS; -Pcompat_runtime=sodium (0.9.4+mc26.3) FAIL once (beacon_beam_through_framed_glass, flake also seen on 26.2), rerun PASS.
- README/NOTICE say 26.3; fabric.mod.json ">=26.3 <26.4"; assemble exit 0.
- Jar: build/libs/FramedBlocksFabric-2.0.0+mc26.3.jar (+ -sources); LICENSE, LICENSE.GPL, NOTICE.md inside.
- javap -p: FramingSawMenu$ContainerRecipeInput is a RecipeInput only, FrameCrafterContainer a SimpleContainer only.

## Integrations for 26.3 (compile against; not tested in game)
JEI 31.25.0.136, Jade 26.3.5, Diagonal Blocks 26.3.0, Searchables 1.0.3, AtlasViewer 18.0.1, Team Reborn Energy 5.0.0, Sodium 0.9.4 (smoke test).

## Open points
- NOTICE release date set to 2026-12-22; adjust if uploaded later.
- Screenshots: under Sodium the two saw shots show no GUI, and the Indigo beacon shot shows no beam, while the checks pass;
  the 26.2 run's shots look the same, so it is screenshot timing in the harness, not a 26.3 change.
- Hitting/breaking sound and particles by hand not tested (the automated behaviour check passes).
- No background tasks left running.
