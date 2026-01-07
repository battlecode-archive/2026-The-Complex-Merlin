package lactosetolerantalexa;

import battlecode.common.*;

public class AttackCat {
    public static int adrenaline;
    public static MapLocation cat_loc;

    public static boolean check() throws GameActionException {
        RobotController rc = Unit.rc;
        int hash = rc.readSharedArray(63);
        if (hash == 0) {
            cat_loc = null;
            return false;
        } else {
            --hash;
            int x = hash >>> 5 << 1;
            int y = (hash & 31) << 1;
            cat_loc = new MapLocation(x, y);

            if (rc.getLocation().distanceSquaredTo(cat_loc) <= 30) {
                return true;
            } else {
                return false;
            }
        }
    }

    public static void attempt_pickup(MapLocation loc, int round) throws GameActionException {
        RobotController rc = Unit.rc;
        Message[] msgs = rc.readSqueaks(round);
        MapLocation unseen = null;
        for (Message msg : msgs) {
            MapLocation cur = msg.getSource();
            if (cur.isAdjacentTo(loc) && !cur.equals(loc)) {
                if (rc.canSenseLocation(cur)) {
                    if (rc.canCarryRat(cur)) {
                        rc.carryRat(cur);
                        return;
                    }
                } else {
                    unseen = cur;
                }
            }
        }

        if (unseen != null) {
            if (rc.canTurn()) {
                rc.turn(loc.directionTo(unseen));
                if (rc.canCarryRat(unseen)) {
                    rc.carryRat(unseen);
                }
            }
        }
    }

    public static void attack_cat() throws Exception {
        RobotController rc = Unit.rc;

        MapLocation loc = rc.getLocation();
        if (rc.getCarrying() == null) {
            if (rc.isActionReady()) {
                int round = rc.getRoundNum();

                attempt_pickup(loc, round);
                attempt_pickup(loc, round - 1);
            }
        }

        Direction dir = loc.directionTo(cat_loc);
        if (rc.canTurn() && !rc.getDirection().equals(dir)) {
            rc.turn(dir);
        }

        if (!Bfs.move(cat_loc)) {
            Unit.nav.move(cat_loc);
        }
        loc = rc.getLocation();

        if (rc.getCarrying() != null) {
            if (rc.canThrowRat() && rc.getDirection().equals(loc.directionTo(cat_loc))) {
                rc.throwRat();
            }
        } else {
            rc.squeak(0);
        }

        if (rc.getRawCheese() >= 55 && rc.canAttack(cat_loc, 55)) {
            rc.attack(cat_loc, 55);
        }
        if (rc.getRawCheese() >= 21 && rc.canAttack(cat_loc, 21)) {
            rc.attack(cat_loc, 21);
        }
        if (rc.getRawCheese() >= 8 && rc.canAttack(cat_loc, 8)) {
            rc.attack(cat_loc, 8);
        }
        if (rc.getRawCheese() >= 3 && rc.canAttack(cat_loc, 3)) {
            rc.attack(cat_loc, 3);
        }
        if(rc.canAttack(cat_loc)) {
            rc.attack(cat_loc);
        }
    }
}
