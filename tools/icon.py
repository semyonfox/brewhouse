import sys
from PIL import Image
# 16x16 pixel art: oak cask with iron hoops and a glass of whiskey in front
grid = [
"................",
"...dooooooood...",
"..dOoOoOoOoOod..",
"..hhhhhhhhhhhh..",
"..doOoOoOoOood..",
".doOoOoOoOoOoOd.",
".hhhhhhhhhhhhhh.",
".doOoOoOoOgggggd",
".doOoOoOoOgwaaag",
".doOoOoOoOgaAAag",
".hhhhhhhhhgaAAag",
"..doOoOoOogaAAag",
"..doOoOoOogaaaag",
"..hhhhhhhhhggggg",
"...dooooooood...",
"................",
]
pal = {
".": (0, 0, 0, 0),
"o": (143, 97, 52, 255),   # oak
"O": (117, 78, 41, 255),   # oak shadow stave
"d": (74, 49, 26, 255),    # outline
"h": (62, 62, 70, 255),    # iron hoop
"g": (196, 222, 230, 255), # glass
"w": (255, 255, 255, 255), # glint
"a": (198, 122, 30, 255),  # whiskey
"A": (226, 154, 54, 255),  # whiskey highlight
}
img = Image.new("RGBA", (16, 16))
for y, row in enumerate(grid):
    assert len(row) == 16, (y, len(row))
    for x, c in enumerate(row):
        img.putpixel((x, y), pal[c])
img.resize((128, 128), Image.NEAREST).save(sys.argv[1])
