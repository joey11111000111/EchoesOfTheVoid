// Original 16 px sprites. Run from the project root using Node without dependencies.
import { deflateSync, crc32 } from 'node:zlib'
import { mkdirSync, writeFileSync } from 'node:fs'

let seed = 2612
export const random = () => (seed = Math.imul(seed, 1664525) + 1013904223 >>> 0) / 4294967296
export const root = 'src/main/resources/'
export const assets = root + 'assets/echoes_of_the_void/'
export const data = root + 'data/echoes_of_the_void/'
export function file(path, content) {
    mkdirSync(path.slice(0, path.lastIndexOf('/')), {recursive: true})
    writeFileSync(path, content)
}
export const json = (path, obj) => file(path + '.json', JSON.stringify(obj, null, 2) + '\n')
const int = n => { const b = Buffer.alloc(4); b.writeUInt32BE(n); return b }
function chunk(name, data) {
    const bytes = Buffer.concat([Buffer.from(name), data])
    return Buffer.concat([int(data.length), bytes, int(crc32(bytes))])
}
export function sprite(name, paint, w=16, h=16) {
    const rgba = Buffer.alloc((w*4+1)*h)
    const dot = (x,y,color) => {
        if (x<0 || y<0 || x>=w || y>=h || !color) return
        rgba.writeUInt32BE(parseInt(color.length===8 ? color : color+'ff',16), (w*4+1)*y + 4*x + 1)
    }
    const fill = fn => {
        for(let y=0;y<h;y++) for(let x=0;x<w;x++) dot(x,y,fn(x,y))
    }
    paint(dot,fill)
    file(assets+'textures/'+name+'.png', Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
        chunk('IHDR',Buffer.concat([int(w),int(h),Buffer.from([8,6,0,0,0])])),
        chunk('IDAT',deflateSync(rgba)),chunk('IEND',Buffer.alloc(0))]))
}
export function item(name, block=false) {
    const id = 'echoes_of_the_void:'+(block?'block/':'item/')+name
    json(assets+'items/'+name,{model:{type:'minecraft:model',model:id}})
    if (!block) json(assets+'models/item/'+name,{parent:'minecraft:item/generated',textures:{layer0:id}})
}
export function block(name, style='cube_all', drop=name) {
    const id='echoes_of_the_void:block/'+name
    json(assets+'blockstates/'+name,{variants:{'':{model:id}}})
    const textures = style==='cube_all'?{all:id}:style==='cross'?{cross:id}:
        {top:id,bottom:id+'_bottom',side:id+'_side'}
    json(assets+'models/block/'+name,{parent:'minecraft:block/'+style,textures})
    item(name,style!=='cross')
    if (style==='cross') json(assets+'models/item/'+name,{parent:'minecraft:item/generated',textures:{layer0:id}})
    json(data+'loot_table/blocks/'+name,{type:'minecraft:block',pools:[{rolls:1,
        conditions:[{condition:'minecraft:survives_explosion'}],
        entries:[{type:'minecraft:item',name:'echoes_of_the_void:'+drop}]}]})
}
export function recipe(name,key,pattern,material,count=1) {
    const id='echoes_of_the_void:'+name
    json(data+'recipe/'+name,{type:'minecraft:crafting_shaped',category:['drift_boots','echo_lens'].includes(name)?'equipment':'building',
        key,pattern,result:{id,count}})
    json(data+'advancement/recipes/'+name,{parent:'minecraft:recipes/root',
        criteria:{gather:{trigger:'minecraft:inventory_changed',conditions:{items:[{items:material}]}},
            known:{trigger:'minecraft:recipe_unlocked',conditions:{recipe:id}}},
        requirements:[['gather','known']],rewards:{recipes:[id]}})
}
