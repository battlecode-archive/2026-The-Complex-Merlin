package randomwalk;

import battlecode.common.RobotController;

public class RobotPlayer {
    public static void run(RobotController rc) {
        (new Unit(rc)).loop();
    }
}
