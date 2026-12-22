# Task: finish 1.19.2 port (IN PROGRESS, waiting for 1.19.3 with 267 blocks)
- Changed: ClientTestHarness.java (removed guessed Fabric creative-tab paging; compileGametestJava had 4 errors there).
- Running: compileGametestJava + runGameTest in background (result not yet checked, unverified).
- Open: 1.19.3 not ready (three-missing-blocks worker still working); merge it into 1.19.2 later. Then runServer, quickTest, jar check on 1.19/1.19.1.
- Gametest structures converted to snbt under data/framedblocks_fabric/gametest/structures (1.19.2 Fabric gametest API needs them); runGameTest rerun in background, result not yet checked (unverified).
