package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Unit;

public class Exploration {
    public static boolean[][] seen = new boolean[15][15];

    public static void update() {
        MapLocation loc = lactosetolerantalexa.Unit.rc.getLocation();
        seen[loc.x >>> 2][loc.y >> 2] = true;
    }

    public static MapLocation random_target() {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation loc = rc.getLocation();
        int x = loc.x - 6, y = loc.y - 6;
        for (int t = 2; --t >= 0;) {
            int xi = x + lactosetolerantalexa.Rng.xss() % 13, yi = y + lactosetolerantalexa.Rng.xss() % 13;
            MapLocation cur = new MapLocation(xi, yi);
            if (rc.onTheMap(cur)) {
                if (!seen[xi >>> 2][yi >>> 2]) {
                    return cur;
                }
            }
        }

        int W = lactosetolerantalexa.Unit.W, H = Unit.H;
        for (int t = 10; --t >= 0;) {
            int xi = lactosetolerantalexa.Rng.xss() % W, yi = lactosetolerantalexa.Rng.xss() % H;
            MapLocation cur = new MapLocation(xi, yi);
            if (rc.onTheMap(cur)) {
                if (!seen[xi >>> 2][yi >>> 2]) {
                    return cur;
                }
            }
        }

        int xi = lactosetolerantalexa.Rng.xss() % W, yi = Rng.xss() % H;
        return new MapLocation(xi, yi);
    }
}
