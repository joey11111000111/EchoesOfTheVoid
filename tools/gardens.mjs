import {sprite, random, json, block, recipe, assets, data} from './pixels.mjs'

const moss=['245265','2b5f70','376d7f','428693','579e9d','79c0b3','acd5c6']
const stone=['736685','8b7b9f','a79ac1','c2b3d2','d5cadb','e9e3dd','fff7df']
const light=['506888','459d9f','56cabe','7de7cd','a5fbdb','defed6','fffbd7']
const noise = (p,k) => p[Math.min(6,Math.max(0,Math.floor(k+random()*1.7)))]
sprite('block/mist_moss',(_,fill)=>fill((x,y)=>noise(moss,1.2+random()*1.4+Math.sin(x*1.57+y*0.79)*0.51)))
sprite('block/mist_moss_side',(_,fill)=>fill((x,y)=> y<3+Math.sin(x*1.4)*1.5+random()*2 ?
    noise(moss,3-y*0.6) : noise(stone,0.5+Math.cos(x*0.785+y*0.393))))
sprite('block/mist_moss_bottom',(_,fill)=>fill((x,y)=>noise(stone,0.5+Math.cos(x*0.785+y*0.393))))
sprite('block/nacre',(_,fill)=>fill((x,y)=>{
    const line = Math.cos(0.7854*y + Math.cos(x*0.393)*1.8 + Math.sin(x*0.785))
    return noise(stone,2.7 + 1.24*line + Math.sin(x*0.39-y*0.39)*0.55)
}))
sprite('block/tide_pearl',(_,fill)=>fill((x,y)=>{
    const r = Math.abs(x-7.5)+Math.abs(y-7.5)
    return noise(light,r<5 ? 5.2 : r<7 ? 3.2 : r<9 ? 0.6 : r<12 ? 2 : 4.3)
}))
block('mist_moss','cube_bottom_top')
block('nacre')
block('tide_pearl')
const lilac=['524477','74639a','946fb2','af86bf','cf9aca','e3b8df','ffe2df']
sprite('block/dusk_petal',(_,fill)=>fill((x,y)=>noise(lilac,2.1+Math.cos((x-2*Math.sin(y*0.4))*0.785)*0.6+Math.sin(y*0.39)*0.8)))
block('dusk_petal')
const colors = ['3a426a','526491','5895ae','52bfbd','92e7cf','cafbe3','fff7d9','ad85cb','ebbae9','fff1fe']
for (const name of ['star_reed','veil']) {
    block(name,'cross')
    const rows = name === 'star_reed' ? [
        '                ',
        '         8      ',
        '        798     ',
        '   5   7887     ',
        '   64   72      ',
        '  454    1    4 ',
        '   31    1   52 ',
        '    2   12  43  ',
        '  4 2   27  2   ',
        '  32 2  21 3  7 ',
        '   21 3 21 2 73 ',
        ' 7  2123122 71  ',
        '  7  22112211   ',
        '  123 312112   3',
        '     1112121222 ',
        '      011100    '] : [
        '  2  17  21  3  ',
        '  32 12  1  23  ',
        '   3 21  2  1   ',
        '   4 1  22  1   ',
        '  56 1  32  1   ',
        '   4 17 23  2   ',
        '   2  8  3  21  ',
        '    1 7  4   3  ',
        '    2 2  3  45  ',
        '    2 1   2 56  ',
        '   2  1  23  4  ',
        '   2  2  34  2  ',
        '  7   3  56  3  ',
        '  8  43  44  2  ',
        '  3  64  22  2  ',
        '  2  23  21  3  ']
    for (const lit of [false,true]) {
        sprite('block/'+name+(lit?'_lit':''),(_,fill)=>fill((x,y)=>{
            const k=parseInt(rows[y][x])
            return lit ? colors[[1,3,4,5,6,9,9,8,9,9][k]] : colors[k]
        }))
    }
    const model='echoes_of_the_void:block/'+name
    json(assets+'models/block/'+name+'_lit',{parent:'minecraft:block/cross',textures:{cross:model+'_lit'}})
    json(assets+'blockstates/'+name,{variants:{'lit=false':{model},'lit=true':{model:model+'_lit'}}})
}
recipe('sky_silk',{R:'echoes_of_the_void:star_reed'},['RR'],'echoes_of_the_void:star_reed')
