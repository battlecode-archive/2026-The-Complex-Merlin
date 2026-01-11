package lactosetolerantalexa;

import battlecode.common.*;

public class Combat {
    public static void handle_throwing() throws GameActionException {
        RobotController rc = Unit.rc;
        RobotInfo carrying = rc.getCarrying();
        MapLocation loc = rc.getLocation();
        Direction dir = rc.getDirection();
        if (carrying != null && carrying.getTeam() != rc.getTeam()) {
            MapLocation wall_target = Unit.wall_target;
            if (wall_target == null) {
                Direction should = loc.directionTo(Unit.closest_king).opposite();
                if (dir != should && rc.canTurn()) {
                    rc.turn(should);
                    dir = should;
                }
                if (dir == should) {
                    if (rc.canThrowRat()) {
                        rc.throwRat();
                        Unit.debug("Throw away from king");
                        return;
                    }
                }
            } else {
                int dist = loc.distanceSquaredTo(wall_target);
                if (dist == 4 || dist == 8) {
                    Unit.throw_target = loc;
                    Direction should = loc.directionTo(wall_target);
                    if (dir != should && rc.canTurn()) {
                        rc.turn(should);
                        dir = should;
                    }
                    if (dir == should) {
                        if (rc.canThrowRat()) {
                            rc.throwRat();
                            Unit.debug("Correct dir for " + Unit.throw_target);
                            return;
                        }
                    }
                }
            }
        }

        if (rc.canThrowRat() && rc.getCarrying().getTeam() != rc.getTeam()) {
            MapLocation thrown_loc = loc.add(dir).add(dir);
            if (rc.getRoundNum() - Unit.enemy_pickup_time >= 10) {
                rc.throwRat();
                Unit.debug("Waited too long");
            } else if ((rc.canSenseLocation(thrown_loc) && !rc.senseMapInfo(thrown_loc).isPassable())) {
                rc.throwRat();
                Unit.debug("Wall " + thrown_loc);
            }
        }
    }

    public static void detect_enemies() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation enemy_target = Unit.enemy_target;
        RobotInfo enemy_robotinfo = Unit.enemy_robotinfo;
        int enemy_chase_start_time = Unit.enemy_chase_start_time;
        MapLocation danger = Unit.danger;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        int mindist = 10000;
        for (RobotInfo enemy_info : enemy_infos) {
            if (enemy_info.getType() == UnitType.RAT_KING) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
                break;
            }
            if(enemy_info.getLocation().distanceSquaredTo(Unit.closest_king) <= 8) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
                break;
            }
            int dist = enemy_info.getLocation().distanceSquaredTo(rc.getLocation());
            if (enemy_info.getHealth() <= rc.getHealth() && dist < mindist) {
                mindist = dist;
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
            }
        }
        for (RobotInfo enemy_info : enemy_infos) {
            if (enemy_info.getHealth() > rc.getHealth()) {
                danger = enemy_info.getLocation();
            }
        }

        if (danger != null) {
            if (!rc.canSenseRobotAtLocation(danger)) {
                danger = null;
            } else if (rc.senseRobotAtLocation(danger).getTeam() == rc.getTeam()) {
                danger = null;
            }
        }

        if (enemy_target != null) {
            if (!rc.canSenseRobotAtLocation(enemy_target)) {
                enemy_target = null;
            } else if (rc.senseRobotAtLocation(enemy_target).getTeam() == rc.getTeam()) {
                enemy_target = null;
            }
        }
        if (enemy_target != null) {
            if (rc.senseRobotAtLocation(enemy_target).getType() != UnitType.RAT_KING
                    && rc.getRoundNum() - enemy_chase_start_time > 30) {
                enemy_target = null;
            }
        }
        if (enemy_target != null) enemy_robotinfo = rc.senseRobotAtLocation(enemy_target);

        Unit.enemy_infos = enemy_infos;
        Unit.enemy_target = enemy_target;
        Unit.danger = danger;
        Unit.enemy_robotinfo = enemy_robotinfo;
        Unit.enemy_chase_start_time = enemy_chase_start_time;
    }

    public static void try_pick_up_enemy(MapLocation enemy_target) throws Exception {
        RobotController rc = Unit.rc;
        if(rc.canCarryRat(enemy_target)) {
            rc.carryRat(enemy_target);
            Unit.debug("Picked!");
            Unit.enemy_pickup_time = rc.getRoundNum();
            MapLocation wall_target = WallFinder.find_wall();
            Unit.wall_target = wall_target;
            if (wall_target != null) {
                Unit.debug("Found wall " + wall_target);
                MapLocation loc = rc.getLocation(), home = Unit.closest_king;
                StringBuilder[] pass = Unit.pass;
                MapLocation best = null;
                long score = 1L << 60;

                for (int i = 8; --i >= 0;) {
                    Direction dir = Unit.directions[i];
                    MapLocation mid = wall_target.add(dir);
                    MapLocation cur = mid.add(dir);
                    if (rc.onTheMap(cur)) {
                        if (pass[cur.y].charAt(cur.x) == '1' && cur.distanceSquaredTo(home) > 2) {
                            if (pass[mid.y].charAt(mid.x) == '1' && mid.distanceSquaredTo(home) > 2) {
                                long cur_score = loc.distanceSquaredTo(cur);
                                cur_score = cur_score << 31 | Rng.mcg();
                                if (cur_score < score) {
                                    best = cur;
                                    score = cur_score;
                                }
                            }
                        }
                    }
                }

                Unit.throw_target = best;
                if (best == null) {
                    Unit.debug(loc + " no good target for " + wall_target);
                } else {
                    Unit.debug("selected " + Unit.throw_target);
                }

                if (Unit.throw_target != null) {
                    if (!Bfs.move(Unit.throw_target)) {
                        Unit.nav.move(Unit.throw_target);
                    }
                }
                Combat.handle_throwing();
            } else {
                Unit.debug("No wall target");
            }
        }
    }

    public static int cheese_score(int num_enemy_cheese) {
        RobotController rc = Unit.rc;
        int raw_cheese = rc.getRawCheese(), global_cheese = rc.getGlobalCheese();
        return Math.min(2 * (raw_cheese + num_enemy_cheese + Math.min(40, Unit.cost_when_born)), global_cheese / 10);
    }

    public static void attack(MapLocation target) throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        try_pick_up_enemy(target);

        RobotInfo[] enemy_infos = Unit.enemy_infos;
        MapLocation best = null;
        double bestscore = 0;
        for(MapInfo map_info : Unit.map_infos) {
            MapLocation temp = map_info.getMapLocation();
            if(rc.canPlaceRatTrap(temp)) {
                double score = 0;
                for(RobotInfo enemy_info : enemy_infos) {
                    MapLocation e_loc = enemy_info.getLocation();
                    Direction e_dir = enemy_info.getDirection();
                    int val = enemy_info.getRawCheeseAmount();
                    if(temp.equals(e_loc.add(e_dir))) score += 1 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir.rotateLeft()))) score += 0.9 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir.rotateLeft().rotateLeft()))) score += 0.9 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir.rotateLeft().rotateLeft().rotateLeft()))) score += 0.6 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir.rotateRight()))) score += 0.6 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir.rotateRight().rotateRight()))) score += 0.2 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir.rotateRight().rotateRight().rotateRight()))) score += 0.2 * (val + 10);

                    if(temp.equals(e_loc.add(e_dir).add(e_dir))) score += 0.6 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir).add(e_dir.rotateLeft()))) score += 0.4 * (val + 10);
                    if(temp.equals(e_loc.add(e_dir).add(e_dir.rotateRight()))) score += 0.4 * (val + 10);
                }
                if(score > bestscore) {
                    bestscore = score;
                    best = temp;
                }
            }
        }
        if(bestscore + rc.getRawCheese() >= 32 && best != null) {
            rc.placeRatTrap(best);
        }

        RobotInfo enemy_info = null;
        if(rc.canSenseLocation(target)) {
            enemy_info = rc.senseRobotAtLocation(target);
        }
        int cheese_score = cheese_score(enemy_info == null ? 0 : enemy_info.getRawCheeseAmount());
        if (rc.canAttack(target)) {
            int[] log_num = Unit.log_num;
            for (int i = log_num.length - 1; i >= 0; i--) {
                if (cheese_score >= log_num[i]
                        && rc.getRawCheese() + rc.getGlobalCheese() >= log_num[i]) {
                    rc.attack(target, log_num[i]);
                    break;
                }
            }
        }
    }

    public static void attack_danger() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation danger = Unit.danger;
        MapLocation loc = rc.getLocation();

        attack(danger);

        Direction best = null;
        long cur_dist = loc.distanceSquaredTo(danger), score = 0;
        Direction[] directions = Unit.directions;
        for (int i = 8; --i >= 0; ) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir);
                long dist = cur.distanceSquaredTo(danger);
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

    public static void attack_enemy() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation enemy_target = Unit.enemy_target;

        if (!Bfs.move(enemy_target)) {
            Unit.nav.move(enemy_target);
        }

        attack(enemy_target);
    }
}
