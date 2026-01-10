package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Movement;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Unit;
import lactosetolerantalexa.WallFinder;

public class Combat {
    public static void handle_throwing() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        RobotInfo carrying = rc.getCarrying();
        MapLocation loc = rc.getLocation();
        Direction dir = rc.getDirection();
        if (carrying != null && carrying.getTeam() != rc.getTeam()) {
            MapLocation wall_target = lactosetolerantalexa.Unit.wall_target;
            if (wall_target == null) {
                Direction should = loc.directionTo(lactosetolerantalexa.Unit.home).opposite();
                if (dir != should && rc.canTurn()) {
                    rc.turn(should);
                    dir = should;
                }
                if (dir == should) {
                    if (rc.canThrowRat()) {
                        rc.throwRat();
                        return;
                    }
                }
            } else {
                int dist = loc.distanceSquaredTo(wall_target);
                if (dist == 4 || dist == 8) {
                    lactosetolerantalexa.Unit.throw_target = loc;
                    Direction should = loc.directionTo(wall_target);
                    if (dir != should && rc.canTurn()) {
                        rc.turn(should);
                        dir = should;
                    }
                    if (dir == should) {
                        if (rc.canThrowRat()) {
                            rc.throwRat();
                            return;
                        }
                    }
                }
            }
        }

        if (rc.canThrowRat() && rc.getCarrying().getTeam() != rc.getTeam()) {
            MapLocation thrown_loc = loc.add(dir).add(dir);
            if(rc.getRoundNum() - lactosetolerantalexa.Unit.enemy_pickup_time >= 10
                || (rc.canSenseLocation(thrown_loc) &&
                !rc.senseMapInfo(thrown_loc).isPassable())) {
                rc.throwRat();
            }
        }
    }

    public static void detect_enemies() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation enemy_target = lactosetolerantalexa.Unit.enemy_target;
        RobotInfo enemy_robotinfo = lactosetolerantalexa.Unit.enemy_robotinfo;
        int enemy_chase_start_time = lactosetolerantalexa.Unit.enemy_chase_start_time;
        MapLocation danger = lactosetolerantalexa.Unit.danger;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        for (RobotInfo enemy_info : enemy_infos) {
            if (enemy_info.getType() == UnitType.RAT_KING) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
                break;
            }
            if(enemy_info.getLocation().distanceSquaredTo(lactosetolerantalexa.Unit.home) <= 8) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
                break;
            }
            if (enemy_info.getHealth() <= rc.getHealth()) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
            } else {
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

        lactosetolerantalexa.Unit.enemy_infos = enemy_infos;
        lactosetolerantalexa.Unit.enemy_target = enemy_target;
        lactosetolerantalexa.Unit.danger = danger;
        lactosetolerantalexa.Unit.enemy_robotinfo = enemy_robotinfo;
        lactosetolerantalexa.Unit.enemy_chase_start_time = enemy_chase_start_time;
    }

    public static void try_pick_up_enemy(MapLocation enemy_target) throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        if(rc.canCarryRat(enemy_target)) {
            rc.carryRat(enemy_target);
            lactosetolerantalexa.Unit.enemy_pickup_time = rc.getRoundNum();
            MapLocation wall_target = WallFinder.find_wall();
            if (wall_target != null) {
                MapLocation loc = rc.getLocation(), home = lactosetolerantalexa.Unit.home;
                StringBuilder[] pass = lactosetolerantalexa.Unit.pass;
                MapLocation best = null;
                long score = 1L << 60;

                for (int i = 8; --i >= 0;) {
                    Direction dir = lactosetolerantalexa.Unit.directions[i];
                    MapLocation mid = wall_target.add(dir);
                    MapLocation cur = mid.add(dir);
                    if (rc.onTheMap(cur)) {
                        if (pass[cur.y].charAt(cur.x) == '1' && cur.distanceSquaredTo(home) > 2) {
                            if (pass[mid.y].charAt(mid.x) == '1' && mid.distanceSquaredTo(home) > 2) {
                                long cur_score = loc.distanceSquaredTo(cur);
                                cur_score = cur_score << 31 | lactosetolerantalexa.Rng.mcg();
                                if (cur_score < score) {
                                    best = cur;
                                    score = cur_score;
                                }
                            }
                        }
                    }
                }

                lactosetolerantalexa.Unit.throw_target = best;
                if (best == null) {
                    System.out.println(loc + " no good target for " + wall_target);
                }
            }
            lactosetolerantalexa.Unit.wall_target = wall_target;
        }
    }

    public static int cheese_score(int num_enemy_cheese) {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        int raw_cheese = rc.getRawCheese(), global_cheese = rc.getGlobalCheese();
        return Math.min(2 * (raw_cheese + num_enemy_cheese + Math.min(40, lactosetolerantalexa.Unit.cost_when_born)), global_cheese / 10);
    }

    public static void attack_danger() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation danger = lactosetolerantalexa.Unit.danger;
        MapLocation loc = rc.getLocation();

        RobotInfo danger_info = null;
        if(rc.canSenseRobotAtLocation(danger)) danger_info = rc.senseRobotAtLocation(danger);
        int cheese_score = cheese_score(danger_info == null ? 0 : danger_info.getRawCheeseAmount());

        if(cheese_score + (10 * lactosetolerantalexa.Unit.enemy_infos.length) >= 30) {
            Direction dirL = danger.directionTo(loc);
            Direction dirR = danger.directionTo(loc);
            for (int i = 0; i < 4; i++) {
                MapLocation temp_loc = danger.add(dirL);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                temp_loc = danger.add(dirR);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
        }

        int[] log_num = lactosetolerantalexa.Unit.log_num;
        for (int i = log_num.length - 1; i >= 0; i--) {
            if (cheese_score >= log_num[i] && rc.canAttack(danger, log_num[i])) {
                rc.attack(danger, log_num[i]);
            }
        }

        Direction best = null;
        long cur_dist = loc.distanceSquaredTo(danger), score = 0;
        Direction[] directions = lactosetolerantalexa.Unit.directions;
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
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation loc = rc.getLocation();
        MapLocation enemy_target = lactosetolerantalexa.Unit.enemy_target;
        RobotInfo enemy_info = null;
        if(rc.canSenseLocation(enemy_target)) {
            enemy_info = rc.senseRobotAtLocation(enemy_target);
        }
        if (!Bfs.move(enemy_target)) {
            lactosetolerantalexa.Unit.nav.move(enemy_target);
        }
        try_pick_up_enemy(enemy_target);
        int cheese_score = cheese_score(enemy_info == null ? 0 : enemy_info.getRawCheeseAmount());
        if(cheese_score >= 30) {
            Direction dirL = loc.directionTo(enemy_target);
            Direction dirR = loc.directionTo(enemy_target);
            for (int i = 0; i < 4; i++) {
                MapLocation temp_loc = enemy_target.add(dirL);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                temp_loc = enemy_target.add(dirR);
                if (rc.canPlaceRatTrap(temp_loc)) {
                    rc.placeRatTrap(temp_loc);
                    break;
                }
                dirL = dirL.rotateLeft();
                dirR = dirR.rotateRight();
            }
        }

        if (rc.canAttack(enemy_target)) {
            int[] log_num = Unit.log_num;
            for (int i = log_num.length - 1; i >= 0; i--) {
                if (cheese_score >= log_num[i]
                        && rc.getRawCheese() + rc.getGlobalCheese() >= log_num[i]) {
                    rc.attack(enemy_target, log_num[i]);
                    break;
                }
            }
        }
    }
}
