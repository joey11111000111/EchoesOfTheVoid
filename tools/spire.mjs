// Wind Spire blocks and crafting data, generated with the project's 16 px palette tools.
import {sprite, block, item, recipe, assets, json, random} from './pixels.mjs'

const ns = 'echoes_of_the_void:'
const stone = ['473d6b','615788','8172a3','a796c2','c8badb','eee6ed']
const edge = ['1c1c3e','302b58','57457b','8064a1','ba8fc5','f1cbe4']
const vein = ['28617b','399baf','6dddd9','acfff0','e6ffec']
const bevel = (x,y) => x+y < 15 ? 1 : 0
sprite('block/aetherstone', (_,fill) => fill((x,y) => {
    const rim = Math.min(x,y,15-x,15-y)
    const r = Math.abs(x-7.5) + Math.abs(y-7.5)
    if (rim === 0) return stone[1+bevel(x,y)]
    if (rim === 1) return stone[3+2*bevel(x,y)]
    if (r === 5 || (r === 8 && rim === 2)) return stone[1]
    if (r === 4) return vein[1+2*bevel(x,y)]
    if (r < 4) return stone[3+bevel(x,y)]
    return stone[2 + Math.floor(random()*2) + bevel(x,y)]
}))
block('aetherstone')
for (const active of [false,true]) {
    const name = active ? 'gale_heart_lit' : 'gale_heart'
    const light = active ? vein : ['413359','775187','ac6caa','d491b5','ffd2cc']
    for (const side of ['', '_side', '_bottom']) {
        sprite('block/'+name+side, (_,fill) => fill((x,y) => {
            const rim = Math.min(x,y,15-x,15-y)
            const a = Math.abs(x-7.5), b = Math.abs(y-7.5)
            if (rim === 0) return edge[1+bevel(x,y)]
            if (a+b >= 12) return light[(rim+bevel(x,y))%5]
            if (rim === 1) return edge[3+bevel(x,y)]
            if (side === '_side') {
                const band = y-Math.floor(a)
                if (band === 3 || band === 8) return light[Math.floor(4-a*0.55)]
                if (band === 4 || band === 9) return edge[0]
                if (a < 1 && y > 4 && y < 8) return light[3]
            } else {
                const r = Math.hypot(a,b)
                if (r > 4.5 && r < 5.5) return light[1+bevel(x,y)]
                if (a+b <= 3) return light[Math.min(4,4-a-b+bevel(x,y))]
                if (a+b === 4) return edge[0]
            }
            return edge[1+Math.floor(random()*2)+bevel(x,y)]
        }))
    }
}
block('gale_heart','cube_bottom_top')
const heart=ns+'block/gale_heart'
json(assets+'models/block/gale_heart_lit',{parent:'minecraft:block/cube_bottom_top',textures:{
    top:heart+'_lit',side:heart+'_lit_side',bottom:heart+'_lit_bottom'}})
json(assets+'blockstates/gale_heart',{variants:{
    'tier=0':{model:heart},'tier=1':{model:heart+'_lit'},
    'tier=2':{model:heart+'_lit'},'tier=3':{model:heart+'_lit'}}})
json('src/main/resources/data/echoes_of_the_void/loot_table/blocks/gale_heart',{type:'minecraft:block',pools:[
    {rolls:1,conditions:[{condition:'minecraft:survives_explosion'}],entries:[{type:'minecraft:item',name:ns+'gale_heart'}]},
    {rolls:1,conditions:[{condition:'minecraft:block_state_property',block:ns+'gale_heart',properties:{anchored:'true'}}],
        entries:[{type:'minecraft:item',name:ns+'ebb_core'}]},
    {rolls:1,conditions:[{condition:'minecraft:block_state_property',block:ns+'gale_heart',properties:{mounted:'true'}},
        {condition:'minecraft:survives_explosion'}],entries:[{type:'minecraft:item',name:ns+'gale_crystal'}]}
]})
recipe('aetherstone',{N:ns+'nacre',E:'minecraft:end_stone'}, ['NE','EN'],ns+'nacre',4)
recipe('gale_heart',{S:ns+'sky_silk',T:ns+'tide_pearl',P:'minecraft:purpur_block'},
    ['STS','TPT','STS'],ns+'tide_pearl')

sprite('item/gale_crystal',(_,fill)=>fill((x,y)=>{
    const dx=Math.abs(x-7.5), dy=Math.abs(y-7.5)
    if(dx/4.5+dy/7.5>1) return
    if(dx/4.5+dy/7.5>.78) return y<8?'d9e8fc':'75539a'
    if(y<8 && x<8) return dx<1.6?'f1fdff':'9aebed'
    if(y<8) return dx<1.6?'e8c9ff':'b68be4'
    if(x<8) return dx<1.6?'b29bea':'728ac9'
    return dx<1.6?'946bc8':'76569d'
}))
item('gale_crystal')
recipe('gale_crystal',{G:ns+'gravitite_shard',T:ns+'tide_pearl'}, [' G ','GTG',' G '],ns+'gravitite_shard')
