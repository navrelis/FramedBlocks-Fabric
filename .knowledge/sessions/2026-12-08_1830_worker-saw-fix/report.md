# saw-fix report
Task: issue 5 Framing Saw crash (AbstractMethodError RecipeInput.getItem).
Changed: src/main/java/xfacthd/framedblocks/common/menu/FramingSawMenu.java (+17/-7)
- FrameCrafterContainer now only `extends SimpleContainer` (RecipeInput + size() removed).
- New `private record ContainerRecipeInput(Container) implements RecipeInput`; field `protected final RecipeInput recipeInput` used in matchWithResult, makeCraftingCalculation, assemble, getRecipeInput, ResultSlot.onTake. Slots/clearContainer stay on inputContainer.
- PoweredFramingSawMenu untouched (own RecipeInputItemStackHandler, compiles).
Evidence:
- `./gradlew --no-daemon build`: BUILD SUCCESSFUL; "All 1002 required tests passed", 27 optional failures.
- javap on remapped jar: `FramingSawMenu$ContainerRecipeInput ... implements net.minecraft.class_9695 { class_1799 method_59984(int); int method_59983(); }`; `FrameCrafterContainer extends class_1277` (no class_9695).
Step 4 suspects (vanilla class + vanilla interface with same-name inherited method): none found. Checked implements-lists in src/main/java: FramedHopperBlockEntity (extends FramedBlockEntity implements Hopper, MenuProvider; own base class, not vanilla Container impl) and FramedStorageBlockEntity (MenuProvider, Nameable, Clearable) - no inherited-method satisfaction. RecipeInputItemStackHandler (capability/RecipeInputItemStackHandler.java:7) extends mod's ItemStackHandler and defines getItem/size itself: safe. Not runtime-tested in game (shift-click not exercised).
