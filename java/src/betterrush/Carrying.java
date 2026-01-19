package betterrush;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Carrying {
    public static int expiry;

    public static void carry(MapLocation loc) throws GameActionException {
        RobotController rc = Unit.rc;
        rc.carryRat(loc);
        expiry = rc.getRoundNum() + 10;
        Combat.wall_target = null;
        Combat.throw_target = null;
    }

    public static void carry_maybe(MapLocation loc) throws GameActionException {
        RobotController rc = Unit.rc;
        if (rc.canCarryRat(loc)) {
            rc.carryRat(loc);
            expiry = rc.getRoundNum() + 10;
            Combat.wall_target = null;
            Combat.throw_target = null;
        }
    }

    public static void drop(Direction dir) throws GameActionException {
        var rc = Unit.rc;
        rc.dropRat(dir);
        int ord = dir.ordinal();
        Safety.safe_loc[ord] = false;
        Safety.safe_pose[ord] = new boolean[8];
        Throwing.throw_loc[ord] = false;
        Throwing.throw_pose[ord] = new boolean[8];
    }
}
