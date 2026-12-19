# f1204: finish the 1.20.4 port (branch claude/elegant-fermi-efc38b, from mc/1.20.4)
Changed: src/main/resources/fabric.mod.json, `minecraft` ">=1.20.3 <=1.20.4" -> "1.20.4". The previous worker's code needed no fixes.
Why narrowed: bundled forgeconfigapiport 20.4.3 declares `minecraft 1.20.4`; Modrinth and Fuzs maven have no 1.20.3 build. Production server 1.20.3 refused the jar: "requires version 1.20.4 of 'Minecraft'".
Evidence:
- `assemble compileGametestJava`: exit 0.
- `runGameTest`: "All 823 required tests passed", 26 optional failed (same counts as 1.20.1/1.20.2).
- `runServer` (dev): "Done (20.875s)!", stopped with `stop`.
- `runClientTest` Indigo: PASS. With sodium 0.5.8 + indium 1.0.31: PASS. No ERROR lines; master volume 0.
- After the range change: `assemble` run again; release jar on a production 1.20.4 server: "Done (17.629s)!", no ERROR lines.
Open points:
- Group 1.20.3 to 1.20.4 is not covered: 1.20.3 is dropped unless a Forge Config API Port for it appears.
- `fabric-api` minimum left at >=0.91.1.
- eula=true and server-port written into the ignored run/ and scratchpad server dirs for the server checks.
Background tasks: none running; no client java process from this worktree.

## Pause (lead request)
State: done, port gate passed. Not verified: nothing left in the task. Next step: merge into mc/1.20.4.
