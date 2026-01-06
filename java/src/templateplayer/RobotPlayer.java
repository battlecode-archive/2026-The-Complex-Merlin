package templateplayer;

import battlecode.common.*;

public class RobotPlayer {
    public static void run(RobotController rc) {
        (new Unit(rc)).loop();
    }
}
