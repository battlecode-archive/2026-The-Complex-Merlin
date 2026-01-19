package betterrush;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

/**
 * ~200 bytecode
 */
public class Bug0 implements Nav {
    MapLocation target;
    boolean turn = false;
    boolean wall = false;

    @Override
    public void reset() {
        target = null;
    }

    @Override
    public void move(MapLocation target) throws GameActionException {
        RobotController rc = Unit.rc;

        if (!rc.isMovementReady()) return;

        if (!target.equals(this.target)) {
            this.target = target;
        }

        MapLocation loc = rc.getLocation();
        Direction dir = loc.directionTo(target);
        if (rc.canMove(dir)) {
            rc.move(dir);
            wall = false;
        } else {
            if (!wall) {
                turn = Rng.xss() < 0x40000000;
                wall = true;
            }

            if (turn) {
                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                }
            } else {
                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                }
            }
        }
    }

    @Override
    public void move_ignore_dirt(MapLocation target) throws Exception {
        move(target);
    }
}
