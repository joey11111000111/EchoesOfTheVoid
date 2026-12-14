// "The Lights We Left", original score for Inverted Peaks.
// Three detuned felt strings per key, bowed harmonics and a distant glass answer.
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

init(152)
const answer=[[0,66,.46],[1.18,69,.39],[1.92,71,.5],[3.58,64,.28],[5.1,62,.45]]
const crest=[[0,78,.58],[.87,76,.42],[1.42,74,.49],[2.61,81,.57],[3.89,78,.36],[5.62,76,.43]]
const falling=[[0,74,.54],[.63,73,.39],[1.56,71,.43],[3.1,66,.41],[4.56,69,.36]]
phrase(1.2,call)
phrase(8.7,answer)
phrase(17.2,call,0,.8,'felt',1.14)
phrase(25.6,falling)
phrase(32.4,[[0,67,.39],[1.4,66,.36],[2.26,62,.46],[4.1,64,.29]])
phrase(41.8,call,12,.34,'glass',1.35)
phrase(50.7,answer,0,.76)
phrase(58.7,[[0,66,.38],[.84,69,.42],[1.73,74,.45],[3.16,76,.47],[5.27,73,.33]])
phrase(68.1,call,0,.86,'felt',.94)
phrase(74.6,crest)
phrase(82.1,falling)
phrase(89.5,call,12,.41,'glass')
phrase(90.3,call,0,.95)
phrase(97.1,crest,0,.87)
phrase(104.7,[[0,76,.56],[1.4,74,.49],[2.3,73,.36],[3.81,71,.41],[5.62,69,.38]])
phrase(116.9,answer,12,.26,'glass',1.29)
phrase(128.7,call,0,.74,'felt',1.33)
phrase(138,[[0,66,.36],[1.28,64,.28],[3.72,62,.31],[5.84,69,.17]])
// The left hand grows from single incomplete intervals to a travelling eighth-note figure.
const chords=[
 [2,43,50,59,66],[9,38,45,54,64],[16.4,35,42,50,57],[24,45,52,61,64],
 [31.3,40,47,55,62],[38.8,43,50,59,66],[49.1,38,45,54,61],[56.9,42,49,57,64],
 [66.9,43,50,59,66],[74.1,38,45,54,64],[81.3,35,42,50,57],[88.8,43,50,59,66],
 [96.4,38,45,54,61],[103.9,45,52,59,64],[112.2,40,47,55,62],[120.7,43,50,59,66],
 [130,43,50,59,66],[137.7,38,45,54,64]]
chords.forEach(([at,bass,fifth,third,ninth],index)=>{
    const moving=index>=6&&index<14
    const scale=moving?.96:index===5||index===15?.32:.67
    if(index!==15)phrase(at,[[0,bass,.58],[.15,fifth,.32],[.41,third,.24]],0,scale)
    if(moving)phrase(at,[[1.65,fifth,.27],[2.37,third,.2],[3.08,ninth,.21],[4.66,third,.24],[5.23,fifth,.21]],0,scale)
    note(at-.9,bass,.49*scale,'choir',12,-.14)
    note(at+.8,fifth,.32*scale,'choir',10,.29)
    if(index>1)note(at+1.9,ninth,.19*scale,'choir',9,.15)
})
for(const [at,key,len,bend,vol] of [[12,50,10,-.04,.23],[19,54,9,-.009,.24],
    [26,52,10,.013,.21],[35,47,12,-.055,.25],[45,45,11,.05,.14],[52,50,9,-.018,.28],
    [58,54,12,-.02,.3],[67,59,9,-.03,.33],[73,57,8,.014,.29],[78,54,10,.01,.25],
    [84,50,10,-.035,.33],[90,55,9,-.015,.32],[96,57,11,.014,.38],[104,52,11,.04,.32],
    [113,47,13,-.06,.23],[121,43,12,-.018,.18],[132,50,12,-.013,.16]])
    note(at,key,vol,'bow',len,-.26,bend)
encode('soundings',.62)
