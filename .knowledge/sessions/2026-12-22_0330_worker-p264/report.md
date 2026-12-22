# p264: 26.4 port (branch p264-26.4, from ac54c1503) - IN PROGRESS, hand-over (context limit reached)

## Done
- Step 1 build setup committed (0ab5feab7): gradle.properties MC 26.4, Fabric API 0.169.4+26.4, FCAP 26.4.4, JEI 32.5.0.16, Jade 26.4.3, DiagBlocks 26.4.1, Searchables 1.0.1, AtlasViewer 19.0.0 (Q4SiKA8x), Sodium mc26.4-0.9.4; fabric.mod.json >=26.4 <26.5. All deps exist.
- Step 2 main compiles: WORK IN PROGRESS (uncommitted/WIP commit), not compiling yet.
  Done so far: sound rework (SoundType -> BlockSoundSet: SoundUtils, SoundEventType/Group, CamoContent.getSounds(), IFramedBlock.getSounds(), BlockHooks.getSounds, mixins Horse/Sniffer/BlockItem/LevelEventHandlerBreakSound rewritten, item frame block_sound_set json in src/generated/.../framedblocks_fabric/block_sound_set/), BlockSetType (DEFAULT_WOOD, no register), fluid/biome/loot/Holder Getter fixes, Slot.Section ctor args, Math.clamp, GuiPipeline.TEXTURED, sign screen, FramedRenderPipelines/RenderTypes rewritten (dynamic pipelines), accesswidener cleaned (ID_MAPPER etc removed).
## Left (known)
- RenderingSetup.initItemModels: ID_MAPPER gone -> Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE / SPECIAL_MODEL_RENDERER_TYPE / CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, id, codec).
- FBClient: MenuScreens.register / BlockEntityRenderers.register now client registries (BuiltInClientRegistries.MENU_SCREEN, BLOCK_ENTITY_RENDERER, keyed like the menu/BE type, BER has 2 type params); ConfigScreenFactoryRegistry / FCAP API v5 package gone (ModConfigEvents, ConfigRegistry: check FCAP 26.4.4 package); ConfigurationScreen import.
- FramingSawScreen/PoweredFramingSawScreen/FramedStorageScreen: hoveredSlot, extractBackground etc (SlotWidget refactor); Pipelines in FramedChest/ItemFrame/Tank/Sign renderers (RenderPipelines moved to net.minecraft.client.renderer.pipeline), WorldRenderBridge LevelRenderContext, FluidCamoContent isSame(Fluid), MixinAbstractHorse done, TargetClientBlockExtensions, FramedTargetGeometry, FramedSignRenderer (getTextColor/getDarkColor), ModelBenchmark etc. Rerun compile (`bash F:/wt/fb-gradle.sh --no-daemon compileJava -q > file`) and fix by file. Vanilla sources: .gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-*/26.4/*-sources.jar (unzip -p). Upstream guide: git show 20ec9e6b1 -- <path>; upstream/26.4 branch.
- Steps 3-6: dev server Done, gametests, client smoke (Indigo/Sodium), release prep (README/NOTICE 26.4, mod_version 2.0.0+mc26.4, javap check).

## Stopped at the limit (2026-12-22T02:06:02.560Z)

Reason: early | branch p264-26.4 | context 279,057 tokens

**Git status**

clean

**Last commits**

```
23c570031 WIP 26.4: sound set rework, render pipelines, slots, misc; compile not verified
0ab5feab7 26.4: build setup (Minecraft 26.4, Fabric API 0.169.4, FCAP 26.4.4, integrations)
ac54c1503 p263 report
33ff45f4c Release prep 2.0.0+mc26.3: README and NOTICE for 26.3
f0efae85f 26.3: client smoke test passes (breaking effect and hit sound hooks moved to ClientLevel)
```

**Diff stat**

no changes

**Progress**

1/6, about 120 calls left

### Done

Step 1 (build setup, commit 0ab5feab7) and the first half of step 2 (main compile): sound-set rework, render pipelines, slot sections, accesswidener cleanup, misc API renames. Details in the section above.

### Left

Rest of step 2 (client registries, FCAP config API, screens, renderers, WorldRenderBridge, FluidCamoContent etc.: see "Left (known)" above), then steps 3-6. Next step: rerun compileJava and fix per file.

### State of the files

Branch p264-26.4, all work committed (WIP 23c570031 plus this report). Main sources do NOT compile yet. Vanilla 26.4 sources jar is in the worktree's .gradle/loom-cache (unzip -p).
