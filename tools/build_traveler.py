"""Rebuild the original traveler filmstrip. Run with Python 3 and Pillow."""
from math import hypot
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw


CELL = (96, 72)
INK = "#211b2b"
HAIR = "#393246"
HAIR_LIGHT = "#65576d"
SHADOW = "#ae6c65"
SKIN = "#dfa07e"
LIGHT = "#ffcf9f"
SEA = "#386a69"
JADE = "#56998a"
MINT = "#88c1a6"
LINEN = "#ebdbc1"
DENIM = "#3d465c"
CUFF = "#66758a"
WINE = "#73334a"
RED = "#b24b60"
ROSE = "#e17b79"
LEATHER = "#654351"
GOLD = "#e0ad69"


def shifted(points, offset):
    x, y = offset
    return [(a + x, b + y) for a, b in points]


def ribbon(draw, offset, tail):
    """Two independently folding tails behind the shoulder."""
    x, y = offset
    tx, ty = tail
    draw.polygon([(44+x,32+y),(38+x,33+y),(34+x,37+y),(tx+4,ty+3),
                  (tx-1,ty+6),(tx+1,ty+1),(33+x,34+y),(38+x,31+y)], WINE)
    draw.polygon([(43+x,31+y),(38+x,29+y),(33+x,30+y),(tx,ty),
                  (tx-4,ty-2),(tx-2,ty+2),(tx,ty+4),(34+x,33+y),(40+x,33+y)], RED)
    draw.line([(tx-2,ty),(tx,ty+1),(34+x,31+y)], ROSE)


def leg(draw, hip, knee, toe, near):
    hx, hy = hip
    kx, ky = knee
    tx, ty = toe
    ax, ay = tx-5, ty-5
    main = DENIM if near else "#333243"
    fold = CUFF if near else "#4e4b62"
    draw.polygon([(hx-3,hy),(hx+4,hy),(kx+4,ky),(ax+2,ay+1),
                  (ax-3,ay),(kx-3,ky-1)], main)
    draw.line([(hx-2,hy+2),(kx-1,ky),(ax-2,ay-1)], fold)
    draw.line([(kx,ky),(kx+2,ky-1)], INK)
    draw.polygon([(ax-3,ay-1),(ax+2,ay),(ax+2,ty-3),(tx-1,ty-2),
                  (tx,ty-1),(tx,ty),(ax-4,ty),(ax-4,ty-2)], LEATHER if near else "#443643")
    draw.line([(ax-2,ay),(ax+1,ay+1)], GOLD if near else "#a97e69")
    draw.line([(ax-3,ty),(tx,ty)], INK)
    if near:
        draw.line([(tx-2,ty-2),(tx-1,ty-2)], SKIN)


def torso(draw, offset):
    def poly(color, *points):
        draw.polygon(shifted(points, offset), color)
    def line(color, *points):
        draw.line(shifted(points, offset), color)
    # Open, split-hem work coat and pleated trousers.
    poly(DENIM,(40,43),(53,43),(54,52),(48,54),(44,51),(37,53))
    poly(SEA,(40,30),(47,29),(53,32),(55,40),(52,44),(55,50),(51,52),
         (47,47),(44,51),(37,53),(34,51),(38,44),(38,35))
    poly(JADE,(41,31),(47,31),(46,38),(43,45),(41,50),(36,51),(39,43),(39,36))
    poly(MINT,(40,33),(43,31),(45,31),(43,34),(40,36))
    poly(LINEN,(47,31),(51,32),(53,38),(51,44),(45,43),(46,37))
    poly("#b5b9a0",(47,33),(50,36),(47,40),(46,42),(45,41))
    poly(JADE,(51,31),(54,33),(55,38),(53,44),(55,50),(52,50),(50,44),(52,38))
    line(MINT,(37,49),(39,48),(40,46))
    line(MINT,(52,46),(53,48))
    poly(LEATHER,(39,42),(51,41),(52,44),(40,45))
    line(GOLD,(48,42),(50,42),(50,43))
    line(LEATHER,(51,32),(49,36),(40,45))
    line(GOLD,(48,35),(47,36))
    # Pen-and-ink pouch, flap, single brass catch.
    poly(INK,(36,42),(41,41),(43,43),(42,48),(36,49),(34,47))
    poly(LEATHER,(36,43),(41,42),(42,44),(41,47),(36,48),(35,46))
    line("#b88168",(36,43),(40,42),(41,43))
    line(GOLD,(38,45),(39,45))


def head(draw, offset, blink):
    def poly(color, *points):
        draw.polygon(shifted(points, offset), color)
    def line(color, *points):
        draw.line(shifted(points, offset), color)
    def dot(color, x, y):
        draw.point((x+offset[0], y+offset[1]), color)
    # Three-quarter profile with wind-swept fringe, ear and tied forelock.
    poly(SHADOW,(44,24),(52,24),(51,31),(47,33),(43,30))
    poly(SKIN,(42,17),(53,16),(56,19),(55,22),(57,24),(55,25),
         (55,27),(52,29),(48,29),(44,26),(41,23))
    poly(LIGHT,(47,18),(53,18),(55,20),(54,22),(56,24),(53,24),
         (53,26),(51,28),(48,27),(46,24))
    line(SHADOW,(51,26),(53,26))
    line(SHADOW,(48,24),(49,24))
    line(HAIR,(51,20),(53,20))
    if blink:
        line(INK,(51,23),(53,22))
    else:
        line(INK,(51,22),(53,21))
        line(INK,(52,22),(52,23))
        dot("#fff0d6",53,22)
    poly(HAIR,(37,14),(41,12),(39,11),(46,11),(49,9),(50,11),
         (54,12),(53,13),(57,15),(58,18),(55,17),(53,19),(49,21),
         (50,17),(46,21),(44,21),(44,24),(42,25),(43,27),(40,26),
         (39,29),(37,26),(35,27),(37,22),(34,23),(36,19),(34,19))
    poly("#493c53",(36,17),(39,14),(45,13),(49,11),(47,14),(42,16),(39,21),(39,18))
    poly(HAIR_LIGHT,(38,16),(40,14),(44,13),(42,15))
    line(HAIR_LIGHT,(48,13),(51,13),(54,15))
    line(INK,(48,16),(45,19),(44,20))
    poly(INK,(36,23),(38,20),(37,24),(40,23),(39,26),(37,26))
    poly(SKIN,(42,21),(44,21),(45,23),(45,25),(43,25),(41,23))
    line(SHADOW,(42,22),(44,23))
    dot(GOLD,43,25)
    line(GOLD,(38,17),(41,15))
    dot(LINEN,39,16)
    # Folded scarf collar with a single lit edge.
    poly(WINE,(41,27),(46,29),(53,28),(53,31),(49,34),(44,33),(40,30))
    poly(RED,(41,27),(46,29),(52,28),(50,31),(46,32),(42,30))
    line(ROSE,(42,28),(46,30),(49,30))


def sleeve(draw, shoulder, elbow, hand, near):
    sx, sy = shoulder
    ex, ey = elbow
    hx, hy = hand
    draw.line([shoulder,elbow,hand], SEA if near else "#365253", width=5)
    draw.polygon([(sx-2,sy-1),(sx+1,sy-2),(sx+3,sy),(ex+2,ey),
                  (ex,ey+2),(ex-3,ey)], JADE if near else SEA)
    draw.line([(sx-1,sy),(sx,sy-1),(sx+1,sy-1)], MINT if near else JADE)
    draw.line([elbow,(hx,hy)], SEA if near else "#365253", width=4)
    dx, dy = hx-ex, hy-ey
    length = max(hypot(dx, dy), 1)
    cuff = (round(hx-2*dx/length),round(hy-2*dy/length))
    draw.line([cuff,hand], LINEN if near else "#aaa691", width=4)
    draw.rectangle((hx-1,hy-1,hx+1,hy+1), SKIN if near else SHADOW)
    if near:
        draw.line([(hx,hy-1),(hx+1,hy-1)], LIGHT)


def brush(draw, hand, direction):
    """Bamboo handle, brass ferrule and two-tone tapered bristles."""
    hx, hy = hand
    dx, dy = direction
    length = hypot(dx,dy)
    dx, dy = dx/length, dy/length
    def pt(along, wide=0):
        return (round(hx+dx*along-dy*wide),round(hy+dy*along+dx*wide))
    draw.line([pt(-7),pt(10)], LEATHER,width=3)
    draw.line([pt(-6,-1),pt(9,-1)], GOLD)
    draw.line([pt(-6),pt(-5)], RED,width=3)
    draw.line([pt(8),pt(11)], GOLD,width=4)
    draw.polygon([pt(11,-2),pt(15,-2),pt(21,-1),pt(24,-2),pt(20,1),
                  pt(16,2),pt(12,2)], "#8caaa2")
    draw.polygon([pt(12,-1),pt(16,-2),pt(21,-1),pt(24,-2),pt(19,0),pt(14,1)], LINEN)
    draw.line([pt(21,-1),pt(24,-2)], HAIR)


# Each leg tuple places knee and toe. The two feet take turns bearing weight.
STEPS = [
    ((51,55),(60,66)), ((53,56),(56,66)), ((50,57),(52,66)), ((46,56),(47,66)),
    ((43,55),(41,65)), ((43,57),(45,61)), ((48,55),(54,60)), ((51,53),(59,63)),
]
# Body shift, elbow, grip, brush vector, scarf tip, front toe, rear toe.
STRIKE = [
    ((-1,1),(47,41),(49,39),(9,-14),(30,34),(54,66),(43,66)),
    ((-3,2),(38,38),(37,33),(-12,-15),(32,38),(54,66),(42,66)),
    ((-4,1),(34,35),(33,28),(-17,-10),(32,40),(55,66),(41,66)),
    ((0,-1),(49,31),(53,27),(5,-19),(26,37),(58,66),(40,65)),
    ((5,1),(57,33),(64,35),(20,2),(23,30),(61,66),(39,65)),
    ((6,3),(58,39),(63,43),(13,11),(24,29),(61,66),(40,64)),
    ((3,2),(54,42),(58,44),(17,-2),(26,31),(58,66),(42,66)),
    ((0,1),(49,43),(53,41),(13,-13),(28,34),(55,66),(43,66)),
]


def make_frame(clip, frame):
    body = Image.new("RGBA", CELL)
    d = ImageDraw.Draw(body)
    blink = False
    if clip == 0:
        bob = (0,0,-1,-1,-1,0,0,0)[frame]
        offset = (0,bob)
        rear = ((42,56),(44,66))
        front = ((49,55),(55,66))
        wave = (0,-1,-1,0,1,2,1,0)[frame]
        tail = (29,33+wave)
        elbow, hand = (49,42+bob),(54,40+bob)
        direction = (14,-13+(0,-1,-2,-2,-1,0,1,1)[frame])
        far_hand = (39,44+bob)
        blink = frame == 6
    elif clip == 1:
        bob = (0,1,0,-1,0,1,0,-1)[frame]
        offset = (1,bob)
        front = STEPS[frame]
        rear = STEPS[(frame+4)%8]
        swing = (-3,-2,0,2,3,2,0,-2)[frame]
        tail = (25,32+(0,1,2,1,0,-1,-2,-1)[frame])
        elbow, hand = (49+swing,42+bob),(55+swing,40+bob)
        direction = (13+swing,-14)
        far_hand = (41-swing,44+bob)
    else:
        offset, elbow, hand, direction, tail, toe, rear_toe = STRIKE[frame]
        front = ((50+offset[0],55+offset[1]),toe)
        rear = ((42+offset[0],55+offset[1]),rear_toe)
        far_hand = (38-offset[0],43+offset[1])

    x, y = offset
    leg(d, (44+x,48+y), *rear, False)
    leg(d, (47+x,48+y), *front, True)
    ribbon(d, offset, tail)
    sleeve(d,(42+x,33+y),(38+x,39+y),far_hand,False)
    torso(d, offset)
    head(d, offset, blink)
    brush(d, hand, direction)
    sleeve(d,(46+x,34+y),elbow,hand,True)

    # Exactly one axial neighbor of the silhouette, with binary alpha.
    mask = body.getchannel("A")
    left, top, right, bottom = mask.getbbox()
    assert left >= 2 and top >= 2 and right <= CELL[0]-2 and bottom <= CELL[1]-2
    edge = mask.copy()
    for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)):
        edge = ImageChops.lighter(edge,ImageChops.offset(mask, dx, dy))
    outlined = Image.new("RGBA", CELL, INK)
    outlined.putalpha(edge)
    outlined.alpha_composite(body)
    if clip == 2:
        fx = ImageDraw.Draw(outlined)
        if frame == 3:
            fx.line([(34,11),(41,7),(49,5),(55,5)], "#95b4aa")
        elif frame == 4:
            fx.line([(54,5),(62,6),(70,9),(78,15),(84,23),(87,31)], LINEN, width=2)
            fx.line([(73,9),(80,14),(85,20)], "#88aeaa")
            fx.line([(87,24),(89,27)], JADE)
        elif frame == 5:
            fx.line([(87,35),(86,41),(83,46),(77,51)], MINT, width=2)
            fx.line([(90,38),(89,41)], JADE)
            fx.point((86,48), LINEN)
    return outlined


def export():
    sheet = Image.new("RGBA", (CELL[0]*8,CELL[1]*3))
    for clip in range(3):
        for frame in range(8):
            sheet.paste(make_frame(clip,frame), (frame*CELL[0],clip*CELL[1]))
    path = Path(__file__).resolve().parents[1] / "assets/actors/traveler.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(path, optimize=True)


if __name__ == "__main__":
    export()
