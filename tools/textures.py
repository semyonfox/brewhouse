import sys, os
from PIL import Image
# each vessel is two layers like vanilla potions: a greyscale liquid overlay that gets tinted
# per drink, and an untinted glass layer drawn on top
PINT = [
"................",
"...ffffffffff...",
"..gffFffffFffg..",
"..gFFFFFFFFFFg..",
"..gLLLLLLLLLlg..",
"..gHLLLLLLLLlg..",
"..gHLLLLLLLLlg..",
"...gHLLLLLLlg...",
"...gHLLLLLLlg...",
"...gHLLLLLLlg...",
"...gLLLLLLLlg...",
"....gLLLLLlg....",
"....gLLLLLlg....",
"....gddddddg....",
"....gggggggg....",
"................",
]
GLASS = [
"................",
"................",
"................",
"................",
"..g..........g..",
"..geeeeeeeeeeg..",
"..gHeeeeeeeeeg..",
"..gHeeeeeeeeeg..",
"..gHLLLLLLLLLg..",
"..gHLLLLLLLLlg..",
"..gHLLLLLLLLlg..",
"..gLLLLLLLLLlg..",
"..gddddddddddg..",
"..gggggggggggg..",
"................",
"................",
]
# thrown versions: the pint's head spills over the rim, the glass sloshes out the top
PINT_SPLASH = [
"..f..ff...f.....",
".ffffffffffff...",
"..fffFffffFfff..",
"..ffFFFFFFFFFg..",
"..fLLLLLLLLLlg..",
"..fHLLLLLLLLlg..",
"..gHLLLLLLLLlg..",
"...gHLLLLLLlg...",
"...gHLLLLLLlg...",
"...gHLLLLLLlg...",
"...gLLLLLLLlg...",
"....gLLLLLlg....",
"....gLLLLLlg....",
"....gddddddg....",
"....gggggggg....",
"................",
]
GLASS_SPLASH = [
"................",
"....L....L......",
"..L...LL...L....",
".....LLLL.L..L..",
"..g.LLLLLL...g..",
"..geLLLLLLeeeg..",
"..gHeLLLLeeeeg..",
"..gHeeeeeeeeeg..",
"..gHLLLLLLLLLg..",
"..gHLLLLLLLLlg..",
"..gHLLLLLLLLlg..",
"..gLLLLLLLLLlg..",
"..gddddddddddg..",
"..gggggggggggg..",
"................",
"................",
]
# 18x18 effect icon: a puddle with a skid streak
SLIPPERY = [
"..................",
"..................",
"..........ww......",
".........wBBw.....",
"........wBbbBw....",
"........wbbbbw....",
".........wbbw.....",
"..........ww......",
"..................",
"...s.s.s..........",
"..................",
"....wwwwwwwwww....",
"..wwBBBBBBBBBBww..",
".wBBbbbbbbbbbbBBw.",
".wBbbbbbbbbbbbbbw.",
"..wwbbbbbbbbbbww..",
"....wwwwwwwwww....",
"..................",
]
CLEAR = (0, 0, 0, 0)
glass_pal = {
"g": (150, 182, 200, 255), "d": (190, 215, 228, 230), "H": (255, 255, 255, 150),
"e": (215, 236, 246, 80), "f": (243, 236, 218, 255), "F": (214, 203, 180, 255),
}
liquid_pal = {"L": (255, 255, 255, 255), "l": (175, 175, 175, 255), "H": (255, 255, 255, 255)}

def layer(grid, pal):
    size = len(grid)
    img = Image.new("RGBA", (size, size))
    for y, row in enumerate(grid):
        assert len(row) == size, (y, row)
        for x, c in enumerate(row):
            img.putpixel((x, y), pal.get(c, CLEAR))
    return img

# usage: textures.py <assets/brewhouse/textures>
out = sys.argv[1]
for sub in ("item", "mob_effect"):
    os.makedirs(os.path.join(out, sub), exist_ok=True)
for name, grid in (("pint", PINT), ("glass", GLASS), ("pint_splash", PINT_SPLASH), ("glass_splash", GLASS_SPLASH)):
    layer(grid, glass_pal).save(os.path.join(out, "item", name + ".png"))
    layer(grid, liquid_pal).save(os.path.join(out, "item", name + "_overlay.png"))
effect_pal = {"w": (230, 246, 255, 255), "B": (120, 190, 235, 255), "b": (159, 211, 240, 255), "s": (200, 230, 250, 255)}
layer(SLIPPERY, effect_pal).save(os.path.join(out, "mob_effect", "slippery.png"))
