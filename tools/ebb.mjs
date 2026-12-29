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

// Keep the suspended gem legible at the native effect icon size.
const anchor=[
    '..........5.......',
    '.........65.......',
    '...5....653.......',
    '...5....773...4...',
    '..453..66775..34..',
    '..452.5436665.235.',
    '.bba2.5435665.235.',
    '.54ba.6777765.2ab.',
    '.5431..43554..ba5.',
    '.4531...335..0234.',
    '..4421...4...1235.',
    '..5321.......124..',
    '...4324455541235..',
    '....32134432135...',
    '....43211211234...',
    '...bb432111234a...',
    '.....abb433baa....',
    '........aba.......'
]
sprite('gui/sprites/hud/sky_anchor',(_,fill)=>fill((x,y)=>palette[parseInt(anchor[y][x],16)]),18,18)
