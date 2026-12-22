# Lead #7: missing blocks and remaining releases

## Uploaded as 2.0.0 (CurseForge 1744977, tags pushed, 2026-12-22)
1.19.2 10515994, 1.19.3 10515597, 1.19.4 10515088, 1.20.1 10513950, 1.20.2 10514132, 1.20.4 10514257,
1.21.4 10516497, 1.21.5 10516498, 1.21.8 10516500, 1.21.10 10513900, 1.21.11 10513901, 26.3 10516501,
26.4 10516502 (tagged 26.4 and 26.4.1). With 1.20.6, 1.21.1, 1.21.3, 26.1, 26.2: 18 files.

## Blocks
Fewer types where Minecraft lacks them: 1.19.2 (no hanging signs, chiseled bookshelf), 1.21.5 and 1.21.8 (no copper torches, lantern).

## Checks
Each release commit passed assemble and quickTest (gametests, client smoke test). Workers also ran Sodium; the lead reran Indigo only.
Reusing one worktree for tests of several versions fails the client test on a stale config ("Correcting" warning).

## Manual test checklist
- New tank and hopper, stacked corner slope edge (1.19.x, 1.20.x): place, fill, break, reload.
- 26.4 framing saw tooltips; 26.4.1 (tagged, not run).
- Integrations in game (mostly compile only on 1.21.x and 26.x).
- 1.20.x old worlds: vertical stairs top_corner/bottom_corner.

## Open
- Listing text, README versions table (plan REL).
- Temp worktrees F:/wt/gate and F:/wt/gate-<version> are left on disk.
- fervent-newton worktree (mc/1.20.4) holds an uncommitted build.gradle edit; that local branch is behind origin.
