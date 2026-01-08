package lactosetolerantalexa;

import battlecode.common.*;

public class Terraform {
    public static void unstuck_king() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;
        MapLocation loc = rc.getLocation();

        MapLocation[] locs = new MapLocation[16];
        int sz = 0;

        MapLocation cur = loc.translate(-2, -2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-2, -1);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-2, 0);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-2, 1);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-2, 2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-1, -2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-1, 2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(0, -2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(0, 2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(1, -2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(1, 2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, -2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, -1);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, 0);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, 1);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, 2);
        if (rc.canRemoveDirt(cur)) {
            locs[sz++] = cur;
        }

        if (sz > 0) {
            int cheese = rc.getGlobalCheese();
            int limit = cheese <= 2000 ? 9 : 9 - (cheese - 2000) / 120;
            if (sz >= limit) {
                cur = locs[Rng.xss() % sz];
                rc.removeDirt(cur);
            }
        }
    }

    public static void clear_surroundings() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;
        if (rc.getGlobalCheese() <= 3300) return;

        MapLocation loc = rc.getLocation();
        MapLocation[] locs = new MapLocation[9];
        Direction[] directions = Unit.directions;
        int sz = 0;
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canRemoveDirt(cur)) {
                locs[sz++] = cur;
            }
        }

        if (sz > 0) {
            rc.removeDirt(locs[Rng.xss() % sz]);
        }
    }
}
