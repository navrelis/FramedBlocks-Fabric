# fabric-1206: port to Minecraft 1.20.5/1.20.6 (branch mc/1.20.6)

## Open points
- 1.20.5 does not start with the release jar: Forge Config API Port has no 1.20.5 build, the bundled 20.6.1 declares minecraft "1.20.6". With that one line relaxed in a test copy the 1.20.5 server reaches Done. Decide: bundle a re-declared copy (MPL-2.0) or narrow the range / CurseForge tags to 1.20.6. fabric.mod.json still says >=1.20.5 <=1.20.6 as briefed.
- No in-game config screen (ConfigurationScreen only exists from 1.21).
- JEI 18: the camo application recipe output no longer follows the cycling inputs (no onDisplayedIngredientsUpdate).
- Amendments integration inactive (no build). Athena compile-only 3.4.0 (1.20.5 artifact).
- REI/EMI compiled, not run. Client smoke test ran on 1.20.6 only.
- mc/1.21.1 faster tests merged afterwards without conflicts; version files kept.

## Changes
Build/deps, plural data folders, c: item tags missing in Fabric API 0.100.8, own platform/crafting/RecipeInput for Container recipes, old VertexConsumer, ModelResourceLocation and model baking, mixins (chunk serializer, beacon colour, level renderer), JEI 18 API.

## Evidence
- runGameTest: "All 1002 required tests passed", "27 optional tests failed" (same as 1.21.1); no "Mixin apply" warning.
- Dev server: Done, 1666 recipes, 1534 advancements.
- runClientTest: PASS on Indigo, sodium+indium+continuity, and jei+jade (JEI search 241 of 241).
- Release jar on a production Fabric server: 1.20.6 Done; 1.20.5 refused (dependency above), Done with patched copy.
- Block set: FBContent and generated assets unchanged against 3aea56093.
- assemble: build/libs/FramedBlocksFabric-1.1.6+mc1.20.6.jar
- No background tasks left running.
- After merging mc/1.21.1: quickTest BUILD SUCCESSFUL in 2m 58s, 1002 required passed, 27 optional failed, client smoke PASS.
