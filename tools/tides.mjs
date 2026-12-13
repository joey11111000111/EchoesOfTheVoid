// "Tidelight" and the wind bed. Original additive synthesis, no external samples.
// Pass the path to an FFmpeg build with libvorbis as the first argument.
import {spawnSync} from 'node:child_process'
import {assets,random} from './pixels.mjs'
import {mkdirSync} from 'node:fs'

const sr=44100, tau=2*Math.PI
const sound=assets+'sounds/'
mkdirSync(sound,{recursive:true})
const encode=(name,a,peak)=>{
    let max=0
    for(const x of a) max=Math.max(max,Math.abs(x))
    for(let i=0;i<a.length;i++) a[i]*=peak/max
    const out=spawnSync(process.argv[2]||'ffmpeg',['-hide_banner','-loglevel','error','-y',
        '-f','f32le','-ar',String(sr),'-ac','2','-i','-','-c:a','libvorbis','-q:a','4',sound+name+'.ogg'],
        {input:Buffer.from(a.buffer)})
    if(out.status!==0) throw out.error||new Error(String(out.stderr))
}
// A loop of low-passed air and phase-locked, slowly crossing harmonics.
const wind=new Float32Array(2*sr*30)
for(let ch=0;ch<2;ch++) {
    let a=0,b=0,c=0
    for(let i=0;i<wind.length/2;i++) {
        const t=i/sr, u=t*tau/30
        a+=0.18*(random()-0.5-a)
        b+=0.09*(a-b)
        c+=0.009*(b-c)
        wind[2*i+ch]=(b-c)*(0.5-0.18*Math.cos(3*u+ch)-0.25*Math.cos(u))*
            Math.min(1,t*3,(30-t)*3) + 0.024*Math.sin(3300*u+Math.sin(4*u+ch))+
            0.013*Math.sin(4945*u+0.4*ch)*(1-Math.cos(2*u))
    }
}
encode('drift',wind,0.085)
const track=new Float32Array(2*sr*96)
function tone(start,midi,amp,pan,pad=false) {
    const f=440*2**((midi-69)/12), length=pad?18:10
    const off=Math.floor(start*sr), phase=tau*f/sr
    for(let i=0;i<length*sr && i+off<track.length/2;i++) {
        const t=i/sr, p=phase*i
        const env=pad ? Math.sin(Math.PI*t/length)**2 :
            (1-Math.exp(-45*t))*Math.exp(-0.65*t)*(1-t/length)
        const sample=amp*env*(pad?
            (Math.sin(p)+0.58*Math.sin(p*1.0018+0.4)+0.21*Math.sin(p*2.002)+0.11*Math.sin(p*3)):
            (Math.sin(p)+0.3*Math.sin(p*2.001)*Math.exp(-1.3*t)+
             (0.25*Math.sin(p*3.013)+0.09*Math.sin(p*5.48))*Math.exp(-3.7*t)))
        track[2*(i+off)]+=sample*(1-pan)
        track[2*(i+off)+1]+=sample*(1+pan)
    }
}
const harmony=[[38,45,57,64],[34,41,53,60],[41,48,57,64],[36,43,55,62],
    [31,43,58,65],[34,41,57,62],[38,45,53,60],[36,43,52,62],[38,45,57,64]]
const phrases=[
    [0,74,81,0,79,0,77],[0,0,72,74,0,0,69],[0,65,72,76,0,0,77,0,76],
    [74,0,67,0,0,0,0],[0,62,69,70,0,0,74,81],[0,79,0,77,0,74,72],
    [0,0,69,0,65,64,62],[0,67,0,72,0,76,0,79],[0,0,74,81,0,0,76,0,74]]
harmony.forEach((notes,k)=>{
    notes.forEach((n,j)=>tone(k*9.5+0.26*j,n,[0.25,0.125,0.085,0.05][j],[0,-0.23,0.34,-0.3][j],true))
    phrases[k].forEach((n,j)=>{
        if(n) tone(1.7+k*9.5+j*0.94+random()*0.13,n,0.42+random()*0.2,0.42*Math.sin(k+j))
    })
})
// Unequal cross-channel reflections with damping.
for(const [delay,gain] of [[0.141,0.28],[0.386,0.22],[0.721,0.16],[1.41,0.1]]) {
    let l=0,r=0
    const d=Math.floor(delay*sr)*2
    for(let i=d;i<track.length;i+=2) {
        l+=0.27*(track[i-d]-l)
        r+=0.27*(track[i-d+1]-r)
        track[i]+=gain*r
        track[i+1]+=gain*l
    }
}
encode('tidelight',track,0.52)
