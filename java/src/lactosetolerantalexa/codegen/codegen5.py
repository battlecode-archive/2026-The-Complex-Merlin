d = [
    (0, 1),
    (1, 1),
    (1, 0),
    (1, -1),
    (0, -1),
    (-1, -1),
    (-1, 0),
    (-1, 1),
    (0, 0)
]
name = [
    "NORTH",
    "NORTHEAST",
    "EAST",
    "SOUTHEAST",
    "SOUTH",
    "SOUTHWEST",
    "WEST",
    "NORTHWEST"
]

print("\t\t\t\t\t// Generated using codegen5.py")
print("\t\t\t\t\tdir_switch: switch (cur_dir) {")
for i in range(8):
    print(f"\t\t\t\t\t\tcase Direction.{name[i]}:")
    for j in range(7):
        dx = d[(i + j + 8) % 8][0] - (d[(i + (j - 1) + 8) % 8][0] if j else 0)
        dy = d[(i + j + 8) % 8][1] - (d[(i + (j - 1) + 8) % 8][1] if j else 0)
        if dx > 0:
            print("\t\t\t\t\t\t\t++x;")
        elif dx < 0:
            print("\t\t\t\t\t\t\t--x;")
        if dy > 0:
            print("\t\t\t\t\t\t\t++y;")
        elif dy < 0:
            print("\t\t\t\t\t\t\t--y;")
        check_x = d[(i + j + 8) % 8][0] < 0
        check_y = d[(i + j + 8) % 8][1] < 0
        if check_x or check_y:
            if check_x and check_y:
                print("\t\t\t\t\t\t\tif (x >= 0 && y >= 0) {")
            elif check_x:
                print("\t\t\t\t\t\t\tif (x >= 0) {")
            elif check_y:
                print("\t\t\t\t\t\t\tif (y >= 0) {")
            print(f"""                                switch (pass[y].charAt(x)) {{
                                    case '0':
                                        if (rc.canTurn()) {{
                                            Direction face = my_loc.directionTo(loc.add(Direction.{name[(i + j + 8) % 8]}));
                                            if (!rc.getDirection().equals(face)) {{
                                                rc.turn(face);
                                                if (Clock.getBytecodesLeft() > 5000) {{
                                                    Sensing.sense(true);
                                                    move(target);
                                                }}
                                            }}
                                        }}
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {{
                                            start[len] = null;
                                        }} else {{
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }}                                
                                        locs[len] = loc.add(Direction.{name[(i + j + 8) % 8]});
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);
    
                                        break dir_switch;
                                }}
                            }}
""")
        else:
            print(f"""                            switch (pass[y].charAt(x)) {{
                                case '0':
                                    if (rc.canTurn()) {{
                                        Direction face = my_loc.directionTo(loc.add(Direction.{name[(i + j + 8) % 8]}));
                                        if (!rc.getDirection().equals(face)) {{
                                            rc.turn(face);
                                            if (Clock.getBytecodesLeft() > 5000) {{
                                                Sensing.sense(true);
                                                move(target);
                                            }}
                                        }}
                                    }}
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {{
                                        start[len] = null;
                                    }} else {{
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }}                                
                                    locs[len] = loc.add(Direction.{name[(i + j + 8) % 8]});
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }}
""")
    print("break;")
print("}")