package naiverush;

import battlecode.common.*;

public class Combat {
    public static void handle_throwing() throws GameActionException {
        RobotController rc = Unit.rc;
        if (rc.canThrowRat() && rc.getCarrying().getTeam() != rc.getTeam()) {
            rc.throwRat();
        }
    }

    public static void detect_enemies() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation enemy_target = Unit.enemy_target;
        RobotInfo enemy_robotinfo = Unit.enemy_robotinfo;
        int enemy_chase_start_time = Unit.enemy_chase_start_time;
        MapLocation danger = Unit.danger;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        for (RobotInfo enemy_info : enemy_infos) {
            if (enemy_info.getType() == UnitType.RAT_KING) {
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

        if (enemy_target != null) {
            if (rc.canCarryRat(enemy_target)) {
                rc.carryRat(enemy_target);
                enemy_target = null;
                Unit.enemy_pickup_time = rc.getRoundNum();
            }
        }

        if(!(enemy_target != null && rc.canSenseRobotAtLocation(enemy_target)
            && !(rc.senseRobotAtLocation(enemy_target).getType() == UnitType.RAT_KING
            && rc.senseRobotAtLocation(enemy_target).getTeam() == rc.getTeam().opponent()))) {
            int w = Unit.W;
            int h = Unit.H;
            int hx = Unit.home.x + 1;
            int hy = Unit.home.y + 1;

            enemy_target = switch (Unit.cost_when_born) {
                case 10 -> new MapLocation(w - (hx - 1), hy);
                case 20 -> new MapLocation(w - (hx + 1), h - hy);
                case 30 -> new MapLocation(w - hx, h - (hy - 1));
                case 40 -> new MapLocation(w - hx, h - (hy + 1));
                default -> new MapLocation(w - hx, h - hy);
            };
        }

        Unit.enemy_infos = enemy_infos;
        Unit.enemy_target = enemy_target;
        Unit.danger = danger;
        Unit.enemy_robotinfo = enemy_robotinfo;
        Unit.enemy_chase_start_time = enemy_chase_start_time;
    }

    public static int cheese_score(int num_enemy_cheese) {
        RobotController rc = Unit.rc;
        int raw_cheese = rc.getRawCheese(), global_cheese = rc.getGlobalCheese();
        return Math.min(2 * (raw_cheese + num_enemy_cheese + Math.min(40, Unit.cost_when_born)), global_cheese / 10);
    }

    public static void attack_danger() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation danger = Unit.danger;
        MapLocation loc = rc.getLocation();

        RobotInfo danger_info = null;
        if(rc.canSenseRobotAtLocation(danger)) danger_info = rc.senseRobotAtLocation(danger);
        int cheese_score = cheese_score(danger_info == null ? 0 : danger_info.getRawCheeseAmount());

        if(cheese_score >= 30) {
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

        int[] log_num = Unit.log_num;
        for (int i = log_num.length - 1; i >= 0; i--) {
            if (cheese_score >= log_num[i] && rc.canAttack(danger, log_num[i])) {
                rc.attack(danger, log_num[i]);
            }
        }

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
        MapLocation loc = rc.getLocation();
        MapLocation enemy_target = Unit.enemy_target;
        RobotInfo enemy_info = null;
        if(rc.canSenseLocation(enemy_target)) {
            enemy_info = rc.senseRobotAtLocation(enemy_target);
        }
        if (!Bfs.move(enemy_target)) {
            Unit.nav.move(enemy_target);
        }
        if(rc.canCarryRat(enemy_target)) {
            rc.carryRat(enemy_target);
            Unit.enemy_pickup_time = rc.getRoundNum();
            MapLocation wall_target = WallFinder.find_wall();
            if(wall_target != null) {
                Direction temp_dir = loc.directionTo(wall_target);
                Unit.throw_target = wall_target.subtract(temp_dir).subtract(temp_dir);
            }
            Unit.wall_target = wall_target;
        }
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
