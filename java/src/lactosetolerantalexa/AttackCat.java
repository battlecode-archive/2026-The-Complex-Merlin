package lactosetolerantalexa;

import battlecode.common.*;

public class AttackCat {
    public static int adrenaline;
    public static MapLocation cat_loc;

    public static boolean check() throws GameActionException {
        RobotController rc = Unit.rc;
        int hash = rc.readSharedArray(63);
        if (hash == 0) {
            cat_loc = null;
            return false;
        } else {
            --hash;
            int x = hash >>> 5 << 1;
            int y = (hash & 31) << 1;
            cat_loc = new MapLocation(x, y);

            if (rc.getLocation().distanceSquaredTo(cat_loc) <= 30) {
                return true;
            } else {
                return false;
            }
        }
    }

    public static void attempt_pickup(MapLocation loc, int round) throws GameActionException {
        RobotController rc = Unit.rc;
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
        RobotController rc = Unit.rc;

        MapLocation loc = rc.getLocation();
        if (rc.getCarrying() == null) {
            if (rc.isActionReady()) {
                int round = rc.getRoundNum();

                attempt_pickup(loc, round);
                attempt_pickup(loc, round - 1);
            }
        }

        Direction dir = loc.directionTo(cat_loc);
        if (rc.canTurn() && !rc.getDirection().equals(dir)) {
            rc.turn(dir);
        }

        if (!Bfs.move(cat_loc)) {
            Unit.nav.move(cat_loc);
        }
        loc = rc.getLocation();

        if (rc.getCarrying() != null) {
            if (rc.canThrowRat() && rc.getDirection().equals(loc.directionTo(cat_loc))) {
                rc.throwRat();
            }
        } else {
            rc.squeak(0);
        }

        if (rc.getRawCheese() >= 55 && rc.canAttack(cat_loc, 55)) {
            rc.attack(cat_loc, 55);
        }
        if (rc.getRawCheese() >= 21 && rc.canAttack(cat_loc, 21)) {
            rc.attack(cat_loc, 21);
        }
        if (rc.getRawCheese() >= 8 && rc.canAttack(cat_loc, 8)) {
            rc.attack(cat_loc, 8);
        }
        if (rc.getRawCheese() >= 3 && rc.canAttack(cat_loc, 3)) {
            rc.attack(cat_loc, 3);
        }
        if(rc.canAttack(cat_loc)) {
            rc.attack(cat_loc);
        }
    }

    public static void attack_cat(RobotInfo cat_info) throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        MapLocation cat_location = cat_info.getLocation();

        boolean seen_by_cat = false;
        Direction cat_to_me = cat_location.directionTo(rc.getLocation());
        if(cat_to_me == cat_info.getDirection()) seen_by_cat = true;
        if(cat_to_me == cat_info.getDirection().rotateLeft()) seen_by_cat = true;
        if(cat_to_me == cat_info.getDirection().rotateLeft().rotateLeft()) seen_by_cat = true;
        if(cat_to_me == cat_info.getDirection().rotateRight()) seen_by_cat = true;
        if(cat_to_me == cat_info.getDirection().rotateRight().rotateRight()) seen_by_cat = true;

        if(rc.getRoundNum() - Unit.born_turn <= 15) {
            Direction dirL = (new MapLocation(Unit.home.x << 1, Unit.home.y << 1)).directionTo(new MapLocation(cat_location.x << 1 | 1, cat_location.y << 1 | 1));
            Direction dirR = dirL;
            for (int i = 0; i < 4; i++) {
                MapLocation temp_loc = Unit.home.add(dirL).add(dirL);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                temp_loc = Unit.home.add(dirR).add(dirR);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
            dirL = (new MapLocation(cat_location.x << 1, cat_location.y << 1)).directionTo(new MapLocation(Unit.home.x << 1 | 1, Unit.home.y << 1 | 1));
            dirR = dirL;
            for (int i = 0; i < 3; i++) {
                MapLocation temp_loc = cat_location.add(dirL);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                temp_loc = cat_location.add(dirR);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
            dirL = (new MapLocation(cat_location.x << 1, cat_location.y << 1)).directionTo(new MapLocation(Unit.home.x << 1 | 1, Unit.home.y << 1 | 1));
            dirR = dirL;
            for (int i = 0; i < 2; i++) {
                MapLocation temp_loc = cat_location.add(dirL).add(dirL);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                temp_loc = cat_location.add(dirR).add(dirR);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
//            Unit.nav.move(cat_location.subtract(cat_info.getDirection()));
        }
        else if (seen_by_cat) {
            Direction best = null;
            MapLocation home = Unit.home;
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

            Direction dirL = cat_to_me;
            Direction dirR = cat_to_me;
            for (int i = 0; i < 4; i++) {
                MapLocation temp_loc = cat_location.add(dirL);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                temp_loc = cat_location.add(dirR);
                if (rc.canPlaceCatTrap(temp_loc)) {
                    rc.placeCatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
        }
        else if(rc.getGlobalCheese() >= 500) {
            MapLocation target = cat_location.subtract(cat_info.getDirection());
            if (!Bfs.move(target)) {
                Unit.nav.move(cat_location.subtract(cat_info.getDirection()));
            }
        }
        else {
            Unit.nav.move(rc.getLocation().add(cat_to_me).add(cat_to_me));
        }
        int[] log_num = Unit.log_num;
        for(int i = log_num.length - 1; i >= 0; i--) {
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
