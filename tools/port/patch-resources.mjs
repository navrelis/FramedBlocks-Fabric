#!/usr/bin/env node
// Re-runnable, idempotent patcher that turns the committed upstream (NeoForge) FramedBlocks resources into
// resources for the Fabric port. Run it from anywhere:  node tools/port/patch-resources.mjs [--dry-run] [--root <repo>]
//
// What it does (every step is safe to repeat, a second run changes nothing):
//   a) moves assets/framedblocks/** and data/framedblocks/** to framedblocks_fabric in src/main/resources and
//      src/generated/resources (files that exist in both places are overwritten by the moved, i.e. newer, file),
//      including the data pack registry folder data/<ns>/framedblocks/block_overlay -> data/<ns>/framedblocks_fabric/block_overlay
//   b) rewrites the "framedblocks:" namespace of resource ids in all JSON/mcmeta files below assets/ and data/
//      (other namespaces and the already renamed "framedblocks_fabric:" are not touched)
//   b2) renames the translation keys in the lang files (block.framedblocks.x -> block.framedblocks_fabric.x,
//      config.jade.plugin_framedblocks.x -> config.jade.plugin_framedblocks_fabric.x, ...)
//   c) reports neoforge:definition_type (left untouched, the rendering lane decides how wrapper definitions are expressed)
//   d) replaces the NeoForge-only texture neoforge:white by framedblocks_fabric:block/white (and provides that texture)
//   e) reports render_type keys (left untouched, vanilla ignores them)
//   f) removes the resources of the dropped integrations (AE2 saw encoder / pattern, Amendments rope, fallback model
//      loader files) and the references to them in blockstates (saw_encoder property, flower_pot_rope aux model)

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const OLD = 'framedblocks';
const NEW = 'framedblocks_fabric';

const args = process.argv.slice(2);
const dryRun = args.includes('--dry-run');
const rootIdx = args.indexOf('--root');
const here = path.dirname(fileURLToPath(import.meta.url));
const repoRoot = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : path.resolve(here, '..', '..');
const resourceRoots = ['src/main/resources', 'src/generated/resources'].map(p => path.join(repoRoot, p)).filter(p => fs.existsSync(p));

const stats = {
    movedFiles: 0, movedDirs: 0, jsonRewritten: 0, idReplacements: 0, langRewritten: 0, langKeys: 0,
    whiteReplaced: 0, deleted: [], blockstatesPatched: [],
    definitionType: [], otherNeoforge: new Map(), renderType: 0, fallbackLoader: [],
};

function walk(dir, out = []) {
    if (!fs.existsSync(dir)) return out;
    for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
        const p = path.join(dir, e.name);
        if (e.isDirectory()) walk(p, out);
        else out.push(p);
    }
    return out;
}

function rel(p) {
    return path.relative(repoRoot, p).replaceAll('\\', '/');
}

function writeIfChanged(file, text) {
    if (fs.readFileSync(file, 'utf8') === text) return false;
    if (!dryRun) fs.writeFileSync(file, text);
    return true;
}

function removeEmptyDirs(dir) {
    if (!fs.existsSync(dir)) return;
    for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
        if (e.isDirectory()) removeEmptyDirs(path.join(dir, e.name));
    }
    if (fs.readdirSync(dir).length === 0 && !dryRun) fs.rmdirSync(dir);
}

// Moves the content of src into dst (merging, moved files win), removes src
function moveMerge(src, dst) {
    for (const file of walk(src)) {
        const target = path.join(dst, path.relative(src, file));
        if (!dryRun) {
            fs.mkdirSync(path.dirname(target), { recursive: true });
            fs.renameSync(file, target);
        }
        stats.movedFiles++;
    }
    stats.movedDirs++;
    removeEmptyDirs(src);
}

// ---- a) namespace folders
for (const root of resourceRoots) {
    for (const kind of ['assets', 'data']) {
        const oldDir = path.join(root, kind, OLD);
        if (fs.existsSync(oldDir)) moveMerge(oldDir, path.join(root, kind, NEW));
    }
    // data pack registry folder: data/<ns>/framedblocks/<registry path> -> data/<ns>/framedblocks_fabric/<registry path>
    const dataDir = path.join(root, 'data');
    if (fs.existsSync(dataDir)) {
        for (const ns of fs.readdirSync(dataDir, { withFileTypes: true }).filter(e => e.isDirectory())) {
            const regDir = path.join(dataDir, ns.name, OLD);
            if (fs.existsSync(regDir)) moveMerge(regDir, path.join(dataDir, ns.name, NEW));
        }
    }
}

// ---- f) dropped integrations (done before the rewrite so the removed files are not processed)
const droppedFiles = [
    'models/block/framing_saw_encoder.json',
    'models/block/hanging_pot_rope.json',
    'models/item/framing_saw_pattern.json',
    'items/framing_saw_pattern.json',
];
for (const root of resourceRoots) {
    for (const ns of [OLD, NEW]) {
        for (const f of droppedFiles) {
            const p = path.join(root, 'assets', ns, f);
            if (fs.existsSync(p)) {
                stats.deleted.push(rel(p));
                if (!dryRun) fs.rmSync(p);
            }
        }
    }
}

// ---- b/c/d/e/f) JSON content
const TEXT_EXT = new Set(['.json', '.mcmeta']);
// "framedblocks:" that is not the tail of a longer identifier/path and not already framedblocks_fabric:
const ID_RE = /(?<![A-Za-z0-9_.\-/])framedblocks:/g;

function patchBlockstate(file, text) {
    const base = path.basename(file);
    const dir = path.basename(path.dirname(file));
    if (dir !== 'blockstates') return text;
    if (base === 'framing_saw.json') {
        const json = JSON.parse(text);
        if (json.variants) {
            const out = {};
            for (const [key, value] of Object.entries(json.variants)) {
                if (!key.includes('saw_encoder')) { out[key] = value; continue; }
                if (key.includes('saw_encoder=true')) continue;
                // the property is gone with the AE2 integration
                const newKey = key.split(',').filter(p => !p.startsWith('saw_encoder=')).join(',');
                out[newKey] = value;
            }
            json.variants = out;
            const result = JSON.stringify(json, null, 2);
            if (result !== text) stats.blockstatesPatched.push(rel(file));
            return result;
        }
    }
    if (base === 'framed_flower_pot.json') {
        const json = JSON.parse(text);
        if (json.aux_models && json.aux_models.flower_pot_rope) {
            delete json.aux_models.flower_pot_rope;
            if (Object.keys(json.aux_models).length === 0) delete json.aux_models;
            stats.blockstatesPatched.push(rel(file));
            return JSON.stringify(json, null, 2);
        }
    }
    return text;
}

for (const root of resourceRoots) {
    for (const kind of ['assets', 'data']) {
        for (const file of walk(path.join(root, kind))) {
            if (!TEXT_EXT.has(path.extname(file))) continue;
            const isLang = kind === 'assets' && path.basename(path.dirname(file)) === 'lang';
            const original = fs.readFileSync(file, 'utf8');
            let text = original;

            if (isLang) {
                text = text.replace(/^(\s*)"((?:[^"\\]|\\.)+)"(\s*:)/gm, (m, pre, key, post) => {
                    const renamed = key.replace(/(^|[._])framedblocks(?=\.|$)/g, `$1${NEW}`);
                    if (renamed === key) return m;
                    stats.langKeys++;
                    return `${pre}"${renamed}"${post}`;
                });
                if (text !== original) stats.langRewritten++;
            } else {
                text = text.replace(ID_RE, () => { stats.idReplacements++; return `${NEW}:`; });
                text = text.replaceAll('"neoforge:white"', () => { stats.whiteReplaced++; return `"${NEW}:block/white"`; });
                text = patchBlockstate(file, text);

                for (const m of text.matchAll(/"(neoforge:[a-z_]+)"/g)) {
                    if (m[1] === 'neoforge:definition_type') stats.definitionType.push(rel(file));
                    else stats.otherNeoforge.set(m[1], (stats.otherNeoforge.get(m[1]) ?? 0) + 1);
                }
                stats.renderType += (text.match(/"render_type"\s*:/g) ?? []).length;
                if (/"loader"\s*:\s*"framedblocks(_fabric)?:fallback"/.test(text)) stats.fallbackLoader.push(rel(file));
            }

            if (text !== original) {
                if (!dryRun) fs.writeFileSync(file, text);
                if (!isLang) stats.jsonRewritten++;
            }
        }
    }
}

// ---- d) the replacement texture for neoforge:white (a plain white 16x16 PNG)
const whiteSrc = path.join(here, 'white.png');
const whiteDst = path.join(repoRoot, 'src/main/resources/assets', NEW, 'textures/block/white.png');
if (fs.existsSync(whiteSrc) && !fs.existsSync(whiteDst)) {
    if (!dryRun) {
        fs.mkdirSync(path.dirname(whiteDst), { recursive: true });
        fs.copyFileSync(whiteSrc, whiteDst);
    }
    console.log(`created ${rel(whiteDst)}`);
}

// ---- report
console.log(`patch-resources${dryRun ? ' (dry run)' : ''}`);
console.log(`  moved files:                 ${stats.movedFiles} (${stats.movedDirs} namespace folders)`);
console.log(`  JSON files rewritten:        ${stats.jsonRewritten} (${stats.idReplacements} ${OLD}: ids renamed)`);
console.log(`  lang files rewritten:        ${stats.langRewritten} (${stats.langKeys} keys renamed)`);
console.log(`  neoforge:white replaced:     ${stats.whiteReplaced}`);
console.log(`  dropped integration files:   ${stats.deleted.length}${stats.deleted.length ? '\n    ' + stats.deleted.join('\n    ') : ''}`);
console.log(`  blockstates patched:         ${stats.blockstatesPatched.length}${stats.blockstatesPatched.length ? '\n    ' + stats.blockstatesPatched.join('\n    ') : ''}`);
console.log(`  neoforge:definition_type:    ${stats.definitionType.length} files (left untouched, N-B1 decides)`);
for (const [k, v] of stats.otherNeoforge) console.log(`  OTHER ${k}: ${v} (needs attention)`);
console.log(`  render_type keys:            ${stats.renderType} (left untouched, ignored by vanilla)`);
if (stats.fallbackLoader.length) console.log(`  WARNING fallback loader still referenced in:\n    ${stats.fallbackLoader.join('\n    ')}`);
