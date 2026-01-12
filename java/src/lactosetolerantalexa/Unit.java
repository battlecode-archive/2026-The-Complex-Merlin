package lactosetolerantalexa;

import battlecode.common.*;

public class Unit {
    public static RobotController rc;
    public static String indicator = "";
    public static Direction[] directions = Direction.allDirections();
    public static Nav nav = new VirtualBug2Unrolled();
    public static MapInfo[] map_infos;
    public static RobotInfo[] ally_infos, enemy_infos, cat_infos;
    public static RobotInfo enemy_robotinfo;
    public static MapLocation centre, cheese_target, explore_target, enemy_target, danger, wall_target, throw_target;
    public static int enemy_chase_start_time;
    public static int enemy_pickup_time;
    public static int W, H;
    public static StringBuilder[] pass, seen;

    public static int num_kings = 0;
    public static MapLocation[] kings = new MapLocation[5];
    public static MapLocation closest_king;
    public static int king_index;

    public static int start_time;
    public static StringBuilder cheeses = new StringBuilder();

    public static StringBuilder mines = new StringBuilder(), mines_queue = new StringBuilder();
    public static int[] mines_visit_time = new int[100];

    public static int cost_when_born;
    public static int born_turn;

    public static int bestdist;
    public static int explore_last_gain;

    public static int make_king_start_time;
    public static MapLocation new_king_location;

    public static int[] log_num = {0, 1, 2, 5, 10, 17, 26, 37, 50, 65, 101};

    public static int seen_by_cat_counter = 0;

    public static MapLocation summon_location;

    public static boolean i_am_going_to_die_for_the_greater_good = false;
    
    Unit(RobotController rc) throws Exception {
        Unit.rc = rc;
        Rng.seed();
        int W = rc.getMapWidth();
        int H = rc.getMapHeight();
        Unit.W = W;
        Unit.H = H;
        centre = new MapLocation(W / 2, H / 2);
        pass = new StringBuilder[H + 1];
        seen = new StringBuilder[H];
        String s = "0".repeat(W);
        for (int i = H; --i >= 0;) {
            seen[i] = new StringBuilder(s);
        }
        s += '3';
        for (int i = H; --i >= 0;) {
            pass[i] = new StringBuilder(s);
        }
        s = "3".repeat(W + 1);
        pass[H] = new StringBuilder(s);

        if (rc.getType() == UnitType.BABY_RAT) {
            cost_when_born = rc.getCurrentRatCost();
            MapLocation loc = rc.getLocation();
            int x = loc.x, y = loc.y;
            switch (rc.getRoundNum()) {
                case 1:
                    throw new Exception("Cannot spawn on round 1");
                case 2:
                case 3:
                case 8:
                case 9:
                case 10:
                case 11:
                case 12:
                    explore_target = centre;
                    break;
                case 4:
                case 6:
                    if (W > H) {
                        explore_target = new MapLocation(W - 1 - x, y);
                    } else {
                        explore_target = new MapLocation(x, H - 1 - y);
                    }
                    break;
                case 5:
                case 7:
                    if (W > H) {
                        explore_target = new MapLocation(x, H - 1 - y);
                    } else {
                        explore_target = new MapLocation(W - 1 - x, y);
                    }
                    break;
            }
        }

        Unit.born_turn = rc.getRoundNum();
        Symmetry.init();
    }


    void run() throws Exception {
        Rng.init_xss();

        Sensing.sense(false);
        Stats.update();
        Symmetry.update();
        Bfs.compute_pass();

        if (rc.getType() == UnitType.RAT_KING) {
            RatKing.run();
        } else {
            BabyRat.run();
        }
    }

    public void loop() {
        while (true) {
            int round = rc.getRoundNum();
            try {
                run();
            } catch (GameActionException e) {
                System.out.println("GameActionException");
                e.printStackTrace();
                rc.setTimelineMarker("GameActionException", 255, 0, 0);
                rc.resign();
            } catch (Exception e) {
                System.out.println("Exception");
                e.printStackTrace();
                rc.setTimelineMarker("Exception", 255, 0, 0);
                rc.resign();
            } finally {
                debug(rc.getRawCheese());
                if (rc.getRoundNum() != round) {
                    System.out.println("OVERFLOW " + round + " -> " + rc.getRoundNum());
                    rc.setTimelineMarker("OVERFLOW " + rc.getType() + " " + rc.getLocation(), 255, 255, 0);
                    rc.resign();
                }
                rc.setIndicatorString(indicator);
                indicator = "";
                Clock.yield();
            }
        }
    }

    public static void debug(Object... o) {
        indicator += "\n";
        for (Object oi : o) indicator += oi + " ";
    }
}
