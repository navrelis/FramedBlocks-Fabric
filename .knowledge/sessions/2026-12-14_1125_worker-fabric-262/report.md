# fabric-262: 26.1 common half (branch claude/elated-lehmann-4fffc0)

## Done
- Setup (AW, injected interfaces, mixin configs, 1.1.6+mc26.1): 89046f084; GUI AW entries: 8ce59e590.
- Common half compiles: 0d67f5d43; client merged (bc2601031, 1f5414807) with Diagonal Blocks tints.
- `compileJava` green; dedicated server `Done (6.785s)`, 0 ERROR lines: d255d2c75.

## Changed
Common renames/imports, DiagonalBlocksCompat, rail constructors, common mixin targets, `mixinextras` min version in
framedblocks_fabric.mixins.json, gametest sources outside `clienttest`.

## Open points
- `clienttest` sources do not compile (about 50 javac lines); runClientTest not run (fabric-264).
- Stale client mixin targets (checker `node F:/wt/f262-mx.js`): MixinClientPacketListenerSync `method_38542`,
  AccessorWrapperBlockStateModel (class missing), MixinIndigoBlockRenderInfo (AltModelBlockRendererImpl missing in merged jar,
  probably a checker miss: it is a Fabric class), MixinLevelRendererParticlePass `method_62213`,
  light/client/MixinLevelRendererLight `getLightColor`. Sodium/Starlight "class missing" is expected.
- Gametests not run. Diagonal Blocks integration compiles, not run.
- Data maps: kept our reload on every DataMapsUpdatedEvent, upstream's DefaultDataComponentsBoundEvent hook not ported.
- Mixin behaviour changes (chorus, rails, minecart, light) are only proven to apply, not tested in game.
