package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class KingMicro {
    public static void do_micro() throws GameActionException  {
        RobotController rc = Unit.rc;
        if (!rc.isMovementReady()) return;

        MapLocation loc = rc.getLocation(), cat_loc = AttackCat.cat_loc;
        loc = new MapLocation(loc.x << 1, loc.y << 1);
        cat_loc = new MapLocation(cat_loc.x << 1 | 1, cat_loc.y << 1 | 1);
        Direction best = null;
        int furthest = 0;
        Direction[] directions = Unit.directions;
        for (int i = 8; --i >= 0;) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir).add(dir);
                int dist = cur.distanceSquaredTo(cat_loc);
                if (dist > furthest) {
                    best = dir;
                    furthest = dist;
                }
            }
        }

        if (best != null) {
            rc.move(best);
        }
    }
}
