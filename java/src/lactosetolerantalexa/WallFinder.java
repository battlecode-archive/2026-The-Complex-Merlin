package lactosetolerantalexa;

import battlecode.common.*;

public class WallFinder {
    /**
     * ~500 bytecode?
     * @return closest wall if it can find one, null otherwise
     */
    public static MapLocation find_wall() {
        MapLocation loc = Unit.rc.getLocation(), cur;
        StringBuilder[] pass = Unit.pass;
        int W = Unit.W, H = Unit.H, x = loc.x, y = loc.y;
        int opp = W - x;

        int dist = 10000;
        MapLocation best = null;
        String row;
        int idx;
        StringBuilder sb;

        switch (y) {
            default:
                row = pass[y - 4].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y - 4);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y - 4);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 3:
                row = pass[y - 3].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y - 3);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y - 3);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 2:
                row = pass[y - 2].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y - 2);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y - 2);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 1:
                row = pass[y - 1].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y - 1);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y - 1);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                case 0:
                    case -1:
                }
            case 0:
                row = pass[y].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
        }

        switch (H - y) {
            default:
                row = pass[y + 4].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y + 4);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y + 4);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 4:
                row = pass[y + 3].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y + 3);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y + 3);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 3:
                row = pass[y + 2].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y + 2);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y + 2);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 2:
                row = pass[y + 1].toString().replace('3', '2');
                idx = row.indexOf('2', x);
                switch (idx) {
                    default:
                        if (idx < W) {
                            cur = new MapLocation(idx, y + 1);
                            int cur_dist = loc.distanceSquaredTo(cur);
                            if (cur_dist < dist) {
                                best = cur;
                                dist = cur_dist;
                            }
                        }
                    case -1:
                }
                sb = new StringBuilder(row).reverse();
                idx = sb.indexOf("2", opp);
                switch (idx) {
                    default:
                        cur = new MapLocation(W - idx, y + 1);
                        int cur_dist = loc.distanceSquaredTo(cur);
                        if (cur_dist < dist) {
                            best = cur;
                            dist = cur_dist;
                        }
                    case 0:
                    case -1:
                }
            case 1:
        }
        Unit.debug(best);

        return best;
    }
}
