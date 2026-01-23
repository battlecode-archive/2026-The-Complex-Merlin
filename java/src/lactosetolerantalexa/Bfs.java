package lactosetolerantalexa;

import battlecode.common.*;

public class Bfs {
    public static long pass0, pass1, raw_pass0, raw_pass1, reach0, reach1;
    public static long pass_ignore_dirt0, pass_ignore_dirt1, reach_ignore_dirt0, reach_ignore_dirt1;
    public static long pass_greedy0, pass_greedy1, reach_greedy0, reach_greedy1;
    public static long ally0, ally1, enemy0, enemy1, cat0, cat1, king_pass0, king_pass1;
    public static boolean clear;

    public static boolean check_king_bad() {
        var ally_infos = Unit.ally_infos;

        long pass0 = Bfs.raw_pass0 & ~0xe0380e000000000L, pass1 = Bfs.raw_pass1;
        var loc = Unit.rc.getLocation();
        int x = loc.x, y = loc.y;
        long r0 = 0, r1 = 0;
        int cnt = 0;
        for (int i = ally_infos.length; --i >= 0;) {
            loc = ally_infos[i].getLocation();
            switch (loc.x - x) { 
                case -4:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x10L;
                            break;
                        case -3:
                            r0 = 0x4000L;
                            break;
                        case -2:
                            r0 = 0x1000000L;
                            break;
                        case -1:
                            r0 = 0x400000000L;
                            break;
                        case 0:
                            r0 = 0x100000000000L;
                            break;
                        case 1:
                            r0 = 0x40000000000000L;
                            break;
                        case 2:
                            r1 = 0x1L;
                            break;
                        case 3:
                            r1 = 0x400L;
                            break;
                        case 4:
                            r1 = 0x100000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case -3:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x20L;
                            break;
                        case -3:
                            r0 = 0x8000L;
                            break;
                        case -2:
                            r0 = 0x2000000L;
                            break;
                        case -1:
                            r0 = 0x800000000L;
                            break;
                        case 0:
                            r0 = 0x200000000000L;
                            break;
                        case 1:
                            r0 = 0x80000000000000L;
                            break;
                        case 2:
                            r1 = 0x2L;
                            break;
                        case 3:
                            r1 = 0x800L;
                            break;
                        case 4:
                            r1 = 0x200000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case -2:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x40L;
                            break;
                        case -3:
                            r0 = 0x10000L;
                            break;
                        case -2:
                            r0 = 0x4000000L;
                            break;
                        case -1:
                            r0 = 0x1000000000L;
                            break;
                        case 0:
                            r0 = 0x400000000000L;
                            break;
                        case 1:
                            r0 = 0x100000000000000L;
                            break;
                        case 2:
                            r1 = 0x4L;
                            break;
                        case 3:
                            r1 = 0x1000L;
                            break;
                        case 4:
                            r1 = 0x400000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case -1:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x80L;
                            break;
                        case -3:
                            r0 = 0x20000L;
                            break;
                        case -2:
                            r0 = 0x8000000L;
                            break;
                        case -1:
                            r0 = 0x2000000000L;
                            break;
                        case 0:
                            r0 = 0x800000000000L;
                            break;
                        case 1:
                            r0 = 0x200000000000000L;
                            break;
                        case 2:
                            r1 = 0x8L;
                            break;
                        case 3:
                            r1 = 0x2000L;
                            break;
                        case 4:
                            r1 = 0x800000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case 0:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x100L;
                            break;
                        case -3:
                            r0 = 0x40000L;
                            break;
                        case -2:
                            r0 = 0x10000000L;
                            break;
                        case -1:
                            r0 = 0x4000000000L;
                            break;
                        case 0:
                            r0 = 0x1000000000000L;
                            break;
                        case 1:
                            r0 = 0x400000000000000L;
                            break;
                        case 2:
                            r1 = 0x10L;
                            break;
                        case 3:
                            r1 = 0x4000L;
                            break;
                        case 4:
                            r1 = 0x1000000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case 1:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x200L;
                            break;
                        case -3:
                            r0 = 0x80000L;
                            break;
                        case -2:
                            r0 = 0x20000000L;
                            break;
                        case -1:
                            r0 = 0x8000000000L;
                            break;
                        case 0:
                            r0 = 0x2000000000000L;
                            break;
                        case 1:
                            r0 = 0x800000000000000L;
                            break;
                        case 2:
                            r1 = 0x20L;
                            break;
                        case 3:
                            r1 = 0x8000L;
                            break;
                        case 4:
                            r1 = 0x2000000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case 2:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x400L;
                            break;
                        case -3:
                            r0 = 0x100000L;
                            break;
                        case -2:
                            r0 = 0x40000000L;
                            break;
                        case -1:
                            r0 = 0x10000000000L;
                            break;
                        case 0:
                            r0 = 0x4000000000000L;
                            break;
                        case 1:
                            r0 = 0x1000000000000000L;
                            break;
                        case 2:
                            r1 = 0x40L;
                            break;
                        case 3:
                            r1 = 0x10000L;
                            break;
                        case 4:
                            r1 = 0x4000000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case 3:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x800L;
                            break;
                        case -3:
                            r0 = 0x200000L;
                            break;
                        case -2:
                            r0 = 0x80000000L;
                            break;
                        case -1:
                            r0 = 0x20000000000L;
                            break;
                        case 0:
                            r0 = 0x8000000000000L;
                            break;
                        case 1:
                            r0 = 0x2000000000000000L;
                            break;
                        case 2:
                            r1 = 0x80L;
                            break;
                        case 3:
                            r1 = 0x20000L;
                            break;
                        case 4:
                            r1 = 0x8000000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                case 4:
                    switch (loc.y - y) { 
                        case -4:
                            r0 = 0x1000L;
                            break;
                        case -3:
                            r0 = 0x400000L;
                            break;
                        case -2:
                            r0 = 0x100000000L;
                            break;
                        case -1:
                            r0 = 0x40000000000L;
                            break;
                        case 0:
                            r0 = 0x10000000000000L;
                            break;
                        case 1:
                            r0 = 0x4000000000000000L;
                            break;
                        case 2:
                            r1 = 0x100L;
                            break;
                        case 3:
                            r1 = 0x40000L;
                            break;
                        case 4:
                            r1 = 0x10000000L;
                            break;
                        default:
                            continue;
                    }
                    break;
                default:
                    continue;
            }
            ++cnt;
        }

        if (cnt <= 1) return false;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & pass1;
        r0 = (r0 << 10 | r0) & pass0;

        for (int i = ally_infos.length; --i >= 0;) {
            loc = ally_infos[i].getLocation();
            switch (loc.x - x) { 
                case -4:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x10L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x4000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x1000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x400000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x100000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x40000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x1L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x400L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x100000L) == 0) return true;
                            break;
                    }
                    break;
                case -3:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x20L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x8000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x2000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x800000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x200000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x80000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x2L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x800L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x200000L) == 0) return true;
                            break;
                    }
                    break;
                case -2:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x40L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x10000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x4000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x1000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x400000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x100000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x4L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x1000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x400000L) == 0) return true;
                            break;
                    }
                    break;
                case -1:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x80L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x20000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x8000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x2000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x800000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x200000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x8L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x2000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x800000L) == 0) return true;
                            break;
                    }
                    break;
                case 0:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x100L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x40000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x10000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x4000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x1000000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x400000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x10L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x4000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x1000000L) == 0) return true;
                            break;
                    }
                    break;
                case 1:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x200L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x80000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x20000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x8000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x2000000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x800000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x20L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x8000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x2000000L) == 0) return true;
                            break;
                    }
                    break;
                case 2:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x400L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x100000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x40000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x10000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x4000000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x1000000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x40L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x10000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x4000000L) == 0) return true;
                            break;
                    }
                    break;
                case 3:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x800L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x200000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x80000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x20000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x8000000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x2000000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x80L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x20000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x8000000L) == 0) return true;
                            break;
                    }
                    break;
                case 4:
                    switch (loc.y - y) { 
                        case -4:
                            if ((r0 & 0x1000L) == 0) return true;
                            break;
                        case -3:
                            if ((r0 & 0x400000L) == 0) return true;
                            break;
                        case -2:
                            if ((r0 & 0x100000000L) == 0) return true;
                            break;
                        case -1:
                            if ((r0 & 0x40000000000L) == 0) return true;
                            break;
                        case 0:
                            if ((r0 & 0x10000000000000L) == 0) return true;
                            break;
                        case 1:
                            if ((r0 & 0x4000000000000000L) == 0) return true;
                            break;
                        case 2:
                            if ((r1 & 0x100L) == 0) return true;
                            break;
                        case 3:
                            if ((r1 & 0x40000L) == 0) return true;
                            break;
                        case 4:
                            if ((r1 & 0x10000000L) == 0) return true;
                            break;
                    }
                    break;
            }
        }

        return false;
    }

    public static long[] compute_mask(StringBuilder locs) {
        MapLocation loc = Unit.rc.getLocation();
        int x0 = loc.x, y0 = loc.y;

        long m0 = 0, m1 = 0;
        for (int i = locs.length(); --i >= 0;) {
            int hash = locs.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            int dx = x - x0, dy = y - y0;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    m0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    m1 |= 1L << (dx + dy * 10 - 16);
                }
            }
        }

        return new long[]{m0, m1};
    }

    public static long[] compute_adj_mask(StringBuilder locs) {
        MapLocation loc = Unit.rc.getLocation();
        int x0 = loc.x, y0 = loc.y;

        long m0 = 0, m1 = 0;
        for (int i = locs.length(); --i >= 0;) {
            int hash = locs.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            int dx = x - x0, dy = y - y0;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    m0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    m1 |= 1L << (dx + dy * 10 - 16);
                }
            }
        }

        m0 |= (m0 << 1) | (m0 >>> 1);
        m1 |= (m1 << 1) | (m1 >>> 1);
        m0 |= (m0 >>> 10) | (m1 << 54);
        m1 = (m1 >>> 10 | m1 | m1 << 10 | m0 >>> 54);
        m0 = (m0 << 10 | m0);

        return new long[]{m0, m1};
    }

    /**
     * ~800 bytecode
     */
    public static void compute_pass() {
        var rc = Unit.rc;
        var loc = rc.getLocation();
        int x = loc.x, y = loc.y;
        long[] vision = TileManager.get_vision();
        long seen0 = vision[0], seen1 = vision[1], dirt0 = vision[2], dirt1 = vision[3], wall0 = vision[4], wall1 = vision[5];
        long pass_ignore_dirt0 = seen0 & ~wall0;
        long pass_ignore_dirt1 = seen1 & ~wall1;
        long pass0 = pass_ignore_dirt0 & ~dirt0;
        long pass1 = pass_ignore_dirt1 & ~dirt1;

        long pass_greedy0 = ~wall0 & 0x7FDFF7FDFF7FDFF0L;
        long pass_greedy1 = ~wall1 & 0x1FF7FDFF;
        switch (x) { 
            case 0:
                pass_greedy0 &= 0x7c1f07c1f07c1f00L;
                pass_greedy1 &= 0x1f07c1f0L;
                break;
            case 1:
                pass_greedy0 &= 0x7e1f87e1f87e1f80L;
                pass_greedy1 &= 0x1f87e1f8L;
                break;
            case 2:
                pass_greedy0 &= 0x7f1fc7f1fc7f1fc0L;
                pass_greedy1 &= 0x1fc7f1fcL;
                break;
            case 3:
                pass_greedy0 &= 0x7f9fe7f9fe7f9fe0L;
                pass_greedy1 &= 0x1fe7f9feL;
                break;
        }
        switch (x - Unit.W) { 
            case -4:
                pass_greedy0 &= 0x3fcff3fcff3fcff0L;
                pass_greedy1 &= 0xff3fcffL;
                break;
            case -3:
                pass_greedy0 &= 0x1fc7f1fc7f1fc7f0L;
                pass_greedy1 &= 0x7f1fc7fL;
                break;
            case -2:
                pass_greedy0 &= 0xfc3f0fc3f0fc3f0L;
                pass_greedy1 &= 0x3f0fc3fL;
                break;
            case -1:
                pass_greedy0 &= 0x7c1f07c1f07c1f0L;
                pass_greedy1 &= 0x1f07c1fL;
                break;
        }
        switch (y) { 
            case 0:
                pass_greedy0 &= 0x7fdff00000000000L;
                pass_greedy1 &= 0x1ff7fdffL;
                break;
            case 1:
                pass_greedy0 &= 0x7fdff7fc00000000L;
                pass_greedy1 &= 0x1ff7fdffL;
                break;
            case 2:
                pass_greedy0 &= 0x7fdff7fdff000000L;
                pass_greedy1 &= 0x1ff7fdffL;
                break;
            case 3:
                pass_greedy0 &= 0x7fdff7fdff7fc000L;
                pass_greedy1 &= 0x1ff7fdffL;
                break;
        }
        switch (y - Unit.H) { 
            case -4:
                pass_greedy0 &= 0x7fdff7fdff7fdff0L;
                pass_greedy1 &= 0x7fdffL;
                break;
            case -3:
                pass_greedy0 &= 0x7fdff7fdff7fdff0L;
                pass_greedy1 &= 0x1ffL;
                break;
            case -2:
                pass_greedy0 &= 0x7fdff7fdff7fdff0L;
                pass_greedy1 &= 0x0L;
                break;
            case -1:
                pass_greedy0 &= 0x1ff7fdff7fdff0L;
                pass_greedy1 &= 0x0L;
                break;
        }
        Bfs.pass_greedy0 = pass_greedy0;
        Bfs.pass_greedy1 = pass_greedy1;
        Bfs.raw_pass0 = pass0;
        Bfs.raw_pass1 = pass1;

        clear = (pass0 & 0xE0380E000000000L) == 0xE0380E000000000L;

        RobotInfo[] ally_infos = Unit.ally_infos;
        long ally0 = 0, ally1 = 0;
        for (int i = 0; i < ally_infos.length; ++i) {
            RobotInfo ally_info = ally_infos[i];

            MapLocation cur = ally_info.getLocation();
            switch (ally_info.getType()) {
                case UnitType.RAT_KING:
                    switch (cur.x - loc.x) { 
                        case -5:
                            switch (cur.y - loc.y) { 
                                case -3:
                                    ally0 |= 0x1004010L;
                                    break;
                                case -2:
                                    ally0 |= 0x401004000L;
                                    break;
                                case -1:
                                    ally0 |= 0x100401000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x40100400000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x40100000000000L;
                                    ally1 |= 0x1L;
                                    break;
                                case 2:
                                    ally0 |= 0x40000000000000L;
                                    ally1 |= 0x401L;
                                    break;
                                case 3:
                                    ally1 |= 0x100401L;
                                    break;
                            }
                            break;
                        case -4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0xc030L;
                                    break;
                                case -3:
                                    ally0 |= 0x300c030L;
                                    break;
                                case -2:
                                    ally0 |= 0xc0300c000L;
                                    break;
                                case -1:
                                    ally0 |= 0x300c03000000L;
                                    break;
                                case 0:
                                    ally0 |= 0xc0300c00000000L;
                                    break;
                                case 1:
                                    ally0 |= 0xc0300000000000L;
                                    ally1 |= 0x3L;
                                    break;
                                case 2:
                                    ally0 |= 0xc0000000000000L;
                                    ally1 |= 0xc03L;
                                    break;
                                case 3:
                                    ally1 |= 0x300c03L;
                                    break;
                                case 4:
                                    ally1 |= 0x300c00L;
                                    break;
                            }
                            break;
                        case -3:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0x70L;
                                    break;
                                case -4:
                                    ally0 |= 0x1c070L;
                                    break;
                                case -3:
                                    ally0 |= 0x701c070L;
                                    break;
                                case -2:
                                    ally0 |= 0x1c0701c000L;
                                    break;
                                case -1:
                                    ally0 |= 0x701c07000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x1c0701c00000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x1c0700000000000L;
                                    ally1 |= 0x7L;
                                    break;
                                case 2:
                                    ally0 |= 0x1c0000000000000L;
                                    ally1 |= 0x1c07L;
                                    break;
                                case 3:
                                    ally1 |= 0x701c07L;
                                    break;
                                case 4:
                                    ally1 |= 0x701c00L;
                                    break;
                                case 5:
                                    ally1 |= 0x700000L;
                                    break;
                            }
                            break;
                        case -2:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0xe0L;
                                    break;
                                case -4:
                                    ally0 |= 0x380e0L;
                                    break;
                                case -3:
                                    ally0 |= 0xe0380e0L;
                                    break;
                                case -2:
                                    ally0 |= 0x380e038000L;
                                    break;
                                case -1:
                                    ally0 |= 0xe0380e000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x380e03800000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x380e00000000000L;
                                    ally1 |= 0xeL;
                                    break;
                                case 2:
                                    ally0 |= 0x380000000000000L;
                                    ally1 |= 0x380eL;
                                    break;
                                case 3:
                                    ally1 |= 0xe0380eL;
                                    break;
                                case 4:
                                    ally1 |= 0xe03800L;
                                    break;
                                case 5:
                                    ally1 |= 0xe00000L;
                                    break;
                            }
                            break;
                        case -1:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0x1c0L;
                                    break;
                                case -4:
                                    ally0 |= 0x701c0L;
                                    break;
                                case -3:
                                    ally0 |= 0x1c0701c0L;
                                    break;
                                case -2:
                                    ally0 |= 0x701c070000L;
                                    break;
                                case -1:
                                    ally0 |= 0x1c0701c000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x701c07000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x701c00000000000L;
                                    ally1 |= 0x1cL;
                                    break;
                                case 2:
                                    ally0 |= 0x700000000000000L;
                                    ally1 |= 0x701cL;
                                    break;
                                case 3:
                                    ally1 |= 0x1c0701cL;
                                    break;
                                case 4:
                                    ally1 |= 0x1c07000L;
                                    break;
                                case 5:
                                    ally1 |= 0x1c00000L;
                                    break;
                            }
                            break;
                        case 0:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0x380L;
                                    break;
                                case -4:
                                    ally0 |= 0xe0380L;
                                    break;
                                case -3:
                                    ally0 |= 0x380e0380L;
                                    break;
                                case -2:
                                    ally0 |= 0xe0380e0000L;
                                    break;
                                case -1:
                                    ally0 |= 0x380e038000000L;
                                    break;
                                case 0:
                                    ally0 |= 0xe0380e000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0xe03800000000000L;
                                    ally1 |= 0x38L;
                                    break;
                                case 2:
                                    ally0 |= 0xe00000000000000L;
                                    ally1 |= 0xe038L;
                                    break;
                                case 3:
                                    ally1 |= 0x380e038L;
                                    break;
                                case 4:
                                    ally1 |= 0x380e000L;
                                    break;
                                case 5:
                                    ally1 |= 0x3800000L;
                                    break;
                            }
                            break;
                        case 1:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0x700L;
                                    break;
                                case -4:
                                    ally0 |= 0x1c0700L;
                                    break;
                                case -3:
                                    ally0 |= 0x701c0700L;
                                    break;
                                case -2:
                                    ally0 |= 0x1c0701c0000L;
                                    break;
                                case -1:
                                    ally0 |= 0x701c070000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x1c0701c000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x1c07000000000000L;
                                    ally1 |= 0x70L;
                                    break;
                                case 2:
                                    ally0 |= 0x1c00000000000000L;
                                    ally1 |= 0x1c070L;
                                    break;
                                case 3:
                                    ally1 |= 0x701c070L;
                                    break;
                                case 4:
                                    ally1 |= 0x701c000L;
                                    break;
                                case 5:
                                    ally1 |= 0x7000000L;
                                    break;
                            }
                            break;
                        case 2:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0xe00L;
                                    break;
                                case -4:
                                    ally0 |= 0x380e00L;
                                    break;
                                case -3:
                                    ally0 |= 0xe0380e00L;
                                    break;
                                case -2:
                                    ally0 |= 0x380e0380000L;
                                    break;
                                case -1:
                                    ally0 |= 0xe0380e0000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x380e038000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x380e000000000000L;
                                    ally1 |= 0xe0L;
                                    break;
                                case 2:
                                    ally0 |= 0x3800000000000000L;
                                    ally1 |= 0x380e0L;
                                    break;
                                case 3:
                                    ally1 |= 0xe0380e0L;
                                    break;
                                case 4:
                                    ally1 |= 0xe038000L;
                                    break;
                                case 5:
                                    ally1 |= 0xe000000L;
                                    break;
                            }
                            break;
                        case 3:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    ally0 |= 0x1c00L;
                                    break;
                                case -4:
                                    ally0 |= 0x701c00L;
                                    break;
                                case -3:
                                    ally0 |= 0x1c0701c00L;
                                    break;
                                case -2:
                                    ally0 |= 0x701c0700000L;
                                    break;
                                case -1:
                                    ally0 |= 0x1c0701c0000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x701c070000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x701c000000000000L;
                                    ally1 |= 0x1c0L;
                                    break;
                                case 2:
                                    ally0 |= 0x7000000000000000L;
                                    ally1 |= 0x701c0L;
                                    break;
                                case 3:
                                    ally1 |= 0x1c0701c0L;
                                    break;
                                case 4:
                                    ally1 |= 0x1c070000L;
                                    break;
                                case 5:
                                    ally1 |= 0x1c000000L;
                                    break;
                            }
                            break;
                        case 4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x601800L;
                                    break;
                                case -3:
                                    ally0 |= 0x180601800L;
                                    break;
                                case -2:
                                    ally0 |= 0x60180600000L;
                                    break;
                                case -1:
                                    ally0 |= 0x18060180000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x6018060000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x6018000000000000L;
                                    ally1 |= 0x180L;
                                    break;
                                case 2:
                                    ally0 |= 0x6000000000000000L;
                                    ally1 |= 0x60180L;
                                    break;
                                case 3:
                                    ally1 |= 0x18060180L;
                                    break;
                                case 4:
                                    ally1 |= 0x18060000L;
                                    break;
                            }
                            break;
                        case 5:
                            switch (cur.y - loc.y) { 
                                case -3:
                                    ally0 |= 0x100401000L;
                                    break;
                                case -2:
                                    ally0 |= 0x40100400000L;
                                    break;
                                case -1:
                                    ally0 |= 0x10040100000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x4010040000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x4010000000000000L;
                                    ally1 |= 0x100L;
                                    break;
                                case 2:
                                    ally0 |= 0x4000000000000000L;
                                    ally1 |= 0x40100L;
                                    break;
                                case 3:
                                    ally1 |= 0x10040100L;
                                    break;
                            }
                            break;
                    }
                    break;
                case UnitType.BABY_RAT:
                    switch (cur.x - loc.x) { 
                        case -4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x10L;
                                    break;
                                case -3:
                                    ally0 |= 0x4000L;
                                    break;
                                case -2:
                                    ally0 |= 0x1000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x400000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x100000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x40000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x1L;
                                    break;
                                case 3:
                                    ally1 |= 0x400L;
                                    break;
                                case 4:
                                    ally1 |= 0x100000L;
                                    break;
                            }
                            break;
                        case -3:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x20L;
                                    break;
                                case -3:
                                    ally0 |= 0x8000L;
                                    break;
                                case -2:
                                    ally0 |= 0x2000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x800000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x200000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x80000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x2L;
                                    break;
                                case 3:
                                    ally1 |= 0x800L;
                                    break;
                                case 4:
                                    ally1 |= 0x200000L;
                                    break;
                            }
                            break;
                        case -2:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x40L;
                                    break;
                                case -3:
                                    ally0 |= 0x10000L;
                                    break;
                                case -2:
                                    ally0 |= 0x4000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x1000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x400000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x100000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x4L;
                                    break;
                                case 3:
                                    ally1 |= 0x1000L;
                                    break;
                                case 4:
                                    ally1 |= 0x400000L;
                                    break;
                            }
                            break;
                        case -1:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x80L;
                                    break;
                                case -3:
                                    ally0 |= 0x20000L;
                                    break;
                                case -2:
                                    ally0 |= 0x8000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x2000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x800000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x200000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x8L;
                                    break;
                                case 3:
                                    ally1 |= 0x2000L;
                                    break;
                                case 4:
                                    ally1 |= 0x800000L;
                                    break;
                            }
                            break;
                        case 0:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x100L;
                                    break;
                                case -3:
                                    ally0 |= 0x40000L;
                                    break;
                                case -2:
                                    ally0 |= 0x10000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x4000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x1000000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x400000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x10L;
                                    break;
                                case 3:
                                    ally1 |= 0x4000L;
                                    break;
                                case 4:
                                    ally1 |= 0x1000000L;
                                    break;
                            }
                            break;
                        case 1:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x200L;
                                    break;
                                case -3:
                                    ally0 |= 0x80000L;
                                    break;
                                case -2:
                                    ally0 |= 0x20000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x8000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x2000000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x800000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x20L;
                                    break;
                                case 3:
                                    ally1 |= 0x8000L;
                                    break;
                                case 4:
                                    ally1 |= 0x2000000L;
                                    break;
                            }
                            break;
                        case 2:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x400L;
                                    break;
                                case -3:
                                    ally0 |= 0x100000L;
                                    break;
                                case -2:
                                    ally0 |= 0x40000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x10000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x4000000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x1000000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x40L;
                                    break;
                                case 3:
                                    ally1 |= 0x10000L;
                                    break;
                                case 4:
                                    ally1 |= 0x4000000L;
                                    break;
                            }
                            break;
                        case 3:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x800L;
                                    break;
                                case -3:
                                    ally0 |= 0x200000L;
                                    break;
                                case -2:
                                    ally0 |= 0x80000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x20000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x8000000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x2000000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x80L;
                                    break;
                                case 3:
                                    ally1 |= 0x20000L;
                                    break;
                                case 4:
                                    ally1 |= 0x8000000L;
                                    break;
                            }
                            break;
                        case 4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    ally0 |= 0x1000L;
                                    break;
                                case -3:
                                    ally0 |= 0x400000L;
                                    break;
                                case -2:
                                    ally0 |= 0x100000000L;
                                    break;
                                case -1:
                                    ally0 |= 0x40000000000L;
                                    break;
                                case 0:
                                    ally0 |= 0x10000000000000L;
                                    break;
                                case 1:
                                    ally0 |= 0x4000000000000000L;
                                    break;
                                case 2:
                                    ally1 |= 0x100L;
                                    break;
                                case 3:
                                    ally1 |= 0x40000L;
                                    break;
                                case 4:
                                    ally1 |= 0x10000000L;
                                    break;
                            }
                            break;
                    }
            }
        }
        Bfs.ally0 = ally0;
        Bfs.ally1 = ally1;

        RobotInfo[] enemy_infos = Unit.enemy_infos;
        long enemy0 = 0, enemy1 = 0;
        for (int i = 0; i < enemy_infos.length; ++i) {
            RobotInfo enemy_info = enemy_infos[i];

            MapLocation cur = enemy_info.getLocation();
            switch (enemy_info.getType()) {
                case UnitType.RAT_KING:
                    switch (cur.x - loc.x) { 
                        case -5:
                            switch (cur.y - loc.y) { 
                                case -3:
                                    enemy0 |= 0x1004010L;
                                    break;
                                case -2:
                                    enemy0 |= 0x401004000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x100401000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x40100400000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x40100000000000L;
                                    enemy1 |= 0x1L;
                                    break;
                                case 2:
                                    enemy0 |= 0x40000000000000L;
                                    enemy1 |= 0x401L;
                                    break;
                                case 3:
                                    enemy1 |= 0x100401L;
                                    break;
                            }
                            break;
                        case -4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0xc030L;
                                    break;
                                case -3:
                                    enemy0 |= 0x300c030L;
                                    break;
                                case -2:
                                    enemy0 |= 0xc0300c000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x300c03000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0xc0300c00000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0xc0300000000000L;
                                    enemy1 |= 0x3L;
                                    break;
                                case 2:
                                    enemy0 |= 0xc0000000000000L;
                                    enemy1 |= 0xc03L;
                                    break;
                                case 3:
                                    enemy1 |= 0x300c03L;
                                    break;
                                case 4:
                                    enemy1 |= 0x300c00L;
                                    break;
                            }
                            break;
                        case -3:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0x70L;
                                    break;
                                case -4:
                                    enemy0 |= 0x1c070L;
                                    break;
                                case -3:
                                    enemy0 |= 0x701c070L;
                                    break;
                                case -2:
                                    enemy0 |= 0x1c0701c000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x701c07000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x1c0701c00000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x1c0700000000000L;
                                    enemy1 |= 0x7L;
                                    break;
                                case 2:
                                    enemy0 |= 0x1c0000000000000L;
                                    enemy1 |= 0x1c07L;
                                    break;
                                case 3:
                                    enemy1 |= 0x701c07L;
                                    break;
                                case 4:
                                    enemy1 |= 0x701c00L;
                                    break;
                                case 5:
                                    enemy1 |= 0x700000L;
                                    break;
                            }
                            break;
                        case -2:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0xe0L;
                                    break;
                                case -4:
                                    enemy0 |= 0x380e0L;
                                    break;
                                case -3:
                                    enemy0 |= 0xe0380e0L;
                                    break;
                                case -2:
                                    enemy0 |= 0x380e038000L;
                                    break;
                                case -1:
                                    enemy0 |= 0xe0380e000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x380e03800000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x380e00000000000L;
                                    enemy1 |= 0xeL;
                                    break;
                                case 2:
                                    enemy0 |= 0x380000000000000L;
                                    enemy1 |= 0x380eL;
                                    break;
                                case 3:
                                    enemy1 |= 0xe0380eL;
                                    break;
                                case 4:
                                    enemy1 |= 0xe03800L;
                                    break;
                                case 5:
                                    enemy1 |= 0xe00000L;
                                    break;
                            }
                            break;
                        case -1:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0x1c0L;
                                    break;
                                case -4:
                                    enemy0 |= 0x701c0L;
                                    break;
                                case -3:
                                    enemy0 |= 0x1c0701c0L;
                                    break;
                                case -2:
                                    enemy0 |= 0x701c070000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x1c0701c000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x701c07000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x701c00000000000L;
                                    enemy1 |= 0x1cL;
                                    break;
                                case 2:
                                    enemy0 |= 0x700000000000000L;
                                    enemy1 |= 0x701cL;
                                    break;
                                case 3:
                                    enemy1 |= 0x1c0701cL;
                                    break;
                                case 4:
                                    enemy1 |= 0x1c07000L;
                                    break;
                                case 5:
                                    enemy1 |= 0x1c00000L;
                                    break;
                            }
                            break;
                        case 0:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0x380L;
                                    break;
                                case -4:
                                    enemy0 |= 0xe0380L;
                                    break;
                                case -3:
                                    enemy0 |= 0x380e0380L;
                                    break;
                                case -2:
                                    enemy0 |= 0xe0380e0000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x380e038000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0xe0380e000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0xe03800000000000L;
                                    enemy1 |= 0x38L;
                                    break;
                                case 2:
                                    enemy0 |= 0xe00000000000000L;
                                    enemy1 |= 0xe038L;
                                    break;
                                case 3:
                                    enemy1 |= 0x380e038L;
                                    break;
                                case 4:
                                    enemy1 |= 0x380e000L;
                                    break;
                                case 5:
                                    enemy1 |= 0x3800000L;
                                    break;
                            }
                            break;
                        case 1:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0x700L;
                                    break;
                                case -4:
                                    enemy0 |= 0x1c0700L;
                                    break;
                                case -3:
                                    enemy0 |= 0x701c0700L;
                                    break;
                                case -2:
                                    enemy0 |= 0x1c0701c0000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x701c070000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x1c0701c000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x1c07000000000000L;
                                    enemy1 |= 0x70L;
                                    break;
                                case 2:
                                    enemy0 |= 0x1c00000000000000L;
                                    enemy1 |= 0x1c070L;
                                    break;
                                case 3:
                                    enemy1 |= 0x701c070L;
                                    break;
                                case 4:
                                    enemy1 |= 0x701c000L;
                                    break;
                                case 5:
                                    enemy1 |= 0x7000000L;
                                    break;
                            }
                            break;
                        case 2:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0xe00L;
                                    break;
                                case -4:
                                    enemy0 |= 0x380e00L;
                                    break;
                                case -3:
                                    enemy0 |= 0xe0380e00L;
                                    break;
                                case -2:
                                    enemy0 |= 0x380e0380000L;
                                    break;
                                case -1:
                                    enemy0 |= 0xe0380e0000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x380e038000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x380e000000000000L;
                                    enemy1 |= 0xe0L;
                                    break;
                                case 2:
                                    enemy0 |= 0x3800000000000000L;
                                    enemy1 |= 0x380e0L;
                                    break;
                                case 3:
                                    enemy1 |= 0xe0380e0L;
                                    break;
                                case 4:
                                    enemy1 |= 0xe038000L;
                                    break;
                                case 5:
                                    enemy1 |= 0xe000000L;
                                    break;
                            }
                            break;
                        case 3:
                            switch (cur.y - loc.y) { 
                                case -5:
                                    enemy0 |= 0x1c00L;
                                    break;
                                case -4:
                                    enemy0 |= 0x701c00L;
                                    break;
                                case -3:
                                    enemy0 |= 0x1c0701c00L;
                                    break;
                                case -2:
                                    enemy0 |= 0x701c0700000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x1c0701c0000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x701c070000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x701c000000000000L;
                                    enemy1 |= 0x1c0L;
                                    break;
                                case 2:
                                    enemy0 |= 0x7000000000000000L;
                                    enemy1 |= 0x701c0L;
                                    break;
                                case 3:
                                    enemy1 |= 0x1c0701c0L;
                                    break;
                                case 4:
                                    enemy1 |= 0x1c070000L;
                                    break;
                                case 5:
                                    enemy1 |= 0x1c000000L;
                                    break;
                            }
                            break;
                        case 4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x601800L;
                                    break;
                                case -3:
                                    enemy0 |= 0x180601800L;
                                    break;
                                case -2:
                                    enemy0 |= 0x60180600000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x18060180000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x6018060000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x6018000000000000L;
                                    enemy1 |= 0x180L;
                                    break;
                                case 2:
                                    enemy0 |= 0x6000000000000000L;
                                    enemy1 |= 0x60180L;
                                    break;
                                case 3:
                                    enemy1 |= 0x18060180L;
                                    break;
                                case 4:
                                    enemy1 |= 0x18060000L;
                                    break;
                            }
                            break;
                        case 5:
                            switch (cur.y - loc.y) { 
                                case -3:
                                    enemy0 |= 0x100401000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x40100400000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x10040100000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x4010040000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x4010000000000000L;
                                    enemy1 |= 0x100L;
                                    break;
                                case 2:
                                    enemy0 |= 0x4000000000000000L;
                                    enemy1 |= 0x40100L;
                                    break;
                                case 3:
                                    enemy1 |= 0x10040100L;
                                    break;
                            }
                            break;
                    }
                    break;
                case UnitType.BABY_RAT:
                    switch (cur.x - loc.x) { 
                        case -4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x10L;
                                    break;
                                case -3:
                                    enemy0 |= 0x4000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x1000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x400000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x100000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x40000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x1L;
                                    break;
                                case 3:
                                    enemy1 |= 0x400L;
                                    break;
                                case 4:
                                    enemy1 |= 0x100000L;
                                    break;
                            }
                            break;
                        case -3:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x20L;
                                    break;
                                case -3:
                                    enemy0 |= 0x8000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x2000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x800000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x200000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x80000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x2L;
                                    break;
                                case 3:
                                    enemy1 |= 0x800L;
                                    break;
                                case 4:
                                    enemy1 |= 0x200000L;
                                    break;
                            }
                            break;
                        case -2:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x40L;
                                    break;
                                case -3:
                                    enemy0 |= 0x10000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x4000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x1000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x400000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x100000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x4L;
                                    break;
                                case 3:
                                    enemy1 |= 0x1000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x400000L;
                                    break;
                            }
                            break;
                        case -1:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x80L;
                                    break;
                                case -3:
                                    enemy0 |= 0x20000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x8000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x2000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x800000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x200000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x8L;
                                    break;
                                case 3:
                                    enemy1 |= 0x2000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x800000L;
                                    break;
                            }
                            break;
                        case 0:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x100L;
                                    break;
                                case -3:
                                    enemy0 |= 0x40000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x10000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x4000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x1000000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x400000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x10L;
                                    break;
                                case 3:
                                    enemy1 |= 0x4000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x1000000L;
                                    break;
                            }
                            break;
                        case 1:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x200L;
                                    break;
                                case -3:
                                    enemy0 |= 0x80000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x20000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x8000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x2000000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x800000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x20L;
                                    break;
                                case 3:
                                    enemy1 |= 0x8000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x2000000L;
                                    break;
                            }
                            break;
                        case 2:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x400L;
                                    break;
                                case -3:
                                    enemy0 |= 0x100000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x40000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x10000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x4000000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x1000000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x40L;
                                    break;
                                case 3:
                                    enemy1 |= 0x10000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x4000000L;
                                    break;
                            }
                            break;
                        case 3:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x800L;
                                    break;
                                case -3:
                                    enemy0 |= 0x200000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x80000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x20000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x8000000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x2000000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x80L;
                                    break;
                                case 3:
                                    enemy1 |= 0x20000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x8000000L;
                                    break;
                            }
                            break;
                        case 4:
                            switch (cur.y - loc.y) { 
                                case -4:
                                    enemy0 |= 0x1000L;
                                    break;
                                case -3:
                                    enemy0 |= 0x400000L;
                                    break;
                                case -2:
                                    enemy0 |= 0x100000000L;
                                    break;
                                case -1:
                                    enemy0 |= 0x40000000000L;
                                    break;
                                case 0:
                                    enemy0 |= 0x10000000000000L;
                                    break;
                                case 1:
                                    enemy0 |= 0x4000000000000000L;
                                    break;
                                case 2:
                                    enemy1 |= 0x100L;
                                    break;
                                case 3:
                                    enemy1 |= 0x40000L;
                                    break;
                                case 4:
                                    enemy1 |= 0x10000000L;
                                    break;
                            }
                            break;
                    }
            }
        }
        Bfs.enemy0 = enemy0;
        Bfs.enemy1 = enemy1;

        RobotInfo[] cat_infos = Unit.cat_infos;
        long cat0 = 0, cat1 = 0;
        for (int i = 0; i < cat_infos.length; ++i) {
            RobotInfo cat_info = cat_infos[i];

            MapLocation cur = cat_info.getLocation();
            switch (cur.x - loc.x) { 
                case -5:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x10L;
                            break;
                        case -4:
                            cat0 |= 0x4010L;
                            break;
                        case -3:
                            cat0 |= 0x1004000L;
                            break;
                        case -2:
                            cat0 |= 0x401000000L;
                            break;
                        case -1:
                            cat0 |= 0x100400000000L;
                            break;
                        case 0:
                            cat0 |= 0x40100000000000L;
                            break;
                        case 1:
                            cat0 |= 0x40000000000000L;
                            cat1 |= 0x1L;
                            break;
                        case 2:
                            cat1 |= 0x401L;
                            break;
                        case 3:
                            cat1 |= 0x100400L;
                            break;
                        case 4:
                            cat1 |= 0x100000L;
                            break;
                    }
                    break;
                case -4:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x30L;
                            break;
                        case -4:
                            cat0 |= 0xc030L;
                            break;
                        case -3:
                            cat0 |= 0x300c000L;
                            break;
                        case -2:
                            cat0 |= 0xc03000000L;
                            break;
                        case -1:
                            cat0 |= 0x300c00000000L;
                            break;
                        case 0:
                            cat0 |= 0xc0300000000000L;
                            break;
                        case 1:
                            cat0 |= 0xc0000000000000L;
                            cat1 |= 0x3L;
                            break;
                        case 2:
                            cat1 |= 0xc03L;
                            break;
                        case 3:
                            cat1 |= 0x300c00L;
                            break;
                        case 4:
                            cat1 |= 0x300000L;
                            break;
                    }
                    break;
                case -3:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x60L;
                            break;
                        case -4:
                            cat0 |= 0x18060L;
                            break;
                        case -3:
                            cat0 |= 0x6018000L;
                            break;
                        case -2:
                            cat0 |= 0x1806000000L;
                            break;
                        case -1:
                            cat0 |= 0x601800000000L;
                            break;
                        case 0:
                            cat0 |= 0x180600000000000L;
                            break;
                        case 1:
                            cat0 |= 0x180000000000000L;
                            cat1 |= 0x6L;
                            break;
                        case 2:
                            cat1 |= 0x1806L;
                            break;
                        case 3:
                            cat1 |= 0x601800L;
                            break;
                        case 4:
                            cat1 |= 0x600000L;
                            break;
                    }
                    break;
                case -2:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0xc0L;
                            break;
                        case -4:
                            cat0 |= 0x300c0L;
                            break;
                        case -3:
                            cat0 |= 0xc030000L;
                            break;
                        case -2:
                            cat0 |= 0x300c000000L;
                            break;
                        case -1:
                            cat0 |= 0xc03000000000L;
                            break;
                        case 0:
                            cat0 |= 0x300c00000000000L;
                            break;
                        case 1:
                            cat0 |= 0x300000000000000L;
                            cat1 |= 0xcL;
                            break;
                        case 2:
                            cat1 |= 0x300cL;
                            break;
                        case 3:
                            cat1 |= 0xc03000L;
                            break;
                        case 4:
                            cat1 |= 0xc00000L;
                            break;
                    }
                    break;
                case -1:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x180L;
                            break;
                        case -4:
                            cat0 |= 0x60180L;
                            break;
                        case -3:
                            cat0 |= 0x18060000L;
                            break;
                        case -2:
                            cat0 |= 0x6018000000L;
                            break;
                        case -1:
                            cat0 |= 0x1806000000000L;
                            break;
                        case 0:
                            cat0 |= 0x601800000000000L;
                            break;
                        case 1:
                            cat0 |= 0x600000000000000L;
                            cat1 |= 0x18L;
                            break;
                        case 2:
                            cat1 |= 0x6018L;
                            break;
                        case 3:
                            cat1 |= 0x1806000L;
                            break;
                        case 4:
                            cat1 |= 0x1800000L;
                            break;
                    }
                    break;
                case 0:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x300L;
                            break;
                        case -4:
                            cat0 |= 0xc0300L;
                            break;
                        case -3:
                            cat0 |= 0x300c0000L;
                            break;
                        case -2:
                            cat0 |= 0xc030000000L;
                            break;
                        case -1:
                            cat0 |= 0x300c000000000L;
                            break;
                        case 0:
                            cat0 |= 0xc03000000000000L;
                            break;
                        case 1:
                            cat0 |= 0xc00000000000000L;
                            cat1 |= 0x30L;
                            break;
                        case 2:
                            cat1 |= 0xc030L;
                            break;
                        case 3:
                            cat1 |= 0x300c000L;
                            break;
                        case 4:
                            cat1 |= 0x3000000L;
                            break;
                    }
                    break;
                case 1:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x600L;
                            break;
                        case -4:
                            cat0 |= 0x180600L;
                            break;
                        case -3:
                            cat0 |= 0x60180000L;
                            break;
                        case -2:
                            cat0 |= 0x18060000000L;
                            break;
                        case -1:
                            cat0 |= 0x6018000000000L;
                            break;
                        case 0:
                            cat0 |= 0x1806000000000000L;
                            break;
                        case 1:
                            cat0 |= 0x1800000000000000L;
                            cat1 |= 0x60L;
                            break;
                        case 2:
                            cat1 |= 0x18060L;
                            break;
                        case 3:
                            cat1 |= 0x6018000L;
                            break;
                        case 4:
                            cat1 |= 0x6000000L;
                            break;
                    }
                    break;
                case 2:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0xc00L;
                            break;
                        case -4:
                            cat0 |= 0x300c00L;
                            break;
                        case -3:
                            cat0 |= 0xc0300000L;
                            break;
                        case -2:
                            cat0 |= 0x300c0000000L;
                            break;
                        case -1:
                            cat0 |= 0xc030000000000L;
                            break;
                        case 0:
                            cat0 |= 0x300c000000000000L;
                            break;
                        case 1:
                            cat0 |= 0x3000000000000000L;
                            cat1 |= 0xc0L;
                            break;
                        case 2:
                            cat1 |= 0x300c0L;
                            break;
                        case 3:
                            cat1 |= 0xc030000L;
                            break;
                        case 4:
                            cat1 |= 0xc000000L;
                            break;
                    }
                    break;
                case 3:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x1800L;
                            break;
                        case -4:
                            cat0 |= 0x601800L;
                            break;
                        case -3:
                            cat0 |= 0x180600000L;
                            break;
                        case -2:
                            cat0 |= 0x60180000000L;
                            break;
                        case -1:
                            cat0 |= 0x18060000000000L;
                            break;
                        case 0:
                            cat0 |= 0x6018000000000000L;
                            break;
                        case 1:
                            cat0 |= 0x6000000000000000L;
                            cat1 |= 0x180L;
                            break;
                        case 2:
                            cat1 |= 0x60180L;
                            break;
                        case 3:
                            cat1 |= 0x18060000L;
                            break;
                        case 4:
                            cat1 |= 0x18000000L;
                            break;
                    }
                    break;
                case 4:
                    switch (cur.y - loc.y) { 
                        case -5:
                            cat0 |= 0x1000L;
                            break;
                        case -4:
                            cat0 |= 0x401000L;
                            break;
                        case -3:
                            cat0 |= 0x100400000L;
                            break;
                        case -2:
                            cat0 |= 0x40100000000L;
                            break;
                        case -1:
                            cat0 |= 0x10040000000000L;
                            break;
                        case 0:
                            cat0 |= 0x4010000000000000L;
                            break;
                        case 1:
                            cat0 |= 0x4000000000000000L;
                            cat1 |= 0x100L;
                            break;
                        case 2:
                            cat1 |= 0x40100L;
                            break;
                        case 3:
                            cat1 |= 0x10040000L;
                            break;
                        case 4:
                            cat1 |= 0x10000000L;
                            break;
                    }
                    break;
            }
        }
        Bfs.cat0 = cat0;
        Bfs.cat1 = cat1;

        if (rc.isMovementReady()) {
            long adj_robot = 0;
            if (!rc.canMove(Direction.NORTH)) {
                adj_robot |= 0x400000000000000L;
            }
            if (!rc.canMove(Direction.NORTHEAST)) {
                adj_robot |= 0x800000000000000L;
            }
            if (!rc.canMove(Direction.EAST)) {
                adj_robot |= 0x2000000000000L;
            }
            if (!rc.canMove(Direction.SOUTHEAST)) {
                adj_robot |= 0x8000000000L;
            }
            if (!rc.canMove(Direction.SOUTH)) {
                adj_robot |= 0x4000000000L;
            }
            if (!rc.canMove(Direction.SOUTHWEST)) {
                adj_robot |= 0x2000000000L;
            }
            if (!rc.canMove(Direction.WEST)) {
                adj_robot |= 0x800000000000L;
            }
            if (!rc.canMove(Direction.NORTHWEST)) {
                adj_robot |= 0x200000000000000L;
            }
            pass_ignore_dirt0 &= ~(pass0 & adj_robot);
            pass0 &= ~adj_robot;
        }

        Safety.pass = pass0 >>> 20 | pass1 << 44;
        Bfs.pass0 = pass0 & ~ally0 & ~enemy0 & ~cat0;
        Bfs.pass1 = pass1 & ~ally1 & ~enemy1 & ~cat1;
        Bfs.pass_ignore_dirt0 = pass_ignore_dirt0 & ~ally0 & ~enemy0 & ~cat0;
        Bfs.pass_ignore_dirt1 = pass_ignore_dirt1 & ~ally1 & ~enemy1 & ~cat1;
    }

    /**
     * ~2500 bytecode
     */
    public static void compute_reach() {
        long reach0 = 1L << 48, reach1 = 0, pass0 = Bfs.pass0, pass1 = Bfs.pass1;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        Bfs.reach0 = reach0;
        Bfs.reach1 = reach1;
        long reach_ignore_dirt0 = 1L << 48, reach_ignore_dirt1 = 0, pass_ignore_dirt0 = Bfs.pass_ignore_dirt0, pass_ignore_dirt1 = Bfs.pass_ignore_dirt1;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        Bfs.reach_ignore_dirt0 = reach_ignore_dirt0;
        Bfs.reach_ignore_dirt1 = reach_ignore_dirt1;
        long reach_greedy0 = 1L << 48, reach_greedy1 = 0, pass_greedy0 = Bfs.pass_greedy0, pass_greedy1 = Bfs.pass_greedy1;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        reach_greedy0 |= (reach_greedy0 << 1) | (reach_greedy0 >>> 1);
        reach_greedy1 |= (reach_greedy1 << 1) | (reach_greedy1 >>> 1);
        reach_greedy0 |= (reach_greedy0 >>> 10) | (reach_greedy1 << 54);
        reach_greedy1 = (reach_greedy1 >>> 10 | reach_greedy1 | reach_greedy1 << 10 | reach_greedy0 >>> 54) & pass_greedy1;
        reach_greedy0 = (reach_greedy0 << 10 | reach_greedy0) & pass_greedy0;

        Bfs.reach_greedy0 = reach_greedy0;
        Bfs.reach_greedy1 = reach_greedy1;
    }

    public static boolean can_reach(MapLocation target) {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return (reach0 >> (dx + dy * 10 + 48) & 1) > 0;
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return (reach1 >> (dx + dy * 10 - 16) & 1) > 0;
            }
        }

        return false;
    }

    public static boolean can_reach_ignore_dirt(MapLocation target) {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return (reach_ignore_dirt0 >> (dx + dy * 10 + 48) & 1) > 0;
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return (reach_ignore_dirt1 >> (dx + dy * 10 - 16) & 1) > 0;
            }
        }

        return false;
    }

    public static boolean can_reach_greedy(MapLocation target) {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return (reach_greedy0 >> (dx + dy * 10 + 48) & 1) > 0;
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return (reach_greedy1 >> (dx + dy * 10 - 16) & 1) > 0;
            }
        }

        return false;
    }

    public static boolean move(MapLocation target) throws Exception {
        return move(target, false);
    }

    public static boolean move(MapLocation target, boolean greedy) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return move(1L << (dx + dy * 10 + 48), 0, greedy);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return move(0, 1L << (dx + dy * 10 - 16), greedy);
            }
        }

        return false;
    }

    public static boolean move_to_adj(MapLocation target) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                long r0 = 1L << (dx + dy * 10 + 48), r1 = 0;
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
                r0 = (r0 << 10 | r0) & reach0;

                return move(r0, r1, false);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                long r0 = 0, r1 = 1L << (dx + dy * 10 - 16);
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
                r0 = (r0 << 10 | r0) & reach0;

                return move(r0, r1, false);
            }
        }

        return false;
    }

    public static void move_adj(long r0, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return;

        RobotController rc = Unit.rc;
        Direction my_dir = rc.getDirection();

        long score = 0;
        Direction best = null;

        if (rc.canTurn()) { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                        case Direction.EAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHWEST:
                        case Direction.NORTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                        case Direction.SOUTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTH:
                        case Direction.EAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                        case Direction.SOUTH:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHEAST:
                        case Direction.SOUTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.EAST:
                        case Direction.SOUTH:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                        case Direction.WEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                        case Direction.NORTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTH:
                        case Direction.WEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                        case Direction.NORTH:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHWEST:
                        case Direction.NORTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                        case Direction.NORTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.WEST:
                        case Direction.NORTH:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                }
            }
        } else { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                }
            }
        }

        if (best != null) {
            Movement.move(best);
        }
    }


    public static boolean move_ignore_dirt(MapLocation target) throws Exception {
        return move_ignore_dirt(target, false);
    }

    public static boolean move_ignore_dirt(MapLocation target, boolean greedy) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return move_ignore_dirt(1L << (dx + dy * 10 + 48), 0, greedy);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return move_ignore_dirt(0, 1L << (dx + dy * 10 - 16), greedy);
            }
        }

        return false;
    }

    public static boolean move_to_adj_ignore_dirt(MapLocation target) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                long r0 = 1L << (dx + dy * 10 + 48), r1 = 0;
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach_ignore_dirt1;
                r0 = (r0 << 10 | r0) & reach_ignore_dirt0;

                return move_ignore_dirt(r0, r1, false);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                long r0 = 0, r1 = 1L << (dx + dy * 10 - 16);
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach_ignore_dirt1;
                r0 = (r0 << 10 | r0) & reach_ignore_dirt0;

                return move_ignore_dirt(r0, r1, false);
            }
        }

        return false;
    }

    public static void move_adj_ignore_dirt(long r0, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return;

        RobotController rc = Unit.rc;
        Direction my_dir = rc.getDirection();
        MapLocation loc = rc.getLocation();
        StringBuilder[] pass = Unit.pass;

        long score = 0;
        Direction best = null;

        if (rc.canTurn()) { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                        case Direction.EAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHWEST:
                        case Direction.NORTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                        case Direction.SOUTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTH:
                        case Direction.EAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                        case Direction.SOUTH:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHEAST:
                        case Direction.SOUTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.EAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.EAST:
                        case Direction.SOUTH:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                        case Direction.WEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                        case Direction.NORTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTH:
                        case Direction.WEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHWEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                        case Direction.NORTH:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHWEST:
                        case Direction.NORTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.WEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                        case Direction.NORTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.WEST:
                        case Direction.NORTH:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHWEST;
                            }
                        }
                    }
                }
            }
        } else { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.EAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHWEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.WEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHWEST;
                            }
                        }
                    }
                }
            }
        }

        if (best != null) {
            Movement.move_ignore_dirt(best);
        }
    }

    public static boolean move(long r0, long r1, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return true;

        long reach0 = Bfs.reach0, reach1 = Bfs.reach1;
        r0 &= reach0;
        r1 &= reach1;
        if ((r0 | r1) == 0) return false;
        final long ADJ = 0b111000000011100000001110000000000000000000000000000000000000L;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        throw new Exception("No shortest path");
    }

    public static boolean move_ignore_dirt(long r0, long r1, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return true;

        long reach0 = Bfs.reach0, reach1 = Bfs.reach1, reach_ignore_dirt0 = Bfs.reach_ignore_dirt0, reach_ignore_dirt1 = Bfs.reach_ignore_dirt1;
        long rid0 = r0 & reach_ignore_dirt0, rid1 = r1 & reach_ignore_dirt1;
        if ((rid0 | rid1) == 0) return false;
        r0 &= reach0;
        r1 &= reach1;
        final long ADJ = 0b111000000011100000001110000000000000000000000000000000000000L;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        throw new Exception("No shortest path");
    }
}