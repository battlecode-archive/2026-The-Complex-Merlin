package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.RobotController;

public class RobotPlayer {
    public static void run(RobotController rc) {
        try {
            (new Unit(rc)).loop();
        } catch (Exception e) {
            System.out.println("Exception");
            e.printStackTrace();
            rc.setTimelineMarker("Exception", 255, 0, 0);
            rc.resign();
        }
    }
}
