// A distant voice heard first through its reflections. Mono so the game can position it.
import {spawnSync} from 'node:child_process'
import {random,assets} from './pixels.mjs'
const rate=44100,samples=new Float32Array(9*rate)
const {sin,cos,PI,exp}=Math
const tau=2*PI
const rise=u=>.5-.5*cos(PI*Math.max(0,Math.min(1,u)))
const rand=()=>random()-.5

// Overlapping breaths with drifting vowel resonances. No shared vibrato or repeated envelope.
function veil(f,start,length,gain,spread){
    for(let j=0;j<68;j++){
        const span=.45+random()*1.28
        const at=start+random()*(length-span)
        const pitch=f*(1+spread*(rand()+rand())),drift=f*spread*rand()
        let p=random()*tau
        const power=gain*(.28+random())*sin(PI*(at+.5*span-start)/length)**1.5
        const vowel=590+rand()*380
        const partial=n=>exp(-(((n*pitch-vowel)/240)**2))
        const b=.14+.54*partial(2),c=.07+.36*partial(3)
        for(let i=0,k=Math.floor(at*rate);i<span*rate;i++){
            const u=i/(span*rate)
            p+=tau*(pitch+drift*(u-.5))/rate
            samples[k+i]+=power*sin(PI*u)**2*(sin(p)+b*sin(2*p)+c*sin(3*p))
        }
    }
}
veil(415.3,0,4,.044,.019)
veil(622.25,0,5.6,.035,.025)
veil(830.61,.14,4.7,.015,.04)
veil(311.13,.53,7.44,.073,.014)
veil(369.99,1.56,6.65,.042,.016)
veil(554.37,2.52,5.98,.034,.022)
veil(739.99,3.55,4.84,.018,.024)

// The low call gradually comes into focus. Stretched harmonics separate into the veil.
for(const [octave,delay,level] of [[1,0,.24],[2,-.48,.088],[.5,.57,.103],[3,.41,.035]]){
    let p=random()*tau
    for(let i=0;i<samples.length;i++){
        const t=i/rate-delay
        const f=124+32*rise((t-.05)/2.86)-17*rise((t-3.3)/2.74)
        p+=tau*(octave*f+.42*sin(t*2.7+octave)+.11*sin(t*8.15))/rate
        const env=rise((t-.22)/2.04)*rise((7.02-t)/4.3)
        samples[i]+=env*level*(sin(p)+.21*sin(2*p+.6*sin(3*t))+.085*sin(3*p))
    }
}

// A thinner, gliding overtone rises away from the fundamental and dissolves into the upper voices.
let phase=0
for(let i=0;i<samples.length;i++){
    const t=i/rate
    const f=277+139*rise((t-.86)/1.4)-47*rise((t-2.6)/1.8)+2.4*sin(4*t)+.85*sin(15*t)
    phase+=tau*f/rate
    samples[i]+=.089*rise((t-1)/1.55)*rise((4.94-t)/2.1)*(sin(phase)+.18*sin(2*phase))
}

// Long diffuse reflections, including a reverse wash before the call.
function mist(backward,amount,feedback){
    const paths=[1777,2203,2689,3253,3767,4409,5101,5987].map(n=>new Float32Array(n))
    const damp=new Float64Array(paths.length)
    for(let i=0;i<samples.length;i++){
        const k=backward?samples.length-i-1:i
        let sum=0,wet=0
        for(let j=0;j<paths.length;j++){
            const line=paths[j]
            damp[j]+=.32*(line[i%line.length]-damp[j])
            sum+=damp[j]
            wet+=j&1 ? damp[j] : -damp[j]
        }
        for(let j=0;j<paths.length;j++){
            const line=paths[j]
            line[i%line.length]=feedback*(sum*.25-damp[j])+(j&2?samples[k]:-samples[k])
        }
        samples[k]+=wet*amount
    }
}
mist(true,.082,.85)
mist(false,.142,.887)
let peak=0
for(let i=0;i<samples.length;i++){
    samples[i]*=rise(i/rate/.52)*rise((samples.length-i)/rate/1.49)
    peak=Math.max(peak,Math.abs(samples[i]))
}
for(let i=0;i<samples.length;i++) samples[i]*=.74/peak
const enc=spawnSync(process.argv[2]||'ffmpeg',['-loglevel','error','-y','-f','f32le','-ar',String(rate),
    '-ac','1','-i','-','-c:a','libvorbis','-q:a','5',assets+'sounds/whale_reply.ogg'],{input:Buffer.from(samples.buffer)})
if(enc.status!==0) throw enc.error||new Error(String(enc.stderr))
