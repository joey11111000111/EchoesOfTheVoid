import {assets, data, item, json, sprite} from './pixels.mjs'
const {abs, max, min, hypot, cos, sin, atan2, round, PI}=Math
const block='echoes_of_the_void:block/'
const ink='0a1926', deep='102f38', jade='115245', green='188064', sea='30ad88',
      mint='7df9d2', white='e5fff5', bronze='875038', gold='dba955', sun='ffde91',
      stone='24243d', slate='3b395b', pearl='a299c1'
const paint=(name,fn)=>sprite('block/'+name,(_,fill)=>fill(fn),32,32)
const gleam=(x,y)=>(x*19+y*13)%7<2?sun:gold
const socket=(x,y,lit)=>{
    const a=abs(x-15.5),b=abs(y-15.5),r=hypot(a,b),d=a+b
    if(r>14.7) return d<23?gold:d<25?bronze:ink
    if(r>13.4) return deep
    if(r>12.2) return gleam(x,y)
    if(r>11.2) return ink
    const light=lit?mint:green
    if(d<=3) return lit?white:sea
    if(r<5.4) return x>y?light:lit?sea:jade
    if(r<6.4) return gold
    if(min(a,b)<1 || a===b) return light
    if(max(a,b)+.5*min(a,b)<9.7) return x<y?green:jade
    return deep
}
for(const name of ['tidal_basin','tidal_ready','tidal_prize'])
    paint(name,(x,y)=>name==='tidal_prize' && hypot(x-15.5,y-15.5)<6?white:socket(x,y,name!=='tidal_basin'))
paint('tidal_relief',(x,y)=>{
    const a=abs(x-15.5),b=abs(y-16),d=a*1.12+b
    if(y<2 || y>29) return ink
    if([2,4,26,29].includes(y)) return gleam(x,y)
    if(y===3 || y===27 || y===28) return bronze
    if(d<3.7) return x<16?white:mint
    if(d<5.2) return sea
    if(d<6.3) return ink
    if(d<7.7) return gleam(x,y)
    if(a>11) return a<13?gold:jade
    if(abs(y-8-a*.72)<.8 || abs(y-24+a*.72)<.8) return sea
    if(abs(y-16)<2) return green
    return (x+2*y)%7===0?deep:ink
})
paint('tidal_riser',(x,y)=>{
    const k=y%8
    if(k===1) return gleam(x,y)
    if(k===2) return bronze
    if(k===0 || k===7) return ink
    if(k===6) return deep
    return (x+k)%8<2?green:jade
})

// A single radial inlay in world pixel coordinates. Each of the five tiles below
// supplies a quadrant; blockstate rotations continue its curves over the seams.
const mosaic=(x,z,inner)=>{
    const a=abs(x),b=abs(z), r=hypot(x,z), angle=atan2(z,x)
    const edge=max(a,b), side=min(a,b)
    const rim=inner?48:80
    const border=min(rim-edge,inner?100:48-side)
    if(border<1) return ink
    if(border<2) return inner?sun:bronze
    if(border<3) return inner?gold:bronze
    const axis=angle-round(angle*4/PI)*PI/4
    const along=r*cos(axis), across=r*sin(axis)
    const tip=abs(cos(4*angle)-1)<1?rim-4:inner?60:63
    const start=inner?17:45
    const t=(along-start)/(tip-start)
    const leaf=abs(across)-(inner?8:10)*sin(PI*t)
    if(t>0 && t<1 && leaf<1.6){
        if(leaf>0) return inner?gold:bronze
        if(leaf>-1.2) return ink
        if(abs(across)<1 && t>.18 && t<.86) return inner?mint:sea
        if(abs(t-.55)*28+abs(across)<3) return inner?mint:sea
        if(!inner) return across>0?jade:green
        return across>0?(t>.54?green:jade):(t>.54?jade:sea)
    }
    const arc=inner?39:69
    if(abs(r-arc)<.8) return inner?gold:bronze
    if(abs(r-arc+3)<1) return inner?sea:green
    if(inner && abs(r-24)<1) return sun
    if(!inner && r>71) return abs(r-75)<1?pearl:slate
    if(abs(leaf-3)<.8 && t>0 && t<1) return green
    return (round(r+4*sin(8*angle))%7===0)?deep:inner?ink:stone
}

const cube=(from,to,top,side,bottom=side)=>{
    const [l,h,n]=from,[r,k,s]=to, faces={}
    const face=(texture,uv)=>({texture:'#'+texture,uv})
    faces.up=face(top,[l,n,r,s])
    faces.down=face(bottom,[l,16-s,r,16-n])
    for(const dir of ['north','south']) faces[dir]=face(side,[l,16-k,r,16-h])
    for(const dir of ['west','east']) faces[dir]=face(side,[n,16-k,s,16-h])
    return {from,to,faces}
}
const model=(name,elements,textures)=>json(assets+'models/block/'+name,{
    parent:'minecraft:block/block',textures:{particle:block+'tidal_relief',...textures}, elements})
const variants={}
for(const [id,[dx,dz]] of [[0,-1],[1,-1],[-1,-2],[0,-2],[1,-2]].entries()){
    const name='tidal_step_'+id, height=id<2?8:4
    paint(name,(x,z)=>mosaic(32*dx+x-15.5,32*dz+z-15.5,id<2))
    model(name,[cube([0,0,0],[16,height,16],'tile','rim')],{tile:block+name,rim:block+'tidal_riser'})
    for(let i=0;i<4;i++) variants['tile='+(5*i+id)]={model:block+name,y:90*i}
}
json(assets+'blockstates/tidal_step',{variants})
json(data+'loot_table/blocks/tidal_step',{type:'minecraft:block',pools:[{rolls:1,
    entries:[{type:'minecraft:item',name:'echoes_of_the_void:nacre'}]}]})

// A flared octagonal foot and lip leave the relief visible between the two bands.
const parts=[]
function course(h,k,inset,corner,side){
    const lo=inset,hi=16-inset
    parts.push(cube([lo,h,corner],[hi,k,16-corner],'top',side))
    for(const [a,b] of [[lo,corner],[16-corner,hi]])
        parts.push(cube([corner,h,a],[16-corner,k,b],'top',side))
}
course(0,2,0,2,'rim')
course(2,4,1,3,'rim')
course(4,12,2,4,'wall')
course(12,14,1,3,'rim')
course(14,16,0,2,'rim')
for(const x of [1,12]) for(const z of [1,12])
    parts.push(cube([x,4,z],[x+3,12,z+3],'rim','rim'))
model('tidal_basin',parts,{top:block+'tidal_basin',wall:block+'tidal_relief',rim:block+'tidal_riser'})
for(const name of ['tidal_ready','tidal_prize']) json(assets+'models/block/'+name,
    {parent:block+'tidal_basin',textures:{top:block+name}})
const offerings={}
for(let i=0;i<=16;i++) offerings['offerings='+i]={model:block+(i===16?'tidal_prize':i===15?'tidal_ready':'tidal_basin')}
json(assets+'blockstates/tidal_basin',{variants:offerings})
item('tidal_basin',true)
