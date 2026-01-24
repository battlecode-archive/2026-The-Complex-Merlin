package lactosetolerantalexa;

import battlecode.common.*;

public class RatKing {
    public static void run() throws Exception {
        Sensing.king_sense();
        Bfs.compute_pass();

        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        Unit.debug("Cheese: " + rc.getGlobalCheese());

        if (rc.getRoundNum() == 1) {
            Unit.king_index = 0;
            Unit.num_kings = 1;
        }

        Symmetry.update();
        Communications.read_array();
        ChunkManager.update_from_array();
        Communications.read_squeaks();

//        for (int i = 0; i < Unit.mines.length(); i++) {
//            int hash = Unit.mines.charAt(i);
//            int x = hash >>> 5 << 1;
//            int y = (hash & 31) << 1;
//            rc.setIndicatorLine(loc, new MapLocation(x, y), 255, 255, 0);
//        }

        for (int i = 0; i < EconHeuristic.difficult_locs.length(); i++) {
            int hash = EconHeuristic.difficult_locs.charAt(i);
            int x = hash >>> 5 << 1;
            int y = (hash & 31) << 1;
            rc.setIndicatorLine(loc, new MapLocation(x, y), 255, 255, 0);
        }

        Unit.i_will_die_for_the_greater_good = false;
        int firstking = 0;
        for(int i = 0; i < 5; i++) {
            if(Unit.kings[i] != null) {
                firstking = i;
                break;
            }
        }
        if(rc.getRoundNum() < 1850 && rc.getGlobalCheese() < 250 && Unit.king_index == firstking && Unit.num_kings > 1) {
            Unit.i_will_die_for_the_greater_good = true;
        }
        if(rc.getRoundNum() < 1850 && rc.getHealth() < 75 && rc.getCurrentRatCost() >= 30 && rc.getGlobalCheese() > 200) {
            Unit.i_will_die_for_the_greater_good = true;
        }
        if(Unit.i_will_die_for_the_greater_good && Unit.num_kings > 1) {
            rc.disintegrate();
        }

        rc.writeSharedArray(61, 0);
        rc.writeSharedArray(62, 0);

        if(!MoreKings.right_time()) {
            rc.writeSharedArray(60, 0);
        }

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());

        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        RobotInfo[] ally_infos = Unit.ally_infos;

        Direction[] directions = Unit.directions;

        MapLocation closest_enemy = null;
        int bestdist = 10000;
        for(RobotInfo enemy_info : enemy_infos) {
            int curdist = enemy_info.getLocation().distanceSquaredTo(Unit.centre);
            if(closest_enemy == null || curdist < bestdist) {
                bestdist = curdist;
                closest_enemy = enemy_info.getLocation();
            }
        }

        boolean urgent_enemy_danger = false;
        if(Unit.enemy_infos.length > 0) urgent_enemy_danger = true;
        int num_allies = Unit.ally_infos.length;
        int num_enemies = Unit.enemy_infos.length;
        if(rc.isCooperation() && num_allies >= num_enemies + 2) {
            urgent_enemy_danger = false;
        }
        if(num_enemies <= 2 && num_allies >= num_enemies + 2) {
            urgent_enemy_danger = false;
        }
        if(num_enemies <= 4 && num_allies >= num_enemies + 3) {
            urgent_enemy_danger = false;
        }
        if(num_allies >= num_enemies + 4) {
            urgent_enemy_danger = false;
        }

        if(rc.getGlobalCheese() >= 100) {
            if(rc.canAttack(closest_enemy, 2)) {
                rc.attack(closest_enemy, 2);
            }
        }
        if(rc.canAttack(closest_enemy)) {
            rc.attack(closest_enemy);
        }

        AttackCat.detect_cats();
        if (AttackCat.king_cat_strat(closest_enemy)) {

        }
        else if(urgent_enemy_danger) {
            Direction best = null;
            int bestscore = 0;

            for (int i = 8; --i >= 0; ) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    if (rc.onTheMap(cur.add(dir).add(dir))) {
                        int score = 0;
                        for(RobotInfo ally_info : ally_infos) {
                            score += (30 - ally_info.getLocation().distanceSquaredTo(loc));
                        }
                        for(RobotInfo enemy_info : enemy_infos) {
                            score += enemy_info.getLocation().distanceSquaredTo(loc);
                        }
                        if(score > bestscore) {
                            bestscore = score;
                            best = dir;
                        }
                    }
                }
            }
            if (best != null) {
                Movement.move(best);
            }

            if(rc.getGlobalCheese() - rc.getCurrentRatCost() < 40) {
                Communications.write_loc(closest_enemy, 61);
            }
            else {
                Spawning.enemy_defence_spawn(closest_enemy);
            }
        } else {
            /*if (Unit.num_kings < (rc.getRoundNum() >= 1200 ? 2 : 5) && candidate != null && candidate.distanceSquaredTo(rc.getLocation()) > 100) {
                Communications.write_loc(candidate, 60);
            } else */
            if (MoreKings.right_time() || Unit.i_will_die_for_the_greater_good) {
                MapLocation candidate = null;

                MapLocation newkingloc = Unit.new_king_location;
                if (newkingloc != null) {
                    boolean fails = false;
                    for(int j = 0; j < 5; j++) {
                        MapLocation king = Unit.kings[j];
                        if(king == null) continue;
                        if(newkingloc.isWithinDistanceSquared(king, 25)) {
                            fails = true;
                            break;
                        }
                    }
                    if(!fails) candidate = newkingloc;
                }

                if(candidate == null && rc.getRoundNum() > 1850) {
                    for (int i = 0; i < 8; i += 2) {
                        Direction big_dir = directions[i];
                        MapLocation cur = loc.add(big_dir).add(big_dir).add(big_dir);
                        boolean blocked = false;
                        for (int j = 9; --j >= 0; ) {
                            Direction dir = directions[j];
                            var adj = cur.add(dir);
                            if (!rc.onTheMap(adj)) break;
                            MapInfo cur_info = rc.senseMapInfo(adj);
                            RobotInfo cur_robot = rc.senseRobotAtLocation(adj);
                            if (!cur_info.isPassable() || cur_robot == null || cur_robot.getType() == UnitType.RAT_KING) {
                                blocked = true;
                                break;
                            }
                        }
                        if (!blocked) {
                            candidate = cur;
                            break;
                        }
                    }

                    if(candidate == null) candidate = MoreKings.closest_mine();
                }

                if(candidate == null) {
                    var difficult_locs = EconHeuristic.difficult_locs;
                    for(int i = difficult_locs.length() - 1; --i >= 0; ) {
                        int hash = difficult_locs.charAt(i);
                        int x = hash >>> 5 << 1;
                        int y = (hash & 31) << 1;
                        MapLocation difficult_loc = new MapLocation(x, y);
                        boolean fails = false;
                        for(int j = 0; j < 5; j++) {
                            MapLocation king = Unit.kings[j];
                            if(king == null) continue;
                            rc.setIndicatorLine(loc, king, 255, 0, 0);
                            if(difficult_loc.isWithinDistanceSquared(king, 25)) {
                                difficult_locs.deleteCharAt(i);
                                fails = true;
                                break;
                            }
                        }
                        if(!fails) {
                            candidate = difficult_loc;
                            break;
                        }
                    }
                }

                if(candidate == null) {
                    candidate = MoreKings.furthest_mine();
                }

                if (candidate != null) {
                    boolean fails = false;
                    for (int i = 0; i < 5; i++) {
                        MapLocation king = Unit.kings[i];
                        if (king == null) continue;
                        if (king.distanceSquaredTo(candidate) <= 50) {
                            fails = true;
                            break;
                        }
                    }

                    candidate = null;
                    if (fails) {
                        for (int i = 0; i < 8; i += 2) {
                            Direction big_dir = directions[i];
                            MapLocation cur = loc.add(big_dir).add(big_dir).add(big_dir);
                            boolean blocked = false;
                            for (int j = 9; --j >= 0; ) {
                                Direction dir = directions[j];
                                var adj = cur.add(dir);
                                if (!rc.onTheMap(adj)) {
                                    blocked = true;
                                    break;
                                }
                                MapInfo cur_info = rc.senseMapInfo(adj);
                                RobotInfo cur_robot = rc.senseRobotAtLocation(adj);
                                if (!cur_info.isPassable() || cur_robot == null || cur_robot.getType() == UnitType.RAT_KING) {
                                    blocked = true;
                                    break;
                                }
                            }
                            if (!blocked) {
                                candidate = cur;
                                break;
                            }
                        }
                    }

                    if (candidate != null) {
                        rc.setIndicatorLine(loc, candidate, 0, 0, 255);
                        Communications.write_loc(candidate, 60);
                    }
                }
            } else {
                rc.writeSharedArray(60, 0);
            }

            if(rc.getRoundNum() > 1900 || Unit.i_will_die_for_the_greater_good) {
                MapLocation closest_mine = null;
                int mindist = 10000;
                for (int i = 0; i < Unit.mines.length(); i++) {
                    int hash = Unit.mines.charAt(i);
                    int x = hash >>> 5 << 1;
                    int y = (hash & 31) << 1;
                    MapLocation mine = new MapLocation(x, y);
                    int dist = mine.distanceSquaredTo(loc);
                    if(dist < mindist) {
                        mindist = dist;
                        closest_mine = mine;
                    }
                }

                if(closest_mine != null) {
                    rc.setIndicatorDot(closest_mine, 255, 0, 0);

                    Direction best = null;
                    int bestscore = 0;
                    for (int i = 8; --i >= 0; ) {
                        Direction dir = directions[i];
                        if (rc.canMove(dir)) {
                            MapLocation cur = loc.add(dir);
                            int score = cur.distanceSquaredTo(closest_mine);
                            if (score > bestscore) {
                                bestscore = score;
                                best = dir;
                            }
                        }
                    }
                    if (best != null) {
                        Movement.move(best);
                    }
                }
            }

            KingMicro.hill_climb();

            if(rc.getGlobalCheese() <= 200) {
                KingMicro.hunt_cheese();
            }

            rc.writeSharedArray(63, 0);
            Spawning.econ_spawn();

            Terraform.unstuck_king();
        }

        KingCombat.attack_enemies();

        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(Unit.directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
        }

        if(rc.getRoundNum() <= 20) {
            AttackCat.king_place_traps();
        }

        Communications.write_king_loc();
    }
}
