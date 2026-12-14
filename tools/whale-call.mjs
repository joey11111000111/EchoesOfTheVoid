import {sprite} from './pixels.mjs'

// A breaching fluke under a rising spark, with room for a small timer.
const fluke=[
'        3       ',
'       343      ',
'      34443     ',
'        3       ',
'   3        3   ',
'  34        43  ',
'  233      332  ',
'  12333  33321  ',
'  012223322210  ',
'   0112222110   ',
'     012210     ',
'      1221      ',
'     012210     ',
'    01222210    ',
'   0123333210   ',
'                ']
for(const [id,palette] of Object.entries({
    whale_call:['232447','375e89','3fcaca','a5fff0','ffdf84'],
    whale_rest:['262639','4c4e60','737686','a7acb4','c9cdd2']
}))sprite('gui/sprites/hud/'+id,(_,fill)=>fill((x,y)=>palette[fluke[y][x]]))
