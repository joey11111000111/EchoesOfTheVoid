import {sprite,assets,data,json} from './pixels.mjs'
const ns='echoes_of_the_void:',block=ns+'block/'
const variants={}
for(const active of [false,true]){
    const name=active?'ebb_awake':'ebb_core'
    for(const side of [false,true])sprite('block/'+name+(side?'_side':''),(_,fill)=>fill((x,y)=>{
        const a=Math.abs(x-7.5),b=Math.abs(y-7.5),d=a+b,r=Math.max(a,b)
        const glow=active?'adfff9':'6495ab',rim=active?'40bcb9':'506582'
        if(side && y===1) return glow
        if(r===7.5) return x+y<15?'544e78':'221f3e'
        if(r===6.5 && d>9) return d===13?glow:'897dac'
        if(d<=3) return d===3?rim:d===1?'ffffff':glow
        if(d===4) return '191931'
        if(d===5) return a>b?'9184bc':'c5afe4'
        if(a===.5 || b===.5) return rim
        return (3*x+y)%5?'373257':'423964'
    }))
    json(assets+'models/block/'+name,{parent:'minecraft:block/cube_bottom_top',textures:{
        bottom:block+'deep_shale',top:block+name,side:block+name+'_side'}})
    for(const i of active?[1,2,3]:[0])variants['field='+i]={model:block+name}
}
json(assets+'blockstates/ebb_core',{variants})
json(data+'loot_table/blocks/ebb_core',{type:'minecraft:block',pools:[{rolls:1,
    entries:[{type:'minecraft:item',name:ns+'ebb_core'}]}]})
