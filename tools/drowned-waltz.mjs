// The Drowned Waltz. Six eighths alternate between three strokes and two.
import {orchestra} from './sea-orchestra.mjs'
const {note,drum,finish}=orchestra(120)
const beat=1.25/6
const time=(bar,i=0)=>.03+(6*bar+i)*beat
const dm=[38,45,50,53], bb=[34,41,46,50], g=[31,38,46,50], a=[33,40,49,52]
const eb=[39,46,51,55], f=[29,36,45,48], c=[36,43,48,52], dim=[37,43,46,52]
const verse=[dm,dm,bb,bb,g,eb,a,a], turn=[dm,c,bb,f,g,dm,eb,a]
const bridge=[bb,c,dm,dm,bb,g,dim,a]
const score=[verse,turn,verse,bridge,turn,bridge,verse,turn,bridge,verse,turn,verse].flat()
for(let bar=0;bar<96;bar++){
    const [root,fifth,mid,top]=score[bar], m=bar%8
    const hush=bar>=40 && bar<48, cut=bar===7 || bar===39 || bar===71 || bar===95
    const surge=bar>=72 || (bar>=24 && bar<40)
    const power=hush ? .35 : surge ? 1.15 : .93
    note(time(bar),root-12,cut?1:1.55,.27*power,0,'horn',-.23)
    if(m%2===0 || surge) note(time(bar),mid,1.48,.13*power,.18,'horn',-.34)
    if(!hush){
        const row=m%2?[root,mid,fifth,top,mid,fifth]:[root,fifth,mid,root,top,mid]
        for(let i=0;i<(cut?2:6);i++){
            const accent=i===0 || (m%2?i===3:i%2===0)
            note(time(bar,i),row[i],accent?.335:.214,(accent?.29:.16)*power,-.32,'short')
            if(surge || (bar>=8 && i%3===0))
                note(time(bar,i+.045),row[i]+12,.247,.135*power,.36,'short')
        }
        drum(time(bar),51,.55*power)
        if(!cut){
            drum(time(bar,m%2?3:4),74,.38*power,.21)
            if(surge || m===6) drum(time(bar,2),101,.26,-.32)
            if(m%2) drum(time(bar,5.04),90,.21,-.19)
            if(m===6) for(let i=0;i<4;i++) drum(time(bar,4+i/2),116,.12+i*.045,.32)
        }
    }
    if(m===0 || m===4) note(time(bar),mid+12,5,.134,.37,'bell')
    if(bar>=16 && !cut){
        note(time(bar),top+12,1.7,.117,-.22,'voice')
        if(surge) note(time(bar),mid+12,1.73,.106,.23,'voice')
    }
}

// The same upward sixth as the mountain theme, broken off by the downbeat.
const cry=[[0,69,2],[2,77,5],[6.8,76,1.5],[8,74,3.8],[12,69,2],[14,77,4],
    [18,79,2],[20,77,1.5],[21.5,74,2.4],[24,70,3],[27,74,3],[30,75,5.6],
    [36,76,2],[38,73,4],[42,69,3.7]]
const chase=[[0,74,3],[3,69,1.5],[4.5,72,1.5],[6,76,4],[10,79,2],[12,77,4],
    [16,74,2],[18,72,5],[24,70,1.5],[25.5,69,1.5],[27,67,3],[30,65,4],[34,69,2],
    [36,70,3],[39,67,3],[42,73,5.4]]
const rise=[[0,65,3],[3,70,3],[6,72,3],[9,76,3],[12,77,7],[19,76,2],[21,74,3],
    [24,77,3],[27,81,3],[30,82,5.8],[36,79,3],[39,76,3],[42,73,3],[45,69,2.7]]
function play(bar,line,kind,shift,gain) {
    for(const [i,key,len] of line)
        note(time(bar,i),key+shift,kind==='felt'?3.7:len*beat+.16,gain*(len<2?.73:1),
            kind==='horn' ? -.17 : .1,kind,len>3?-.46:-.12)
}
play(0,cry,'horn',-12,.31)
play(0,cry.slice(0,4),'voice',0,.19)
play(8,chase,'string',0,.226)
play(16,cry,'string',0,.249)
play(16,cry,'horn',-12,.192)
play(24,rise,'voice',0,.27)
play(24,rise,'string',-12,.225)
play(32,chase,'horn',-12,.27)
play(32,chase,'string',0,.227)
// A brief unaccompanied memory, then the drums come back under the held voice.
play(40,rise,'felt',-12,.23)
play(40,rise.slice(4),'voice',0,.201)
play(48,cry,'string',-12,.29)
play(48,cry,'voice',0,.211)
play(56,chase,'voice',0,.231)
play(64,rise,'string',0,.236)
play(72,cry,'string',0,.26)
play(72,cry,'horn',-12,.283)
play(80,chase,'voice',0,.242)
play(80,chase,'string',-12,.237)
play(88,cry,'horn',-12,.263)
play(88,cry,'voice',0,.239)
finish('drowned_waltz',.84,.103,.61)
