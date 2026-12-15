// A splash of displaced air and a single descending whale call, positioned by the game.
import {spawnSync} from 'node:child_process'
import {random,assets} from './pixels.mjs'
const rate=44100,samples=new Float32Array(3.35*rate)
const {sin,PI,exp}=Math
let low=0,air=0,p=0
for(let i=0;i<samples.length;i++){
    const t=i/rate,u=(t-.47)/2.46
    air+=.35*(random()-.5-air)
    low+=.032*(air-low)
    const splash=(air-low)*1.25+low*4
    let x=.55*splash*(1-exp(-t*55))*exp(-t*7)
    for(const s of [.03,.117,.154,.24]){
        const v=t-s
        if(v>0) x+=.14*sin(2*PI*(230+840*s+1900*v)*v)*(1-exp(-v*220))*exp(-v*33)
    }
    if(u>0 && u<1){
        const f=91+89*exp(-(((u-.26)/.24)**2))-25*u+3*sin(24*u)+1.4*sin(53*u)
        p+=2*PI*f/rate
        const env=sin(PI*u)**.8
        x+=env*(.35*sin(p)+.22*sin(2*p+.4*sin(9*u))+.12*sin(3*p)+.055*sin(4*p)+
            .06*sin(5*p)*exp(-4*u)+.36*low)
    }
    samples[i]=x+(i>8300 ? .17*samples[i-8300]:0)
}
const enc=spawnSync(process.argv[2]||'ffmpeg',['-loglevel','error','-y','-f','f32le','-ar',String(rate),
    '-ac','1','-i','-','-c:a','libvorbis','-q:a','5',assets+'sounds/whale_reply.ogg'],{input:Buffer.from(samples.buffer)})
if(enc.status!==0) throw enc.error||new Error(String(enc.stderr))
