// node gen-items.js <dump: "<item id> <model|block|double>" per line>   (run from the repo root)
const fs=require('fs');const ns='framedblocks_fabric',out=`src/generated/resources/assets/${ns}/items`;
fs.mkdirSync(out,{recursive:true});
const has=n=>['src/generated','src/main'].some(r=>fs.existsSync(`${r}/resources/assets/${ns}/models/item/${n}.json`));
const model=n=>{if(!has(n))console.log('no item model:',n);return{type:'minecraft:model',model:`${ns}:item/${n}`}};
for(const [id,type] of fs.readFileSync(process.argv[2],'utf8').trim().split('\n').map(l=>l.split(' '))){
  const [space,name]=id.split(':');if(space!==ns){console.log('other namespace:',id);continue}
  const block={type:`${ns}:block`,block:id};
  if(name==='framed_target')block.tint_provider='target';else if(type==='double')block.tint_provider='double';
  let m;
  if(name==='framed_blueprint')m={type:'minecraft:condition',property:`${ns}:blueprint_has_data`,on_false:model(name),on_true:model(name+'_written')};
  else if(name==='framed_tank')m={type:`${ns}:tank`,base:block};
  else if(name==='framed_banner')m={type:'minecraft:special',base:`${ns}:item/${name}`,model:{type:`${ns}:banner`}};
  else m=type==='model'?model(name):block;
  fs.writeFileSync(`${out}/${name}.json`,JSON.stringify({model:m},null,2)+'\n');
}
