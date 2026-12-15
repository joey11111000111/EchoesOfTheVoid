// One long, moving call. Its high harmonics linger after the throat falls quiet.
import {spawnSync} from 'node:child_process'
import {random,assets} from './pixels.mjs'
const rate=44100,samples=new Float32Array(7.6*rate)
const {sin,PI,exp}=Math
const tau=2*PI
const bloom=(t,width)=>exp(-((t/width)**2))
const rise=u=>.5-.5*Math.cos(PI*Math.max(0,Math.min(1,u)))
let p=0,q=0,deep=0
for(let i=0;i<samples.length;i++){
    const t=i/rate
    const f=84+63*rise((t-.18)/1.85)-38*rise((t-2.32)/2.04)-32*rise((t-4.52)/1.38)
        +2.6*sin(4*t)+.85*sin(12.3*t)+.36*sin(24*t)
    p+=tau*f/rate
    deep+=tau*(72.9+.57*sin(2.4*t))/rate
    q+=tau*(2.014*f+42*bloom(t-1.42,.51)-8*bloom(t-3.1,.71))/rate
    const body=rise(t/.93)*rise((6.24-t)/3.48)
    const cry=rise((t-.47)/1.15)*rise((4.7-t)/2.18)
    samples[i]=body*(.34*sin(p)+.12*sin(2*p+.48*sin(3*t))+.06*sin(3*p)+.19*sin(deep))
        +cry*(.132*sin(q)+.048*sin(2*q)+.03*sin(3*q)*bloom(t-2,.67))
}

// Staggered vowels on the same overtone series. Each voice drifts independently.
for(const [ratio,start,end,gain] of [[6,0,3.8,.064],[9,.04,3.1,.037],[3,.78,6.1,.081],
        [4,1.18,6.76,.114],[6,1.8,7.16,.077],[8,2.5,6.96,.053],[12,3,6.46,.017]]){
    for(let j=0;j<6;j++){
        let phase=tau*random()
        const offset=phase,detune=(j-2.5)*.0019,delay=random()*.22
        for(let i=Math.floor((start+delay)*rate);i<end*rate;i++){
            const t=i/rate-start-delay,u=t/(end-start-delay)
            const f=73.42*ratio*(1+detune+.0022*sin(4*t+offset)+.0017*sin((26+j)*t+offset)
                -.02*exp(-3*t))
            phase+=tau*f/rate
            const env=rise(u/(start<.1 ? .19 : .39))*rise((1-u)/.56)
            samples[i]+=gain*.41*env*(sin(phase)+.28*sin(2*phase)+.09*sin(3*phase))
        }
    }
}

// Diffuse reflections with a soft tail, in mono for entity-based positioning.
for(const delay of [1567,2281,3079,4051,5827,8521,12109]){
    let low=0
    for(let i=delay;i<samples.length;i++){
        low+=.17*(samples[i-delay]-low)
        samples[i]+=.22*low
    }
}
let peak=0
for(const x of samples) peak=Math.max(peak,Math.abs(x))
for(let i=0;i<samples.length;i++) samples[i]*=.74/peak*rise((samples.length-i)/rate/.8)
const enc=spawnSync(process.argv[2]||'ffmpeg',['-loglevel','error','-y','-f','f32le','-ar',String(rate),
    '-ac','1','-i','-','-c:a','libvorbis','-q:a','5',assets+'sounds/whale_reply.ogg'],{input:Buffer.from(samples.buffer)})
if(enc.status!==0) throw enc.error||new Error(String(enc.stderr))
