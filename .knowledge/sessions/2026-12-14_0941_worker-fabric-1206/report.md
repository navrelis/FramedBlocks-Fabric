# fabric-1206: port to Minecraft 1.20.6 (branch mc/1.20.6)

## Open points
- 1.20.6 only (lead decision): Forge Config API Port has no build for the previous patch version, no patched copy. fabric.mod.json says ~1.20.6.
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
- Second mc/1.21.1 merge and range change: quickTest BUILD SUCCESSFUL, 1002 required passed, client smoke PASS.

## Release jar on a production Fabric server
1. `assemble`; make `run/prod-<mc>/mods` (ignored by git), copy in `build/libs/<jar>` and the matching fabric-api jar from maven.fabricmc.net.
2. Download `https://meta.fabricmc.net/v2/versions/loader/<mc>/0.19.5/1.0.1/server/jar` as `server.jar`.
3. Write `eula=true` to eula.txt; `online-mode=false` and `server-port=0` to server.properties.
4. `(sleep 100; echo stop) | timeout 400 <jdk21>/bin/java -Xmx2G -jar server.jar nogui > out.log 2>&1`
5. grep out.log for `Done (`, `Mixin apply`, `Incompatible`, `/ERROR`, `Exception`.
