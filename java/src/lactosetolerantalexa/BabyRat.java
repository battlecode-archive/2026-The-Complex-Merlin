package lactosetolerantalexa;

import battlecode.common.*;

public class BabyRat {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        Sensing.update_home();
        Communications.read_array();
        Communications.broadcast_queue();

        if (rc.isBeingCarried()) {
            return;
        }

        Bfs.compute_pass();
        Bfs.calculate_reach();

        if (!rc.isCooperation() && AttackCat.check()) {
            AttackCat.attack_cat();
            return;
        }

        if (rc.canThrowRat() && rc.getCarrying().getTeam() != rc.getTeam()) {
            rc.throwRat();
        }

        Unit.pick_or_give_cheese();

        StringBuilder cheeses = Unit.cheeses;
        for (int i = cheeses.length(); --i >= 0;) {
            int hash = cheeses.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            MapLocation cur = new MapLocation(x, y);
            if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                cheeses.deleteCharAt(i);
            }
        }

        MapInfo[] map_infos = Unit.map_infos;
        for (MapInfo map_info : map_infos) {
            if (map_info.getCheeseAmount() > 0 && map_info.isPassable()) {
                MapLocation cur = map_info.getMapLocation();
                char c = (char) (cur.x << 6 | cur.y);
                if (cheeses.indexOf(String.valueOf(c)) == -1) {
                    cheeses.append(c);
                }
            }
        }

        if (cheeses.length() > 20) {
            cheeses.delete(0, cheeses.length() - 20);
        }


        Unit.enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        if(!rc.isCooperation()) {
            for (RobotInfo enemy_info : Unit.enemy_infos) {
                if (enemy_info.getType() == UnitType.RAT_KING) {
                    Unit.enemy_target = enemy_info.getLocation();
                    Unit.enemy_robotinfo = enemy_info;
                    Unit.enemy_chase_start_time = rc.getRoundNum();
                    break;
                }
                if (enemy_info.getHealth() <= rc.getHealth()) {
                    Unit.enemy_target = enemy_info.getLocation();
                    Unit.enemy_robotinfo = enemy_info;
                    Unit.enemy_chase_start_time = rc.getRoundNum();
                }
                else {
                    Unit.danger = enemy_info.getLocation();
                }
            }
        }

        if (Unit.danger != null) {
            if (!rc.canSenseRobotAtLocation(Unit.danger)) {
                Unit.danger = null;
            }
            else if (rc.senseRobotAtLocation(Unit.danger).getTeam() == rc.getTeam()) {
                Unit.danger = null;
            }
        }

        if (Unit.enemy_target != null) {
            if (!rc.canSenseRobotAtLocation(Unit.enemy_target)) {
                Unit.enemy_target = null;
            } else if (rc.senseRobotAtLocation(Unit.enemy_target).getTeam() == rc.getTeam()) {
                Unit.enemy_target = null;
            }
        }
        if (Unit.enemy_target != null) {
            if (rc.senseRobotAtLocation(Unit.enemy_target).getType() != UnitType.RAT_KING
                    && rc.getRoundNum() - Unit.enemy_chase_start_time > 30) {
                Unit.enemy_target = null;
            }
        }
        if (Unit.enemy_target != null) Unit.enemy_robotinfo = rc.senseRobotAtLocation(Unit.enemy_target);

        int raw_cheese = rc.getRawCheese();
        if (Unit.enemy_target != null) {
            if (rc.canCarryRat(Unit.enemy_target)) {
                rc.carryRat(Unit.enemy_target);
                Unit.enemy_target = null;
                Unit.enemy_pickup_time = rc.getRoundNum();
            }
        }

        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        RobotInfo cat_info = null;
        if(Unit.cat_infos.length > 0) cat_info = Unit.cat_infos[0];

        if(!(!rc.isCooperation() && AttackCat.check()) && cat_info != null) {
            MapLocation cat_location = cat_info.getLocation();
            if(rc.getRoundNum() - Unit.born_turn <= 25) {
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
            }
            boolean seen_by_cat = false;
            Direction cat_to_me = cat_location.directionTo(rc.getLocation());
            if(cat_to_me == cat_info.getDirection()) seen_by_cat = true;
            if(cat_to_me == cat_info.getDirection().rotateLeft()) seen_by_cat = true;
            if(cat_to_me == cat_info.getDirection().rotateLeft().rotateLeft()) seen_by_cat = true;
            if(cat_to_me == cat_info.getDirection().rotateRight()) seen_by_cat = true;
            if(cat_to_me == cat_info.getDirection().rotateRight().rotateRight()) seen_by_cat = true;
            if(seen_by_cat) {
                Unit.nav.move(rc.getLocation().subtract(rc.getLocation().directionTo(Unit.home)));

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
            else {
                Unit.nav.move(cat_location.subtract(cat_info.getDirection()));
            }
            if (rc.getRawCheese() >= 55 && rc.canAttack(cat_location, 55)) {
                rc.attack(cat_location, 55);
            }
            if (rc.getRawCheese() >= 21 && rc.canAttack(cat_location, 21)) {
                rc.attack(cat_location, 21);
            }
            if (rc.getRawCheese() >= 8 && rc.canAttack(cat_location, 8)) {
                rc.attack(cat_location, 8);
            }
            if (rc.getRawCheese() >= 3 && rc.canAttack(cat_location, 3)) {
                rc.attack(cat_location, 3);
            }
        }
        else if (Unit.danger != null) {
            if (rc.getAllCheese() >= 200 && rc.getRawCheese() >= 45 && rc.canAttack(Unit.danger, 55)) {
                rc.attack(Unit.danger, 55);
            }
            if (rc.getAllCheese() >= 100 && rc.getRawCheese() >= 18 && rc.canAttack(Unit.danger, 21)) {
                rc.attack(Unit.danger, 21);
            }
            if (rc.getAllCheese() >= 50 && rc.getRawCheese() >= 8 && rc.canAttack(Unit.danger, 8)) {
                rc.attack(Unit.danger, 8);
            }
            if (rc.getAllCheese() >= 10 && rc.canAttack(Unit.danger, 3)) {
                rc.attack(Unit.danger, 3);
            }
            if(rc.canAttack(Unit.enemy_target)) {
                rc.attack(Unit.enemy_target);
            }
            Direction dirL = Unit.danger.directionTo(rc.getLocation());
            Direction dirR = Unit.danger.directionTo(rc.getLocation());
            for (int i = 0; i < 4; i++) {
                MapLocation temp_loc = Unit.danger.add(dirL);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                temp_loc = Unit.danger.add(dirR);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
            Unit.nav.move(rc.getLocation().add(Unit.danger.directionTo(rc.getLocation())));
            Unit.explore_last_gain = rc.getRoundNum();
        }
        else if (Unit.enemy_target != null) {
            Unit.nav.move(Unit.enemy_target);
            Direction dirL = rc.getLocation().directionTo(Unit.enemy_target);
            Direction dirR = rc.getLocation().directionTo(Unit.enemy_target);
            for (int i = 0; i < 4; i++) {
                MapLocation temp_loc = Unit.enemy_target.add(dirL);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                temp_loc = Unit.enemy_target.add(dirR);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
            if (rc.canSenseRobotAtLocation(Unit.enemy_target) &&
                    rc.senseRobotAtLocation(Unit.enemy_target).getRawCheeseAmount() >= 70) {
                if (rc.getAllCheese() >= 200 && rc.canAttack(Unit.enemy_target, 55)) {
                    rc.attack(Unit.enemy_target, 55);
                }
            }
            if (rc.canSenseRobotAtLocation(Unit.enemy_target) &&
                    rc.senseRobotAtLocation(Unit.enemy_target).getRawCheeseAmount() >= 30) {
                if (rc.getAllCheese() >= 100 && rc.canAttack(Unit.enemy_target, 21)) {
                    rc.attack(Unit.enemy_target, 21);
                }
            }
            if (rc.canSenseRobotAtLocation(Unit.enemy_target) &&
                    rc.senseRobotAtLocation(Unit.enemy_target).getRawCheeseAmount() >= 15) {
                if (rc.getAllCheese() >= 50 && rc.getAllCheese() >= 8 && rc.canAttack(Unit.enemy_target, 8)) {
                    rc.attack(Unit.enemy_target, 8);
                }
            }
            if (rc.getAllCheese() >= 10 && rc.canAttack(Unit.enemy_target, 3) && rc.getAllCheese() >= 3) {
                rc.attack(Unit.enemy_target, 3);
            }
            if(rc.canAttack(Unit.enemy_target)) {
                rc.attack(Unit.enemy_target);
            }
            Unit.explore_last_gain = rc.getRoundNum();
        }
        else if (raw_cheese >= Math.max(5, (50 + (Unit.W + Unit.H - 60) / 3 + ((int)Math.sqrt(rc.getLocation().distanceSquaredTo(Unit.home))) / 2
                - Math.max(0, (300 - rc.getGlobalCheese()) / 5)))
                || (Unit.cheese_target == null && raw_cheese >= 20)) {
            Unit.nav.move(Unit.home);
            Unit.explore_last_gain = rc.getRoundNum();
        } else {
            if (rc.getRoundNum() - Unit.start_time > 40) {
                Unit.cheese_target = null;
            }

            for (int i = cheeses.length();;) {
                if (Unit.cheese_target != null) {
                    if (rc.canSenseLocation(Unit.cheese_target)) {
                        if (rc.senseMapInfo(Unit.cheese_target).getCheeseAmount() == 0) {
                            Unit.cheese_target = null;
                        }
                    }

                    if (Unit.cheese_target != null) break;
                }

                if (i == 0) break;
                --i;
                int hash = cheeses.charAt(i);

                Unit.cheese_target = new MapLocation(hash >> 6, hash & 63);
                if (Unit.cheese_target.distanceSquaredTo(loc) > 50) {
                    Unit.cheese_target = null;
                    cheeses.deleteCharAt(i);
                } else {
                    Unit.start_time = rc.getRoundNum();
                }
            }

            if (rc.isMovementReady()) {
                long[] mask = Bfs.compute_adj_mask(cheeses);
                if (Bfs.move(mask[0], mask[1])) {
                    // Yay
                } else if (Unit.cheese_target != null) {
                    rc.setIndicatorLine(loc, Unit.cheese_target, 255, 255, 0);
                    Unit.nav.move(Unit.cheese_target);
                } else {
                    if (Unit.explore_target != null) {
                        if (loc.distanceSquaredTo(Unit.explore_target) <= 2) {
                            Unit.explore_target = null;
                        }
                    }

                    if (Unit.explore_target == null && Unit.cost_when_born <= 10 * Unit.mines.length() / 4) {
                        int cnt = 0;
                        for (int i = 0; i < Unit.mines.length(); i++) {
                            if (rc.getRoundNum() - Unit.mines_visit_time[i] >= 30) {
                                cnt++;
                            }
                        }
                        if(cnt > 0) {
                            int num = (Rng.lcg() % cnt) + 1;
                            for (int i = 0; i < Unit.mines.length(); i++) {
                                if (rc.getRoundNum() - Unit.mines_visit_time[i] >= 30) {
                                    num--;
                                }
                                if (num == 0) {
                                    int hash = Unit.mines.charAt(i);
                                    int x = hash >>> 5 << 1;
                                    int y = (hash & 31) << 1;
                                    Unit.explore_target = new MapLocation(x, y);
                                    Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                                    Unit.explore_last_gain = rc.getRoundNum();
                                    break;
                                }
                            }
                        }
                    }

                    if (Unit.explore_target == null) {
                        Unit.explore_target = new MapLocation(Rng.xss() % Unit.W, Rng.xss() % Unit.H);
                        Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                        Unit.explore_last_gain = rc.getRoundNum();
                    }

                    Unit.nav.move(Unit.explore_target);
                    rc.setIndicatorLine(loc, Unit.explore_target, 255, 0, 0);
                    if (rc.getLocation().distanceSquaredTo(Unit.explore_target) < Unit.bestdist) {
                        Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                        Unit.explore_last_gain = rc.getRoundNum();
                    } else if (rc.getRoundNum() - Unit.explore_last_gain > 80) {
                        Unit.explore_target = null;
                    }
                }
            }
        }

        if (rc.canTurn()) {
            if (Unit.danger != null) {
                rc.turn(rc.getLocation().directionTo(Unit.danger));
            }
            else if (Unit.enemy_target != null) {
                rc.turn(rc.getLocation().directionTo(Unit.enemy_target));
            }
            else {
                rc.turn(rc.getDirection().rotateLeft().rotateLeft());
            }
        }

        Unit.pick_or_give_cheese();
    }
}
