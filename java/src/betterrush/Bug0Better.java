package betterrush;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

/**
 * ~200 bytecode
 */
public class Bug0Better implements Nav {
    MapLocation target;
    boolean turn;
    int prev_dist = -1;
    Direction prev_dir;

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

        if (loc.equals(target)) return;

        Direction dir = loc.directionTo(target);
        if (prev_dist == -1) {
            if (rc.canMove(dir)) {
                rc.move(dir);
                return;
            } else {
                prev_dist = loc.distanceSquaredTo(target);
                turn = Rng.xss() < 0x40000000;
                prev_dir = null;
            }
        }
        if (rc.canMove(dir) && loc.distanceSquaredTo(target) < prev_dist) {
            rc.move(dir);
            prev_dist = -1;
        } else {
            if (prev_dir != null) {
                if (turn) {
                    dir = prev_dir.rotateRight().rotateRight();
                } else {
                    dir = prev_dir.rotateLeft().rotateLeft();
                }
            }

            if (turn) {
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateLeft();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                }
            } else {
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                    return;
                }

                dir = dir.rotateRight();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    prev_dir = dir;
                }
            }
        }
    }

    @Override
    public void move_ignore_dirt(MapLocation target) throws Exception {
        move(target);
    }
}