package lactosetolerantalexa;

import battlecode.common.*;

public class Exploration {
    public static boolean[][] seen = new boolean[15][15];
    public static StringBuilder queue = new StringBuilder(), rem = new StringBuilder();

    public static void init() {
        int X = (Unit.W + 1) / 6, Y = (Unit.H + 1) / 6;
        for (int chunk_x = X; --chunk_x >= 0;) {
            for (int chunk_y = Y; --chunk_y >= 0;) {
                rem.append((char) (chunk_y * 10 + chunk_x));
            }
        }
    }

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
//                var mines_difficulty = EconHeuristic.mines_difficulty;
//                var mines_visit_amount = EconHeuristic.mines_visit_amount;
                var mines = Unit.mines;
                var mines_visit_time = Unit.mines_visit_time;

                int cnt = 0;
                for (int i = 0; i < mines.length(); i++) {
                    if (rc.getRoundNum() - mines_visit_time[i] >= 30) {
                        cnt++;
                    }
                }
                if (cnt > 0) {
                    int num = (Rng.xss() % cnt) + 1;
                    for (int i = 0; i < mines.length(); i++) {
                        if (rc.getRoundNum() - mines_visit_time[i] >= 30) {
                            num--;
                        }
                        if (num == 0) {
                            int hash = mines.charAt(i);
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
        if(Unit.rc.getRoundNum() > 500) return random_target();

        MapLocation loc = Unit.rc.getLocation();
        int x = loc.x, y = loc.y, W = Unit.W, H = Unit.H;
        switch (rat_index) {
            case 0:
            case 1:
            case 10:
                return Unit.centre;
            case 2:
            case 5:
            case 8:
                if (W > H) {
                    return new MapLocation(W - 1 - x, y);
                } else {
                    return new MapLocation(x, H - 1 - y);
                }
            case 3:
            case 6:
            case 9:
                if (W > H) {
                    return new MapLocation(x, H - 1 - y);
                } else {
                    return new MapLocation(W - 1 - x, y);
                }
            case 4:
            case 7:
                return new MapLocation(W - 1 - x, H - 1 - y);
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
                if (!TileManager.seen(x, y)) {
                    return new MapLocation(x, y);
                }
            }
        }

        Unit.debug("Queue empty");

//        RobotController rc = Unit.rc;
//        MapLocation loc = rc.getLocation();
//        int x = loc.x - 6, y = loc.y - 6;
//        for (int t = 5; --t >= 0;) {
//            int xi = x + Rng.xss() % 13, yi = y + Rng.xss() % 13;
//            MapLocation cur = new MapLocation(xi, yi);
//            if (rc.onTheMap(cur)) {
//                if (!seen[xi >>> 2][yi >>> 2]) {
//                    return cur;
//                }
//            }
//        }
//
        int W = Unit.W, H = Unit.H;
//        for (int t = 10; --t >= 0;) {
//            int xi = Rng.xss() % W, yi = Rng.xss() % H;
//            MapLocation cur = new MapLocation(xi, yi);
//            if (rc.onTheMap(cur)) {
//                if (!seen[xi >>> 2][yi >>> 2]) {
//                    return cur;
//                }
//            }
//        }

        var rem = Exploration.rem;
        var queue = ChunkManager.queue;
        long first = ChunkManager.first, second = ChunkManager.second;
        while (!rem.isEmpty()) {
            int i = Rng.lcg() % rem.length();
            char c = rem.charAt(i);
            if (queue.indexOf(String.valueOf(c)) == -1) {
                if (c < 50) {
                    if ((first >> c & 1) == 0) {
                        return new MapLocation(c % 10 * 6 + 3, c / 10 * 6 + 3);
                    }
                } else {
                    if ((second >> (c - 50) & 1) == 0) {
                        return new MapLocation(c % 10 * 6 + 3, c / 10 * 6 + 3);
                    }
                }
            }
            rem.deleteCharAt(i);
        }

        int xi = Rng.xss() % W, yi = Rng.xss() % H;
        return new MapLocation(xi, yi);
    }
}
