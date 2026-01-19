package betterrush;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class BugAwu implements Nav {
    MapLocation target;
    int start, delta;
    boolean turn;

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
            start = -1;
        }

        MapLocation loc = rc.getLocation();
        Direction dir = loc.directionTo(target);
        boolean can_move = rc.canMove(dir);
        if (start == -1) {
            if (can_move) {
                rc.move(dir);
                return;
            } else {
                // Some big multiple of 8 so we don't have to deal with negative mod
                start = dir.ordinal() + 800000;
                turn = Rng.xss() < 0x40000000;
                if (turn) {
                    delta = 1;
                } else {
                    delta = -1;
                }
            }
        }

        Direction[] directions = Unit.directions;
        if (turn) {
            while (delta > 0) {
                Direction cur_dir = directions[(start + delta - 1) % 8];
                if (rc.canMove(cur_dir)) {
                    --delta;
                } else {
                    break;
                }
            }
        } else {
            while (delta < 0) {
                Direction cur_dir = directions[(start + delta + 1) % 8];
                if (rc.canMove(cur_dir)) {
                    ++delta;
                } else {
                    break;
                }
            }
        }

        if (delta == 0 && can_move) {
            rc.move(dir);
            start = -1;
            return;
        }

        if (turn) {
            for (int i = 8; --i >= 0;) {
                Direction cur_dir = directions[(start + delta) % 8];
                if (rc.canMove(cur_dir)) {
                    rc.move(cur_dir);
                    break;
                } else {
                    ++delta;
                }
            }
        } else {
            for (int i = 8; --i >= 0;) {
                Direction cur_dir = directions[(start + delta) % 8];
                if (rc.canMove(cur_dir)) {
                    rc.move(cur_dir);
                    break;
                } else {
                    --delta;
                }
            }
        }
    }

    @Override
    public void move_ignore_dirt(MapLocation target) throws Exception {
        move(target);
    }
}
