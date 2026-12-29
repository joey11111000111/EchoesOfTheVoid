import {item, sprite} from './pixels.mjs'

// Bronze cage ribs around a dark spindle, with reflected light on the grooves.
const colors = {
    k:'191427', v:'292039', p:'463251', m:'684968', l:'a984a0',
    r:'853746', c:'c45b42', g:'f29b41', y:'ffdc77', w:'fff1b1'
}
const rows = [
    '................',
    '.....mmmmmm.....',
    '...mmppvvppmm...',
    '..mllpvvvvppmk..',
    '..mlpvpyypvppk..',
    '.mplvygccgyvvpk.',
    '.mpvycwggycgvpk.',
    '.mvvgrgkkgrgvvk.',
    '.pvvcrckkcrcvvk.',
    '.kpvcrgyygrcvpk.',
    '.kpvvccggccvmpk.',
    '..kpvvprrpvmpk..',
    '..kkppvvvvlpkk..',
    '...kkppvvppkk...',
    '.....kkkkkk.....',
    '................'
]
item('music_disc_arena')
sprite('item/music_disc_arena', (_, fill) => fill((x,y) => colors[rows[y][x]]))
