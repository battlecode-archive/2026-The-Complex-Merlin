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
        long[] seen = TileManager.seen, wall = TileManager.wall;
        MapLocation loc = rc.getLocation();
        int H = Unit.H, W = Unit.W, x = loc.x, y = loc.y;
        long cur, opp, mask;
        long rowm4 = 0, rowm3 = 0, rowm2 = 0, rowm1 = 0, row0 = 0, rowp1 = 0, rowp2 = 0, rowp3 = 0, rowp4 = 0;
        long rev_rowm4 = 0, rev_rowm3 = 0, rev_rowm2 = 0, rev_rowm1 = 0, rev_row0 = 0, rev_rowp1 = 0, rev_rowp2 = 0, rev_rowp3 = 0, rev_rowp4 = 0;
        long maskm4 = 0, maskm3 = 0, maskm2 = 0, maskm1 = 0, mask0 = 0, maskp1 = 0, maskp2 = 0, maskp3 = 0, maskp4 = 0;
        long rev_maskm4 = 0, rev_maskm3 = 0, rev_maskm2 = 0, rev_maskm1 = 0, rev_mask0 = 0, rev_maskp1 = 0, rev_maskp2 = 0, rev_maskp3 = 0, rev_maskp4 = 0;

        int shift = 64 - W;
        switch (y) { 
            default:
                rowm4 = wall[y - 4];
                rev_rowm4 = Long.reverse(rowm4) >>> shift;
                maskm4 = seen[y - 4];
                rev_maskm4 = Long.reverse(maskm4) >>> shift;
            case 3:
                rowm3 = wall[y - 3];
                rev_rowm3 = Long.reverse(rowm3) >>> shift;
                maskm3 = seen[y - 3];
                rev_maskm3 = Long.reverse(maskm3) >>> shift;
            case 2:
                rowm2 = wall[y - 2];
                rev_rowm2 = Long.reverse(rowm2) >>> shift;
                maskm2 = seen[y - 2];
                rev_maskm2 = Long.reverse(maskm2) >>> shift;
            case 1:
                rowm1 = wall[y - 1];
                rev_rowm1 = Long.reverse(rowm1) >>> shift;
                maskm1 = seen[y - 1];
                rev_maskm1 = Long.reverse(maskm1) >>> shift;
            case 0:
                row0 = wall[y];
                rev_row0 = Long.reverse(row0) >>> shift;
                mask0 = seen[y];
                rev_mask0 = Long.reverse(mask0) >>> shift;
        }
        switch (H - y) { 
            default:
                rowp4 = wall[y + 4];
                rev_rowp4 = Long.reverse(rowp4) >>> shift;
                maskp4 = seen[y + 4];
                rev_maskp4 = Long.reverse(maskp4) >>> shift;
            case 4:
                rowp3 = wall[y + 3];
                rev_rowp3 = Long.reverse(rowp3) >>> shift;
                maskp3 = seen[y + 3];
                rev_maskp3 = Long.reverse(maskp3) >>> shift;
            case 3:
                rowp2 = wall[y + 2];
                rev_rowp2 = Long.reverse(rowp2) >>> shift;
                maskp2 = seen[y + 2];
                rev_maskp2 = Long.reverse(maskp2) >>> shift;
            case 2:
                rowp1 = wall[y + 1];
                rev_rowp1 = Long.reverse(rowp1) >>> shift;
                maskp1 = seen[y + 1];
                rev_maskp1 = Long.reverse(maskp1) >>> shift;
            case 1:
        }

        switch (y) { 
            default:
                if (((rowm4 ^ rev_rowm4) & maskm4 & rev_maskm4) > 0) hor = false;
                if (((rowm4 ^ wall[H - y + 3]) & maskm4 & seen[H - y + 3]) > 0) ver = false;
                if (((rev_rowm4 ^ wall[H - y + 3]) & rev_maskm4 & seen[H - y + 3]) > 0) rot = false;
            case 3:
                if (((rowm3 ^ rev_rowm3) & maskm3 & rev_maskm3) > 0) hor = false;
                if (((rowm3 ^ wall[H - y + 2]) & maskm3 & seen[H - y + 2]) > 0) ver = false;
                if (((rev_rowm3 ^ wall[H - y + 2]) & rev_maskm3 & seen[H - y + 2]) > 0) rot = false;
            case 2:
                if (((rowm2 ^ rev_rowm2) & maskm2 & rev_maskm2) > 0) hor = false;
                if (((rowm2 ^ wall[H - y + 1]) & maskm2 & seen[H - y + 1]) > 0) ver = false;
                if (((rev_rowm2 ^ wall[H - y + 1]) & rev_maskm2 & seen[H - y + 1]) > 0) rot = false;
            case 1:
                if (((rowm1 ^ rev_rowm1) & maskm1 & rev_maskm1) > 0) hor = false;
                if (((rowm1 ^ wall[H - y]) & maskm1 & seen[H - y]) > 0) ver = false;
                if (((rev_rowm1 ^ wall[H - y]) & rev_maskm1 & seen[H - y]) > 0) rot = false;
            case 0:
                if (((row0 ^ rev_row0) & mask0 & rev_mask0) > 0) hor = false;
                if (((row0 ^ wall[H - y - 1]) & mask0 & seen[H - y - 1]) > 0) ver = false;
                if (((rev_row0 ^ wall[H - y - 1]) & rev_mask0 & seen[H - y - 1]) > 0) rot = false;
        }
        switch (H - y) { 
            default:
                if (((rowp4 ^ rev_rowp4) & maskp4 & rev_maskp4) > 0) hor = false;
                if (((rowp4 ^ wall[H - y - 5]) & maskp4 & seen[H - y - 5]) > 0) ver = false;
                if (((rev_rowp4 ^ wall[H - y - 5]) & rev_maskp4 & seen[H - y - 5]) > 0) rot = false;
            case 4:
                if (((rowp3 ^ rev_rowp3) & maskp3 & rev_maskp3) > 0) hor = false;
                if (((rowp3 ^ wall[H - y - 4]) & maskp3 & seen[H - y - 4]) > 0) ver = false;
                if (((rev_rowp3 ^ wall[H - y - 4]) & rev_maskp3 & seen[H - y - 4]) > 0) rot = false;
            case 3:
                if (((rowp2 ^ rev_rowp2) & maskp2 & rev_maskp2) > 0) hor = false;
                if (((rowp2 ^ wall[H - y - 3]) & maskp2 & seen[H - y - 3]) > 0) ver = false;
                if (((rev_rowp2 ^ wall[H - y - 3]) & rev_maskp2 & seen[H - y - 3]) > 0) rot = false;
            case 2:
                if (((rowp1 ^ rev_rowp1) & maskp1 & rev_maskp1) > 0) hor = false;
                if (((rowp1 ^ wall[H - y - 2]) & maskp1 & seen[H - y - 2]) > 0) ver = false;
                if (((rev_rowp1 ^ wall[H - y - 2]) & rev_maskp1 & seen[H - y - 2]) > 0) rot = false;
            case 1:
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