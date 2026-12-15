// Soundings — Returning Tide. Preserve the old cello line beneath a plucked, then bowed reply.
import {spawnSync} from 'node:child_process'
import {assets,random} from './pixels.mjs'
const rate=44100, pi=Math.PI, tau=2*pi
function render(name, seconds, peak, compose) {
    const a=new Float32Array(seconds*rate*2)
    function note(when, key, len, volume, pan, kind='bow', bend=0) {
        const f=440*2**((key-69)/12)
        let phase=0, breath=0
        for(let i=0;i<rate*len;i++){
            const t=i/rate, u=t/len, k=2*(Math.floor(rate*when)+i)
            const swell=Math.sin(pi*u)**2
            breath+=.045*(random()-.5-breath)
            phase+=tau*f/rate*2**((bend*(1-u)**3 + .038*swell*Math.sin(t*29+key))/12)
            const p=phase
            let sample
            if(kind==='harp') {
                const attack=(1-Math.exp(-t*145))*(1-u)**1.4
                sample=attack*(.84*Math.sin(p)+.33*Math.sin(2.0007*p)*Math.exp(-1.6*t)
                    +.21*Math.sin(3.002*p)*Math.exp(-.6*t)+.18*Math.sin(p*1.0018+.2)
                    +.12*Math.sin(5.012*p)*Math.exp(-4*t)+.3*breath*Math.exp(-25*t))*Math.exp(-.44*t)
            } else if(kind==='sing') {
                const arc=(1-Math.exp(-4*t))*Math.min(1,(1-u)*2.1)**1.8
                sample=arc*((.78+.22*swell)*Math.sin(p)+.15*Math.sin(2*p+.1)
                    +.08*Math.sin(3*p+.28)+.08*Math.sin(p*.998)+.056*breath)
            } else if(kind==='glass') sample=(1-Math.exp(-11*t))*Math.exp(-.58*t)*(1-u)*
                (Math.sin(p)+.36*Math.sin(2.003*p)+.14*Math.sin(3.976*p)*Math.exp(-t))
            else if(kind==='pipe') sample=swell*(Math.sin(p)+.37*Math.sin(1.002*p)+.12*Math.sin(3*p))
            else sample=swell*((1+breath)*Math.sin(p)+.38*Math.sin(2*p+.45*Math.sin(2*t))+
                .29*Math.sin(3*p)+.11*Math.sin(4*p)+swell*.12*Math.sin(5.001*p)+.14*breath)
            a[k]+=sample*volume*Math.sqrt(1-pan)
            a[k+1]+=sample*volume*Math.sqrt(1+pan)
        }
    }
    compose(note,a)
    for(const [delay,gain] of [[.107,.23],[.263,.29],[.673,.24],[1.474,.19],[2.013,.09]]){
        let l=0,r=0
        for(let i=2*Math.floor(delay*rate);i<a.length;i+=2){
            const d=i-2*Math.floor(delay*rate)
            l+=.17*(a[d]-l); r+=.17*(a[d+1]-r)
            a[i]+=gain*r; a[i+1]+=gain*l
        }
    }
    let max=0
    for(let i=0;i<a.length;i++){
        a[i]*=Math.min(1,(a.length-i)/(4*rate),i/(3*rate))
        max=Math.max(max,Math.abs(a[i]))
    }
    for(let i=0;i<a.length;i++)a[i]*=peak/max
    const enc=spawnSync(process.argv[2]||'ffmpeg',['-hide_banner','-loglevel','error','-y','-f','f32le',
        '-ar',String(rate),'-ac','2','-i','-','-c:a','libvorbis','-q:a','4',assets+'sounds/'+name+'.ogg'],
        {input:Buffer.from(a.buffer)})
    if(enc.status!==0)throw enc.error||new Error(String(enc.stderr))
}
if(import.meta.main && !process.argv.includes('--score'))render('hollow_tide',55,.099,(note,a)=>{
    for(let ch=0;ch<2;ch++){
        let f=0,g=0,h=0
        for(let k=ch;k<a.length;k+=2){
            f+=.055*(random()-.5-f);g+=.018*(f-g);h+=.006*(g-h)
            a[k]=(g-h)*(.49+.18*Math.cos(k/rate*.23)+.14*Math.sin(k/rate*.39+ch))
        }
    }
    note(6,38,12,.028,-.42,'pipe',-2)
    note(11,50,8,.014,.3,'bow',.75)
    note(34,45,13,.022,.47,'pipe',-1)
})

export function returningTideBass(n) {
    // A minor, Fmaj7, C, G, Dm9. Leave the low fifth out when the cello is present.
    const chords=[[0,33,48,59],[13,29,45,52],[28,36,52,62],[50,31,46,57],
        [63,26,41,52],[76,29,45,55],[96,36,52,62],[109,31,47,57],[121,33,48,59],
        [135,36,52,57]]
    for(const [start,root,third,top] of chords){
        n(start,root,17,.14,0,'pipe')
        n(start+1,root+19,14,.079,-.31,'pipe')
        n(start+3,third,13,.125,.28)
        n(start+6,top,10,.085,.4,'pipe')
    }
    for(const [start,key,len,bend] of [[3,52,8,-2],[9,57,9,-.4],[15,55,7,1],[19,52,10,0],
        [30,50,10,2],[36,48,9,.5],[53,46,8,-4],[58,53,9,-1],[65,52,10,.5],[73,50,9,1],
        [80,45,10,-1],[97,55,10,-3],[105,62,7,-.5],[110,59,9,1],[117,55,9,1],[124,52,12,-.5],
        [136,55,10,.12],[141,52,10,-.04]])n(start,key,len,.245,-.21,'bow',bend)
}

if(import.meta.main) render('soundings',156,.56,n=>{
    returningTideBass(n)
    const home=[[0,69,2.4],[1.85,74,1.3],[2.65,76,3.8],[5.7,71,2.2],[7.38,69,4.4]]
    const echo=[[0,72,2.2],[1.58,76,1.7],[2.67,79,3.1],[5,76,2.7],[7.02,74,4.3]]
    function play(at,line,amp,voice='harp',pace=1,transpose=0){
        line.forEach(([dt,key,len],k)=>{
            const arch=[.78,.52,.94,.71,.64,.59,.56][k]
            n(at+dt*pace,key+transpose,voice==='harp'?6:len*pace,amp*arch,
                voice==='harp'? .31-.09*(k%3):.12,voice,voice==='sing'?-.085:0)
        })
    }
    play(6.7,home.slice(0,3),.20)
    play(17,home,.24,'harp',1.22)
    play(30,echo,.215)
    play(36.8,home,.13,'sing',1.24)
    play(51,[[0,62,3],[2,67,3],[4,69,4],[7,65,4]],.155)
    play(63.3,home,.255)
    play(65.1,home,.112,'sing',1.06,12)
    play(75.8,[[0,77,3.6],[3,76,2.2],[4.4,72,3.9],[7.7,69,4.9]],.168,'sing',1.27)
    play(83.4,echo,.176,'harp',1.24,-12)
    play(95.2,echo,.205,'sing',1.13)
    play(97.1,home,.254,'harp',1.13)
    play(108.8,[[0,79,3],[2.36,81,2.1],[3.85,83,3.4],[6.68,79,2.4],[8.46,74,4.2]],.14,'sing')
    play(121.5,home,.164,'sing',1.32)
    play(123,home,.211,'harp',1.32,-12)
    play(135,[[0,72,4],[2.6,76,3],[4.4,79,3],[7.2,76,3],[9.8,72,4]],.185)
    for(const [start,keys] of [[14,[76,71]],[42,[79,76]],[92,[69,76,79]],[143,[79,76,72]]])
        keys.forEach((key,i)=>n(start+[0,1.7,3.7][i],key,8,.066,-.46,'glass'))
})
