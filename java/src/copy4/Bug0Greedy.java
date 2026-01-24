package copy4;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

/**
 * ~200 bytecode
 */
public class Bug0Greedy implements Nav {
    MapLocation target;
    boolean turn = false;
    int prev_dist = -1;

    @Override
    public void reset() {
        target = null;
    }


    public void move(MapLocation target) throws GameActionException {
        RobotController rc = Unit.rc;

        if (!rc.isMovementReady()) return;

        if (!target.equals(this.target)) {
            this.target = target;
        }

        MapLocation loc = rc.getLocation();
        Direction dir = loc.directionTo(target);
        if (prev_dist == -1) {
            if (rc.canMove(dir)) {
                Movement.raw_move(dir);
                return;
            } else {
                prev_dist = loc.distanceSquaredTo(target);
                turn = Rng.xss() < 0x40000000;
            }
        }
        if (rc.canMove(dir) && loc.distanceSquaredTo(target) < prev_dist) {
            Movement.raw_move(dir);
            prev_dist = -1;
        } else {
            if (turn) {
                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                }
            } else {
                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    Movement.raw_move(dir);
                    return;
                }

                dir = dir.rotateRight();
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