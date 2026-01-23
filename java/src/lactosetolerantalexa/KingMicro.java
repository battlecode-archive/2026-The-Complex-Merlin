package lactosetolerantalexa;

import battlecode.common.*;

public class KingMicro {
    public static StringBuilder banned = new StringBuilder();

    public static void do_micro() throws GameActionException  {
        RobotController rc = Unit.rc;
        if (!rc.isMovementReady()) return;

        RobotInfo[] cat_infos = Unit.cat_infos;

        MapLocation loc = rc.getLocation();
        loc = new MapLocation(loc.x << 1, loc.y << 1);
        Direction best = null;
        int bestscore = 0;
        Direction[] directions = Unit.directions;
        for (int i = 8; --i >= 0;) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir).add(dir);
                int score = 0;
                for(RobotInfo cat_info : cat_infos) {
                    MapLocation cat_loc = cat_info.getLocation();
                    cat_loc = new MapLocation(cat_loc.x << 1 | 1, cat_loc.y << 1 | 1);
                    score += cat_loc.distanceSquaredTo(cur);
                }
                if (score > bestscore) {
                    best = dir;
                    bestscore = score;
                }
            }
        }

        if (best != null) {
            Movement.raw_move(best);
        }
    }

    public static void retreat_from_king() throws GameActionException  {
        RobotController rc = Unit.rc;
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
        Direction[] directions = Unit.directions;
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
            Movement.raw_move(best);
        }
    }

    public static void hill_climb() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isMovementReady() || Endgame.active()) return;

        boolean[] can_move = new boolean[9];

        var my_loc = rc.getLocation();
        char hash = (char) (my_loc.x << 6 | my_loc.y);
        var banned = KingMicro.banned;
        if (banned.indexOf(String.valueOf(hash)) == -1) {
            if (Bfs.check_king_bad()) {
                banned.append(hash);
            } else {
                can_move[8] = true;
            }
        }

        var directions = Unit.directions;
        for (int i = 8; --i >= 0;) {
            var dir = directions[i];
            if (rc.canMove(dir)) {
                var loc = my_loc.add(dir);
                hash = (char) (loc.x << 6 | loc.y);
                if (banned.indexOf(String.valueOf(hash)) == -1) {
                    can_move[i] = true;
                }
            }
        }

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
            Movement.raw_move(dirs[Rng.xss() % sz]);
        } else if (!can_move[8]) {
            dirs = new Direction[8];
            directions = Unit.directions;
            for (int i = 8; --i >= 0;) {
                if (can_move[i]) {
                    dirs[sz++] = directions[i];
                }
            }
            if (sz > 0) {
                Movement.raw_move(dirs[Rng.xss() % sz]);
            }
        }
    }

    public static void hunt_cheese() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        if (!rc.isMovementReady()) return;

        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        MapLocation closest_cheese = null;
        int closest_dist = 10000;
        for(MapInfo map_info : map_infos) {
            if(!map_info.isPassable()) continue;
            if(map_info.getCheeseAmount() > 0) {
                MapLocation cur = map_info.getMapLocation();
                int dist = cur.distanceSquaredTo(loc);
                if(dist <= 25 && rc.canMove(loc.directionTo(cur))) dist -= 10;
                if(dist < closest_dist) {
                    closest_dist = dist;
                    closest_cheese = cur;
                }
            }
        }
        if(closest_cheese == null) {
            for (int i = 0; i < Unit.mines.length(); i++) {
                int hash = Unit.mines.charAt(i);
                int x = hash >>> 5 << 1;
                int y = (hash & 31) << 1;
                MapLocation cur = new MapLocation(x, y);
                int dist = cur.distanceSquaredTo(loc);
                if(dist < closest_dist) {
                    closest_dist = dist;
                    closest_cheese = cur;
                }
            }
        }

        if (closest_cheese != null) {
            rc.setIndicatorLine(loc, closest_cheese, 255, 255, 0);
            Direction best = null;
            int bestscore = 10000;
            for (int i = 8; --i >= 0; ) {
                Direction dir = Unit.directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    int score = cur.distanceSquaredTo(closest_cheese);
                    if (score < bestscore) {
                        bestscore = score;
                        best = dir;
                    }
                }
            }
            if (best != null) {
                rc.move(best);
            }
        }
    }
}
