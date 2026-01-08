package lactosetolerantalexa;

import battlecode.common.*;

public class Movement {
    public static boolean urgent;

    public static void update() {
        urgent = false;
    }
    public static void move(Direction dir) throws GameActionException {
        RobotController rc = Unit.rc;
        if (urgent) {
            if (!rc.getDirection().equals(dir) && rc.canTurn()) {
                rc.turn(dir);
            }
        }

        rc.move(dir);
    }
}
