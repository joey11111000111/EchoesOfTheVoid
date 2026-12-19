import {sprite,item} from './pixels.mjs'
const ink='241b45', shadow='524375', ivory='f5e6ca', lavender='af94df', teal='3fb3bc', frost='a2fff6'
for (const name of ['tide_antler','bell_plate']) item(name)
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
import './tidal-basin.mjs'
