package lactosetolerantalexa;

import battlecode.common.*;
import lactosetolerantalexa.AttackCat;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Endgame;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Unit;

public class KingMicro {
    public static void do_micro() throws GameActionException  {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        if (!rc.isMovementReady()) return;

        MapLocation loc = rc.getLocation(), cat_loc = AttackCat.cat_loc;
        loc = new MapLocation(loc.x << 1, loc.y << 1);
        cat_loc = new MapLocation(cat_loc.x << 1 | 1, cat_loc.y << 1 | 1);
        Direction best = null;
        int furthest = 0;
        Direction[] directions = lactosetolerantalexa.Unit.directions;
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

    public static void retreat_from_king() throws GameActionException  {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation loc = rc.getLocation();
        if (!rc.isMovementReady()) return;
        MapLocation closest_king = Unit.kings[0];
        for(int i = 1; i < Unit.num_kings; i++) {
            if(loc.distanceSquaredTo(Unit.kings[i]) < loc.distanceSquaredTo(closest_king)) {
                closest_king = Unit.kings[i];
            }
        }
        Direction best = null;
        int furthest = 0;
        Direction[] directions = lactosetolerantalexa.Unit.directions;
        for (int i = 8; --i >= 0;) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir).add(dir);
                int dist = cur.distanceSquaredTo(closest_king);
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

    public static void hill_climb() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        if (!rc.isMovementReady() || Endgame.active()) return;

        boolean[] can_move = new boolean[9];
        long r0 = Bfs.king_pass0;

        if ((r0 & 0b10000000000000000000000000000000000000L) > 0) {
            can_move[5] = rc.canMove(Direction.SOUTHWEST);
        }

        if ((r0 & 0b1000000000000000000000000000000000000000L) > 0) {
            can_move[3] = rc.canMove(Direction.SOUTHEAST);
        }

        if ((r0 & 0b100000000000000000000000000000000000000000000000000000000000L) > 0) {
            can_move[1] = rc.canMove(Direction.NORTHEAST);
        }

        if ((r0 & 0b1000000000000000000000000000000000000000000000000000000000L) > 0) {
            can_move[7] = rc.canMove(Direction.NORTHWEST);
        }

        if ((r0 & 0b100000000000000000000000000000000000000L) > 0) {
            can_move[4] = rc.canMove(Direction.SOUTH);
        }

        if ((r0 & 0b100000000000000000000000000000000000000000000000L) > 0) {
            can_move[6] = rc.canMove(Direction.WEST);
        }

        if ((r0 & 0b10000000000000000000000000000000000000000000000000L) > 0) {
            can_move[2] = rc.canMove(Direction.EAST);
        }

        if ((r0 & 0b10000000000000000000000000000000000000000000000000000000000L) > 0) {
            can_move[0] = rc.canMove(Direction.NORTH);
        }

        can_move[8] = (r0 & 0b1000000000000000000000000000000000000000000000000L) > 0;

        RobotInfo[] ally_infos = Unit.ally_infos;
        Direction[] dirs = new Direction[ally_infos.length];
        int sz = 0;

        MapLocation loc = rc.getLocation();
        for (int i = ally_infos.length; --i >= 0;) {
            RobotInfo ally_info = ally_infos[i];
            if (ally_info.cheeseAmount > 0) {
                Direction dir = loc.directionTo(ally_info.getLocation());
                if (can_move[dir.ordinal()]) {
                    dirs[sz++] = dir;
                }
            }
        }

        if (sz > 0) {
            rc.move(dirs[Rng.xss() % sz]);
        } else if (!can_move[8]) {
            dirs = new Direction[8];
            Direction[] directions = Unit.directions;
            for (int i = 8; --i >= 0;) {
                if (can_move[i]) {
                    dirs[sz++] = directions[i];
                }
            }
            if (sz > 0) {
                rc.move(dirs[Rng.xss() % sz]);
            }
        }
    }
}
