# fabric-1214 (branch mc/1.21.4)

## Done
- Step 1 build setup, step 2 main + gametest sources compile (`compileJava`, `compileGametestJava` exit 0). Both committed. Nothing has run successfully.
- Item code: `client/itemmodel/*` (block and tank item models), banner/tank special renderers, blueprint property. Camo tint is baked into the emitted quads (`ItemPassModel`), no item tint sources, no mixin. Framed sign op-only data now via `MixinBlockEntityType`.

## Blocked on step 3 and the runs
- `runGameTest` fails: mixins MixinLivingEntity, MixinWitherBoss, MixinBoat, MixinAbstractMinecart, MixinEnderDragon do not apply, then "Item id not set". These look like 1.21.3 port issues (fabric-1213b); mc/1.21.3 has no new commits yet.

## Left
- After merging mc/1.21.3: temporary dump in `FramedBlocksTestMod` at SERVER_STARTED (all framedblocks items: id + `model`, or `block`/`double` when the block has `getItemModelSource() != null`, double = `getBlockType().isDoubleBlock()`), then `node gen-items.js <dump>` (in this folder). Remove `overrides` from framed_blueprint item model.
- Steps 4-6.

## Unverified
- All 1.21.4 client code at runtime. `MixinBakedModelSodiumCapture` assumes Sodium 0.6.13 still merges `emitBlockQuads` into BakedModel.
