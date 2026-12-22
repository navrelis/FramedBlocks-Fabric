# w119: TANK, HOPPER, STACKED_CORNER_SLOPE_EDGE on 1.19.4 / 1.19.3
- 1.19.4: branch claude/ecstatic-lumiere-90ab73, head 4fe5e1d37, jar build/libs/FramedBlocksFabric-2.0.0+mc1.19.4.jar. Indigo quickTest GAMETEST 975/1001 PASS, sodium 975/975 PASS, CLIENT PASS. Jar has LICENSE, LICENSE.GPL, NOTICE.md; javap of tank/hopper shows no mixed-interface problem.
- 1.19.3: branch claude/ecstatic-lumiere-90ab73-1193 from mc/1.19.3, jar build/libs/FramedBlocksFabric-2.0.0+mc1.19.3.jar (in the same worktree). Indigo 975/975 PASS, sodium 975/975 PASS, CLIENT PASS.
- Adaptations: 1.19.4 LootContext.Builder/MaterialColor; 1.19.3 ItemTransforms.TransformType, no Container.stillValidBlockEntity, no Storage.nonEmptyIterator, no StorageUtil.simulateInsert (test helper); helper.assertFalse -> assertTrue(!x).
- Open: README still says 1.20.1 (as on the 1.20.x branches); worktree is on the -1193 branch now.
