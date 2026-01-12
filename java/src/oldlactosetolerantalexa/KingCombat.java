package oldlactosetolerantalexa;

import battlecode.common.*;

public class KingCombat {
    public static void attack_enemies() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;

        MapLocation best = null, loc = rc.getLocation();
        long score = 0;
        RobotInfo[] enemy_infos = Unit.enemy_infos;
        for (int i = enemy_infos.length; --i >= 0;) {
            RobotInfo enemy_info = enemy_infos[i];
            MapLocation cur = enemy_info.getLocation();
            if (enemy_info.getType() == UnitType.RAT_KING) {
                cur = cur.add(cur.directionTo(loc));
            }
            if (rc.canAttack(cur)) {
                long cur_score = switch (enemy_info.getType()) {
                    case UnitType.RAT_KING -> 10000 - enemy_info.getHealth();
                    default -> 20000 - enemy_info.getHealth();
                };
                cur_score = cur_score << 31 | Rng.mcg();
                if (cur_score > score) {
                    best = cur;
                    score = cur_score;
                }
            }
        }

        if (best != null) {
            rc.attack(best);
            System.out.println("ATTACK");
        }
    }
}
