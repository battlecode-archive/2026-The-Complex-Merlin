package lactosetolerantalexa;

import battlecode.common.*;

public class Carrying {
    public static int expiry;

    public static void carry(MapLocation loc) throws GameActionException {
        RobotController rc = Unit.rc;
        rc.carryRat(loc);
        expiry = rc.getRoundNum() + 10;
    }

    public static void carry_maybe(MapLocation loc) throws GameActionException {
        RobotController rc = Unit.rc;
        if (rc.canCarryRat(loc)) {
            rc.carryRat(loc);
            expiry = rc.getRoundNum() + 10;
        }
    }
}
