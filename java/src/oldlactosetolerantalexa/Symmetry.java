package oldlactosetolerantalexa;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;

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
        update_mines();

        RobotController rc = Unit.rc;
        StringBuilder[] pass = Unit.pass, seen = Unit.seen;
        MapLocation loc = rc.getLocation();
        int H = Unit.H, W = Unit.W, x = loc.x, y = loc.y;
        long cur, opp, mask;

        if (ver) {
            switch (y) {
                default:
                    cur = Long.parseLong(pass[y - 4].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y + 3].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y - 4].toString(), 2);
                    mask &= Long.parseLong(seen[H - y + 3].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 3:
                    cur = Long.parseLong(pass[y - 3].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y + 2].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y - 3].toString(), 2);
                    mask &= Long.parseLong(seen[H - y + 2].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 2:
                    cur = Long.parseLong(pass[y - 2].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y + 1].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y - 2].toString(), 2);
                    mask &= Long.parseLong(seen[H - y + 1].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 1:
                    cur = Long.parseLong(pass[y - 1].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y - 1].toString(), 2);
                    mask &= Long.parseLong(seen[H - y].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 0:
                    cur = Long.parseLong(pass[y].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y - 1].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y].toString(), 2);
                    mask &= Long.parseLong(seen[H - y - 1].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
            }

            switch (H - y) {
                default:
                    cur = Long.parseLong(pass[y + 4].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y - 5].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y + 4].toString(), 2);
                    mask &= Long.parseLong(seen[H - y - 5].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 4:
                    cur = Long.parseLong(pass[y + 3].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y - 4].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y + 3].toString(), 2);
                    mask &= Long.parseLong(seen[H - y - 4].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 3:
                    cur = Long.parseLong(pass[y + 2].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y - 3].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y + 2].toString(), 2);
                    mask &= Long.parseLong(seen[H - y - 3].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 2:
                    cur = Long.parseLong(pass[y + 1].toString().replace('2', '1').replace('3', '0'), 2);
                    opp = Long.parseLong(pass[H - y - 2].toString().replace('2', '1').replace('3', '0'), 2);
                    mask = Long.parseLong(seen[y + 1].toString(), 2);
                    mask &= Long.parseLong(seen[H - y - 2].toString(), 2);
                    if ((((cur ^ opp) >>> 1) & mask) > 0) ver = false;
                case 1:
            }
        }

        StringBuilder sb;
        if (hor) {
            switch (y) {
                default:
                    sb = pass[y - 4];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y - 4];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 3:
                    sb = pass[y - 3];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y - 3];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 2:
                    sb = pass[y - 2];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y - 2];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 1:
                    sb = pass[y - 1];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y - 1];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 0:
                    sb = pass[y];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
            }

            switch (H - y) {
                default:
                    sb = pass[y + 4];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y + 4];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 4:
                    sb = pass[y + 3];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y + 3];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 3:
                    sb = pass[y + 2];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y + 2];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 2:
                    sb = pass[y + 1];
                    cur = Long.parseLong(sb.toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    sb = seen[y + 1];
                    mask = Long.parseLong(sb.toString(), 2);
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) hor = false;
                case 1:
            }
        }

        if (rot) {
            switch (y) {
                default:
                    cur = Long.parseLong(pass[y - 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y + 3];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y - 4].toString(), 2);
                    sb = seen[H - y + 3];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 3:
                    cur = Long.parseLong(pass[y - 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y + 2];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y - 3].toString(), 2);
                    sb = seen[H - y + 2];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 2:
                    cur = Long.parseLong(pass[y - 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y + 1];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y - 2].toString(), 2);
                    sb = seen[H - y + 1];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 1:
                    cur = Long.parseLong(pass[y - 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y - 1].toString(), 2);
                    sb = seen[H - y];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 0:
                    cur = Long.parseLong(pass[y].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y - 1];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y].toString(), 2);
                    sb = seen[H - y - 1];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
            }

            switch (H - y) {
                default:
                    cur = Long.parseLong(pass[y + 4].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y - 5];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y + 4].toString(), 2);
                    sb = seen[H - y - 5];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 4:
                    cur = Long.parseLong(pass[y + 3].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y - 4];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y + 3].toString(), 2);
                    sb = seen[H - y - 4];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 3:
                    cur = Long.parseLong(pass[y + 2].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y - 3];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y + 2].toString(), 2);
                    sb = seen[H - y - 3];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 2:
                    cur = Long.parseLong(pass[y + 1].toString().replace('2', '1').replace('3', '0'), 2) >>> 1;
                    sb = pass[H - y - 2];
                    opp = Long.parseLong(sb.reverse().toString().replace('2', '1').replace('3', '0'), 2);
                    sb.reverse();
                    mask = Long.parseLong(seen[y + 1].toString(), 2);
                    sb = seen[H - y - 2];
                    mask &= Long.parseLong(sb.reverse().toString(), 2);
                    sb.reverse();
                    if (((cur ^ opp) & mask) > 0) rot = false;
                case 1:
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