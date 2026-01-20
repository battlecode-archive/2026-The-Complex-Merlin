package lactosetolerantalexa;

import battlecode.common.*;

import java.awt.*;

public class AttackCat {
    public static MapLocation cat_loc = null;
    public static RobotInfo cat_info = null;
    public static int last_time_seen = 0;
    public static int fear = 0;

    public static void detect_cats() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        RobotInfo[] cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        int cur_turn = rc.getRoundNum();

        fear++;
        if(cur_turn - last_time_seen > 4) {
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
            rc.setIndicatorLine(loc, cat_loc, 255, 0, 255);
        }
    }

    public static boolean cat_strat() throws Exception {
        if(cat_loc == null) return false;

        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        MapLocation closest_king = Unit.closest_king;

        int dist_cat_king = cat_loc.distanceSquaredTo(closest_king);
        int dist_me_cat = Math.max(Math.max(loc.distanceSquaredTo(cat_loc),
                        loc.distanceSquaredTo(cat_loc.add(Direction.NORTH))),
                Math.max(loc.distanceSquaredTo(cat_loc.add(Direction.EAST)),
                        loc.distanceSquaredTo(cat_loc.add(Direction.NORTHEAST))));

        boolean cat_can_see_me = false;
        Direction cat_to_me = cat_loc.directionTo(loc);
        Direction cat_dir = null;
        if(cat_info == null) {
            cat_can_see_me = false;
        }
        else {
            cat_dir = cat_info.getDirection();
            if(cat_to_me == cat_dir) cat_can_see_me = true;
            if(cat_to_me == cat_dir.rotateLeft()) cat_can_see_me = true;
            if(cat_to_me == cat_dir.rotateRight()) cat_can_see_me = true;
            if(cat_to_me == cat_dir.rotateLeft().rotateLeft()) cat_can_see_me = true;
            if(cat_to_me == cat_dir.rotateRight().rotateRight()) cat_can_see_me = true;
        }

        MapLocation ifsqueak = cat_loc.add(cat_loc.directionTo(loc));
        MapLocation ifnot = (cat_dir == null ? cat_loc : cat_loc.add(cat_dir));
        if(ifsqueak.distanceSquaredTo(closest_king) > ifnot.distanceSquaredTo(closest_king)
                && dist_me_cat <= 30 && dist_cat_king <= 50) {
            rc.squeak(1);
        }
        else if(!cat_can_see_me && cat_dir != null && rc.getGlobalCheese() > 2000 && dist_me_cat <= 30) {
            if(dist_me_cat <= 14) {
                Direction best = null;
                int bestscore = -100000;
                Direction[] directions = Unit.directions;
                for (int i = 9; --i >= 0; ) {
                    Direction dir = directions[i];
                    if (rc.canMove(dir)) {
                        MapLocation cur = loc.add(dir);
                        boolean cat_can_see_cur = false;
                        Direction cat_to_cur = cat_loc.directionTo(cur);
                        if(cat_to_cur == cat_dir) cat_can_see_cur = true;
                        if(cat_to_cur == cat_dir.rotateLeft()) cat_can_see_cur = true;
                        if(cat_to_cur == cat_dir.rotateRight()) cat_can_see_cur = true;
                        if(cat_to_cur == cat_dir.rotateLeft().rotateLeft()) cat_can_see_cur = true;
                        if(cat_to_cur == cat_dir.rotateRight().rotateRight()) cat_can_see_cur = true;

                        int dist_cat = Math.max(Math.max(cur.distanceSquaredTo(cat_loc),
                                    cur.distanceSquaredTo(cat_loc.add(Direction.NORTH))),
                            Math.max(cur.distanceSquaredTo(cat_loc.add(Direction.EAST)),
                                    cur.distanceSquaredTo(cat_loc.add(Direction.NORTHEAST))));

                        int score = -1 * dist_cat;
                        if(cat_can_see_cur) score -= -10000;
                        if (score > bestscore) {
                            bestscore = score;
                            best = dir;
                        }
                    }
                }
                if (best != null && best != Direction.CENTER) {
                    Movement.urgent = true;
                    Movement.move(best);
                }
            }
            else {
                MapLocation behind_cat = cat_loc.subtract(cat_dir);
                if (!Bfs.move(behind_cat)) {
                    Unit.nav.move(behind_cat);
                }
            }
            return true;
        }

        MapLocation target;
        if(fear > 10) target = Exploration.random_target();
        else if(Unit.summon_location != null) target = Unit.summon_location;
        else if(Unit.enemy_target != null) target = Unit.enemy_target;
        else if(Unit.new_king_location != null) target = Unit.new_king_location;
        else if(Unit.go_home) target = Unit.closest_king;
        else { Exploration.find_target(); target = Unit.explore_target; }

        Direction best = null;
        int bestscore = -1000000;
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
                if(rc.isCooperation()) {
                    if (dist_cat_king <= 30) {
                        if(rc.getGlobalCheese() < 200) {
                            score = dist_king - dist_cat;
                            if (dist_cat > 20) score -= 10000;
                        }
                        else {
                            score = -1 * dist_cat;
                        }
                    }
                    else if(rc.getGlobalCheese() >= 1500) {
                        score = -1 * dist_cat;
                    }
                    // if we have enough cheese, should try to put traps in front of the cat
                    else {
                        score = -1 * cur.distanceSquaredTo(target);
                    }
                    if (dist_cat <= 5) score -= 10000;
                }
                else {
                    if (dist_cat_king <= 30) {
                        score = dist_king - dist_cat;
                        if (dist_cat > 20) score -= 10000;
                        if (dist_cat <= 15) score -= 10000;
                    } else {
                        score = -1 * cur.distanceSquaredTo(target);
                        if (dist_cat <= 17) score += 10 * dist_cat - 10000;
                        if (dist_cat <= 5) score -= 50000;
                        if(cat_dir != null) {
                            MapLocation next_cat = cat_loc.add(cat_dir);
                            int dist_next_cat = Math.max(Math.max(cur.distanceSquaredTo(next_cat),
                                            cur.distanceSquaredTo(next_cat.add(Direction.NORTH))),
                                    Math.max(cur.distanceSquaredTo(next_cat.add(Direction.EAST)),
                                            cur.distanceSquaredTo(next_cat.add(Direction.NORTHEAST))));
                            if(dist_next_cat <= 5) score -= 50000;
                        }
                    }
                }
                if (score > bestscore) {
                    bestscore = score;
                    best = dir;
                }
            }
        }
        if (best != null) {
            Movement.urgent = true;
            Movement.move(best);
            return true;
        }

        return false;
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

    public static void place_trap_around_cat() throws GameActionException {
        if(cat_loc == null) return;
        if(cat_info == null) return;
        if(cat_info.getHealth() < 80) return;
        RobotController rc = Unit.rc;
        int cheese = rc.getGlobalCheese();
        if(cheese < 200) return;
        if(cheese < 1000 && rc.getLocation().distanceSquaredTo(Unit.closest_king) > 50) return;
        int cnt_traps = 0;
        for(MapInfo map_info : Unit.map_infos) {
            if(map_info.getTrap().equals(TrapType.CAT_TRAP)) {
                cnt_traps++;
            }
        }
        if(cnt_traps > 4) return;
        if(cat_info.getHealth() - cnt_traps * 100 < 80) return;
        Direction dir = cat_info.getDirection();
        place_trap_around(cat_loc, dir);
        place_trap_around(cat_loc.add(dir), dir);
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

    public static void passive_attack() throws GameActionException {
        var rc = Unit.rc;
        var loc = cat_loc;
        if (loc != null) {
            if (rc.canAttack(loc)) {
                rc.attack(loc);
                return;
            }

            loc = loc.add(Direction.NORTH);
            if (rc.canAttack(loc)) {
                rc.attack(loc);
                return;
            }

            loc = loc.add(Direction.EAST);
            if (rc.canAttack(loc)) {
                rc.attack(loc);
                return;
            }

            loc = loc.add(Direction.SOUTH);
            if (rc.canAttack(loc)) {
                rc.attack(loc);
            }
        }
    }
}
