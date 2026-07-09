"""Generate simple tab bar icons for WeChat mini program."""
from PIL import Image, ImageDraw

SIZE = 81
OUT = "."

def circle(draw, xy, fill):
    """Draw a filled circle given [x1,y1,x2,y2]."""
    draw.ellipse(xy, fill=fill)

def home_icon(color):
    img = Image.new("RGBA", (SIZE, SIZE), (255, 255, 255, 0))
    d = ImageDraw.Draw(img)
    # roof - triangle
    d.polygon([(40, 10), (10, 38), (70, 38)], fill=color)
    # body
    d.rectangle([(16, 38), (64, 72)], fill=color)
    # door
    d.rectangle([(32, 48), (48, 72)], fill=(255, 255, 255, 255))
    return img

def venue_icon(color):
    img = Image.new("RGBA", (SIZE, SIZE), (255, 255, 255, 0))
    d = ImageDraw.Draw(img)
    # map pin shape
    circle(d, [25, 12, 55, 42], color)  # round top
    # triangle bottom
    d.polygon([(25, 36), (40, 76), (55, 36)], fill=color)
    # inner hole
    circle(d, [33, 20, 47, 34], (255, 255, 255, 255))
    return img

def mine_icon(color):
    img = Image.new("RGBA", (SIZE, SIZE), (255, 255, 255, 0))
    d = ImageDraw.Draw(img)
    # head
    circle(d, [26, 8, 54, 38], color)
    # body
    circle(d, [12, 42, 68, 80], color)
    # cutout to make it a person shape - use background color at bottom center
    return img

for name, fn in [("home", home_icon), ("venue", venue_icon), ("mine", mine_icon)]:
    fn("#999999").save(f"{OUT}/{name}.png")
    fn("#409EFF").save(f"{OUT}/{name}-active.png")
    print(f"Generated {name}.png and {name}-active.png")

print("Done!")
