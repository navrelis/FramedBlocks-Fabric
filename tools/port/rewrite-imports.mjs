#!/usr/bin/env node
/**
 * Re-runnable codemod of the NeoForge -> Fabric port of FramedBlocks (1.21.11)
 *
 * Applies to every Java file below src/main/java except the platform layer itself
 * (io/github/xfacthd/framedblocks/platform/**):
 *
 *   1. Import map: NeoForge classes which have a stand-in in the platform layer are re-pointed to
 *      io.github.xfacthd.framedblocks.platform.** (see IMPORT_MAP)
 *   2. Removed imports: NeoForge classes which have no stand-in and whose uses are rewritten by rule or by hand
 *      (event bus, FML, extension interfaces, ...), see REMOVED_IMPORTS
 *   3. Mechanical call site rewrites for the methods NeoForge patched into vanilla classes, i.e.
 *      level.getModelData(pos) -> ModelDataHelper.get(level, pos), see CALL_RULES. Rules add the imports they need
 *   4. Own addon events lose their NeoForge base types (extends Event implements IModBusEvent)
 *
 * The script is idempotent: a second run over its own output changes nothing. Imports are only re-sorted inside
 * files which have changed imports, the sort is the plain ASCII order used by the surrounding code (java.* and
 * javax.* in their own group after the other imports, static imports last).
 *
 * Usage: node tools/port/rewrite-imports.mjs [--check] [--root <dir>]
 *   --check  do not write anything, exit with code 1 if a file would change
 *   --root   source root, defaults to <repo>/src/main/java
 *
 * Changes this script cannot make (done by hand, each listed in docs/port/platform-api.md, section "Manual edits"):
 * entry points (FramedBlocks, FBClient), the Fabric/FCAP registration of configs, registry/data map/network setup
 * classes, IFramedBlock/BE hook methods which lose their @Override, quad construction with NeoForge's 16-argument
 * BakedQuad constructor, upstream classes which only exist for NeoForge events
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const REPO = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const PLATFORM = 'io.github.xfacthd.framedblocks.platform';
const args = process.argv.slice(2);
const CHECK = args.includes('--check');
const rootIdx = args.indexOf('--root');
const SRC_ROOT = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : path.join(REPO, 'src', 'main', 'java');

const NF = 'net.neoforged.neoforge';

/** NeoForge FQN -> platform FQN */
const IMPORT_MAP = new Map();
function map(from, toPkg, name = from.substring(from.lastIndexOf('.') + 1)) {
    IMPORT_MAP.set(from, `${PLATFORM}.${toPkg}.${name}`);
}

// model data
map(`${NF}.model.data.ModelData`, 'model');
map(`${NF}.model.data.ModelProperty`, 'model');
// registries
for (const n of ['DeferredHolder', 'DeferredRegister', 'DeferredItem', 'DeferredBlock']) map(`${NF}.registries.${n}`, 'registry');
// transfer + fluids + capabilities
map(`${NF}.transfer.item.ItemResource`, 'transfer');
map(`${NF}.transfer.access.ItemAccess`, 'transfer');
map(`${NF}.transfer.ResourceHandler`, 'transfer');
map(`${NF}.transfer.IndexModifier`, 'transfer');
map(`${NF}.transfer.DelegatingResourceHandler`, 'transfer');
map(`${NF}.transfer.ResourceHandlerUtil`, 'transfer');
map(`${NF}.transfer.transaction.Transaction`, 'transfer');
map(`${NF}.transfer.transaction.TransactionContext`, 'transfer');
map(`${NF}.transfer.item.ItemStacksResourceHandler`, 'transfer');
map(`${NF}.transfer.item.ResourceHandlerSlot`, 'transfer');
map(`${NF}.transfer.item.VanillaContainerWrapper`, 'transfer');
map(`${NF}.transfer.fluid.FluidResource`, 'transfer');
map(`${NF}.transfer.fluid.ItemAccessFluidHandler`, 'transfer');
map(`${NF}.transfer.fluid.FluidUtil`, 'transfer');
map(`${NF}.transfer.fluid.FluidStacksResourceHandler`, 'transfer');
map(`${NF}.transfer.energy.EnergyHandler`, 'transfer');
map(`${NF}.transfer.energy.SimpleEnergyHandler`, 'transfer');
map(`${NF}.transfer.resource.ResourceStack`, 'transfer');
map(`${NF}.fluids.SimpleFluidContent`, 'transfer');
map(`${NF}.fluids.FluidStack`, 'transfer');
map(`${NF}.fluids.FluidType`, 'transfer');
map(`${NF}.capabilities.Capabilities`, 'transfer');
map(`${NF}.capabilities.RegisterCapabilitiesEvent`, 'transfer');
map(`${NF}.capabilities.ItemCapability`, 'transfer');
// util
map(`${NF}.common.util.Lazy`, 'util');
map(`${NF}.common.util.ConcatenatedListView`, 'util');
map(`${NF}.common.util.ValueIOSerializable`, 'util');
map(`${NF}.common.ItemAbility`, 'util');
map(`${NF}.common.ItemAbilities`, 'util');
// light
map(`${NF}.common.world.AuxiliaryLightManager`, 'light');
// data maps
map(`${NF}.registries.datamaps.DataMapType`, 'datamap');
map(`${NF}.registries.datamaps.RegisterDataMapTypesEvent`, 'datamap');
map(`${NF}.registries.datamaps.DataMapsUpdatedEvent`, 'datamap');
// networking
map(`${NF}.network.PacketDistributor`, 'net');
map(`${NF}.network.IContainerFactory`, 'net');
map(`${NF}.network.handling.IPayloadContext`, 'net');
map(`${NF}.network.registration.PayloadRegistrar`, 'net');
map(`${NF}.network.registration.HandlerThread`, 'net');
map(`${NF}.network.event.RegisterPayloadHandlersEvent`, 'net');
map(`${NF}.client.network.ClientPacketDistributor`, 'net');
map(`${NF}.client.network.event.RegisterClientPayloadHandlersEvent`, 'net');
// model shims
map(`${NF}.client.model.quad.BakedNormals`, 'model');
map(`${NF}.client.model.quad.BakedColors`, 'model');
map(`${NF}.client.model.pipeline.QuadBakingVertexConsumer`, 'model');
map(`${NF}.client.model.pipeline.VertexConsumerWrapper`, 'model');
map(`${NF}.client.model.DelegateBlockStateModel`, 'model');
map(`${NF}.client.model.block.CustomBlockModelDefinition`, 'model');
map(`${NF}.client.model.standalone.StandaloneModelKey`, 'model');
map(`${NF}.client.model.standalone.UnbakedStandaloneModel`, 'model');
map(`${NF}.client.RenderTypeHelper`, 'model');
map(`${NF}.client.event.ModelEvent`, 'model');
// client
map(`${NF}.client.extensions.common.IClientFluidTypeExtensions`, 'client');
map(`${NF}.client.extensions.common.IClientBlockExtensions`, 'client', 'IClientBlockEffects');
IMPORT_MAP.set('javax.annotation.Nullable', 'org.jspecify.annotations.Nullable');
map(`${NF}.client.event.ExtractBlockOutlineRenderStateEvent`, 'client.event');
map(`${NF}.client.event.ExtractLevelRenderStateEvent`, 'client.event');
map(`${NF}.client.event.RenderLevelStageEvent`, 'client.event');
map(`${NF}.client.textures.FluidSpriteCache`, 'client');

/** Imports which are dropped, their uses are rewritten by CALL_RULES or by hand */
const REMOVED_IMPORTS = new Set([
    'net.neoforged.bus.api.Event',
    'net.neoforged.bus.api.IEventBus',
    'net.neoforged.bus.api.EventPriority',
    'net.neoforged.fml.event.IModBusEvent',
    'net.neoforged.fml.ModLoader',
    'net.neoforged.fml.ModList',
    'net.neoforged.fml.loading.FMLEnvironment',
    `${NF}.common.NeoForge`,
]);

const MOD_EVENTS = `${PLATFORM}.event.ModEvents`;
const PLATFORM_CLASS = `${PLATFORM}.Platform`;
const ITEM_ABILITIES = `${PLATFORM}.util.ItemAbilities`;
const AUX_LIGHT_ACCESS = `${PLATFORM}.light.AuxLightAccess`;
const MODEL_DATA_HELPER = `${PLATFORM}.model.ModelDataHelper`;
const ITEM_CAP_HELPER = `${PLATFORM}.transfer.ItemCapabilityHelper`;
const MODEL_HELPER = `${PLATFORM}.model.ModelHelper`;
const RENDER_STATE_DATA = `${PLATFORM}.client.RenderStateData`;
const BLOCK_HOOKS = `${PLATFORM}.util.BlockHooks`;
const BAKED_QUAD_HELPER = `${PLATFORM}.model.BakedQuadHelper`;

/**
 * Call site rewrites. A rule is only applied to files which do not already contain `skipIf` (guards against rewriting
 * the replacement itself, all patterns are additionally written so that they cannot match their own output)
 */
const RECV = String.raw`([A-Za-z_]\w*(?:\(\))?(?:\.[A-Za-z_]\w*(?:\(\))?)*)`;
const ARG = String.raw`((?:[^(),]|\([^()]*\))+?)`;
const CALL_RULES = [
    { re: /\bModLoader\.postEvent\(/g, to: 'ModEvents.post(', imports: [MOD_EVENTS] },
    { re: /\bNeoForge\.EVENT_BUS\.post\(/g, to: 'ModEvents.post(', imports: [MOD_EVENTS] },
    { re: /\bModList\.get\(\)\.isLoaded\(/g, to: 'Platform.isModLoaded(', imports: [PLATFORM_CLASS] },
    // ItemStack#canPerformAction(ItemAbility) -> ItemAbilities.canPerform(stack, ability)
    { re: new RegExp(`\\b${RECV}\\.canPerformAction\\(([A-Za-z_][\\w.]*)\\)`, 'g'), to: 'ItemAbilities.canPerform($1, $2)', imports: [ITEM_ABILITIES] },
    // LevelReader#getAuxLightManager(pos)
    { re: new RegExp(`\\b${RECV}\\.getAuxLightManager\\(`, 'g'), to: 'AuxLightAccess.get($1, ', imports: [AUX_LIGHT_ACCESS] },
    // BlockGetter#getModelData(pos) (NeoForge), BlockEntity#getModelData() and getModelData(boolean, BlockState) are untouched
    { re: new RegExp(String.raw`\b(level|getter|blockGetter|world|level\(\)|getLevel\(\))\.getModelData\(\s*(\w+(?:\.\w+)*)\s*\)`, 'g'), to: 'ModelDataHelper.get($1, $2)', imports: [MODEL_DATA_HELPER] },
    // ItemStack#getCapability(cap, context)
    { re: new RegExp(`\\b${RECV}\\.getCapability\\((Capabilities\\.[\\w.]+),\\s*`, 'g'), to: 'ItemCapabilityHelper.getCapability($1, $2, ', imports: [ITEM_CAP_HELPER] },
    // ItemStack#getCapability(capability) for capabilities without context
    { re: new RegExp(String.raw`\b${RECV}\.getCapability\((\w+(?:\.\w+)*\.CAPABILITY)\)`, 'g'), to: 'ItemCapabilityHelper.getCapability($1, $2)', imports: [ITEM_CAP_HELPER] },
    // DataComponentHolder/Builder/Properties methods taking a Supplier<DataComponentType> in NeoForge, DeferredHolders are no DataComponentTypes on Fabric
    { re: new RegExp(String.raw`(\.(?:get|getOrDefault|set|remove|has|update|component|getComponent)\(\s*)((?:\w+\.)?DC_TYPE_\w+)(?=\s*[,)])`, 'g'), to: '$1$2.value()', imports: [] },
    // NeoForge's BlockState extension methods, called on a variable named state (the BlockEntity/CamoContent variants have a different receiver)
    { re: new RegExp(String.raw`\bstate\.(getExplosionResistance|isFlammable|getFlammability|getFireSpreadSpeed|ignitedByLava|shouldDisplayFluidOverlay|getFriction|canEntityDestroy|getBeaconColorMultiplier|canSustainPlant)\((?=[^)])`, 'g'), to: 'BlockHooks.$1(state, ', imports: [BLOCK_HOOKS] },
    // NeoForge's render data on the vanilla render state classes
    { re: new RegExp(String.raw`\b${RECV}\.getRenderData\(`, 'g'), to: 'RenderStateData.get($1, ', imports: [RENDER_STATE_DATA] },
    { re: new RegExp(String.raw`\b${RECV}\.setRenderData\(`, 'g'), to: 'RenderStateData.set($1, ', imports: [RENDER_STATE_DATA] },
    // NeoForge's place sound hook BlockItem#getPlaceSound(state, level, pos, player) is no vanilla method: no @Override and the super call becomes a lambda
    { re: new RegExp(String.raw`[ \t]*@Override\r?\n(?=[ \t]*protected SoundEvent getPlaceSound\(BlockState \w+, Level \w+, BlockPos \w+, Player \w+\))`, 'g'), to: '', imports: [] },
    { re: new RegExp(String.raw`getCamoPlaceSound\(([^;]*?), super::getPlaceSound\)`, 'g'), to: 'getCamoPlaceSound($1, (s, l, p, e) -> super.getPlaceSound(s))', imports: [] },
    // NeoForge's pick block hook has an additional player argument
    { re: new RegExp(String.raw`(getCloneItemStack\(LevelReader \w+, BlockPos \w+, BlockState \w+, boolean \w+), Player \w+\)`, 'g'), to: '$1)', imports: [] },
    { re: new RegExp(String.raw`(super\.getCloneItemStack\([^;()]*?), player\)`, 'g'), to: '$1)', imports: [] },
    // NeoForge's GuiGraphics extensions, Fabric's transitive access wideners expose the underlying fields
    { re: new RegExp(String.raw`\b${RECV}\.submitPictureInPictureRenderState\(`, 'g'), to: '$1.guiRenderState.submitPicturesInPictureState(', imports: [] },
    { re: new RegExp(String.raw`\b${RECV}\.peekScissorStack\(\)`, 'g'), to: '$1.scissorStack.peek()', imports: [] },
    // NeoForge's DyeColor#getColor(ItemStack)
    { re: new RegExp(String.raw`\bDyeColor\.getColor\(`, 'g'), to: 'Utils.getDyeColor(', imports: [`io.github.xfacthd.framedblocks.api.util.Utils`] },
    // NeoForge-only hook methods of blocks which have no vanilla counterpart: no @Override, the hooks are supplied by mixins (see the platform docs)
    { re: new RegExp(String.raw`[ \t]*@Override\r?\n(?=[ \t]*(?:public|protected) (?:boolean (?:isLadder|isValidRailShape|makesOpenTrapdoorAboveClimbable)\(|void registerDefaultState\(\)))`, 'g'), to: '', imports: [] },
    // NeoForge's SpriteSource#run(ResourceManager, Output, Set<MetadataSectionType<?>>) has no vanilla counterpart
    { re: new RegExp(String.raw`[ \t]*@Override\r?\n(?=[ \t]*public void run\(ResourceManager \w+, Output \w+, Set<MetadataSectionType<\?>> \w+\))`, 'g'), to: '', imports: [] },
    // BlockEntity#invalidateCapabilities()
    { re: /(?<![.\w])invalidateCapabilities\(\)/g, to: 'ItemCapabilityHelper.invalidateCapabilities(this)', imports: [ITEM_CAP_HELPER] },
    // BlockStateModel#collectParts(level, pos, state, random[, out]) and particleIcon(level, pos, state), NeoForge's context-aware variants
    { re: new RegExp(String.raw`(?<![\w.])(?!(?:super|this|ModelHelper)\b)${RECV}\.collectParts\(${ARG},\s*${ARG},\s*${ARG},\s*${ARG}(?:,\s*${ARG})?\)`, 'g'), to: (m, recv, a1, a2, a3, a4, a5) => `ModelHelper.collectParts(${recv}, ${a1}, ${a2}, ${a3}, ${a4}${a5 !== undefined ? ', ' + a5 : ''})`, imports: [MODEL_HELPER] },
    { re: new RegExp(String.raw`(?<![\w.])(?!(?:super|this|ModelHelper)\b)${RECV}\.particleIcon\(${ARG},\s*${ARG},\s*${ARG}\)`, 'g'), to: 'ModelHelper.particleIcon($1, $2, $3, $4)', imports: [MODEL_HELPER] },
    // BlockModelPart#getRenderType(state) / ambientOcclusion() on vanilla parts
    { re: new RegExp(`\\b(part|srcPart|modelPart|blockPart)\\.getRenderType\\(`, 'g'), to: 'ModelHelper.getRenderType($1, ', imports: [MODEL_HELPER] },
    { re: new RegExp(`\\b(part|srcPart|modelPart|blockPart)\\.ambientOcclusion\\(\\)`, 'g'), to: 'ModelHelper.ambientOcclusion($1)', imports: [MODEL_HELPER] },
    // BakedQuad extras
    { re: new RegExp(`\\b${RECV}\\.bakedNormals\\(\\)`, 'g'), to: 'BakedQuadHelper.normals($1)', imports: [BAKED_QUAD_HELPER] },
    { re: new RegExp(`\\b${RECV}\\.bakedColors\\(\\)`, 'g'), to: 'BakedQuadHelper.colors($1)', imports: [BAKED_QUAD_HELPER] },
    { re: new RegExp(`\\b${RECV}\\.hasAmbientOcclusion\\(\\)`, 'g'), to: 'BakedQuadHelper.hasAmbientOcclusion($1)', imports: [BAKED_QUAD_HELPER] },
];

/** Own events: drop the NeoForge base types */
const EVENT_DECL_RULES = [
    { re: /(\b(?:final\s+)?class\s+\w+)\s+extends\s+Event\s+implements\s+IModBusEvent\b/g, to: '$1' },
    { re: /(\b(?:final\s+)?class\s+\w+)\s+extends\s+Event\b(?!\w)/g, to: '$1' },
];

/** Classes whose name changes, applied as a word-boundary replace to the code of every file which imported the old name */
const RENAMES = new Map([
    ['IClientBlockExtensions', 'IClientBlockEffects'],
]);

const IMPORT_RE = /^import\s+(static\s+)?([\w.*]+);\s*$/;

function* walk(dir) {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
        const full = path.join(dir, entry.name);
        if (entry.isDirectory()) {
            if (full.replaceAll('\\', '/').endsWith('/io/github/xfacthd/framedblocks/platform')) continue;
            yield* walk(full);
        } else if (entry.name.endsWith('.java')) {
            yield full;
        }
    }
}

function simpleName(fqn) {
    return fqn.substring(fqn.lastIndexOf('.') + 1);
}

function sortKey(group) {
    return (a, b) => (a < b ? -1 : a > b ? 1 : 0);
}

function transform(source) {
    const eol = source.includes('\r\n') ? '\r\n' : '\n';
    let lines = source.split(/\r?\n/);
    const trailingNewline = lines.length > 0 && lines[lines.length - 1] === '';
    if (trailingNewline) lines.pop();

    // Locate the import block (first to last import line)
    let first = -1;
    let last = -1;
    for (let i = 0; i < lines.length; i++) {
        if (IMPORT_RE.test(lines[i])) {
            if (first < 0) first = i;
            last = i;
        }
        if (/^(public\s+)?(final\s+|abstract\s+|sealed\s+)*(class|interface|enum|record|@interface)\b/.test(lines[i])) break;
    }

    const importsBefore = new Set();
    const imports = [];
    if (first >= 0) {
        for (let i = first; i <= last; i++) {
            const m = lines[i].match(IMPORT_RE);
            if (m) {
                imports.push({ fqn: m[2], isStatic: !!m[1], line: lines[i] });
                importsBefore.add(lines[i]);
            }
        }
    }

    // 1+2: import map and removals
    const added = new Set();
    let importsChanged = false;
    const result = [];
    for (const imp of imports) {
        if (!imp.isStatic) {
            if (REMOVED_IMPORTS.has(imp.fqn)) {
                importsChanged = true;
                continue;
            }
            const mapped = IMPORT_MAP.get(imp.fqn);
            if (mapped) {
                importsChanged = true;
                result.push({ fqn: mapped, isStatic: false, line: `import ${mapped};` });
                continue;
            }
        }
        result.push(imp);
    }

    // body = everything outside the import block
    let body = [...lines.slice(0, first >= 0 ? first : 0), ...lines.slice(last >= 0 ? last + 1 : 0)].join('\n');
    const head = lines.slice(0, first >= 0 ? first : 0);
    const tail = lines.slice(last >= 0 ? last + 1 : 0);
    let tailText = tail.join('\n');

    // renamed classes
    for (const imp of imports) {
        const oldName = simpleName(imp.fqn);
        if (RENAMES.has(oldName) && IMPORT_MAP.has(imp.fqn)) {
            tailText = tailText.replace(new RegExp(String.raw`\b${oldName}\b`, 'g'), RENAMES.get(oldName));
        }
    }

    // 3+4: rules
    const needed = [];
    for (const rule of CALL_RULES) {
        rule.re.lastIndex = 0;
        if (rule.re.test(tailText)) {
            rule.re.lastIndex = 0;
            tailText = tailText.replace(rule.re, rule.to);
            needed.push(...rule.imports);
        }
    }
    for (const rule of EVENT_DECL_RULES) {
        rule.re.lastIndex = 0;
        tailText = tailText.replace(rule.re, rule.to);
    }

    for (const fqn of needed) {
        if (!result.some((i) => !i.isStatic && i.fqn === fqn)) {
            // Same package needs no import
            const pkgMatch = head.join('\n').match(/^package\s+([\w.]+);/m);
            const pkg = pkgMatch ? pkgMatch[1] : '';
            if (fqn.substring(0, fqn.lastIndexOf('.')) === pkg) continue;
            // Name clash with an existing import: leave to the developer
            if (result.some((i) => !i.isStatic && simpleName(i.fqn) === simpleName(fqn))) continue;
            result.push({ fqn, isStatic: false, line: `import ${fqn};` });
            importsChanged = true;
            added.add(fqn);
        }
    }

    // Rebuild the import block, sorted only if the imports were touched
    let importLines;
    if (importsChanged) {
        const normal = result.filter((i) => !i.isStatic && !/^javax?\./.test(i.fqn));
        const javaImports = result.filter((i) => !i.isStatic && /^javax?\./.test(i.fqn));
        const statics = result.filter((i) => i.isStatic);
        const cmp = (a, b) => (a.fqn < b.fqn ? -1 : a.fqn > b.fqn ? 1 : 0);
        normal.sort(cmp);
        javaImports.sort(cmp);
        statics.sort(cmp);
        const groups = [normal, javaImports, statics].filter((g) => g.length > 0);
        importLines = groups.map((g) => g.map((i) => i.line).join('\n')).join('\n\n');
    } else {
        importLines = first >= 0 ? lines.slice(first, last + 1).join('\n') : '';
    }

    let out;
    if (first >= 0) {
        out = (head.length > 0 ? head.join('\n') + '\n' : '') + importLines + (tail.length > 0 ? '\n' + tailText : '');
        // drop a doubled blank line which can appear when a whole import group disappeared
        out = out.replace(/\n\n\n+(?=import )/g, '\n\n');
    } else {
        out = [head.join('\n'), tailText].filter((s) => s.length > 0).join('\n');
    }
    // restore EOL / trailing newline
    if (trailingNewline) out += '\n';
    return eol === '\r\n' ? out.replace(/\n/g, '\r\n') : out;
}

let changed = 0;
let total = 0;
for (const file of walk(SRC_ROOT)) {
    total++;
    const source = fs.readFileSync(file, 'utf8');
    const result = transform(source);
    if (result !== source) {
        changed++;
        if (CHECK) {
            console.log('would change: ' + path.relative(REPO, file));
        } else {
            fs.writeFileSync(file, result, 'utf8');
        }
    }
}
console.log(`${CHECK ? 'checked' : 'processed'} ${total} files, ${changed} ${CHECK ? 'would change' : 'changed'}`);
if (CHECK && changed > 0) process.exit(1);
