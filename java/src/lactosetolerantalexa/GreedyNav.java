package lactosetolerantalexa;

import battlecode.common.*;

public class GreedyNav implements Nav {
    @Override
    public void reset() {}

    @Override
    public void move(MapLocation target) throws GameActionException {
        RobotController rc = Unit.rc;

        if (!rc.isMovementReady()) return;

        MapLocation loc = rc.getLocation();
        Direction dir = loc.directionTo(target);

        if (rc.canMove(dir)) {
            Movement.raw_move(dir);
        } else {
            if (rc.canTurn()) {
                rc.turn(dir);
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                }
            }
        }
    }

    @Override
    public void move_ignore_dirt(MapLocation target) throws Exception {
        move(target);
    }
}
