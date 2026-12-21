# t1201: tank, hopper, stacked corner slope edge on 1.20.1 (stopped at the context limit)

## Done
- 2ea1097f7 FRAMED_STACKED_CORNER_SLOPE_EDGE (block, registration, preds, resources). It needed the 7 vertical stairs types of 1.21.1
  (StairsType, FramedVerticalStairsBlock/Model, conn/face preds, shapes, upstream 12cf36b91; old serialized names top_corner/bottom_corner are now top_both/bottom_both).
  compileJava green; skippreds-codegen rerun: zero diff. NOT run: gametests, quickTest, in game check.
- WIP commit (does NOT compile): FRAMED_TANK. Added block, block entity, TankFluidHandler (fluid in BlockEntityTag.fluid of the item,
  loot table uses copy_nbt), TankItemFluidStorage, TransferSetup, renderer, item renderer, item model wrapper, lang, loot, recipes, blockstate/models.

## Left (tank)
- FramedTankBlockEntity: FluidStorageUtil import is wrong for fabric 0.92.12 (find the class: it is not in transfer.v1.fluid.base).
- TankItemRenderer: ItemRenderer.renderModelLists is private on 1.20.1 (use an accessor mixin or render quads by hand).
- Gametests (port TransferTests tank cases from mc/1.21.1, plus save/load and break/place round trip), quickTest Indigo+sodium, check render.
## Left (all)
- FRAMED_HOPPER (not started): FramedHopperBlock/BlockEntity/Geometry, HopperConnectionPredicate, HopperSkipPredicate (handwritten), MixinHopperBlockEntity, registration, resources.
- Step 2 gate, step 3 release prep (2.0.0+mc1.20.1, licenses, changelog), step 5 for 1.20.2 and 1.20.4.

## Stopped at the limit (2026-12-21T23:35:17.316Z)

Reason: early | branch claude/happy-bartik-fcbdbb | context 277,516 tokens

**Git status**

clean

**Last commits**

```
8b447fe0b WIP Framed Tank on 1.20.1 (does not compile yet: FluidStorageUtil import, private renderModelLists)
2ea1097f7 Add Framed Stacked Corner Slope Edge (with the 7 vertical stairs types of 1.21.1, upstream 12cf36b91)
e39fd26ec s1201 report: stopped at the context limit
5e385fbd1 s1201 report
c759259ae Fix two Framing Saw crashes from 1.21.1 (stale powered saw tooltip status, recipe cache before onLoad)
```

**Diff stat**

no changes

**Progress**

1/12, about 60 calls left

### Done
Stacked Corner Slope Edge in 2ea1097f7 (compiles, codegen zero diff, tests not run). Tank is in 8b447fe0b as WIP and does not compile.

### Left
Fix the two Tank compile errors, hopper (not started), gametests, quickTest Indigo and sodium, release prep for 1.20.1, then 1.20.2 and 1.20.4. Details are in the first part of this report.

### State of the files
Everything is committed on claude/happy-bartik-fcbdbb. Last commit 8b447fe0b fails compileJava (FluidStorageUtil import, private ItemRenderer.renderModelLists).
