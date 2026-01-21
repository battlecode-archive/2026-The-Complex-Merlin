package nullplayer;

import battlecode.common.*;

public class RobotPlayer {
    public static void run(RobotController rc) {
        while (true) {
            Profiler.start();
            MapLocation test = new MapLocation(0, 0);
            Profiler.end();
            Clock.yield();
        }
    }
}
