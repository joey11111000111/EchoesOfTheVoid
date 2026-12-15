// What the Sea Remembers. The sixth opens like a breath, then falls by a semitone.
import {returningTideBass} from './soundings.mjs'
import {orchestra} from './sea-orchestra.mjs'

const {note,finish}=orchestra(156)
returningTideBass(note)

// Seconds from first pickup, pitch, held length, accent.
const call=[[0,64,1.35,.61],[1.32,72,3.54,1],[4.62,71,1.06,.73],[5.53,69,3.92,.8]]
const answer=[[0,69,1.4,.62],[1.15,76,3.25,.95],[4.16,74,1.75,.78],[5.63,72,2.4,.85],
    [7.85,71,1.42,.59],[9.06,69,3.68,.74]]
function phrase(at,notes,gain,kind='string',pace=1,shift=0){
    notes.forEach(([dt,key,len,v],i)=>{
        const struck=kind==='felt'
        note(at+dt*pace,key+shift,struck?5.8:len*pace+.15,gain*v,struck?.27:-.04,kind,i===1?-.34:.07)
    })
}
function keys(at,line,vol=.09,step=1.64) {
    line.forEach((key,i)=>{
        if(key) note(at+i*step+.048*Math.sin(i*3.84),key,6.7,vol*(i%3===0?1:.73),.31,'felt')
    })
}

phrase(4.65,call,.244,'felt')
phrase(14.55,answer,.19,'string')
phrase(15.91,answer.slice(1,4),.087,'felt',1,-12)
keys(17,[53,60,64,0,60,55])
keys(24.61,[76,74,72,71,69],.094,.62)
keys(28.6,[48,55,62,64,67,0,64,62])
phrase(30.8,call,.183,'string',1.14)
phrase(32.22,call.slice(1),.101,'voice',1.14)
phrase(42,[[0,67,1.6,.64],[1.55,74,2.35,.88],[3.58,72,2,.75],[5.43,67,3.7,.67]],.227,'felt')
note(46,60,9,.044,-.45,'bell')

// Where the old G bass slips to B flat, keep the high line suspended on A.
keys(52,[50,57,65,0,62,57],.108,1.89)
phrase(53,[[0,62,1.82,.62],[1.76,69,4.2,1],[5.63,67,2.63,.8],[8.02,65,3.14,.73]],.16,'voice')
phrase(64.1,[[0,65,1.5,.7],[1.42,72,3.4,.96],[4.68,71,1.45,.65],[5.91,69,2.2,.83],
    [8,67,1.62,.65],[9.47,65,2.85,.68]],.205)
keys(64,[50,57,64,65,69,64,62],.097)
keys(68.9,[76,77,76,0,72,69],.104,.51)
phrase(75.66,answer,.201,'felt',1.26)
phrase(75.66,answer,.126,'voice',1.26,-12)
keys(78,[53,60,64,69,67,64,60,0,55],.1,1.9)

keys(90.35,[69,72,76,79,76,74],.103,.76)

// First statement above the original call. Hold the harmony against the descent.
phrase(94.8,call,.211,'string',1.05,7)
phrase(94.81,call,.149,'felt',1.05,7)
note(96.1,64,7.3,.102,.13,'voice')
keys(96.4,[48,55,62,64,67,64,62],.105,1.52)
const crest=[[0,72,1.54,.71],[1.33,81,3.81,1],[4.85,79,2.1,.85],[6.76,76,2.2,.8],
    [8.8,74,3.47,.73],[12,71,2.5,.57]]
phrase(105.4,crest,.193)
phrase(105.43,crest,.146,'voice',1,-12)
keys(108.9,[55,62,67,69,74,71,62],.118,1.65)
keys(116.68,[79,76,74,71,67],.128,.72)
phrase(120.18,call,.181,'string',1.43)
phrase(120.18,call,.151,'felt',1.43)
note(121.95,76,6.25,.076,.23,'voice')
keys(122,[45,52,59,60,64,59,57],.085,1.9)

// Last question at the keyboard, without the answering voice.
phrase(135.24,call,.197,'felt',1.39)
note(138,72,9,.038,-.46,'bell')
keys(143,[67,64,60],.116,2.13)
finish('sea_memory',.62,.135)
