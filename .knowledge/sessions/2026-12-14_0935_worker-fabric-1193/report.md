# Task: Fabric port for 1.19.3 (mc/1.19.3) - in progress
- Done: build setup retargeted to 1.19.3 (gradle.properties, build.gradle, fabric.mod.json, pack_format 12). Unverified: first compileJava still running (background task bsepads78).
- Dropped: Supplementaries integration (no Fabric build for 1.19.3), SupplementariesCompat stays inactive.
- Open: compile main and gametest, merge 2bb04fbb0, resources, server, quickTest (Indigo, Sodium), missing-block list.
