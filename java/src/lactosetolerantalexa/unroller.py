import os
from jinja2 import Environment, FileSystemLoader

# Configuration
TEMPLATE_DIR = '.'  # Look in the current directory
OUTPUT_DIR = '.' # Adjust this to your actual package path

DX = [0, 1, 1, 1, 0, -1, -1, -1, 0]
DY = [1, 1, 0, -1, -1, -1, 0, 1, 0]
BLIND = [[""] * 8 for _ in range(9)]
SENSIBLE = []
for i in range(8):
    arr = []
    for dx in range(-4, 5):
        for dy in range(-4, 5):
            dist = dx ** 2 + dy ** 2
            if dist <= 20:
                dot = dx * DX[i] + dy * DY[i]
                if dot >= 0 and dot ** 2 * 2 >= dist * (1 + i % 2):
                    arr.append((dx, dy))
    SENSIBLE.append(arr)

DEAD_ENDS = []
for sz in range(4, 8):
    s = "1" * sz + "0" * (8 - sz)
    for _ in range(8):
        DEAD_ENDS.append(hex(int(f"0b{s}", 2)))
        s = s[1:] + s[0]

for i in range(9):
    for j in range(8):
        dx = DX[i]
        dy = DY[i]
        ret = 0
        for k in range(8):
            diff = (k - j + 8) % 8
            if 2 <= diff <= 6:
                dxk = dx + DX[k]
                dyk = dy + DY[k]
                ret |= 1 << (dxk + dyk * 10 + 28)
        BLIND[i][j] = hex(ret)

def adj_local(x, y):
    ret = 0
    for dx in range(-1, 2):
        for dy in range(-1, 2):
            xi = x + dx
            yi = y + dy
            if -2 <= xi <= 2 and -2 <= yi <= 2:
                ret |= 1 << (xi + yi * 10 + 28)
    return hex(ret)

def adj0(x, y):
    ret = 0
    for dx in range(-1, 2):
        for dy in range(-1, 2):
            xi = x + dx
            yi = y + dy
            if -4 <= xi <= 4 and -4 <= yi <= 1:
                ret |= 1 << (xi + yi * 10 + 48)
    return ret

def adj1(x, y):
    ret = 0
    for dx in range(-1, 2):
        for dy in range(-1, 2):
            xi = x + dx
            yi = y + dy
            if -4 <= xi <= 4 and 2 <= yi <= 4:
                ret |= 1 << (xi + yi * 10 - 16)
    return ret

def cat_adj0(x, y):
    ret = 0
    for dx in range(0, 2):
        for dy in range(0, 2):
            xi = x + dx
            yi = y + dy
            if -4 <= xi <= 4 and -4 <= yi <= 1:
                ret |= 1 << (xi + yi * 10 + 48)
    return ret

def cat_adj1(x, y):
    ret = 0
    for dx in range(0, 2):
        for dy in range(0, 2):
            xi = x + dx
            yi = y + dy
            if -4 <= xi <= 4 and 2 <= yi <= 4:
                ret |= 1 << (xi + yi * 10 - 16)
    return ret

def get_vision(name, y, lo, hi, op):
    lo = max(lo, -y)
    hi = min(hi, 59 - y)
    a = [[] for _ in range(2)]
    for dy in range(lo, hi + 1):
        s = dy * 10 + 44
        x = f"(_{name}{y + dy} {op} shift & 0x1FF)"
        if s % 64:
            x += f" << {s % 64}"
        a[s // 64].append(x)
    return (" | ".join(a[0]) if a[0] else "0") + ", " + (" | ".join(a[1]) if a[1] else "0")

def on_the_map_left0(x):
    m = 0
    for dy in range(-4, 2):
        for dx in range(-4, 5):
            if x + dx >= 0:
                m |= 1 << (dx + dy * 10 + 48)
    return m

def on_the_map_left1(x):
    m = 0
    for dy in range(2, 5):
        for dx in range(-4, 5):
            if x + dx >= 0:
                m |= 1 << (dx + dy * 10 - 16)
    return m

def on_the_map_right0(x):
    m = 0
    for dy in range(-4, 2):
        for dx in range(-4, 5):
            if x + dx < 0:
                m |= 1 << (dx + dy * 10 + 48)
    return m

def on_the_map_right1(x):
    m = 0
    for dy in range(2, 5):
        for dx in range(-4, 5):
            if x + dx < 0:
                m |= 1 << (dx + dy * 10 - 16)
    return m

def on_the_map_up0(y):
    m = 0
    for dy in range(-4, 2):
        if y + dy < 0:
            for dx in range(-4, 5):
                m |= 1 << (dx + dy * 10 + 48)
    return m

def on_the_map_up1(y):
    m = 0
    for dy in range(2, 5):
        if y + dy < 0:
            for dx in range(-4, 5):
                m |= 1 << (dx + dy * 10 - 16)
    return m

def on_the_map_down0(y):
    m = 0
    for dy in range(-4, 2):
        if y + dy >= 0:
            for dx in range(-4, 5):
                m |= 1 << (dx + dy * 10 + 48)
    return m

def on_the_map_down1(y):
    m = 0
    for dy in range(2, 5):
        if y + dy >= 0:
            for dx in range(-4, 5):
                m |= 1 << (dx + dy * 10 - 16)
    return m

def render_templates():
    # Setup Jinja environment
    env = Environment(loader=FileSystemLoader(TEMPLATE_DIR))
    env.globals["name"] = ["NORTH", "NORTHEAST", "EAST", "SOUTHEAST", "SOUTH", "SOUTHWEST", "WEST", "NORTHWEST", "CENTER"]
    env.globals["DX"] = DX
    env.globals["DY"] = DY
    env.globals["BLIND"] = BLIND
    env.globals["adj_local"] = adj_local
    env.globals["hex"] = hex
    env.globals["pow"] = lambda x: 1 << x
    env.globals["adj0"] = adj0
    env.globals["adj1"] = adj1
    env.globals["cat_adj0"] = cat_adj0
    env.globals["cat_adj1"] = cat_adj1
    env.globals["SENSIBLE"] = SENSIBLE
    env.globals["sensible_has_dx"] = lambda i, dx: any(d[0] == dx for d in SENSIBLE[i])
    env.globals["len"] = len
    env.globals["str"] = str
    env.globals["min"] = min
    env.globals["max"] = max
    env.globals["ADJ"] = "0xE0380E000000000L"
    env.globals["plus"] = lambda x: f" + {x}" if x > 0 else f" - {-x}" if x < 0 else ""
    env.globals["get_vision"] = get_vision
    env.globals["DEAD_ENDS"] = DEAD_ENDS
    env.globals["on_the_map_left0"] = on_the_map_left0
    env.globals["on_the_map_left1"] = on_the_map_left1
    env.globals["on_the_map_right0"] = on_the_map_right0
    env.globals["on_the_map_right1"] = on_the_map_right1
    env.globals["on_the_map_up0"] = on_the_map_up0
    env.globals["on_the_map_up1"] = on_the_map_up1
    env.globals["on_the_map_down0"] = on_the_map_down0
    env.globals["on_the_map_down1"] = on_the_map_down1

    # Example data you might want to use in your templates
    context = {}

    # Find all .j2 files
    for file in os.listdir(TEMPLATE_DIR):
        if file.endswith(".j2"):
            print(f"Unrolling: {file}...")
            template = env.get_template(file)
            rendered_code = template.render(context)

            # Remove .j2 extension for the output filename
            output_file = os.path.join(OUTPUT_DIR, file.replace('.j2', ''))

            with open(output_file, 'w') as f:
                f.write(rendered_code)
            print(f"Generated: {output_file}")

if __name__ == "__main__":
    # Create output dir if it doesn't exist
    if not os.path.exists(OUTPUT_DIR):
        os.makedirs(OUTPUT_DIR)
    render_templates()