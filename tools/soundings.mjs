// "Soundings" — bowed harmonics, breath and a distant portamento. No sampled instruments.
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
            if(kind==='glass') sample=(1-Math.exp(-11*t))*Math.exp(-.58*t)*(1-u)*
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
render('hollow_tide',55,.099,(note,a)=>{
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
render('soundings',144,.5,n=>{
    for(const [start,root,third,top] of [[0,33,48,59],[13,29,45,52],[28,36,52,62],
        [50,31,46,57],[63,26,41,52],[76,29,45,55],[96,36,52,62],[109,31,47,57],[121,33,48,59]]){
        n(start,root,18,.48,0,'pipe')
        n(start+1,root+7,15,.22,-.31,'pipe')
        n(start+3,third,13,.16,.28)
        n(start+6,top,10,.1,.4,'pipe')
    }
    for(const [start,key,len,bend] of [[3,52,8,-2],[9,57,9,-.4],[15,55,7,1],[19,52,10,0],
        [30,50,10,2],[36,48,9,.5],[53,46,8,-4],[58,53,9,-1],[65,52,10,.5],[73,50,9,1],
        [80,45,10,-1],[97,55,10,-3],[105,62,7,-.5],[110,59,9,.4],[117,55,9,1],[124,52,12,-.5]])
        n(start,key,len,.34,-.16,'bow',bend)
    for(const [start,phrase] of [[13,[76,71,69]],[33,[67,74,76,71]],[69,[65,72,76]],[87,[69,64]],[112,[79,74,71]],[127,[76,71,69]]])
        phrase.forEach((key,i)=>n(start+[0,1.7,4.3,6.1][i],key,9,.16,.56*Math.cos(start+i),'glass'))
})
