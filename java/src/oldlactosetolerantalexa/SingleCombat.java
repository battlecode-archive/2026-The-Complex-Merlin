package oldlactosetolerantalexa;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.Team;

public class SingleCombat {
    public static void attack(RobotInfo enemy_info) {
        RobotController rc = Unit.rc;
        MapLocation my_loc = rc.getLocation();
        Team team = rc.getTeam();

        RobotInfo carrying = rc.getCarrying();
        if (carrying != null) {
            if (carrying.getTeam() == team) {
                // Put them down safely?
                if (rc.isActionReady()) {
                }
            } else {

            }
        }
    }
}
