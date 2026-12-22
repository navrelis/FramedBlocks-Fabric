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
