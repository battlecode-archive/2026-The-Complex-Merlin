package lactosetolerantalexa;

import battlecode.common.*;

public class Unit {
    public static RobotController rc;
    public static String indicator = "";
    public static Direction[] directions = Direction.allDirections();
    public static Nav nav = new Bug2();
    public static MapInfo[] map_infos;
    public static RobotInfo[] ally_infos, enemy_infos, cat_infos;
    public static RobotInfo enemy_robotinfo;
    public static MapLocation centre, cheese_target, explore_target, enemy_target, danger;
    public static int enemy_chase_start_time;
    public static int enemy_pickup_time;
    public static int W, H;
    public static StringBuilder[] pass, seen;
    public static MapLocation home;
    public static int start_time;
    public static StringBuilder cheeses = new StringBuilder();

    public static StringBuilder mines = new StringBuilder(), mines_queue = new StringBuilder();
    public static int[] mines_visit_time = new int[100];

    public static int cost_when_born;
    public static int born_turn;

    public static int bestdist;
    public static int explore_last_gain;

    Unit(RobotController rc) throws Exception {
        Unit.rc = rc;
        Rng.seed();
        W = rc.getMapWidth();
        H = rc.getMapHeight();
        centre = new MapLocation(W / 2, H / 2);
        pass = new StringBuilder[H];
        seen = new StringBuilder[H];
        String s = "0".repeat(W);
        for (int i = H; --i >= 0;) {
            pass[i] = new StringBuilder(s);
            seen[i] = new StringBuilder(s);
        }

        if (rc.getType() == UnitType.RAT_KING) {
            MapLocation loc = rc.getLocation();
            int x = loc.x >> 1, y = loc.y >> 1;
            int hash = x << 5 | y;
            rc.writeSharedArray(62, hash);
        }

        cost_when_born = rc.getCurrentRatCost();
        born_turn = rc.getRoundNum();
        if (cost_when_born <= 10) explore_target = new MapLocation(W / 2, H / 2);
        else explore_target = new MapLocation(Rng.xss() % W, Rng.xss() % H);
        bestdist = rc.getLocation().distanceSquaredTo(explore_target);
        explore_last_gain = rc.getRoundNum();
    }

    public static void sense() throws GameActionException {
        map_infos = rc.senseNearbyMapInfos();
        StringBuilder[] pass = Unit.pass, seen = Unit.seen;
        for (int i = map_infos.length; --i >= 0;) {
            MapInfo map_info = map_infos[i];
            MapLocation loc = map_info.getMapLocation();
            int x = loc.x, y = loc.y;
            if (map_info.isPassable()) {
                if (map_info.hasCheeseMine()) {
                    int hash = (loc.x >>> 1) << 5 | loc.y >>> 1;
                    char c = (char) hash;
                    String val = String.valueOf(c);
                    int idx = mines.indexOf(val);
                    if (idx == -1) {
                        idx = mines_queue.indexOf(val);
                        if (idx == -1) {
                            mines_queue.append(c);

                            if (Symmetry.rot) {
                                explore_target = new MapLocation(W - 1 - x, H - 1 - y);
                            } else if (Symmetry.hor) {
                                explore_target = new MapLocation(W - 1 - x, H);
                            } else if (Symmetry.ver) {
                                explore_target = new MapLocation(W, H - 1 - y);
                            }
                        }
                    } else {
                        mines_visit_time[idx] = rc.getRoundNum();
                    }
                } else {
                    pass[y].setCharAt(x, '1');
                }
            } else if (map_info.isDirt()) {
                pass[y].setCharAt(x, '2');
            } else {
                pass[y].setCharAt(x, '3');
            }
            seen[y].setCharAt(x, '1');
        }
        ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
    }

    void run() throws Exception {
        Rng.init_xss();

        sense();
        Symmetry.update();

        if (rc.getType() == UnitType.RAT_KING) {
            RatKing.run();
        } else {
            BabyRat.run();
        }
    }

    public static void update_home() {
        for (int i = ally_infos.length; --i >= 0;) {
            RobotInfo ally_info = ally_infos[i];
            if (ally_info.getType() == UnitType.RAT_KING) {
                home = ally_info.getLocation();
                break;
            }
        }
    }

    public static void pick_or_give_cheese() throws GameActionException {
        int raw_cheese = rc.getRawCheese();
        if (rc.canTransferCheese(home, raw_cheese)) {
            rc.transferCheese(home, raw_cheese);
        }

        MapLocation loc = rc.getLocation();
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
            if(rc.canRemoveCatTrap(cur) && (rc.getRoundNum() - born_turn) > 50) {
                rc.removeCatTrap(cur);
            }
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

    public static void debug(Object o) {
        indicator += "\n" + o;
    }
}
