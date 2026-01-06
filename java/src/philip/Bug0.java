package philip;

import battlecode.common.*;

public class Bug0 implements Nav {
    @Override
    public void move(MapLocation target) throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isMovementReady()) return;

        MapLocation loc = rc.getLocation();
        rc.setIndicatorLine(loc, target, 255, 0, 0);
        if (loc.equals(target)) return;

        Direction dir = loc.directionTo(target);
        int x0 = loc.x, y0 = loc.y, W = Unit.W, H = Unit.H;
        StringBuilder[] pass = Unit.pass;
        for (int i = 7; --i >= 0;) {
            int x1 = x0, y1 = y0;
            switch (dir) {
                case NORTH:
                    ++y1;
                    break;
                case NORTHEAST:
                    ++x1;
                    ++y1;
                    break;
                case EAST:
                    ++x1;
                    break;
                case SOUTHEAST:
                    ++x1;
                    --y1;
                    break;
                case SOUTH:
                    --y1;
                    break;
                case SOUTHWEST:
                    --x1;
                    --y1;
                    break;
                case WEST:
                    --x1;
                    break;
                case NORTHWEST:
                    --x1;
                    ++y1;
                    break;
            };
            if (x1 < 0 || x1 >= W || y1 < 0 || y1 >= H) continue;
            if (pass[y1].charAt(x1) == '1') {
                if (rc.canMove(dir)) {
                    rc.move(dir);
                    break;
                } else {
                    if (rc.canTurn()) {
                        rc.turn(dir);
                        if (rc.canMove(dir)) {
                            rc.move(dir);
                            break;
                        }
                    }
                }
            }

            dir = dir.rotateLeft();
        }
    }
}
