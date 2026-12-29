import {assets, sprite, json} from './pixels.mjs'

// Four baked models per material. The vanilla blockstate picker varies them by position.
export function rockFaces(name) {
    let seed = 391
    const rand = () => (seed = Math.imul(seed,1664525)+1013904223 >>> 0) / 4294967296
    const pick = (palette, value) => palette[Math.min(palette.length-1,Math.max(0,Math.floor(value)))]
    const slate = ['292740','352e50','3e3659','473e66','50446f','594c78','675781']
    const reef = ['102036','0e3036','143e3a','155345','226949','36865b','5b9e66']
    const shell = ['9384aa','a799bf','b8aacd','c4b8d5','d4cadd','e6dfe3','f5eddf']
    const models = []
    for (let v=0; v<4; v++) {
        const id = name + (v ? '_'+v : '')
        const model = 'echoes_of_the_void:block/'+id
        models.push({model})
        json(assets+'models/block/'+id,{parent:'minecraft:block/cube_all',textures:{all:model}})
        sprite('block/'+id,(dot,fill)=>{
            const phase = Math.PI/8
            if (name==='deep_shale') {
                // Short split beds and a lighter lip below the fracture.
                const strata = Array.from({length:16},()=>rand()*1.5)
                fill((x,y)=>pick(slate,1.35+strata[y]+rand()*2.2+.45*Math.sin(x*.77+y*.4)))
                for (let j=0;j<4;j++) {
                    const start=Math.floor(rand()*10), row=j*4+Math.floor(rand()*3)
                    const length=4+Math.floor(rand()*6), split=2+Math.floor(rand()*4)
                    for(let k=0;k<length;k++){
                        const y=row+(k>=split ? 1 : 0), x=(start+k)%16
                        dot(x,y,slate[rand()<.32?1:2])
                        if(rand()<.74)dot(x,(y+1)%16,slate[rand()<.23?5:4])
                    }
                }
            } else if (name==='reefstone') {
                // Broad ledges with a pale upper rim and a few recessed cavities.
                const ledges=[
                    [[-2,3,7,3],[8,7,6,3],[0,13,5,3],[12,15,4,2]],
                    [[3,1,6,3],[11,5,6,3],[3,9,5,3],[9,14,7,2]],
                    [[9,2,7,3],[1,6,6,3],[10,10,5,3],[3,14,5,3]],
                    [[0,2,5,3],[7,6,5,3],[15,9,6,3],[5,13,7,3]]
                ]
                fill((x,y)=>{
                    let tone=2
                    for(const [a,b,w,h] of ledges[v]){
                        const dx=Math.abs(x-a), dy=(y-b+24)%16-8
                        const r=(Math.min(dx,16-dx)/w)**2+((dy+.5*Math.sin(x*phase*2))/h)**2
                        if(r<1) tone=dy<0 && r>.60 && x%5!==v ? 5 : dy<-.3 ? 4 : 3
                    }
                    if(rand()<.13) tone += rand()<.6 ? -1 : 1
                    return reef[tone]
                })
                for(const [x,y] of [[2+v,4+v],[11-v,11-v]]){
                    dot(x,y,reef[1]); dot(x+1,y,reef[1])
                    dot(x,y+1,reef[1]); dot(x+1,y+1,reef[3])
                    dot(x,y+2,reef[4])
                }
            } else if (name==='nacre') {
                // Keep the edge phase shared between shells, vary the growth lines inside.
                fill((x,y)=>{
                    const bend=.20+.80*Math.sin(x*phase/2)*Math.sin(y*phase/2)
                    const phi=2*y*phase+Math.cos(x*phase)*1.5+Math.sin(2*x*phase)*.7
                    const band=Math.cos(phi+bend*2.7*Math.sin(x*phase+v*1.6+y*.29))
                    const sheen=Math.sin((x-y)*phase+v*1.3)
                    const light=2.26+band*1.21+sheen*.36+rand()*1.8
                    if(light>3.7 && sheen>.52 && rand()<.52)return light>4.5?'d5e7e5':'bdd4d8'
                    if(light>3.5 && sheen<-.46 && rand()<.58)return light>4.3?'f1dce0':'dcc5d4'
                    return pick(shell,light)
                })
            } else throw Error(name)
        })
    }
    json(assets+'blockstates/'+name,{variants:{'':models}})
}
