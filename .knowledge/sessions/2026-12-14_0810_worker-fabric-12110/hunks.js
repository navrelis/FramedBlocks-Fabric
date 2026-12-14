// usage: list|show|apply. Conflict hunks: ours = current 1.21.10 port, theirs = upstream reversed
const fs=require('fs'),cp=require('child_process');
const files=cp.execSync('git diff --name-only --diff-filter=U').toString().trim().split('\n');
function parse(f){const L=fs.readFileSync(f,'utf8').split('\n');const out=[];let i=0;while(i<L.length){if(L[i].startsWith('<<<<<<<')){const a=[],b=[];let j=i+1;while(!L[j].startsWith('=======')){a.push(L[j]);j++}j++;while(!L[j].startsWith('>>>>>>>')){b.push(L[j]);j++}out.push({a,b});i=j+1}else{out.push(L[i]);i++}}return out}
module.exports={files,parse};
