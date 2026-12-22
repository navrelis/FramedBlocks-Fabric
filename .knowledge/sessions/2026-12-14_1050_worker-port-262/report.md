# port-262: 26.2 common + client main (branch port/26.2, from fe0c1ade4)

## Done
- Build setup 26.2 (all coordinates HTTP 200 in their Mavens); 1.1.6+mc26.2, range >=26.2 <26.3. The repo has no pack.mcmeta.
- `compileJava`, `assemble`, `validateAccessWidener`: BUILD SUCCESSFUL. Dedicated server `Done (1.900s)`; its 2 ERROR lines are environment (Perflib counters, missing server.properties). Last commit 92ee4f0d1.

## Changed
- Outline + collapsible indicator: submit-based drawing, new platform/client/SubmitPhases; END_MAIN workaround removed.
- Placement preview: vanilla submitCustomGeometry; GhostBlockRenderConfig, MixinLevelRendererParticlePass, AfterParticles removed.
- Emissive camos: MixinLightCoordsUtil (the state predicate has no level any more). Bouncy cube: bounceRestitution(1.0F).
- Holder is sealed: AW `extendable class net/minecraft/core/Holder` keeps DeferredHolder.
- RuntimeMaterialBaker, PiP renderers, sign screen, MixinLevelExtractor, FireBlock infiniburn target, renames, AW descriptors.

## Open points
- Not run: compileGametestJava, gametests, any client. clienttest sources waits for the green 26.1 hash.
- Untested in game: outlines, indicator, placement preview, emissive camos, GUI block previews, signs, debug renderers.
- Stale client mixin targets inherited from 26.1 (fabric-264): MixinClientPacketListenerSync method_38542, AccessorWrapperBlockStateModel.
- Upstream's new camo-dependent bounciness (getCamoBounceRestitution) not ported: new feature.
- Mixin target checker for 26.2: copy of F:/wt/f262-mx.js with the 26.2 jar path; misses generic static methods (Leashable.angularFriction is fine).
- No background tasks running.
