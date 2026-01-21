package lactosetolerantalexa;

import battlecode.common.*;

public class EnemyMicroInfo {
    public MapLocation loc;
    public Direction dir;
    public int health;

    public EnemyMicroInfo(RobotInfo r_info) {
        loc = r_info.getLocation();
        dir = r_info.getDirection();
        health = r_info.getHealth();
    }

    public EnemyMicroInfo(MapLocation loc, Direction dir, int health) {
        this.loc = loc;
        this.dir = dir;
        this.health = health;
    }

    public void attack() throws GameActionException {
        RobotController rc = Unit.rc;
        if (rc.canAttack(loc)) {
            int oppcheese = rc.senseRobotAtLocation(loc).getRawCheeseAmount();
            int cheese_score = 2;
//            if(oppcheese >= 20) cheese_score = 5;
            if (rc.getHealth() <= 12) {
                // Go all in
                cheese_score = rc.getRawCheese();
            }
            if (health > 10) {
                int max = (health - 11) * (health - 11) + 1;
                if (cheese_score > max) {
                    cheese_score = max;
                }
            } else {
                cheese_score = 0;
            }
            int my_cheese = rc.getAllCheese();
            int[] log_num = Unit.log_num;
            for (int i = log_num.length - 1; i >= 0; i--) {
                if (cheese_score >= log_num[i] && my_cheese >= log_num[i]) {
                    rc.attack(loc, log_num[i]);
                    break;
                }
            }
        }
    }
}
