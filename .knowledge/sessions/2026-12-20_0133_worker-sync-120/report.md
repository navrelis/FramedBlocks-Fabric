# sync-120: 1.20.1 block set into 1.20.2 and 1.20.4 (IN PROGRESS)
- Merged 5e385fbd1 into claude/ecstatic-wing-b2e5df (from mc/1.20.2); one conflict, gradle.properties mod_version, kept 1.1.6+mc1.20.2.
- Running: first `assemble` for 1.20.2 (background task bkqnvp1ut). Result unverified.
- Left: adapt to 1.20.2, gate (server "Done" twice), sync/1.20.4 from mc/1.20.4 (f95be3533), gate.
- Missing types carried from 1.20.1: FRAMED_TANK, FRAMED_HOPPER, FRAMED_STACKED_CORNER_SLOPE_EDGE.
- Update: 1.20.2 `assemble` exit 0 with no source adaptation; skip predicate codegen rerun has zero content diff (only LF endings, restored).
- Gate running (background task bxxni5cl5: quickTest Indigo and Sodium, server twice). Results unverified.
- 1.20.2 gate passed (code commit be70df554): quickTest Indigo and Sodium "GAMETEST PASS 961/961, CLIENT PASS", server "Done" fresh (12.1s) and again with those configs (3.5s), codegen zero content diff. BlockType, FBContent, src/generated identical to 5e385fbd1.
- 1.20.4: sync/1.20.4 from f95be3533, merged 7eee17c21 without conflicts, `assemble` exit 0. Gate running (task bn1mn02q6), unverified.
