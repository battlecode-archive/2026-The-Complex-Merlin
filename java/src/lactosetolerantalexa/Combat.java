package lactosetolerantalexa;

import battlecode.common.*;

public class Combat {
    public static void detect_enemies() throws GameActionException {
        RobotController rc = Unit.rc;
        RobotInfo[] enemy_infos = Unit.enemy_infos;
        MapLocation enemy_target = Unit.enemy_target;
        RobotInfo enemy_robotinfo = Unit.enemy_robotinfo;
        int enemy_chase_start_time = Unit.enemy_chase_start_time;
        MapLocation danger = Unit.danger;

        enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        if (!rc.isCooperation()) {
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

        Unit.enemy_infos = enemy_infos;
        Unit.enemy_target = enemy_target;
        Unit.enemy_robotinfo = enemy_robotinfo;
        Unit.enemy_chase_start_time = enemy_chase_start_time;
    }
}
