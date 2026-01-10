package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Unit;

public class Spawning {
    public static int last_spawn;

    /**
     * ~1500 bytecode
     * @param cat where the cat is
     */
    public static void cat_defence_spawn(MapLocation cat) throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        if (!rc.isActionReady()) return;

        MapLocation loc = rc.getLocation();
        MapLocation twice_loc = new MapLocation(loc.x << 1, loc.y << 1);
        cat = new MapLocation(cat.x << 1 | 1, cat.y << 1 | 1);

        if(rc.isCooperation()) {
            if (lactosetolerantalexa.Unit.ally_infos.length >= 3) {
                if (rc.getRoundNum() - last_spawn <= 3 && twice_loc.distanceSquaredTo(cat) >= 24) return;
                if (rc.getCurrentRatCost() > 60) return;
            }
        }

        int bad_range = 18;
        MapLocation best = null, cur;
        long score = 1L << 60;

        cur = loc.translate(-3, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-6, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, -1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-6, -2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, 0);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-6, 0);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, 1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-6, 2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-3, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-6, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-4, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, -1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-4, -2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, 0);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-4, 0);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, 1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-4, 2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-2, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-4, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, -3);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-2, -6);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-2, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-2, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(-1, 3);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(-2, 6);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, -3);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(0, -6);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(0, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(0, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(0, 3);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(0, 6);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, -3);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(2, -6);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(2, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(2, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(1, 3);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(2, 6);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(4, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, -1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(4, -2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, 0);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(4, 0);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, 1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(4, 2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(2, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(4, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, -2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(6, -4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, -1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(6, -2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, 0);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(6, 0);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, 1);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(6, 2);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | lactosetolerantalexa.Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        cur = loc.translate(3, 2);
        if (rc.canBuildRat(cur)) {
            MapLocation twice = twice_loc.translate(6, 4);
            long dist = twice.distanceSquaredTo(cat);
            if (dist > bad_range) {
                dist = dist << 31 | Rng.mcg();
                if (dist < score) {
                    best = cur;
                    score = dist;
                }
            }
        }

        if (best != null) {
            last_spawn = rc.getRoundNum();
            if(rc.canTurn()) {
                rc.turn(best.directionTo(cat));
            }
            rc.buildRat(best);
        }
    }

    public static void econ_spawn() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        if (!rc.canTurn()) return;

        int cost = rc.getCurrentRatCost(), cheese = rc.getGlobalCheese();
        boolean good_to_spawn = false;
        if(cost <= 10 && cheese >= 150) good_to_spawn = true;
        if(cost <= 20 && cheese >= 500) good_to_spawn = true;
        for(int i = 0; i <= 12; i++) {
            if(cost <= 30 + (i * 10) && cheese >= 1750 + (i * 42)
                    && rc.getRoundNum() >= 125 + (i * 4)) {
                good_to_spawn = true;
            }
        }
        if(!good_to_spawn) return;

        int closest = 10000;
        MapLocation best = null, centre = lactosetolerantalexa.Unit.centre;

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

    public static void enemy_defence_spawn(MapLocation closest_enemy) throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;

        if(rc.isCooperation() && lactosetolerantalexa.Unit.ally_infos.length >= lactosetolerantalexa.Unit.enemy_infos.length + 2) {
            return;
        }
        if(rc.isCooperation() && rc.getGlobalCheese() - rc.getCurrentRatCost() < 500) {
            return;
        }
        if(lactosetolerantalexa.Unit.ally_infos.length >= Unit.enemy_infos.length + 6) {
            return;
        }

        int closest = 10000;
        MapLocation best = null;

        MapLocation loc = rc.getLocation().translate(3, 2);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.SOUTHWEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.WEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTHWEST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTH);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.NORTHEAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        loc = loc.add(Direction.EAST);
        if (rc.canBuildRat(loc)) {
            int cur = loc.distanceSquaredTo(closest_enemy);
            if (cur < closest) {
                best = loc;
                closest = cur;
            }
        }

        if (best != null) {
            if(rc.canTurn()) {
                rc.turn(best.directionTo(closest_enemy));
            }
            rc.buildRat(best);
            last_spawn = rc.getRoundNum();
        }
    }
}
