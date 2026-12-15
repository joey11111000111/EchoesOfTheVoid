import {sprite,item,json,assets} from './pixels.mjs'
const ink='241b45', shadow='524375', ivory='f5e6ca', lavender='af94df', teal='3fb3bc', frost='a2fff6'
for (const name of ['tide_antler','bell_plate','ebb_core']) item(name)
sprite('item/tide_antler',dot=>{
    const lines=[[3,14,9,8],[9,8,11,2],[6,11,4,6],[9,8,14,5],[5,8,6,3],[11,7,14,3]]
    for(const n of [1,0]) for(const [x,y,a,b] of lines) for(let k=0;k<=16;k++){
        let i=Math.round(x+(a-x)*k/16),j=Math.round(y+(b-y)*k/16)
        for(let h=-n;h<=n;h++)for(let v=-n;v<=n;v++)dot(i+h,j+v,n?ink:j>9?lavender:ivory)
    }
})
sprite('item/bell_plate',(_,fill)=>fill((x,y)=>{
    let a=Math.abs(x-7.5),d=a*.55+Math.abs(y-7.5)
    if(d>6.8 || a>6) return
    return d>5.6 || a>5 ? ink:y<5?frost:(y+Math.floor(a*.65))%4===0?teal:y>9?shadow:lavender
}))
function heart(x,y) {
    let a=Math.abs(x-7.5),b=Math.abs(y-7.5),d=Math.hypot(a,b)
    if(d<3.6)return d<1.6?'ffffff':x+y<16?frost:teal
    if(d<4.6)return ink
    if(d<6.2||a+b<7.2)return x+y<13?lavender:shadow
    if((a<1||b<1)&&d<8)return frost
}
sprite('item/ebb_core',(_,fill)=>fill(heart))
const ns='echoes_of_the_void:block/'
const variants={}
for(let i=0;i<=16;i++) variants['offerings='+i]={model:ns+(i===16?'tidal_prize':i===15?'tidal_ready':'tidal_basin')}
json(assets+'blockstates/tidal_basin',{variants})
for(const name of ['tidal_basin','tidal_ready','tidal_prize']){
    sprite('block/'+name,(_,fill)=>fill((x,y)=>{
        let d=Math.hypot(x-7.5,y-7.5)
        if(name==='tidal_prize')return heart(x,y)||ink
        return d>8?shadow:d>7?lavender:d>6?ink:d>5?teal:d>3?shadow:name==='tidal_ready'?frost:ink
    }))
    json(assets+'models/block/'+name,{parent:'minecraft:block/cube_all',textures:{all:ns+name}})
}
item('tidal_basin',true)
