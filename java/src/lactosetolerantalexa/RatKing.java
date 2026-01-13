package lactosetolerantalexa;

import battlecode.common.*;

public class RatKing {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        Unit.debug("Cheese: " + rc.getGlobalCheese());

        if (rc.getRoundNum() == 1) {
            Unit.king_index = 0;
            Unit.num_kings = 1;
        }

        Communications.check_dead_kings();
        Communications.read_array();
        Communications.read_squeaks();

        if(Unit.i_will_die_for_the_greater_good && Unit.num_kings > 1) {
            rc.disintegrate();
        }
        Unit.i_will_die_for_the_greater_good = false;

        rc.writeSharedArray(61, 0);

        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        rc.writeSharedArray(62, 0);
        if (Unit.cat_infos.length > 0) {
            RobotInfo cat_info = Unit.cat_infos[0];
            AttackCat.cat_loc = cat_info.getLocation();
            Stats.adrenaline = 6;
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(AttackCat.cat_loc));
            }
        }
        MapLocation cat_loc = AttackCat.cat_loc;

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
        if(rc.isCooperation()) {
            int num_allies = Unit.ally_infos.length;
            int num_enemies = Unit.enemy_infos.length;
            if(num_allies >= 1 && num_enemies <= 2) urgent_enemy_danger = false;
            if(num_allies >= num_enemies - 1 && rc.getRoundNum() > 1507) {
                urgent_enemy_danger = false;
            }
            if(num_allies >= num_enemies && rc.getRoundNum() > 1007) {
                urgent_enemy_danger = false;
            }
            if(num_allies >= num_enemies + 1 && rc.getRoundNum() > 507) {
                urgent_enemy_danger = false;
            }
            if(num_allies >= num_enemies + 2) {
                urgent_enemy_danger = false;
            }

        }
        if(Unit.ally_infos.length >= Unit.enemy_infos.length + 6) {
            urgent_enemy_danger = false;
        }

        if (--Stats.adrenaline >= 0) {
            if(Unit.ally_infos.length < 6) {
                if (rc.getRoundNum() < 100 || rc.getGlobalCheese() < 200) Communications.write_loc(cat_loc, 62);
                else if (enemy_infos.length > 0) Spawning.enemy_defence_spawn(closest_enemy);
                else Spawning.cat_defence_spawn(cat_loc);
            }

            Direction best = null;
            int bestscore = 0;

            for (int i = 8; --i >= 0; ) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    if (rc.onTheMap(cur.add(dir).add(dir))) {
                        int score = 0;
                        for(RobotInfo enemy_info : enemy_infos) {
                            score += enemy_info.getLocation().distanceSquaredTo(loc);
                        }
                        if (cat_loc != null) score += 2 * cur.distanceSquaredTo(cat_loc);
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
                        if (cat_loc != null) score += 2 * cur.distanceSquaredTo(cat_loc);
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

            if(rc.getRoundNum() < 100 || rc.getGlobalCheese() < 200) {
                Communications.write_loc(closest_enemy, 61);
            }
            else {
                Spawning.enemy_defence_spawn(closest_enemy);
            }

            if(rc.canAttack(closest_enemy, 2)) {
                rc.attack(closest_enemy, 2);
            }
        } else {
            if(rc.getGlobalCheese() <= 80) {
                MapInfo[] map_infos = rc.senseNearbyMapInfos();
                MapLocation closest_cheese = null;
                int closest_dist = 10000;
                for(MapInfo map_info : map_infos) {
                    if(map_info.getCheeseAmount() > 0) {
                        MapLocation cur = map_info.getMapLocation();
                        int dist = cur.distanceSquaredTo(loc);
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
                int turns_left_to_live = rc.getGlobalCheese() / 2;
                if(closest_cheese != null && Math.sqrt(closest_cheese.distanceSquaredTo(loc) * 4) < turns_left_to_live) {
                    Unit.nav.move(closest_cheese);
                }
            }

            if(rc.getHealth() < 75 && rc.getCurrentRatCost() >= 30 && rc.getGlobalCheese() > 200) {
                Unit.i_will_die_for_the_greater_good = true;
            }

            if(MoreKings.right_time() || Unit.i_will_die_for_the_greater_good) {
                MapLocation temp = MoreKings.furthest_mine();
                if(Unit.new_king_location != null) temp = Unit.new_king_location;
                boolean fails = false;
                for(int i = 0; i < 5; i++) {
                    MapLocation king = Unit.kings[i];
                    if(king == null) continue;
                    if(king.distanceSquaredTo(temp) <= 20) {
                        fails = true;
                        break;
                    }
                }
                if(fails) {
                    for (int i = 0; i < 8; i += 2) {
                        Direction big_dir = directions[i];
                        MapLocation cur = loc.add(big_dir).add(big_dir).add(big_dir);
                        boolean blocked = false;
                        for (int j = 9; --j >= 0; ) {
                            Direction dir = directions[j];
                            MapInfo cur_info = rc.senseMapInfo(cur.add(dir));
                            RobotInfo cur_robot = rc.senseRobotAtLocation(cur.add(dir));
                            if (!cur_info.isPassable() || cur_robot.getType() == UnitType.RAT_KING) {
                                blocked = true;
                                break;
                            }
                        }
                        if (!blocked) {
                            temp = cur;
                            break;
                        }
                    }
                }
                if(temp != null) {
                    int x = temp.x >>> 1;
                    int y = temp.y >>> 1;
                    int hash = x << 5 | y;
                    rc.writeSharedArray(60, hash + 1);
                }
            } else {
                rc.writeSharedArray(60, 0);
            }

            if(rc.getRoundNum() > 1900) {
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
