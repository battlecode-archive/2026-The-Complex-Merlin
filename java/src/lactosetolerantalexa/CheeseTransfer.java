package lactosetolerantalexa;

import battlecode.common.*;

public class CheeseTransfer {
    public static void pick_or_give_cheese() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder cheeses = Unit.cheeses;
        MapLocation loc = rc.getLocation();
        MapLocation[] cheese_locs = new MapLocation[cheeses.length()];
        int sz = 0;
        for (int i = cheeses.length(); --i >= 0;) {
            int hash = cheeses.charAt(i);
            MapLocation cur = new MapLocation(hash >>> 6, hash & 63);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            } else if (cur.distanceSquaredTo(loc) <= 4 && !rc.canSenseLocation(cur)) {
                cheese_locs[sz++] = cur;
            }
        }
        int raw_cheese = rc.getRawCheese();
        if (raw_cheese > 0) {
            MapLocation home = Unit.closest_king;
            if (!rc.canSenseLocation(home) && rc.canTurn() && loc.isWithinDistanceSquared(home, 29)) {
                Direction dir = rc.getLocation().directionTo(home);
                if (rc.getDirection() != dir) {
                    rc.turn(dir);
                }
            }
            Direction dir = home.directionTo(rc.getLocation());
            if (rc.canTransferCheese(home.add(dir), raw_cheese)) {
                rc.transferCheese(home.add(dir), raw_cheese);
            }
            if (rc.canTransferCheese(home.add(dir.rotateLeft()), raw_cheese)) {
                rc.transferCheese(home.add(dir.rotateLeft()), raw_cheese);
            }
            if (rc.canTransferCheese(home.add(dir.rotateRight()), raw_cheese)) {
                rc.transferCheese(home.add(dir.rotateRight()), raw_cheese);
            }
        }
        Direction[] directions = Unit.directions;
        if (rc.canTurn() && sz > 0) {
            rc.turn(loc.directionTo(cheese_locs[0]));
            for (int i = sz; --i >= 0;) {
                MapLocation cur = cheese_locs[i];
                if (rc.canPickUpCheese(cur)) {
                    rc.pickUpCheese(cur);
                }
            }
        }
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
        }
    }

    public static void give_cheese() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        int raw_cheese = rc.getRawCheese();
        if (raw_cheese > 0) {
            MapLocation home = Unit.closest_king;
            if (!rc.canSenseLocation(home) && rc.canTurn() && loc.isWithinDistanceSquared(home, 29)) {
                Direction dir = rc.getLocation().directionTo(home);
                if (rc.getDirection() != dir) {
                    rc.turn(dir);
                }
            }
            Direction dir = home.directionTo(rc.getLocation());
            if (rc.canTransferCheese(home.add(dir), raw_cheese)) {
                rc.transferCheese(home.add(dir), raw_cheese);
            }
            if (rc.canTransferCheese(home.add(dir.rotateLeft()), raw_cheese)) {
                rc.transferCheese(home.add(dir.rotateLeft()), raw_cheese);
            }
            if (rc.canTransferCheese(home.add(dir.rotateRight()), raw_cheese)) {
                rc.transferCheese(home.add(dir.rotateRight()), raw_cheese);
            }
        }
    }
}
