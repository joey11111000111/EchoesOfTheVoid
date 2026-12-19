import {sprite,item,assets,json} from './pixels.mjs'

// Four rows of facet colours, each tile survives four mipmap levels.
const palette=[
    '081d23','0b342f','0b5144','14735b',
    '209677','53ceb0','a1ffe2','effff5',
    '55383b','a66a40','e2ae61','ffdf92',
    '292447','514377','9980cb','ddd3ff'
]
const block='echoes_of_the_void:block/'
sprite('block/ebb_core',(_,fill)=>fill((x,y)=>palette[(x>>4)+4*(y>>4)]),64,64)
for(const name of ['ebb_core','ebb_awake']) {
    json(assets+'models/block/'+name,{
        parent:'minecraft:block/block',ambientocclusion:false,
        textures:{particle:block+'ebb_core'},
        display:{gui:{rotation:[15,30,0],translation:[0,0,0],scale:[.91,.91,.91]}}
    })
}
item('ebb_core',true)
const variants={}
for(let i=0;i<=8;i++) variants['field='+i]={model:block+(i?'ebb_awake':'ebb_core')}
json(assets+'blockstates/ebb_core',{variants})
