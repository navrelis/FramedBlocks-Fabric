# s1201: finish 1.21.1 types and fixes on 1.20.1

## Result
BlockType 264 of 267 (was 237). mod_version 1.1.6+mc1.20.1, jar range stays "1.20.1".

## Missing 1.21.1 types (3)
- FRAMED_TANK: needs a port of the fluid storage (block entity, item fluid storage, renderer, item model) from the 1.21.1 component/transfer code to 1.20.1.
- FRAMED_HOPPER: needs block entity, menu use, hopper mixin and geometry ported.
- FRAMED_STACKED_CORNER_SLOPE_EDGE: needs vertical stairs StairsType TOP/BOTTOM_FWD/CCW/BOTH, 1.20.1 only has TOP/BOTTOM_CORNER.

## Evidence (at the last code commit)
- assemble + quickTest (Indigo): exit 0, GAMETEST PASS 961/987, CLIENT PASS.
- quickTest sodium: GAMETEST PASS 961/961, CLIENT PASS (before the Framing Saw fix commit, not rerun after it).
- runServer: "Done" on a fresh world, again with the configs from that start (before the saw fix commit).
- Skip predicate generator: rerun gives zero diff.

## Open points
- No new gametests written; existing all-type tests cover the new types. 1.21.1 LayeredCube tests not ported.
- Fixes 1.1.1-1.1.6: ported the two 1.1.3 saw crashes now (no regression test). Layered cube fixes came with the ported classes.
  1.1.5 (issue 5) does not apply (no RecipeInput). 1.1.4 and 1.1.6: notes/icon only. 1.1.1/1.1.2 and upstream fixes: not re-checked one by one.
- Ray based new double blocks (stacked, sliced/sloped stairs): no player at hit time, the hit ray runs along the face normal. Not checked in game.
- New shapes not looked at in game; lantern, chain, lightning rod, layered cube interaction code was converted by hand.
- Layered cube loot rewritten with set_count conditions; dropping camos of the new multi camo items (lantern, chain) has no hover text.
- Likely old bug: runServer crashed once with a client toml dated Dec 14 ("Cannot load class HudRenderCallback", nested enum BlockInteractOverlay.Mode in ClientConfig). Fresh configs start fine.
- Test changes: TestUtils picks another hit for ray based double blocks; light/beacon exclusions as on 1.21.1; self test honours noSelfTest.

No background tasks running.
