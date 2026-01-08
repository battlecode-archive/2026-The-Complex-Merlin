package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Exploration {
    public static boolean[][] seen = new boolean[15][15];

    public static void update() {
        MapLocation loc = Unit.rc.getLocation();
        seen[loc.x >>> 2][loc.y >> 2] = true;
    }

    public static MapLocation random_target() {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        int x = loc.x - 6, y = loc.y - 6;
        for (int t = 3; --t >= 0;) {
            int xi = x + Rng.xss() % 13, yi = y + Rng.xss() % 13;
            MapLocation cur = new MapLocation(xi, yi);
            if (rc.onTheMap(cur)) {
                if (!seen[xi >>> 2][yi >>> 2]) {
                    return cur;
                }
            }
        }

        int W = Unit.W, H = Unit.H;
        for (int t = 10; --t >= 0;) {
            int xi = Rng.xss() % W, yi = Rng.xss() % H;
            MapLocation cur = new MapLocation(xi, yi);
            if (rc.onTheMap(cur)) {
                if (!seen[xi >>> 2][yi >>> 2]) {
                    return cur;
                }
            }
        }

        int xi = Rng.xss() % W, yi = Rng.xss() % H;
        return new MapLocation(xi, yi);
    }
}
