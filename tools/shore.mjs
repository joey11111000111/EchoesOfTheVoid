import {assets,root,data,random,block,item,sprite,json,recipe} from './pixels.mjs'
import {readFileSync} from 'node:fs'
const ns='echoes_of_the_void:', id=ns+'block/gravitite'
function extend(path,modify){
    const value=JSON.parse(readFileSync(path+'.json','utf8'))
    modify(value);json(path,value)
}
const prism=['393058','514492','6153b1','6473da','7398ed','7ecff3','a4f7f9','d5fffa','fff9f1']
const shade=(i)=>prism[Math.max(0,Math.min(8,Math.floor(i)))]
sprite('block/budding_opal',(_,fill)=>fill((x,y)=>{
    const veins=Math.abs(7.5-x+Math.sin(y*.393)*3)+Math.abs(7.5-y)*.34
    return shade((veins<1.38?6:veins<3?1:3.1)+random()*1.8)
}))
block('budding_opal')
sprite('block/gravitite',(dot,fill)=>{
    const facets=[2,2,6,5,4,3,3,2,5,7,6,5,4,3,2,1]
    fill((x,y)=>shade(facets[x]+.76*Math.cos(y*Math.PI/8)+random()*.8))
    for(const [x,y] of [[2,9],[9,4],[12,13]]){
        for(let i=-1;i<=1;i++)dot(x,y+i,prism[7])
        dot(x+1,y,prism[6]);dot(x-1,y,prism[6]);dot(x,y,prism[8])
    }
})
sprite('item/gravitite_shard',(dot,fill)=>fill((x,y)=>{
    const t=x-10.5+.43*y
    if(y<1||y>14||Math.abs(t)>(y<5?.8+y*.61:3.6-.29*(y-5)))return
    return shade(t<-1?1:t<0?6+random()*2:t<1?5:t<2?3:2)
}))
item('gravitite_shard')
const variants={}
for(let k=0;k<4;k++){
    const parts=[]
    function prismSection(x,z,low,high,w,angle){
        const faces={}
        for(const face of ['east','west','south','north','up','down'])
            faces[face]={texture:'#crystal',uv:[0,16-high,16,16-low]}
        parts.push({from:[x-w,low,z-w],to:[x+w,high,z+w],faces,
            rotation:{origin:[x,8,z],axis:'y',angle}})
    }
    const bands=[[[0,3,1],[3,7,2],[7,11,3],[11,16,4]],
        [[0,7,4],[7,16,5]],[[0,8,5],[8,16,5.5]],[[0,16,5.5]]][k]
    for(const [l,h,w] of bands)prismSection(8,8,l,h,w,45)
    if(k===3){
        prismSection(3.5,4.5,6,16,2,22.5)
        prismSection(12,12,2,16,1.8,45)
    }
    json(assets+'models/block/gravitite_'+k,{textures:{crystal:id,particle:id},elements:parts})
    variants['part='+k]={model:id+'_'+k}
}
json(assets+'blockstates/gravitite',{variants})
json(data+'loot_table/blocks/gravitite',{type:'minecraft:block',pools:[{rolls:1,
    conditions:[{condition:'minecraft:survives_explosion'}],
    entries:[{type:'minecraft:item',name:ns+'gravitite_shard'}]}]})
recipe('nacre',{G:ns+'gravitite_shard'},['GGG','GGG','GGG'],ns+'gravitite_shard')
recipe('tideglass',{G:ns+'gravitite_shard'},['GG','GG'],ns+'gravitite_shard')
extend(root+'data/minecraft/tags/block/mineable/pickaxe',v=>{
    v.values=[...new Set([...v.values,ns+'budding_opal',ns+'gravitite'])]
})
for(const [lang,bud,gem,shard] of [
    ['hu_hu','Sarjadó déropál','Gravitit','Gravititszilánk'],
    ['en_us','Budding Frost Opal','Gravitite','Gravitite Shard']
])extend(assets+'lang/'+lang,v=>{
    v['block.echoes_of_the_void.budding_opal']=bud
    v['block.echoes_of_the_void.gravitite']=gem
    v['item.echoes_of_the_void.gravitite_shard']=shard
})
for(const lit of [false,true]){
    const name=lit?'shorebell_lit':'shorebell'
    const ink=['51476c','68708c','79a1aa','a0c9bd','daa4c4','e7a2ab','ffc9ab','ffefd2','ffffff']
    sprite('block/'+name,dot=>{
        // Bent stems with a pair of downward-facing, translucent calyces.
        const rows=[
            '         2332   ',
            '        2    2  ',
            '       2    445 ',
            '       2   45565',
            '      2    56776',
            '  222 2    6 76 ',
            ' 2   32      7  ',
            '444  2     3    ',
            '5655 2    23  2 ',
            '6776 12  23  2  ',
            '6 7  12 22  3   ',
            '  7  1222 23    ',
            '    2111222     ',
            '   312012   23  ',
            ' 21111101122    ',
            '   1100111      ']
        rows.forEach((s,y)=>[...s].forEach((a,x)=>{
            if(a!==' ')dot(x,y,ink[Math.min(8,+a+(lit?2:0))])
        }))
    })
}
block('shorebell','cross')
json(assets+'models/block/shorebell_lit',{parent:'minecraft:block/cross',textures:{cross:ns+'block/shorebell_lit'}})
json(assets+'blockstates/shorebell',{variants:{'lit=false':{model:ns+'block/shorebell'},'lit=true':{model:ns+'block/shorebell_lit'}}})
for(const [lang,name] of [['hu_hu','Parti harangvirág'],['en_us','Shorebell']])
    extend(assets+'lang/'+lang,v=>v['block.echoes_of_the_void.shorebell']=name)
block('harbour_light')
for(const lit of [false,true]){
    const name=lit?'harbour_light_lit':'harbour_light'
    const ink=['302039','523b64','835178','b16d79','e69879','ffc38b','ffdcaa','ffedcd','fff7df','ffffff']
    sprite('block/'+name,(dot,fill)=>fill((x,y)=>{
        const u=Math.min(x,15-x),v=Math.min(y,15-y)
        const d=Math.abs(7.5-x)+Math.abs(7.5-y)
        let n=v===0?0:v===1?3:u===0?1:u===1&&v<5?2:d<3?8:d===4?4:d<7?6:d===7?2:d===8?3:1
        if(u===7 && v===2)n=6
        if(u===2 && v===2)n=5
        return ink[Math.min(9,n+(lit&&n>1?2:0)+Math.floor(random()*1.23))]
    }))
}
json(assets+'models/block/harbour_light_lit',{parent:'minecraft:block/cube_all',textures:{all:ns+'block/harbour_light_lit'}})
json(assets+'blockstates/harbour_light',{variants:{'lit=false':{model:ns+'block/harbour_light'},'lit=true':{model:ns+'block/harbour_light_lit'}}})
recipe('harbour_light',{G:ns+'gravitite_shard',S:'minecraft:purpur_block'},[' G ','GSG',' G '],ns+'gravitite_shard')
extend(root+'data/minecraft/tags/block/mineable/pickaxe',v=>v.values=[...new Set([...v.values,ns+'harbour_light'])])
for(const [lang,name] of [['hu_hu','Kikötői lámpás'],['en_us','Harbour Light']])
    extend(assets+'lang/'+lang,v=>v['block.echoes_of_the_void.harbour_light']=name)
