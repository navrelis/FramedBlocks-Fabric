# fabric-1204: 1.20.3/1.20.4 port (branch mc/1.20.4), IN PROGRESS
Done: step 1/5, build setup (commit "Build setup for Minecraft 1.20.3/1.20.4": gradle.properties, build.gradle, fabric.mod.json).
Running: background task bku6eqi70, first `compileJava` (log /tmp/c1.log), result not seen yet; build setup is therefore UNVERIFIED.
Findings:
- Diagonal Fences/Windows: use the integration from mc/1.20.6 (same diagonalblocks 20.4.4, on Fuzs maven), not the 1.20.1 one. Dependency added, code not yet.
- Supplementaries: no 1.20.4 Fabric build on Modrinth, stays dropped.
- fabric-api minimum set to >=0.91.1 for 1.20.3, unverified until step 5.
Left: steps 2-5.
