import {sprite, random, json, item, block, recipe, assets} from './pixels.mjs'

// Neutral texel for the depth-tested, vertex-coloured spirit meshes.
sprite('entity/spirit',dot=>dot(0,0,'ffffff'),1,1)
const ink=['272039','494066','77679a','bc96cf','cbd5ff','357083','46b4bc','83f9ea','f6ffda']
function icon(name,rows) {
    sprite('item/'+name, (_,fill)=>fill((x,y)=>ink[rows[y]?.[x]]))
    item(name)
}
icon('echo_lens',[
'                ',
'                ',
'                ',
'   0000000000   ',
'  033444444330  ',
' 02111111111120 ',
'0122555115552210',
'0268776556877620',
'0157675005767510',
' 015650  056510 ',
'  0110    0110  ',
'                ',
'                ',
'                ',
'                ',
'                '])
sprite('entity/equipment/humanoid/echo_lens',dot=>{
    for(let x=0;x<32;x++) {
        dot(x,11,ink[2])
        dot(x,12,ink[1])
    }
    for(const x of [8,12]) for(let y=0;y<3;y++) for(let i=0;i<4;i++)
        dot(x+i,11+y,ink[[[1,5,5,1],[5,8,7,5],[1,6,5,1]][y][i]])
},64,32)
json(assets+'equipment/echo_lens',{layers:{humanoid:[{texture:'echoes_of_the_void:echo_lens'}]}})
recipe('echo_lens',{S:'echoes_of_the_void:sky_silk',G:'minecraft:glass',P:'minecraft:ender_pearl'},
    ['SSS','GPG'],'echoes_of_the_void:sky_silk')
icon('drift_boots', [
'                ',
'                ',
'  07  0  0  70  ',
' 06878100187860 ',
'  062210012260  ',
'  032210012230  ',
' 07462100126470 ',
'  076510015670  ',
'  021510015120  ',
' 01265200256210 ',
'0268751001578620',
'0155511001155510',
'0677600000067760',
' 0000      0000 ',
'                ',
'                '])
icon('sky_silk',[
'                ',
'            78  ',
'          675   ',
'         585  6 ',
'       6785 76  ',
'      687 676   ',
'     5787675    ',
'    568763  4   ',
'   567647234    ',
'  067747230     ',
'  1586420       ',
'  075220        ',
'  670           ',
'  50            ',
'  0             ',
'                '])
sprite('entity/equipment/humanoid/drift',(dot)=>{
    for (const [u,v] of [[0,16],[0,32],[16,48]]) {
        for(let x=0;x<16;x++) for(let y=0;y<5;y++) {
            let code=[7,2,1,5,0][y]
            if ((x%4===1||x%4===2)&&y===1) code=6
            if ((x===5||x===6)&&y===3) code=7
            dot(u+x,v+11+y,ink[code])
            if (x>=8 && x<12) dot(u+x,v+7-y%4,ink[1])
        }
    }
},64,64)
json(assets+'equipment/drift',{layers:{humanoid:[{texture:'echoes_of_the_void:drift'}]}})
const stone=()=>ink[random()<0.18?2:random()<0.5?1:0]
sprite('block/wind_bloom',(_,fill)=>fill((x,y)=>{
    const a=Math.abs(x-7.5), b=Math.abs(y-7.5), r=Math.hypot(a,b)
    const d = r - Math.cos(4*Math.atan2(a,b))*0.9
    return d<1.6 ? ink[8] : d<2.8 ? ink[7] : d<3.7 ? ink[5] :
        d>4.6 && d<5.7 ? ink[a<b?6:7] : Math.min(a,b)<1 && r>5?ink[6]:stone()
}))
sprite('block/wind_bloom_side',(_,fill)=>fill((x,y)=>{
    const a=Math.abs(x-7.5)
    return y===0?ink[2]:y===1||y===14?ink[0]:y===2&&a<3?ink[6]:
        a<1&&y<11?ink[7]:Math.floor(a+y*0.55)===7&&y>4?ink[5]:stone()
}))
sprite('block/wind_bloom_bottom',(_,fill)=>fill(stone))
block('wind_bloom','cube_bottom_top','sky_silk')
recipe('drift_boots',{S:'echoes_of_the_void:sky_silk',L:'minecraft:leather'},['S S','L L'],'echoes_of_the_void:sky_silk')
