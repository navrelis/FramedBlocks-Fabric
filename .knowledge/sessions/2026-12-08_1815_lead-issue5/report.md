# Lead report: issue #5 (Framing Saw crash), release 1.1.5+mc1.21.1

- Issue #5 vetted: plain crash report, no links or attachments, nothing malicious. Real bug, reproduced from the 1.1.4 jar with javap.
- Cause: `FramingSawMenu.FrameCrafterContainer extends SimpleContainer implements RecipeInput`. In mojmap `Container.getItem` and `RecipeInput.getItem` share a name; after remapping the class had `method_5438` only, not `method_59984`, giving an AbstractMethodError on any input slot change.
- Fix (worker saw-fix, Sonnet, commit 2d001e1a0): new `ContainerRecipeInput` record wraps the container and is passed to recipes; the container no longer implements RecipeInput. Only mc/1.21.1 had this shape; no other suspects in `src/main/java`.
- Version 1.1.5+mc1.21.1 (fd7ec97ff): gradle.properties, README, CurseForge template, listing description and metadata.
- Checks: full `build` on the merged branch passed (exit 0); javap on the 1.1.5 jar shows `ContainerRecipeInput implements class_9695` with `method_59984(int)`. Not tested in game.
- Released: CurseForge file 10141100 (game version 1.21.1 only, display name = file name). Pushed mc/1.21.1. Issue #5 closed with a comment.
- Manual check: in a production client, shift-click and drag items into the Framing Saw input and additive slots and craft a shape.
