package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Movement;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Unit;

public class AttackCat {
    public static MapLocation cat_loc;

    public static int cat_urgency() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation home = lactosetolerantalexa.Unit.home;
        RobotInfo[] cat_infos = lactosetolerantalexa.Unit.cat_infos;
        if (cat_infos.length > 0) {
            cat_loc = cat_infos[0].getLocation();
            if (home.distanceSquaredTo(cat_loc) <= 10) {
                return 2;
            } else return 1;
        } else {
            int hash = rc.readSharedArray(63);
            if (hash == 0) {
                cat_loc = null;
                return 0;
            } else {
                --hash;
                int x = hash >>> 5 << 1;
                int y = (hash & 31) << 1;
                cat_loc = new MapLocation(x, y);

                if (home.distanceSquaredTo(cat_loc) <= 10) {
                    return 2;
                }
                else if (home.distanceSquaredTo(cat_loc) <= 30) {
                    return 1;
                } else {
                    return 0;
                }
            }
        }
    }

    public static void attempt_pickup(MapLocation loc, int round) throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        Message[] msgs = rc.readSqueaks(round);
        MapLocation unseen = null;
        for (Message msg : msgs) {
            MapLocation cur = msg.getSource();
            if (cur.isAdjacentTo(loc) && !cur.equals(loc)) {
                if (rc.canSenseLocation(cur)) {
                    if (rc.canCarryRat(cur)) {
                        rc.carryRat(cur);
                        return;
                    }
                } else {
                    unseen = cur;
                }
            }
        }

        if (unseen != null) {
            if (rc.canTurn()) {
                rc.turn(loc.directionTo(unseen));
                if (rc.canCarryRat(unseen)) {
                    rc.carryRat(unseen);
                }
            }
        }
    }

    public static void feed_cat() throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;

        MapLocation loc = rc.getLocation();
        if (rc.getCarrying() == null) {
            if (rc.isActionReady()) {
                int round = rc.getRoundNum();

                attempt_pickup(loc, round);
                attempt_pickup(loc, round - 1);
            }
        }

        Direction dir = loc.directionTo(cat_loc);
        if (rc.canTurn() && dir != Direction.CENTER) {
            rc.turn(dir);
        }

        if (!lactosetolerantalexa.Bfs.move(cat_loc)) {
            lactosetolerantalexa.Unit.nav.move(cat_loc);
        }
        loc = rc.getLocation();

        if (rc.getCarrying() != null) {
            lactosetolerantalexa.Unit.debug(cat_loc);
            lactosetolerantalexa.Unit.debug(rc.getCarrying());
            dir = loc.directionTo(cat_loc);
            if (rc.canThrowRat() && rc.getDirection() == loc.directionTo(cat_loc)) {
                rc.setIndicatorLine(rc.getLocation(), rc.getLocation().add(dir).add(dir), 0, 255, 255);
                rc.throwRat();
            }
        } else {
            rc.squeak(0);
        }

        int[] log_num = lactosetolerantalexa.Unit.log_num;
        for(int i = log_num.length - 1; i >= 0; i--) {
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

    public static void king_place_traps() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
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
            rc.placeCatTrap(locs[lactosetolerantalexa.Rng.xss() % sz]);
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
            rc.placeCatTrap(locs[lactosetolerantalexa.Rng.xss() % sz]);
        }
    }

    public static void place_trap_around(MapLocation loc, Direction dir) throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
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

    public static boolean urgent_attack(RobotInfo cat_info) {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation cat_location = cat_info.getLocation();
        Direction cat_dir = cat_info.getDirection();
        MapLocation loc = rc.getLocation();
        boolean seen_by_cat = false;
        Direction cat_to_me = cat_location.directionTo(loc);
        if(cat_to_me == cat_dir) seen_by_cat = true;
        if(cat_to_me == cat_dir.rotateLeft()) seen_by_cat = true;
        if(cat_to_me == cat_dir.rotateRight()) seen_by_cat = true;
        if(cat_to_me == cat_dir.rotateLeft().rotateLeft()) seen_by_cat = true;
        if(cat_to_me == cat_dir.rotateRight().rotateRight()) seen_by_cat = true;
        return rc.getRoundNum() - lactosetolerantalexa.Unit.born_turn <= 15 || seen_by_cat;
    }

    public static void attack_cat(RobotInfo cat_info) throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation cat_location = cat_info.getLocation();
        Direction cat_dir = cat_info.getDirection();
        MapLocation loc = rc.getLocation();

        int cnt = 0;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        for(MapInfo map_info : map_infos) {
            if(map_info.getTrap() == TrapType.CAT_TRAP) {
                cnt++;
            }
        }

        boolean urgent = urgent_attack(cat_info);
        if(urgent) {
            if(cnt <= 2) {
                place_trap_around(cat_location, cat_dir);
                place_trap_around(cat_location.add(cat_dir), cat_dir);
            }

            MapLocation target = cat_location.subtract(cat_info.getDirection());
            if (!lactosetolerantalexa.Bfs.move(target)) {
                lactosetolerantalexa.Unit.nav.move(cat_location.subtract(cat_info.getDirection()));
            }

            if(cnt <= 2) {
                place_trap_around(cat_location, cat_dir);
                place_trap_around(cat_location.add(cat_dir), cat_dir);
            }
        }
        else if(rc.getGlobalCheese() >= 800 || cat_info.getHealth() < 1500) {
            if(cnt <= 2) {
                place_trap_around(cat_location, cat_dir);
                place_trap_around(cat_location.add(cat_dir), cat_dir);
            }

            MapLocation target = cat_location.subtract(cat_info.getDirection());
            if (!Bfs.move(target)) {
                lactosetolerantalexa.Unit.nav.move(cat_location.subtract(cat_info.getDirection()));
            }

            if(cnt <= 2) {
                place_trap_around(cat_location, cat_dir);
                place_trap_around(cat_location.add(cat_dir), cat_dir);
            }
        }
        else if(loc.distanceSquaredTo(lactosetolerantalexa.Unit.home) > 150) {
            lactosetolerantalexa.Unit.nav.move(lactosetolerantalexa.Unit.home);
        }
        else {
            Direction best = null;
            MapLocation home = lactosetolerantalexa.Unit.home;
            long cur_dist = loc.distanceSquaredTo(home), score = 0;
            Direction[] directions = lactosetolerantalexa.Unit.directions;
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
        int[] log_num = Unit.log_num;
        for(int i = 2; i >= 0; i--) {
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_location, log_num[i])) {
                rc.attack(cat_location, log_num[i]);
            }
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_location.add(Direction.NORTH), log_num[i])) {
                rc.attack(cat_location.add(Direction.NORTH), log_num[i]);
            }
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_location.add(Direction.EAST), log_num[i])) {
                rc.attack(cat_location.add(Direction.EAST), log_num[i]);
            }
            if(rc.getRawCheese() >= log_num[i] && rc.canAttack(cat_location.add(Direction.NORTHEAST), log_num[i])) {
                rc.attack(cat_location.add(Direction.NORTHEAST), log_num[i]);
            }
        }
    }
}
