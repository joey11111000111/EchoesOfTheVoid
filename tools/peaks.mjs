import {rockFaces} from './rock-faces.mjs'
import {assets,root,random,block,sprite,json} from './pixels.mjs'
import {readFileSync} from 'node:fs'
const ids=['violet_shale','deep_shale','strandstone','frost_opal','tideglass']
const palettes=[
    ['524566','625476','66577d','705e88','796793','86749e'],
    ['302d4c','403859','473e66','50446f','594c78','655578'],
    ['a58da1','baa0ae','ccb4b8','d6c6c1','e9d8c6','fceacb'],
    ['454790','545aaa','716dc7','798dd6','8cb4f5','bfedff'],
    ['7388cc','86a7ef','98d3ff','aeedff','ccf5ff','efffff']
]
ids.forEach((id,i)=>{
    if(id==='deep_shale'){
        // Keep Strandstone and the crystals on their original random sequence.
        for(let k=0;k<327;k++) random()
        block(id)
        rockFaces(id)
        return
    }
    const colors=palettes[i]
    sprite('block/'+id,(dot,fill)=>{
        const beds=Array.from({length:16},()=>random()*1.2)
        fill((x,y)=>{
            const fault=(y+Math.floor(x/7)+Math.floor(Math.sin(y*1.6)+1))%16
            const face=i<3?beds[fault]+.43*Math.sin(x*.785+y*.4):
                1.18*Math.cos(x*.785+.38*Math.sin(y*.39))+.7+.49*Math.sin(y*.39+x)
            return colors[Math.max(0,Math.min(5,Math.floor(random()*2.55+.83+face)))]
        })
        if(i<3)for(let k=0;k<8;k++){
            const x=Math.floor(random()*16),y=Math.floor(random()*16)
            for(let d=0;d<random()*4+1;d++)dot((x+d)%16,y,colors[k%2?1:4])
        }
        if(i>=2)for(let k=0;k<3;k++){
            const x=Math.floor(random()*16),y=Math.floor(random()*16)
            dot(x,y,colors[5]);dot(x+1,y,colors[4]);dot(x,y+1,colors[4])
        }
    })
    block(id)
})
function extend(path,fn){
    const value=JSON.parse(readFileSync(path+'.json','utf8'))
    fn(value);json(path,value)
}
extend(root+'data/minecraft/tags/block/mineable/pickaxe',v=>{
    v.values=[...new Set([...v.values,...ids.map(x=>'echoes_of_the_void:'+x)])]
})
for(const [lang,biome,names] of [
    ['hu_hu','A vágyódás partjai',['Ibolyapala','Mélységi pala','Partkő','Déropál','Árapályüveg']],
    ['en_us','Shores of Longing',['Violet Shale','Abyssal Shale','Strandstone','Frost Opal','Tideglass']]
])extend(assets+'lang/'+lang,v=>{
    v['biome.echoes_of_the_void.inverted_peaks']=biome
    ids.forEach((id,i)=>v['block.echoes_of_the_void.'+id]=names[i])
})
