## Stopped at the limit (2026-12-14T08:43:43.600Z)

Reason: early | branch claude/peaceful-benz-7b02c3 | context 294,710 tokens

**Git status**

```
M  NewBlock.md
M  build.gradle
M  gradle.properties
M  gradle/wrapper/gradle-wrapper.properties
 M src/gametest/java/io/github/xfacthd/framedblocks/gametest/clienttest/ClientTestHarness.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/SpecialTestCommand.java
MM src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/client/ModelPerformanceTest.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/tests/BlockStateInfo.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/tests/ChunkBanTest.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/tests/ModelBenchmarkCube.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/tests/SkipPredicateConsistency.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/tests/SkipPredicateErrors.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/cmdtests/tests/SkipPredicateRedundancy.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/client/DoubleBlockPartModelStateConsistency.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/BlockEntityPresence.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/JadeRenderStateErrors.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/LockingPropertyConsistency.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/OcclusionPropertyConsistency.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/RecipePresence.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/RotateMirrorErrors.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/SkipPredicatePresenceConsistency.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/StateCacheValidity.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/selftest/tests/WaterloggingPropertyConsistency.java
M  src/gametest/java/io/github/xfacthd/framedblocks/gametest/util/AsyncTypeTest.java
M  src/generated/resources/assets/framedblocks_fabric/items/framed_adj_double_copycat_panel.json
M  src/generated/resources/assets/framedblocks_fabric/items/framed_adj_double_copycat_slab.json
M  src/generated/resources/assets/framedblocks_fabric/items/framed_adj_double_panel.json
M  src/generated/resources/assets/framedblocks_fabric/items/framed_adj_double_slab.json
M  src/generated/resources/assets/framedblocks_fabric/items/framed_checkered_cube.json
M  src/generated/resources/assets/framedblocks_fabric/items/framed_checkered_panel.json
… and 1165 more
```

**Last commits**

```
0e80af661 fabric-12111 report: stopped at context limit
115d5a6aa Fix framing saw crashes: stale powered saw status, uninitialized recipe cache, separate RecipeInput view
cb2fe1c1d Fix framed chiseled bookshelf camo sync and tank item GUI cache, client test: behaviour, overlay and saw checks
726453913 Gametests: take over the partial 1.21.11 API port
0ff48456d Merge N-K compat
```

**Diff stat**

```
 .../gametest/clienttest/ClientTestHarness.java     |   2 +-
 .../cmdtests/client/ModelPerformanceTest.java      |   5 +-
 .../block/render/FramedClientBlockExtensions.java  |   2 +-
 .../framedblocks/api/camo/CamoContainerHelper.java |   3 +-
 .../api/model/AbstractFramedBlockStateModel.java   |   2 +-
 .../api/model/ExtendedBlockStateModelPart.java     |  23 +-
 .../api/model/block/FramedBlockDisplayContext.java |   2 +-
 .../wrapping/DelegateBlockStateModelPart.java      |   9 -
 .../api/render/fakelevel/BlockRenderFakeLevel.java |   2 +-
 .../fakelevel/DelegatingBlockRenderFakeLevel.java  |   2 +-
 .../FreestandingBlockRenderFakeLevel.java          |   2 +-
 .../xfacthd/framedblocks/api/util/ClientUtils.java |   1 -
 .../api/util/registration/DeferredMapCodec.java    |   2 +-
 .../xfacthd/framedblocks/client/FBClient.java      | Unmerged
 .../xfacthd/framedblocks/client/FBClient.java      | 631 +++++++++++++--------
 .../block/FlowerPotClientBlockExtensions.java      |   2 +-
 .../block/TargetClientBlockExtensions.java         |   2 +-
 .../framedblocks/client/model/FluidCubeModel.java  |   2 +-
 .../client/model/FramedBlockStateModelPart.java    |  10 +-
 .../client/model/RuntimeMaterialBaker.java         |   2 +-
… and 47 more
```

**Progress**

0/6, about 250 calls left

### Done

<fill>

### Left

<fill>

### State of the files

<fill>
