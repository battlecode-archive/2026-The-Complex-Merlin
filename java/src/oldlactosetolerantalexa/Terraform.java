package oldlactosetolerantalexa;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Terraform {
    public static void unstuck_king() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;
        MapLocation loc = rc.getLocation();

        MapLocation[] locs = new MapLocation[16];
        int sz = 0;

        MapLocation cur = loc.translate(-2, -1);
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

        if (sz > 0) {
            int cheese = rc.getGlobalCheese();
            int limit = 12;
            int x = loc.x, y = loc.y;
            if (x == 1 || x == Unit.W - 2) limit -= 3;
            if (y == 1 || y == Unit.H - 2) limit -= 3;
            if (cheese > 2500) limit -= (cheese - 2500) / 120;
            if (sz >= limit) {
                cur = locs[Rng.xss() % sz];
                rc.removeDirt(cur);
            }
        }
    }

    public static void clear_surroundings() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;
        if (Stats.cortisol <= 30) {
            if (rc.getGlobalCheese() <= 3300) return;
        }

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
