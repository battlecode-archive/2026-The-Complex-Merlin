package lactosetolerantalexa;

import battlecode.common.*;

public class Spawning {
    public static int last_spawn;

    public static void defence_spawn(MapLocation cat) throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;

        MapLocation loc = rc.getLocation();
        Direction dir = (new MapLocation(loc.x << 1, loc.y << 1)).directionTo(new MapLocation(cat.x << 1 | 1, cat.y << 1 | 1));

        if(rc.isCooperation()) {
            if(rc.getRoundNum() - last_spawn <= 2 && loc.distanceSquaredTo(cat) >= 6) return;
            if(rc.getCurrentRatCost() > 40) return;
        }

        int bad_range = 10;
        MapLocation cat_loc = AttackCat.cat_loc, best = null, cur;
        int score = 10000;

        cur = loc.translate(-3, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, -1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, 0);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, 1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, -1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, 0);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, 1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, -3);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, 3);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, -3);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, 3);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, -3);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, 3);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, -1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, 0);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, 1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, -2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, -1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, 0);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, 1);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, 2);
        if (rc.canBuildRat(cur)) {
            int dist = cur.distanceSquaredTo(cat_loc);
            if (dist > bad_range) {
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        if (best != null) {
            rc.buildRat(best);
        }
    }

    public static void econ_spawn() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.canTurn()) return;

        int cost = rc.getCurrentRatCost(), cheese = rc.getGlobalCheese();
//        if (!(cost <= 10 && cheese >= 300) && !(cost <= 20 && cheese >= 1200)) return;
        if (!(cost <= 10 && cheese >= 150) && !(cost <= 20 && cheese >= 1200)) return;

        int closest = 10000;
        MapLocation best = null, centre = Unit.centre;
        
        MapLocation loc = rc.getLocation().translate(3, 2);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTHWEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTHWEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTHEAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(centre);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        if (best != null) {
            if (rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(best).opposite());
            }
            rc.buildRat(best);
        }
    }
}
