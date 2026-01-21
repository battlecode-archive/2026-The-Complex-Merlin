package betterrush;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Exploration {
    public static boolean[][] seen = new boolean[15][15];
    public static StringBuilder queue = new StringBuilder();

    public static void find_target() {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        if (Unit.explore_target != null) {
            if (loc.distanceSquaredTo(Unit.explore_target) <= 2) {
                Unit.explore_target = null;
            }
        }

        if (Unit.explore_target == null) {
            BabyRat.safe_journey = true;
            if (Economy.dissatisfaction <= 30 &&
                    !(rc.getRoundNum() <= 150 && rc.getGlobalCheese() >= 1500)) {
                int cnt = 0;
                for (int i = 0; i < Unit.mines.length(); i++) {
                    if (rc.getRoundNum() - Unit.mines_visit_time[i] >= 30) {
                        cnt++;
                    }
                }
                if (cnt > 0) {
                    int num = (Rng.xss() % cnt) + 1;
                    for (int i = 0; i < Unit.mines.length(); i++) {
                        if (rc.getRoundNum() - Unit.mines_visit_time[i] >= 30) {
                            num--;
                        }
                        if (num == 0) {
                            int hash = Unit.mines.charAt(i);
                            int x = hash >>> 5 << 1;
                            int y = (hash & 31) << 1;
                            Unit.explore_target = new MapLocation(x, y);
                            Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                            Unit.explore_last_gain = rc.getRoundNum();
                            break;
                        }
                    }
                }
            } else {
                Economy.dissatisfaction -= 30;
                if (Economy.dissatisfaction < 0) Economy.dissatisfaction = 0;
            }
        }

        if (Unit.explore_target == null) {
            Unit.explore_target = Exploration.random_target();
            Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
            Unit.explore_last_gain = rc.getRoundNum();
        }
    }

    public static void update() {
        MapLocation loc = Unit.rc.getLocation();
        seen[loc.x >>> 2][loc.y >> 2] = true;
    }

    public static MapLocation initial_target(int rat_index) {
        MapLocation loc = Unit.rc.getLocation();
        int x = loc.x, y = loc.y, W = Unit.W, H = Unit.H;
        switch (rat_index) {
            case 0:
            case 1:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
                return Unit.centre;
            case 2:
            case 4:
                if (W > H) {
                    return new MapLocation(W - 1 - x, y);
                } else {
                    return new MapLocation(x, H - 1 - y);
                }
            case 3:
            case 5:
                if (W > H) {
                    return new MapLocation(x, H - 1 - y);
                } else {
                    return new MapLocation(W - 1 - x, y);
                }
        }

        return null;
    }

    public static MapLocation random_target() {
        if (Rng.xss() < 0x40000000) {
            StringBuilder queue = Exploration.queue;
            while (!queue.isEmpty()) {
                int i = Rng.xss() % queue.length();
                int hash = queue.charAt(i);
                queue.deleteCharAt(i);
                int x = hash >>> 5 << 1, y = (hash & 31) << 1;
                System.out.println("Dequeue " + x + " " + y);
                if (Unit.seen[y].charAt(x) == '0') {
                    return new MapLocation(x, y);
                }
            }
        }

        System.out.println("Queue empty");

        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        int x = loc.x - 6, y = loc.y - 6;
        for (int t = 5; --t >= 0;) {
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
