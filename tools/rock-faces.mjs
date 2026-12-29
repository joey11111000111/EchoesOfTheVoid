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
                // Irregular porous limestone under a thin green crust.
                const cells=Array.from({length:23},()=>[rand()*16,rand()*16,rand()*3-1.5])
                fill((x,y)=>{
                    let tint=3.6+rand()*1.5
                    for(const [a,b,z] of cells) {
                        const dx=Math.abs(x-a), dy=Math.abs(y-b)
                        tint+=.78*z*Math.max(0,1-Math.hypot(Math.min(dx,16-dx),Math.min(dy,16-dy))/3.7)
                    }
                    return pick(reef,Math.min(5,tint-1.08))
                })
                for(let j=0;j<14;j++){
                    const x=Math.floor(rand()*15), y=Math.floor(rand()*15)
                    dot(x,y,reef[j%3===0?0:1])
                    if(rand()<.55)dot(x+1,y,reef[2])
                    dot(x,y+1,reef[rand()<.65?4:5])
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
