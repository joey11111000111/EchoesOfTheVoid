// The harbour bell. The score is in soundings.mjs.
import {spawnSync} from 'node:child_process'
import {assets,random} from './pixels.mjs'
const sr=44100, tau=2*Math.PI, sin=Math.sin
let l,r
function init(seconds){
    l=new Float32Array(seconds*sr); r=new Float32Array(l.length)
}
function note(start,midi,amp,kind='felt',duration=7,pan=(midi-62)*.013,bend=0){
    const freq=440*2**((midi-69)/12), offset=Math.round(sr*start)
    const glass=kind==='glass', felt=kind==='felt', bow=kind==='bow'
    const voice=new Float32Array(Math.round(duration*sr))
    const harmonics=glass?[1,.3,.11,.08,.04]:felt?[1,.55,.31,.16,.12,.07,.07,.033,.026,.015]:
        bow?[1,.4,.32,.16,.09,.075,.05,.024]:[1,.26,.16,.083,.045]
    const tones=glass?[0,3.8]:felt?[-1.95,0,2.4]:bow?[-2.8,1.3]:[-6,-1,4,8]
    // A resonant string rings in two stages. Its higher modes die away first.
    for(const cents of tones) for(let j=1;j<=harmonics.length;j++){
        const w=tau*freq*j*Math.sqrt(1+(glass?.00052:felt?.00011:.000003)*j*j)*2**(cents/1200)/sr
        if(w>1.8)continue
        const am=harmonics[j-1]*(.94+random()*.12)/tones.length
        const mod=bow?.0028:.0012, startPhase=random()*tau
        let phase=(felt||glass)?random()*.27:startPhase
        let decay=am
        const fall=Math.exp(-(glass?.49+j*.22:felt?.48+.052*j*j+freq*.00024:.03)/sr)
        for(let i=0;i<voice.length;i++){
            const t=i/sr,u=i/voice.length
            if(felt||glass)phase+=w
            else phase+=w*(1+mod*sin(29*t+startPhase)*sin(Math.PI*u)+bend*(1-u)**5)
            voice[i]+=sin(phase)*decay
            decay*=fall
        }
    }
    const a=amp*Math.sqrt(1-pan), b=amp*Math.sqrt(1+pan)
    let noise=0, hammer=0, body=0
    for(let i=0;i<voice.length && i+offset<l.length;i++){
        const t=i/sr,u=i/voice.length
        noise+=.16*(random()-.5-noise)
        hammer+=.065*(noise-hammer)
        const env=felt||glass ? (1-Math.exp(-t*(felt?160:440)))*Math.min(1,6*(1-u)) :
            sin(Math.PI*u)**1.6*(1+.035*sin(4*t))
        const x=voice[i]+(felt?.76*hammer*Math.exp(-32*t):bow?.046*noise:0)
        body+=.37*(x-body)
        l[i+offset]+=a*env*body
        r[i+offset]+=b*env*body
    }
}
function encode(name,volume,mono=false){
    // Early reflections and eight unequal, damped feedback paths.
    const left=l.slice(),right=r.slice()
    for(const [ms,mix] of [[43,.12],[71,.11],[113,.087],[151,.078],[197,.07],[239,.064],[293,.056],[359,.05]]){
        let a=0,b=0
        const delay=Math.round(sr*ms/1000), gain=.78-ms*.00065
        const dl=new Float32Array(delay),dr=new Float32Array(delay)
        for(let k=0;k<l.length;k++){
            const n=k%delay
            a+=.26*(dl[n]-a); b+=.23*(dr[n]-b)
            dl[n]=left[k]+gain*(.8*a-.6*b)
            dr[n]=right[k]+gain*(.6*a+.8*b)
            l[k]+=b*mix; r[k]+=a*mix
        }
    }
    const out=new Float32Array(l.length*(mono?1:2))
    let max=0
    for(let i=0;i<l.length;i++){
        const fade=Math.min(1,(l.length-i)/sr/(mono?.5:4))
        if(mono)out[i]=(l[i]+r[i])*.5*fade
        else {out[i*2]=l[i]*fade; out[i*2+1]=r[i]*fade}
    }
    for(const sample of out)max=Math.max(max,Math.abs(sample))
    for(let i=0;i<out.length;i++)out[i]=volume*Math.tanh(1.38*out[i]/max)
    const result=spawnSync(process.argv[2]||'ffmpeg',['-hide_banner','-loglevel','error','-y','-f','f32le',
        '-ar',String(sr),'-ac',mono?'1':'2','-i','-','-c:a','libvorbis','-q:a','5',assets+'sounds/'+name+'.ogg'],
        {input:Buffer.from(out.buffer)})
    if(result.status!==0)throw result.error||new Error(String(result.stderr))
}
// A hand-played call and its delayed answer. The lamp remembers only this fragment.
const call=[[0,69,.55],[.79,74,.62],[1.23,76,.31],[2.65,71,.52],[4.36,69,.34]]
function phrase(at,notes,shift=0,level=1,kind='felt',pace=1){
    for(const [offset,key,v] of notes)
        note(at+offset*pace+random()*.025,key+shift,level*v,kind,kind==='glass'?5:7)
}
init(7)
phrase(.02,call,0,1,'glass',.68)
encode('last_bell',.46,true)
