import {assets,root,random,block,sprite,json} from './pixels.mjs'
import {readFileSync} from 'node:fs'
const green=['102036','0e3036','143e3a','155345','226949','36865b','5b9e66','94c979','d8ef93']
sprite('block/reefstone',(_,fill)=>fill((x,y)=>{
    const vein=1.6*Math.cos(.7854*x+Math.sin(y*.39)*1.5)+Math.cos(.7854*y)
    return green[Math.max(0,Math.floor(2.4+random()*1.8+vein*.86))]
}))
block('reefstone')
for(let style=0;style<3;style++){
    sprite('block/sky_kelp'+(style||''),(dot,fill)=>{
        for(let y=0;y<16;y++){
            const mid=Math.round(7+Math.sin(y*.3927)*(style===1?-2:2))
            for(let x=-2;x<=2;x++)dot(mid+x,y,green[Math.floor(2.5+x*.79+random())])
        }
        for(const [x,y,dir,r] of [[7,-1,1,6],[8,3,-1,7],[8,7,1,7],[6,11,-1,5]]){
            for(let i=0;i<r;i++){
                let dy=y+Math.floor(i*i*.145)
                for(let j=0;j<(i===r-1?2:4);j++)
                    dot(x+dir*i,dy+j,green[Math.min(8,Math.floor(3+i*.55+random()-j+style*.57))])
            }
        }
        if(style===2)for(const [x,y] of [[4,7],[5,7],[5,8],[11,12],[11,13]])dot(x,y,'fff4b1')
    })
}
block('sky_kelp','cross')
const id='echoes_of_the_void:block/sky_kelp'
for(const k of [1,2])json(assets+'models/block/sky_kelp'+k,{parent:'minecraft:block/cross',textures:{cross:id+k}})
json(assets+'blockstates/sky_kelp',{variants:{'lit=false':[{model:id},{model:id+'1'}],'lit=true':{model:id+'2'}}})
json(root+'data/minecraft/tags/block/climbable',{values:['echoes_of_the_void:sky_kelp']})
for(const [lang,kelp,reef,whale] of [['hu_hu','Éginda','Zátonykő','Emlékbálna'],['en_us','Sky Kelp','Reefstone','Echo Whale']]){
    const path=assets+'lang/'+lang
    json(path,{...JSON.parse(readFileSync(path+'.json','utf8')),
        'block.echoes_of_the_void.sky_kelp':kelp,'block.echoes_of_the_void.reefstone':reef,
        'entity.echoes_of_the_void.echo_whale':whale})
}
