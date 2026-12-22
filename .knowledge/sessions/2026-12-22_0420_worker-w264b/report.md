# w264b: 26.4 port finish (branch w264b, from p264-26.4), done

- Commits: 383a985dc main compiles; e8488e723 gametest sources + beacon mixin target; 9b46f9ad1 gametest command args, server starts; 8c370cb9f server-safe target color table; 291addb70 client smoke fixes; 206392fa7 release prep (README/NOTICE 26.4).
- Gametests: `runGameTest` 756 run, required all passed, 27 optional failed (same as 26.3); quickTest line `GAMETEST PASS 729/756`.
- Client smoke: Indigo PASS (run/clienttest result.json, 167 s), Sodium 0.9.4+mc26.4 PASS (-Pcompat_runtime=sodium, 122 s).
- Release: mod_version 2.0.0+mc26.4, fabric.mod.json minecraft >=26.4 <26.5, LGPL-3.0-only, LICENSE/LICENSE.GPL/NOTICE.md in jar. Jar: build/libs/FramedBlocksFabric-2.0.0+mc26.4.jar (5.95 MB). javap -p: FramingSawMenu$ContainerRecipeInput is a RecipeInput only, FrameCrafterContainer a SimpleContainer only.
- Integrations (suggests): JEI 32.5.0.16, Jade 26.4.3, DiagBlocks 26.4.1, Searchables 1.0.1, AtlasViewer 19.0.0, Team Reborn Energy; tested in game only with Sodium (others compile only).
## Open points
- FramingSaw/PoweredFramingSaw: the custom tooltips (recipe, warning, status) are drawn from an extractRenderState override via the scaled mouse position; the hovered-slot item tooltip is now the vanilla SlotWidget one (loses the extra material line). Not checked visually.
- ServerConfig registered as ModConfig.Type.SYNCED (FCAP 26.4 has no SERVER); client harness sectionStatistics replaced by "n/a" in a log line; SawChecks reads tooltips via IFramingSawScreen.extractCustomTooltips (new public method).
- Target block / sign colors use a copy of vanilla BRIGHT_TEXT_COLORS (client-only class not loadable on server).
