// Offline instruments for the two Peaks scores. No samples or run-time synthesis.
import {spawnSync} from 'node:child_process'
import {assets,random} from './pixels.mjs'

const rate=44100, tau=2*Math.PI, sin=Math.sin, exp=Math.exp
const jitter=()=>random()-.5
const hz=key=>440*2**((key-69)/12)
const size=4096
const wave=new Float32Array(size)
for(let i=0;i<size;i++) wave[i]=sin(i*tau/size)

// Harmonics near the vowel formants stay strong as the choir changes pitch.
function spectrum(kind,f) {
    const table=new Float32Array(size)
    for(let n=1;n<=Math.min(32,11500/f);n++){
        const bell=(center,width)=>exp(-(((n*f-center)/width)**2))
        let gain=1/n
        if(kind==='voice') gain*=.1+1.25*bell(650,225)+.57*bell(1120,170)+.28*bell(2850,310)
        if(kind==='string' || kind==='short')
            gain*=.54+.7*bell(460,245)+.34*bell(1100,220)+.55*bell(2450,660)
        if(kind==='horn') gain*=1.6*bell(390,400)+.15*bell(1190,680)
        if(n===1) gain=Math.max(.85,gain)
        const offset=Math.floor(size*jitter())
        for(let i=0;i<size;i++) table[i]+=gain*wave[(n*i+offset)&(size-1)]
    }
    return table
}
const cache=new Map()
export function orchestra(seconds) {
    const samples=new Float32Array(2*rate*seconds)
    function add(start,len,level,pan,source){
        const l=level*Math.sqrt(1-pan),r=level*Math.sqrt(1+pan)
        const offset=Math.round(start*rate), count=Math.min(Math.round(rate*len),samples.length/2-offset)
        for(let i=0;i<count;i++){
            const x=source(i/rate,i/count),j=2*(offset+i)
            samples[j]+=l*x
            samples[j+1]+=r*x
        }
    }
    function note(when,key,len,level,pan,kind='bow',bend=0){
        const f=hz(key)
        let phase=0,air=0
        if(kind==='pipe'||kind==='bow') {
            // Same slow bow and low fifths as Returning Tide.
            add(when,len,level,pan,(t,u)=>{
                const swell=sin(Math.PI*u)**2
                air+=.045*(jitter()-air)
                phase+=tau*f/rate*2**((bend*(1-u)**3+.038*swell*sin(t*29+key))/12)
                const p=phase
                return swell*(kind==='pipe'?sin(p)+.37*sin(1.002*p)+.12*sin(3*p):
                    (1+air)*sin(p)+.38*sin(2*p+.45*sin(2*t))+.29*sin(3*p)+.11*sin(4*p)+
                    swell*.12*sin(5.001*p)+.14*air)
            })
        } else if(kind==='felt'||kind==='bell'){
            add(when,len,level,pan,(t,u)=>{
                const p=t*tau*f
                air+=.28*(jitter()-air)
                const env=(1-exp(-t*190))*(1-u)**1.4
                if(kind==='bell') return env*exp(-.19*t)*(.78*sin(p)+.31*sin(1.503*p)+
                    .43*sin(2.007*p)+exp(-1.3*t)*(.24*sin(2.716*p)+.19*sin(4.09*p)+.34*air))
                return env*exp(-.34*t)*(.69*sin(p)+.32*sin(p*1.0019+.13)+
                    .32*sin(2.0006*p)*exp(-t)+.19*sin(3.003*p)*exp(-1.5*t)+
                    .11*sin(4.008*p)*exp(-3*t)+.06*sin(6.018*p)*exp(-5*t)+.7*air*exp(-52*t))
            })
        } else {
            const id=kind+key
            if(!cache.has(id)) cache.set(id,spectrum(kind,f))
            const table=cache.get(id), short=kind==='short', choir=kind==='voice'
            const voices=short?2:choir?6:4
            for(let j=0;j<voices;j++){
                const spread=(j+.5)/voices-.5, vibrato=31+jitter()*6, start=random()*tau
                const speed=f*size/rate*(1+spread*.009+jitter()*.002)
                let pos=random()*size,noise=0
                const attack=short ? .022 : Math.min(len*.38,choir ? .54 : kind==='horn' ? .11 : .39)
                add(when+random()*(short ? .013 : .055),len,level/Math.sqrt(voices),pan+spread*.83,(t,u)=>{
                    const v=Math.min(1,t*1.6)*(choir ? .0048 : .0031)*sin(vibrato*t+start)
                    pos=(pos+speed*(1+v+bend*.05776*exp(-t*10)))%size
                    const a=Math.min(1,t/attack),b=Math.min(1,(1-u)*len/Math.min(len*.42,choir ? .55 : .35))
                    const env=sin(a*1.571)*b*b*(short?exp(-2.2*u):.57+.43*sin(Math.PI*u))
                    noise+=.14*(jitter()-noise)
                    const k=Math.floor(pos),bright=table[k]+(pos-k)*(table[(k+1)%size]-table[k])
                    const mix=short ? .98 : choir ? .75 : .36+.4*env
                    return env*((1-mix)*wave[k]+mix*bright+noise*(short ? .55 : .13))
                })
            }
        }
    }
    function drum(when,f,level,pan=0){
        let noise=0,low=0
        add(when,1.9,level,pan,(t,u)=>{
            noise+=.36*(jitter()-noise)
            low+=.032*(noise-low)
            const p=tau*(f*t+1.45*(1-exp(-52*t))+1.6*(1-exp(-9*t)))
            return (1-exp(-620*t))*(1-u)*(exp(-4.3*t)*(sin(p)+.48*sin(1.55*p)+.32*sin(2.14*p))
                +low*exp(-7*t)*6+noise*exp(-31*t)*1.3)
        })
    }
    function finish(name,peak,wet,fade=4){
        // Eight coupled delays. Reflect about the mean and darken each trip through the room.
        const lines=[1559,1867,2137,2381,2683,2939,3299,3671].map(n=>new Float32Array(n))
        const lp=new Float64Array(8)
        let max=0
        for(let i=0;i<samples.length;i+=2){
            let sum=0,left=0,right=0
            for(let j=0;j<8;j++){
                const line=lines[j]
                lp[j]+=.41*(line[(i/2)%line.length]-lp[j])
                sum+=lp[j]
                if(j&1) left+=lp[j];else right+=lp[j]
            }
            for(let j=0;j<8;j++){
                const line=lines[j]
                line[(i/2)%line.length]=samples[i+(j&1)]*(j&2?1:-1)+.865*(sum*.25-lp[j])
            }
            const gain=Math.min(1,i/(.018*rate),(samples.length-i)/(2*rate*fade))
            samples[i]=gain*(samples[i]+wet*left)
            samples[i+1]=gain*(samples[i+1]+wet*right)
            max=Math.max(max,Math.abs(samples[i]),Math.abs(samples[i+1]))
        }
        if(!(max>0)) throw new Error('Empty or invalid score')
        const scale=peak/max
        for(let i=0;i<samples.length;i++) samples[i]*=scale
        const enc=spawnSync(process.argv[2]||'ffmpeg',['-loglevel','error','-y','-f','f32le',
            '-ar',String(rate),'-ac','2','-i','-','-c:a','libvorbis','-q:a','5',assets+'sounds/'+name+'.ogg'],
            {input:Buffer.from(samples.buffer)})
        if(enc.status!==0) throw enc.error||new Error(String(enc.stderr))
    }
    return {note,drum,finish}
}
