# fabric-12110: steps 1-4 (MC 1.21.10 port, before the merge of mc/1.21.11)
- Commit e1d801f13: build setup, sources ported (ResourceLocation, Util, RenderType, int[] BakedQuad vertices in BakedQuadHelper, no PartCache, Fabric renderer 7.2.3).
- Evidence: `fb-gradle.sh compileJava -q` exit 0; `runServer` "Done (2.270s)!", 0 ERROR lines; server process stopped.
- Versions: fapi 0.138.4+1.21.10, fcap 21.10.1, Parchment 2025.10.12, JEI 26.3.0.31, Jade 20.1.0, Sodium 0.7.3, DiagBlocks 21.10.0, Searchables 1.0.2, AtlasViewer 14.0.2, AdditionalPlacements 3.0.1.1; jspecify 1.0.0 added as compileOnly.
- Already set: mod_version 1.1.6+mc1.21.10, fabric.mod.json ">=1.21.9 <=1.21.10".
## Open / unverified
- Gametest source set not compiled; client never started (client mixins, ghost renderer samplers, outline line width, tank item, fluid model unverified).
- mezz_config_version 0.6.6 not checked for 1.21.10 (compat_runtime only; the JEI 26.3.0.31 pom does not list it).
- compat_runtime integrations only compiled against, not run.
- Comments in gradle.properties may still name 1.21.11-era details.
- run/server.properties (untracked) uses port 25610.

# fabric-12110: 1.21.8 port (branch fabric-1218, from mc/1.21.8)
- Step 1 done: 801a84280 build setup (fapi 0.136.1+1.21.8, fcap 21.8.2, Parchment 2025.09.14, JEI 24.2.0.6 Fabric exists on the maven, Jade 19.3.2, DiagBlocks 21.8.1, AtlasViewer 13.0.1, AP 3Z0vcjeE, range >=1.21.6 <=1.21.8). compileJava resolves all deps; 273 errors left.
- Stopped before step 2 (context); steps 2-4 open. Working tree clean.
## Recipe for step 2/3 (tried, then reset)
1. `git diff --binary c54f072f4 339ee2bac~1 -- src/main/java > p` (c54f072f4 = upstream 1.21.10, matches our names), then `git -c core.autocrlf=false apply --3way p`.
2. apply is atomic: collect the `error:` paths (files we don't have: outline renderers and others), add each as `:(exclude)path` to the diff, apply again.
3. Result: 30 clean, 12 added, 5 deleted, 83 conflicted; 71 conflict hunks are imports only, 115 real hunks in 58 files.
- Helpers in this folder: javac-errors.js <compile log> (German javac output -> one line per file), hunks.js (conflict hunk parser).
- Likely from the 1.21.10 work to keep or revisit: BakedQuadHelper int[] layout, FluidModel without PartCache, AccessWidener ModelBakerImpl.
