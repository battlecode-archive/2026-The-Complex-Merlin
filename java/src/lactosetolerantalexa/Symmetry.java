package lactosetolerantalexa;

import battlecode.common.*;

public class Symmetry {
    public static boolean hor = true, ver = true, rot = true;
    public static StringBuilder[] has_mine;
    public static int symmetry = 0;

    public static void init() {
        int H = Unit.H;
        has_mine = new StringBuilder[H];
        String s = "0".repeat(Unit.W);
        for (int i = H; --i >= 0;) {
            has_mine[i] = new StringBuilder(s);
        }
    }

    public static void update_mines() {
        StringBuilder mines = Unit.mines;
        StringBuilder[] has_mine = Symmetry.has_mine;
        int W = Unit.W, H = Unit.H, mod = Unit.rc.getRoundNum() % 8, len = mines.length();
        for (int i = mod; i < len; i += 8) {
            int hash = mines.charAt(i);
            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
            int oppx = W - 1 - x, oppy = H - 1 - y;
            if (ver) {
                if (has_mine[oppy].charAt(x) == '2') {
                    if (has_mine[oppy].charAt(x + 1) == '2') {
                        if (has_mine[oppy - 1].charAt(x) == '2') {
                            if (has_mine[oppy - 1].charAt(x + 1) == '2') {
                                ver = false;
                            }
                        }
                    }
                }
            }
            if (hor) {
                if (has_mine[y].charAt(oppx) == '2') {
                    if (has_mine[y].charAt(oppx - 1) == '2') {
                        if (has_mine[y + 1].charAt(oppx) == '2') {
                            if (has_mine[y + 1].charAt(oppx - 1) == '2') {
                                hor = false;
                            }
                        }
                    }
                }
            }
            if (rot) {
                if (has_mine[oppy].charAt(oppx) == '2') {
                    if (has_mine[oppy].charAt(oppx - 1) == '2') {
                        if (has_mine[oppy - 1].charAt(oppx) == '2') {
                            if (has_mine[oppy - 1].charAt(oppx - 1) == '2') {
                                rot = false;
                            }
                        }
                    }
                }
            }
        }
    }

    public static void update() {
//        update_mines();

        RobotController rc = Unit.rc;
        StringBuilder[] pass = Unit.pass;
        MapInfo[] map_infos = Unit.map_infos;
        int Wm1 = Unit.W - 1, Hm1 = Unit.H - 1;
        if (ver && hor && rot) {
            MapLocation loc;
            int x, y, oppx, oppy;
            char c;
            map_infos_loop: switch (map_infos.length) { 
                case 22:
                    System.out.println("SYMMETRY");
                    Profiler.start();
                    loc = map_infos[21].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                    Profiler.end();
                case 21:
                    loc = map_infos[20].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 20:
                    loc = map_infos[19].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 19:
                    loc = map_infos[18].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 18:
                    loc = map_infos[17].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 17:
                    loc = map_infos[16].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 16:
                    loc = map_infos[15].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 15:
                    loc = map_infos[14].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 14:
                    loc = map_infos[13].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 13:
                    loc = map_infos[12].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 12:
                    loc = map_infos[11].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 11:
                    loc = map_infos[10].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 10:
                    loc = map_infos[9].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 9:
                    loc = map_infos[8].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 8:
                    loc = map_infos[7].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 7:
                    loc = map_infos[6].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 6:
                    loc = map_infos[5].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 5:
                    loc = map_infos[4].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 4:
                    loc = map_infos[3].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 3:
                    loc = map_infos[2].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 2:
                    loc = map_infos[1].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
                case 1:
                    loc = map_infos[0].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                    }
            }
        } else if (ver && hor) {
            MapLocation loc;
            int x, y, oppx, oppy;
            char c;
            map_infos_loop: switch (map_infos.length) { 
                case 22:
                    loc = map_infos[21].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 21:
                    loc = map_infos[20].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 20:
                    loc = map_infos[19].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 19:
                    loc = map_infos[18].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 18:
                    loc = map_infos[17].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 17:
                    loc = map_infos[16].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 16:
                    loc = map_infos[15].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 15:
                    loc = map_infos[14].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 14:
                    loc = map_infos[13].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 13:
                    loc = map_infos[12].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 12:
                    loc = map_infos[11].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 11:
                    loc = map_infos[10].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 10:
                    loc = map_infos[9].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 9:
                    loc = map_infos[8].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 8:
                    loc = map_infos[7].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 7:
                    loc = map_infos[6].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 6:
                    loc = map_infos[5].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 5:
                    loc = map_infos[4].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 4:
                    loc = map_infos[3].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 3:
                    loc = map_infos[2].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 2:
                    loc = map_infos[1].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                case 1:
                    loc = map_infos[0].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
            }
        } else if (ver && rot) {
            MapLocation loc;
            int x, y, oppx, oppy;
            char c;
            map_infos_loop: switch (map_infos.length) { 
                case 22:
                    loc = map_infos[21].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 21:
                    loc = map_infos[20].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 20:
                    loc = map_infos[19].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 19:
                    loc = map_infos[18].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 18:
                    loc = map_infos[17].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 17:
                    loc = map_infos[16].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 16:
                    loc = map_infos[15].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 15:
                    loc = map_infos[14].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 14:
                    loc = map_infos[13].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 13:
                    loc = map_infos[12].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 12:
                    loc = map_infos[11].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 11:
                    loc = map_infos[10].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 10:
                    loc = map_infos[9].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 9:
                    loc = map_infos[8].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 8:
                    loc = map_infos[7].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 7:
                    loc = map_infos[6].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 6:
                    loc = map_infos[5].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 5:
                    loc = map_infos[4].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 4:
                    loc = map_infos[3].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 3:
                    loc = map_infos[2].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 2:
                    loc = map_infos[1].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 1:
                    loc = map_infos[0].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[oppy].charAt(x)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            ver = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
            }
        } else if (hor && rot) {
            MapLocation loc;
            int x, y, oppx, oppy;
            char c;
            map_infos_loop: switch (map_infos.length) { 
                case 22:
                    loc = map_infos[21].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 21:
                    loc = map_infos[20].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 20:
                    loc = map_infos[19].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 19:
                    loc = map_infos[18].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 18:
                    loc = map_infos[17].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 17:
                    loc = map_infos[16].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 16:
                    loc = map_infos[15].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 15:
                    loc = map_infos[14].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 14:
                    loc = map_infos[13].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 13:
                    loc = map_infos[12].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 12:
                    loc = map_infos[11].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 11:
                    loc = map_infos[10].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 10:
                    loc = map_infos[9].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 9:
                    loc = map_infos[8].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 8:
                    loc = map_infos[7].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 7:
                    loc = map_infos[6].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 6:
                    loc = map_infos[5].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 5:
                    loc = map_infos[4].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 4:
                    loc = map_infos[3].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 3:
                    loc = map_infos[2].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 2:
                    loc = map_infos[1].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
                case 1:
                    loc = map_infos[0].getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    oppx = Wm1 - x;
                    oppy = Hm1 - y;
                    c = pass[y].charAt(x);
                    switch (c * pass[y].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            hor = false;
                            break map_infos_loop;
                    }
                    switch (c * pass[oppy].charAt(oppx)) {
                        case 'ৃ':  // u09c3
                        case '৶':  // u09f6
                            rot = false;
                            break map_infos_loop;
                    }
            }
        }
        Unit.debug(ver + " " + hor + " " + rot);
        if (ver && !hor && !rot) {
            symmetry = 1;
        } else if (!ver && hor && !rot) {
            symmetry = 2;
        } else if (!ver && !hor && rot) {
            symmetry = 3;
        }
    }

    public static void update_king() {
//        update_mines();

        RobotController rc = Unit.rc;
        StringBuilder[] pass = Unit.pass, seen = Unit.seen;
        MapLocation loc = rc.getLocation();
        int H = Unit.H, W = Unit.W, x = loc.x, y = loc.y;
        long cur, opp, mask;
        long rowm4 = 0, rowm3 = 0, rowm2 = 0, rowm1 = 0, row__ = 0, rowp1 = 0, rowp2 = 0, rowp3 = 0, rowp4 = 0;
        long maskm4 = 0, maskm3 = 0, maskm2 = 0, maskm1 = 0, mask__ = 0, maskp1 = 0, maskp2 = 0, maskp3 = 0, maskp4 = 0;

        switch (y) {
            default:
                rowm4 = Long.parseLong(pass[y - 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskm4 = Long.parseLong(seen[y - 4].toString(), 2);
            case 3:
                rowm3 = Long.parseLong(pass[y - 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskm3 = Long.parseLong(seen[y - 3].toString(), 2);
            case 2:
                rowm2 = Long.parseLong(pass[y - 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskm2 = Long.parseLong(seen[y - 2].toString(), 2);
            case 1:
                rowm1 = Long.parseLong(pass[y - 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskm1 = Long.parseLong(seen[y - 1].toString(), 2);
            case 0:
                row__ = Long.parseLong(pass[y].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                mask__ = Long.parseLong(seen[y].toString(), 2);
        }

        switch (H - y) {
            default:
                rowp4 = Long.parseLong(pass[y + 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskp4 = Long.parseLong(seen[y + 4].toString(), 2);
            case 4:
                rowp3 = Long.parseLong(pass[y + 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskp3 = Long.parseLong(seen[y + 3].toString(), 2);
            case 3:
                rowp2 = Long.parseLong(pass[y + 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskp2 = Long.parseLong(seen[y + 2].toString(), 2);
            case 2:
                rowp1 = Long.parseLong(pass[y + 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                maskp1 = Long.parseLong(seen[y + 1].toString(), 2);
            case 1:
        }

        if (ver) {
            switch (y) {
                default:
                    opp = Long.parseLong(pass[H - y + 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask = Long.parseLong(seen[H - y + 3].toString(), 2);
                    if (((rowm4 ^ opp) & maskm4 & mask) > 0) ver = false;
                case 3:
                    opp = Long.parseLong(pass[H - y + 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask = Long.parseLong(seen[H - y + 2].toString(), 2);
                    if (((rowm3 ^ opp) & maskm3 & mask) > 0) ver = false;
                case 2:
                    opp = Long.parseLong(pass[H - y + 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask = Long.parseLong(seen[H - y + 1].toString(), 2);
                    if (((rowm2 ^ opp) & maskm2 & mask) > 0) ver = false;
                case 1:
                    opp = Long.parseLong(pass[H - y].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask = Long.parseLong(seen[H - y].toString(), 2);
                    if (((rowm1 ^ opp) & maskm1 & mask) > 0) ver = false;
                case 0:
                    opp = Long.parseLong(pass[H - y - 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask = Long.parseLong(seen[H - y - 1].toString(), 2);
                    if (((row__ ^ opp) & mask__ & mask) > 0) ver = false;
            }

            switch (H - y) {
                default:
                    opp = Long.parseLong(pass[H - y - 5].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask = Long.parseLong(seen[H - y - 5].toString(), 2);
                    if (((rowp4 ^ opp) & maskp4 & mask) > 0) ver = false;
                case 4:
                    opp = Long.parseLong(pass[H - y - 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask &= Long.parseLong(seen[H - y - 4].toString(), 2);
                    if (((rowp3 ^ opp) & maskp3 & mask) > 0) ver = false;
                case 3:
                    opp = Long.parseLong(pass[H - y - 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask &= Long.parseLong(seen[H - y - 3].toString(), 2);
                    if (((rowp2 ^ opp) & maskp2 & mask) > 0) ver = false;
                case 2:
                    opp = Long.parseLong(pass[H - y - 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    mask &= Long.parseLong(seen[H - y - 2].toString(), 2);
                    if (((rowp1 ^ opp) & maskp1 & mask) > 0) ver = false;
                case 1:
            }
        }

        if (hor || ver) {
            int shift = 64 - W;
            long rrowm4 = 0, rrowm3 = 0, rrowm2 = 0, rrowm1 = 0, rrow__ = 0, rrowp1 = 0, rrowp2 = 0, rrowp3 = 0, rrowp4 = 0;
            long rmaskm4 = 0, rmaskm3 = 0, rmaskm2 = 0, rmaskm1 = 0, rmask__ = 0, rmaskp1 = 0, rmaskp2 = 0, rmaskp3 = 0, rmaskp4 = 0;
            switch (y) {
                default:
                    rrowm4 = Long.reverse(rowm4) >>> shift;
                    rmaskm4 = Long.reverse(maskm4) >>> shift;
                case 3:
                    rrowm3 = Long.reverse(rowm3) >>> shift;
                    rmaskm3 = Long.reverse(maskm3) >>> shift;
                case 2:
                    rrowm2 = Long.reverse(rowm2) >>> shift;
                    rmaskm2 = Long.reverse(maskm2) >>> shift;
                case 1:
                    rrowm1 = Long.reverse(rowm1) >>> shift;
                    rmaskm1 = Long.reverse(maskm1) >>> shift;
                case 0:
                    rrow__ = Long.reverse(row__) >>> shift;
                    rmask__ = Long.reverse(mask__) >>> shift;
            }

            switch (H - y) {
                default:
                    rrowp4 = Long.reverse(rowp4) >>> shift;
                    rmaskp4 = Long.reverse(maskp4) >>> shift;
                case 4:
                    rrowp3 = Long.reverse(rowp3) >>> shift;
                    rmaskp3 = Long.reverse(maskp3) >>> shift;
                case 3:
                    rrowp2 = Long.reverse(rowp2) >>> shift;
                    rmaskp2 = Long.reverse(maskp2) >>> shift;
                case 2:
                    rrowp1 = Long.reverse(rowp1) >>> shift;
                    rmaskp1 = Long.reverse(maskp1) >>> shift;
                case 1:
            }

            StringBuilder sb;
            if (hor) {
                switch (y) {
                    default:
                        if (((rowm4 ^ rrowm4) & maskm4 & rmaskm4) > 0) hor = false;
                    case 3:
                        if (((rowm3 ^ rrowm3) & maskm3 & rmaskm3) > 0) hor = false;
                    case 2:
                        if (((rowm2 ^ rrowm2) & maskm2 & rmaskm2) > 0) hor = false;
                    case 1:
                        if (((rowm1 ^ rrowm1) & maskm1 & rmaskm1) > 0) hor = false;
                    case 0:
                        if (((row__ ^ rrow__) & mask__ & rmask__) > 0) hor = false;
                }

                switch (H - y) {
                    default:
                        if (((rowp4 ^ rrowp4) & maskp4 & rmaskp4) > 0) hor = false;
                    case 4:
                        if (((rowp3 ^ rrowp3) & maskp3 & rmaskp3) > 0) hor = false;
                    case 3:
                        if (((rowp2 ^ rrowp2) & maskp2 & rmaskp2) > 0) hor = false;
                    case 2:
                        if (((rowp1 ^ rrowp1) & maskp1 & rmaskp1) > 0) hor = false;
                    case 1:
                }
            }

            if (rot) {
                switch (y) {
                    default:
                        opp = Long.parseLong(pass[y - 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y - 4].toString(), 2);
                        if (((rrowm4 ^ opp) & rmaskm4 & mask) > 0) rot = false;
                    case 3:
                        opp = Long.parseLong(pass[y - 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y - 3].toString(), 2);
                        if (((rrowm3 ^ opp) & rmaskm3 & mask) > 0) rot = false;
                    case 2:
                        opp = Long.parseLong(pass[y - 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y - 2].toString(), 2);
                        if (((rrowm2 ^ opp) & rmaskm2 & mask) > 0) rot = false;
                    case 1:
                        opp = Long.parseLong(pass[y - 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y - 1].toString(), 2);
                        if (((rrowm1 ^ opp) & rmaskm1 & mask) > 0) rot = false;
                    case 0:
                        opp = Long.parseLong(pass[y].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y].toString(), 2);
                        if (((rrow__ ^ opp) & rmask__ & mask) > 0) rot = false;
                }

                switch (H - y) {
                    default:
                        opp = Long.parseLong(pass[y + 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y + 4].toString(), 2);
                        if (((rrowp4 ^ opp) & rmaskp4 & mask) > 0) rot = false;
                    case 4:
                        opp = Long.parseLong(pass[y + 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y + 3].toString(), 2);
                        if (((rrowp3 ^ opp) & rmaskp3 & mask) > 0) rot = false;
                    case 3:
                        opp = Long.parseLong(pass[y + 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y + 2].toString(), 2);
                        if (((rrowp2 ^ opp) & rmaskp2 & mask) > 0) rot = false;
                    case 2:
                        opp = Long.parseLong(pass[y + 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                        mask = Long.parseLong(seen[y + 1].toString(), 2);
                        if (((rrowp1 ^ opp) & rmaskp1 & mask) > 0) rot = false;
                    case 1:
                }
            }
        }
        Unit.debug(ver + " " + hor + " " + rot);
        if (ver && !hor && !rot) {
            symmetry = 1;
        } else if (!ver && hor && !rot) {
            symmetry = 2;
        } else if (!ver && !hor && rot) {
            symmetry = 3;
        }
    }
}