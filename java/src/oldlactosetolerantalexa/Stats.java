package oldlactosetolerantalexa;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Stats {
    public static double cortisol = 0;
    public static int adrenaline = 0;

    public static void update() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        Direction dir = rc.getDirection();

        MapLocation cur = loc.add(dir);
        if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).isDirt()) {
            cortisol += 2;
        }

        cur = loc.add(dir.rotateLeft());
        if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).isDirt()) {
            cortisol += 0.5;
        }

        cur = loc.add(dir.rotateRight());
        if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).isDirt()) {
            cortisol += 0.5;
        }

        --cortisol;
        if (cortisol < 0) cortisol = 0;
    }
}
