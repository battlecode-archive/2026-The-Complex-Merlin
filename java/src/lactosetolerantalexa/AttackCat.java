package lactosetolerantalexa;

import battlecode.common.*;

public class AttackCat {
    public static MapLocation cat_loc;
    public static RobotInfo cat_info;
    public static int last_time_seen = 0;
    public static int fear = 0;

    public static void detect_cats() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        RobotInfo[] cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        int cur_turn = rc.getRoundNum();

        fear++;
        if(cur_turn - last_time_seen >= 8) {
            cat_loc = null;
            cat_info = null;
            fear = 0;
        }
        int mindist = 10000;
        for(RobotInfo cat : cat_infos) {
            MapLocation cur = cat.getLocation();
            int dist = cur.distanceSquaredTo(loc);
            if(dist < mindist) {
                mindist = dist;
                cat_loc = cur;
                cat_info = cat;
                last_time_seen = cur_turn;
            }
        }
        int hash = rc.readSharedArray(62) - 1;
        if(hash >= 0) {
            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
            MapLocation temp = new MapLocation(x, y);
            if(loc.distanceSquaredTo(temp) <= 50
                && !(cat_loc != null && cat_loc.distanceSquaredTo(temp) <= 10)) {
                cat_loc = temp;
                last_time_seen = cur_turn;
                if(rc.canSenseLocation(cat_loc)) cat_info = rc.senseRobotAtLocation(cat_loc);
                else cat_info = null;
            }
        }
        if(cat_loc != null) {
            rc.setIndicatorLine(loc, cat_loc, 0, 255, 255);
        }
    }

    public static void deal_damage_to_cat_if_possible() throws GameActionException {
        RobotController rc = Unit.rc;
        int[] log_num = Unit.log_num;
        for(int i = 2; i >= 0; i--) {
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_loc, log_num[i])) {
                rc.attack(cat_loc, log_num[i]);
            }
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_loc.add(Direction.NORTH), log_num[i])) {
                rc.attack(cat_loc.add(Direction.NORTH), log_num[i]);
            }
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_loc.add(Direction.EAST), log_num[i])) {
                rc.attack(cat_loc.add(Direction.EAST), log_num[i]);
            }
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_loc.add(Direction.NORTHEAST), log_num[i])) {
                rc.attack(cat_loc.add(Direction.NORTHEAST), log_num[i]);
            }
        }
    }

    public static void flee_cat() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        MapLocation target = null;
        if(fear > 15) target = Exploration.random_target();
        else if(Unit.summon_location != null) target = Unit.summon_location;
        else if(Unit.enemy_target != null) target = Unit.enemy_target;
        else if(Unit.new_king_location != null) target = Unit.new_king_location;
        else if(Unit.go_home) target = Unit.closest_king;
        else { Exploration.find_target(); target = Unit.explore_target; }

        if(target != null) {
            rc.setIndicatorLine(loc, target, 255, 0, 0);
        }

        MapLocation closest_king = Unit.closest_king;

        rc.setIndicatorLine(loc, cat_loc, 255, 0, 255);

        int dist_cat_king = cat_loc.distanceSquaredTo(closest_king);

//        boolean cat_going_away_from_king = false;
//        if(cat_info != null) {
//            if(dist_cat_king < cat_loc.add(cat_info.getDirection()).distanceSquaredTo(closest_king)) {
//                cat_going_away_from_king = true;
//            }
//        }
//        boolean dangerous = false;
//        if(!cat_going_away_from_king) dangerous = true;
//        else if(dist_cat_king <= 20) dangerous = true;

        int dist_if_squeak = cat_loc.add(cat_loc.directionTo(loc)).distanceSquaredTo(closest_king);
        int dist_if_not = dist_cat_king;
        if(cat_info != null) dist_if_not = cat_loc.add(cat_info.getDirection()).distanceSquaredTo(closest_king);

        if(dist_if_squeak > dist_if_not
                && loc.distanceSquaredTo(cat_loc) <= 30) {
            rc.squeak(1);
        }
        else if(rc.getGlobalCheese() > 200 && !seen_by_cat()) {
            if(cat_info != null) {
                if (!Bfs.move(target)) {
                    Unit.nav.move(cat_loc.subtract(cat_info.getDirection()));
                }
            }
            else {
                Unit.nav.move(cat_loc);
            }
            deal_damage_to_cat_if_possible();
            return;
        }

        Direction best = null;
        int bestscore = -100000;
        Direction[] directions = Unit.directions;
        for (int i = 8; --i >= 0; ) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir);
                int dist_king = cur.distanceSquaredTo(closest_king);
                int dist_cat = Math.max(Math.max(cur.distanceSquaredTo(cat_loc),
                    cur.distanceSquaredTo(cat_loc.add(Direction.NORTH))),
                    Math.max(cur.distanceSquaredTo(cat_loc.add(Direction.EAST)),
                    cur.distanceSquaredTo(cat_loc.add(Direction.NORTHEAST))));
                int score;
//                if(!dangerous) {
//                    score = dist_cat;
//                    if(target != null && dist_cat_king > 30) {
//                        score -= 2 * cur.distanceSquaredTo(target);
//                    }
//                    if(dist_cat <= 18) score -= 10000;
//                }
//                else
                if(dist_cat_king <= 30) {
                    score = dist_king - dist_cat;
                    if(dist_cat > 20) score -= 10000;
                }
                else {
                    score = Math.min(36, dist_king) + dist_cat;
                    if(target != null && dist_cat_king > 50) {
                        score -= 2 * cur.distanceSquaredTo(target);
                    }
                    if(dist_cat <= 18) score -= 10000;
                }
                if(dist_cat <= 15) score -= 10000;
                if (score > bestscore) {
                    bestscore = score;
                    best = dir;
                }
            }
        }
        if (best != null) {
            Movement.urgent = true;
            Movement.move(best);
        }
    }

    public static void king_place_traps() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;
        MapLocation loc = rc.getLocation();

        MapLocation[] locs = new MapLocation[16];
        int sz = 0;

        MapLocation cur = loc.translate(-2, -1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-1, 2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(1, -2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, 1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        if (sz > 0) {
            rc.placeCatTrap(locs[Rng.xss() % sz]);
            return;
        }

        cur = loc.translate(-2, 1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-1, -2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, -1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(1, 2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        if (sz > 0) {
            rc.placeCatTrap(locs[Rng.xss() % sz]);
        }
    }

    public static void place_trap_around(MapLocation loc, Direction dir) throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation temp_loc;
        MapLocation[][] grid = new MapLocation[4][4];
        grid[0][0] = loc.add(Direction.NORTH).add(Direction.NORTHWEST);
        grid[0][1] = loc.add(Direction.NORTH).add(Direction.NORTH);
        grid[0][2] = loc.add(Direction.NORTH).add(Direction.NORTHEAST);
        grid[0][3] = loc.add(Direction.NORTHEAST).add(Direction.NORTHEAST);

        grid[1][0] = loc.add(Direction.NORTHWEST);
        grid[2][0] = loc.add(Direction.WEST);

        grid[1][3] = loc.add(Direction.NORTHEAST).add(Direction.EAST);
        grid[2][3] = loc.add(Direction.EAST).add(Direction.EAST);

        grid[3][0] = loc.add(Direction.SOUTHWEST);
        grid[3][1] = loc.add(Direction.SOUTH);
        grid[3][2] = loc.add(Direction.SOUTHEAST);
        grid[3][3] = loc.add(Direction.SOUTHEAST).add(Direction.EAST);
        if(dir == Direction.NORTH) {
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.NORTHEAST) {
            temp_loc = grid[0][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.EAST) {
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.SOUTHEAST) {
            temp_loc = grid[3][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.SOUTH) {
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.SOUTHWEST) {
            temp_loc = grid[3][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.WEST) {
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.NORTHWEST) {
            temp_loc = grid[0][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
    }

    public static boolean seen_by_cat() {
        RobotController rc = Unit.rc;
        if(cat_loc.distanceSquaredTo(rc.getLocation()) > 17) return false;
        boolean seen_by_cat = false;
        if(cat_info != null) {
            Direction cat_dir = cat_info.getDirection();
            Direction cat_to_me = cat_loc.directionTo(rc.getLocation());
            if (cat_to_me == cat_dir) seen_by_cat = true;
            if (cat_to_me == cat_dir.rotateLeft()) seen_by_cat = true;
            if (cat_to_me == cat_dir.rotateRight()) seen_by_cat = true;
            if (cat_to_me == cat_dir.rotateLeft().rotateLeft()) seen_by_cat = true;
            if (cat_to_me == cat_dir.rotateRight().rotateRight()) seen_by_cat = true;
        }
        return seen_by_cat;
    }

    public static boolean urgent_attack() {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        return rc.getRoundNum() - Unit.born_turn <= 15 || (seen_by_cat() && rc.getGlobalCheese() > 100)
                || cat_loc.distanceSquaredTo(Unit.closest_king) <= 25;
    }

    public static void attack_cat() throws Exception {
        MapLocation home = Unit.closest_king;
        RobotController rc = Unit.rc;
        Direction cat_dir;
        if(cat_info == null) cat_dir = cat_loc.directionTo(rc.getLocation());
        else cat_dir = cat_info.getDirection();
        MapLocation loc = rc.getLocation();

        if(loc.directionTo(cat_loc) != Direction.CENTER && rc.canTurn()) {
            rc.turn(loc.directionTo(cat_loc));
        }
        if(rc.canSenseLocation(cat_loc)) {
            cat_info = rc.senseRobotAtLocation(cat_loc);
        }

        int cnt = 0;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        for(MapInfo map_info : map_infos) {
            if(map_info.getTrap() == TrapType.CAT_TRAP) {
                cnt++;
            }
        }

        boolean urgent = urgent_attack();
        if(urgent && cat_info != null) {
            if(cnt <= 2) {
                place_trap_around(cat_loc, cat_dir);
                place_trap_around(cat_loc.add(cat_dir), cat_dir);
            }

            MapLocation target = cat_loc.subtract(cat_info.getDirection());
            if (!Bfs.move(target)) {
                Unit.nav.move(cat_loc.subtract(cat_info.getDirection()));
            }

            if(cnt <= 2) {
                place_trap_around(cat_loc, cat_dir);
                place_trap_around(cat_loc.add(cat_dir), cat_dir);
            }
        }
        else if(cat_info != null && (rc.getGlobalCheese() >= 800 || cat_info.getHealth() < 1500)) {
            if(cnt <= 2) {
                place_trap_around(cat_loc, cat_dir);
                place_trap_around(cat_loc.add(cat_dir), cat_dir);
            }

            MapLocation target = cat_loc.subtract(cat_info.getDirection());
            if (!Bfs.move(target)) {
                Unit.nav.move(cat_loc.subtract(cat_info.getDirection()));
            }

            if(cnt <= 2) {
                place_trap_around(cat_loc, cat_dir);
                place_trap_around(cat_loc.add(cat_dir), cat_dir);
            }
        }
        else if(loc.distanceSquaredTo(home) > 150) {
            Unit.nav.move(home);
        }
        else {
            Direction best = null;
            long cur_dist = loc.distanceSquaredTo(home), score = 0;
            Direction[] directions = Unit.directions;
            for (int i = 8; --i >= 0; ) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    long dist = cur.distanceSquaredTo(home);
                    if (dist > cur_dist) {
                        dist = dist << 31 | Rng.xss();
                        if (dist > score) {
                            best = dir;
                            score = dist;
                        }
                    }
                }
            }

            if (best != null) {
                Movement.move(best);
            }
        }

        deal_damage_to_cat_if_possible();
    }
}
