package lactosetolerantalexa;

import battlecode.common.*;

public class Movement {
    public static boolean urgent;
    public static int expiry = 0;

    public static void update() {
        urgent = false;
    }
    
    public static void raw_move(Direction dir) throws GameActionException {
//        DeadEndManager.update();
        Unit.rc.move(dir);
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

//        DeadEndManager.update();
        rc.move(dir);
        expiry = rc.getRoundNum() + 3;
    }

    public static void move_ignore_dirt(Direction dir) throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation next = rc.getLocation().add(dir);
        if (urgent || !rc.canSenseLocation(next)) {
            if (!rc.getDirection().equals(dir)) {
                if (rc.canTurn()) {
                    rc.turn(dir);
                } else {
                    Unit.debug("Can't turn " + rc.getTurningCooldownTurns());
                }
            }
        }

        if (rc.canRemoveDirt(next)) try_dig: {
            if (rc.getRoundNum() < expiry) {
                MapLocation loc = rc.getLocation();
                for (RobotInfo ally_info : Unit.ally_infos) {
                    if (ally_info.getLocation().isAdjacentTo(loc)) {
                        break try_dig;
                    }
                }
            }
            rc.removeDirt(next);
        }

        if (rc.canMove(dir)) {
//            DeadEndManager.update();
            rc.move(dir);
            expiry = rc.getRoundNum() + 3;
        }
    }
}
