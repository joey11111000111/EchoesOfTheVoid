// Run from the repository root. Coordinates cover the NW quarter of a fourfold spiral.
import {block, sprite, json, assets, recipe} from './pixels.mjs'
const shard='echoes_of_the_void:gravitite_shard'
block('eddy_glass')
sprite('block/eddy_glass',(_,fill)=>fill((x,z)=>{
    const u=(15.5-x)/16, v=(15.5-z)/16
    const r=Math.hypot(u,v)
    const twist=4*Math.atan2(v,u)+7*r
    const wave=Math.cos(twist)
    const edge=Math.min(x,z)
    const star=x+z
    if(star<4) return ['fff9eede','dae9ffc0','ccacffa6','9480e085'][star]
    if(r<.13) return 'dcfffac5'
    if(edge===0 || r>1.16) return '63459532'
    if(wave>.89) return 'acffe4ac'
    if(wave>.53) return '5ce5cf93'
    if(wave>.08) return '36aeae75'
    if(wave>-.25) return '388ea564'
    if(wave<-.93 && r>.4) return 'e0b0ff9a'
    if(wave<-.78 && r>.4) return 'a375de71'
    return '59388b32'
}))
const variants={}
for(const [i,d] of ['north','east','south','west'].entries())
    variants['facing='+d]={model:'echoes_of_the_void:block/eddy_glass',y:i*90}
json(assets+'blockstates/eddy_glass',{variants})
recipe('eddy_glass',{G:'minecraft:glass',S:shard},['GGG','GSG','GGG'],shard,8)

block('reef_bar')
sprite('block/reef_bar',(_,fill)=>fill((x,y)=>{
    if(y===2 || y===13) return ['ad6941','ffdc83','d8884a'][x%3]
    if(y===1 || y===14) return '643554'
    return ['1e1538','423364','615788','534575','372956','251b41'][x%6]
}))
const faces={}
for(const side of ['up','down','north','east','south','west'])
    faces[side]={texture:'#all',uv:['up','down'].includes(side)?[0,0,6,6]:[0,0,6,16]}
json(assets+'models/block/reef_bar',{parent:'minecraft:block/block',
    textures:{particle:'#all',all:'echoes_of_the_void:block/reef_bar'},
    elements:[{from:[5,0,5],to:[11,16,11],faces}]})
recipe('reef_bar',{I:'minecraft:iron_ingot',S:shard},['ISI','III'],shard,16)
