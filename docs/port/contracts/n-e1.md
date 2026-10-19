# N-E1 contract: client wiring (Fabric 1.21.11)

Paths are relative to `src/main/java/io/github/xfacthd/framedblocks/` (`…/`). Nothing here was run in the client (the lead tests in game).
State: `compileJava` + `validateAccessWidener` green, no `TODO N-E1` left in `src/`. **No mixin was added**, no mixin config touched. Dedicated server check: see §5.

Fabric API sources read for this lane: `fabric-rendering-v1 16.2.10` (HUD registries, `SpecialGuiElementRegistry`), `fabric-networking-api-v1 5.1.6` (disconnect event), `fabric-loader 0.19.5` (entrypoint patch). Vanilla facts were read with `javap -p -c` on the Loom merged jar of this worktree.

## 1. What was done per TODO

| TODO | Result |
|---|---|
| `FBClient.java` init timing (`onInitClientRegistries`) | **Verified, hook unchanged.** fabric-loader's `EntrypointPatch` runs the client entrypoints from the `Minecraft` constructor directly after the run directory field was set, i.e. before `Options`, `GameRenderer`, the resource manager and the first reload exist. `ModelWrappingManager.fireRegistration()` at the end of `onInitializeClient()` is therefore before model loading. `FramedModelLoadingPlugin#ensureWrappersRegistered()` (first thing of every model reload and of the blockstate instantiation) remains a idempotent fallback. The call order inside the method is unchanged: `fireRegistration()` -> `FramedBlockDebugRenderer.init()` -> `BlockOutlineRenderer.init()` (reads the state mergers of the wrappers) -> `GhostBlockRenderer.init()` -> `BlockItemModelProviders.init()` -> `DynamicItemTintProviders.init()`. TODO replaced by a javadoc. Caveat (unchanged from N-B1): an add-on whose client entrypoint runs after FramedBlocks' and listens to `RegisterModelWrappersEvent` misses the event (NeoForge fired it after all mod constructors) |
| `BlockInteractOverlayLayer` HUD position | `HudElementRegistry.attachElementAfter(VanillaHudElements.PLAYER_LIST, …)` instead of `addLast`. Reason: Fabric renders the `addLast` root layer through `SubtitleOverlay#render`, and 1.21.11 `Gui#renderSubtitleOverlay` defers that call until after the screen when the open screen is an in-game-UI screen (chat): the overlay would have been drawn on top of the chat screen. The player list is the last element of the regular HUD pass (its call site in `Gui#render` is inside the `!hideGui` branch, which the layer checks as well), so the layer is above all vanilla HUD elements except the sound subtitles (bottom right corner, no overlap) and below every screen, same as NeoForge's `registerAboveAll()` |
| `BlockInteractOverlayWrapper` stack height | `Math.min(Gui#leftHeight, Gui#rightHeight)` replaced by `getStatusBarStackHeight(player)`: Fabric's `HudStatusBarHeightRegistry.getHeight(id)` returns 39 + everything below the element `id`, so left = `getHeight(ARMOR_BAR)` + 10 if `getArmorValue() > 0`, right = `getHeight(AIR_BAR)` + 10 if the air bubbles are shown (same condition as Fabric's own air provider: eye in water or air supply below max), result is the minimum of both. `getHeight(AIR_BAR)` already contains the mount health or food row. Falls back to 39 when the registry throws (`IllegalStateException`: not frozen / no camera player, `IllegalArgumentException`: a mod removed a vanilla bar). Status bars of other mods that are registered after the vanilla ones are not counted (their ids are unknown here). The unused `Gui` local was removed |
| `FramedChestRenderer` / `FramedSignRenderer` `getRenderBoundingBox` | **Accepted deviation, no mixin** (§2) |
| Picture-in-picture renderers | Registration matches the Fabric API (`SpecialGuiElementRegistry.register(Factory)` before the `GuiRenderer` exists, the three states are exact classes returned by `getRenderStateClass()`, which is the key Fabric uses for its per-frame renderer pool). **Bug found and fixed:** `SpinningItemPictureInPictureRenderer` read `Minecraft.getInstance().gameRenderer` in its constructor, but Fabric creates the renderers at the end of the `GameRenderer` constructor (`GameRendererMixin#guiRendererReady`), when `Minecraft#gameRenderer` is still null: NPE at client start. The submit node storage and the feature render dispatcher are now fetched in `renderToTexture` (same as vanilla's renderers fetch `getLighting()`). The state is submitted through `graphics.guiRenderState.submitPicturesInPictureState(…)` with `graphics.scissorStack.peek()` as in vanilla's `GuiGraphics#submitSignRenderState` etc.; those call sites (`FramedSignScreen`, `BlockPreviewTooltipComponent`, Jade `FramedBlockElement`) compile against the widened fields and were not changed. `BlockPictureInPictureRenderer` renders the parts one by one into the `BufferSource` with the layer of each part (`ModelHelper.getRenderType`), PiP's `prepare` ends the batch afterwards |
| Disconnect cleanup (not in the TODO list, found while checking step 5) | `ClientPlayConnectionEvents.DISCONNECT` is also fired from `Connection#channelInactive` on the netty thread, so the handler now hops with `client.execute(ClientEventHandler::onClientDisconnect)` (clears the saw recipe cache and the model caches on the client thread) |

## 2. Block entity bounding boxes (chest, sign): why no mixin

In 1.21.11 vanilla there is **no per-block-entity AABB culling** (NeoForge's `getRenderBoundingBox` patch is what made the enlarged box matter):

- `SectionCompiler#handleBlockEntity` (javap offset 14-27): a block entity with a renderer is added to `Results.blockEntities` of its chunk section unless `BlockEntityRenderer#shouldRenderOffScreen()` is true.
- `LevelRenderer#extractVisibleBlockEntities(Camera, float, LevelRenderState)` has no frustum parameter: it iterates the visible render sections (frustum + occlusion tested per 16x16x16 section) and calls `BlockEntityRenderDispatcher#tryExtractRenderState`, whose only check is `BlockEntityRenderer#shouldRender(be, camera)` = distance <= `getViewDistance()` (64). Block entities with `shouldRenderOffScreen() == true` are put into `ClientLevel#getGloballyRenderedBlockEntities` and rendered every frame without any culling (used by the vanilla beacon).

So the only things an override could do are "render always" (`shouldRenderOffScreen`, wrong: every framed sign in range would be extracted every frame, also behind the player) or nothing. The part of the chest lid / sign that sticks out of its block (lid up to y+1.5 and 0.25 beyond the block sides, standing sign above the block) is only lost when the block's own section is culled while a neighbouring section is visible, i.e. a sliver at a section boundary at the screen edge, which is the same behaviour as for every vanilla block entity (beds, banners, vanilla chest lids). A mixin would have to re-run the section visibility with an enlarged box inside `extractVisibleBlockEntities` (and would not apply with Sodium, which replaces that method). Therefore: **accepted deviation**. The two `getRenderBoundingBox(...)` methods stay in the renderers (without `@Override`, unused) so that diffs against upstream stay small and the NeoForge bounds are documented.

| Mixin | Target | Verification |
|---|---|---|
| none | - | - |

## 3. Wiring check of `FBClient#onInitializeClient` (platform-api init table steps 3-5)

| Item | State |
|---|---|
| Menu screens | `MenuScreens.register` x4 (storage, double chest, saw, powered saw). Registered at client init, after the menu types exist (main entrypoint runs first). OK |
| BE renderers | `BlockEntityRenderers.register` x5. OK |
| Block colours | `ColorProviderRegistry.BLOCK.register(provider, blocks…)` for default / flower pot / target colour. OK |
| Particle providers | `ParticleFactoryRegistry.register(type, provider)` x2 (plain providers, NeoForge `registerSpecial`; no `particles/*.json` needed). OK |
| Sprite sources | `AtlasSourceRegistry.register(Utils.id(…), CODEC)`; `assets/minecraft/atlases/blocks.json` uses the types `framedblocks_fabric:anim_splitter`/`area_mask`. OK |
| Tooltip components | `TooltipComponentCallback.EVENT`, `BlockPreviewTooltipComponent` implements both `TooltipComponent` and `ClientTooltipComponent`. OK |
| PiP renderers | see §1 (one bug fixed) |
| Client block effects | unchanged (N-E2) |
| Key mappings | `KeyMapping.Category.register(framedblocks_fabric:main)` + `KeyBindingHelper.registerKeyBinding` x2 in `KeyMappings.register()`; lang keys `key.category.framedblocks_fabric.main`, `framedblocks_fabric.key.update_cull`/`wipe_cache` exist. OK |
| HUD layer + reload listener | see §1; the reload listener goes through `ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloader` (unchanged). OK |
| Render pipelines | `FramedRenderPipelines.register()` -> `RenderPipelines.register(…)` at init, before the first reload precompiles the pipelines. OK |
| Ticks | `START_CLIENT_TICK` = NeoForge `ClientTickEvent.Pre` -> `KeyMappings.onClientTick`, `END_CLIENT_TICK` = `ClientTickEvent.Post` -> `ClientTaskQueue.onClientTick`. OK (both verified against the upstream listeners) |
| Disconnect | see §1 |
| Item model types | untouched, in `RenderingSetup.initItemModels()` (N-B2) |

## 4. Manual test checklist (client, nothing of this was run)

1. **Start**: client reaches the title screen without an NPE in `SpinningItemPictureInPictureRenderer` (constructor ran during `GameRenderer` construction), no "ModelWrappingHandler registration is locked" error, log shows the wrapper registration before the first model reload.
2. **HUD overlay position**: look at a framed block while holding a hammer/screwdriver/blueprint etc. so that an overlay is active. Icon right of the crosshair, detailed text above the hotbar (config mode `DETAILED_ALWAYS`, or sneak with `DETAILED_TOGGLE`). Chat screen open (`T`): overlay is *below* the chat window, not over it. Tab list held: overlay above or equal to the list, no flicker. F1 (hide GUI) hides it. Sound subtitles enabled: no overlap.
3. **Status bar heights**: the detailed text is hidden when it would overlap the bars (`y + height > maxY - 10`). Compare with and without armor (armor row +10 on the left), full health vs. two rows of hearts / absorption, underwater (air bubbles +10 on the right), while riding a horse (mount health replaces food), with low `screenHeight` (GUI scale 4, small window) where the box does not fit. Nothing should throw, the text should never cover the bars.
4. **Chest / sign culling**: open a framed chest next to a chunk section boundary (y = 15 / 16 mod 16 and x/z = 0/15) and rotate the camera so that the block is at the very edge of the screen: lid should stay visible until the block's section leaves the view. Same for standing and hanging signs at the screen edge. Accepted deviation: a thin sliver of the lid may pop at a section boundary.
5. **PiP renderers in GUIs**: (a) sign edit screen shows the rotated framed sign model, (b) the block preview tooltip of the framing saw result slots spins (hover a recipe result of a block with block light) and keeps spinning with several tooltips in a frame, (c) Jade tooltip shows the framed block (needs Jade, N-K). With several PiP elements on screen at once (Fabric renderer pool) none flickers or shows the wrong model. Resize the window / change GUI scale: no stale textures.
6. **Key mappings**: controls screen lists the category "FramedBlocks" with "Update culling cache" (F9) and "Clear model cache" (unbound); F9 on a framed block shows the action bar message, "Clear model cache" shows "Model cache cleared"; both ignored with a screen open. Rebinding survives a restart.
7. **Disconnect cleanup**: join a world, open the framing saw (recipe cache filled), leave via the pause menu (singleplayer and a LAN/dedicated server) and also kick yourself / stop the server: no exception in the log, the next join rebuilds the recipe cache and the models without stale camo/geometry caches.
8. **Screens/renderers/colours**: storage, double chest, framing saw and powered framing saw open; framed grass / leaves camo tint, flower pot and target tint, framed tank and item frame render, framed sign text renders.

## 5. Verification record

- `./gradlew compileJava validateAccessWidener --offline`: BUILD SUCCESSFUL.
- Dedicated server (`run/eula.txt` `eula=true`, port 25661, offline mode): `./gradlew runServer --offline` reached `Done (4.278s)!` with 44 mods, no error or exception in `run/logs/latest.log` (only the offline-mode warnings and the missing Mod Menu recommendation), and stopped cleanly on `stop` (`BUILD SUCCESSFUL`). No client-only class was loaded on the server, in particular nothing from this lane (all touched files are under `client/`).
