package oldlactosetolerantalexa;

import battlecode.common.*;

public class Movement {
    public static boolean urgent;

    public static void update() {
        urgent = false;
    }

    public static void move(Direction dir) throws GameActionException {
        RobotController rc = Unit.rc;
        Unit.debug("Urgent: " + urgent);
        if (urgent) {
            if (!rc.getDirection().equals(dir)) {
                if (rc.canTurn()) {
                    rc.turn(dir);
                } else {
                    Unit.debug("Can't turn " + rc.getTurningCooldownTurns());
                }
            }
        }

        rc.move(dir);
    }
}
