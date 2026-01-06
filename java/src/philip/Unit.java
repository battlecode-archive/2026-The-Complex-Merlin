package philip;

import battlecode.common.*;

public class Unit {
    public static RobotController rc;
    public static String indicator = "";
    public static Direction[] directions = Direction.allDirections();
    public static Nav nav = new Bug0();
    public static MapInfo[] map_infos;
    public static MapLocation cheese_target, explore_target;
    public static int W, H;
    public static StringBuilder[] pass;
    public static MapLocation home;

    Unit(RobotController rc) {
        Unit.rc = rc;
        Rng.seed();
        W = rc.getMapWidth();
        H = rc.getMapHeight();
        pass = new StringBuilder[H];
        String s = "0".repeat(W);
        for (int i = H; --i >= 0;) {
            pass[i] = new StringBuilder(s);
        }
    }

    void sense() {
        map_infos = rc.senseNearbyMapInfos();
        StringBuilder[] pass = Unit.pass;
        for (int i = map_infos.length; --i >= 0;) {
            MapInfo map_info = map_infos[i];
            MapLocation loc = map_info.getMapLocation();
            int x = loc.x, y = loc.y;
            if (map_info.isPassable()) {
                pass[y].setCharAt(x, '1');
            } else {
                pass[y].setCharAt(x, '0');
            }
        }
    }

    void run() throws Exception {
        Rng.init_xss();
        MapLocation loc = rc.getLocation();

        sense();

        if (rc.getType() == UnitType.RAT_KING) {
            if (rc.getCurrentRatCost() <= 30) {
                for (int i = 8; --i >= 0; ) {
                    Direction dir = Direction.allDirections()[i];
                    MapLocation cur = loc.add(dir).add(dir);
                    if (rc.canBuildRobot(cur)) {
                        rc.buildRobot(cur);
                    }
                }
            }
        } else {
            if (cheese_target != null) {
                if (rc.canSenseLocation(cheese_target)) {
                    if (rc.senseMapInfo(cheese_target).getCheeseAmount() == 0) {
                        cheese_target = null;
                    }
                }
            }

            if (cheese_target == null) {
                for (MapInfo map_info : map_infos) {
                    if (map_info.getCheeseAmount() > 0) {
                        cheese_target = map_info.getMapLocation();
                        break;
                    }
                }
            }

            if (cheese_target != null) {
                nav.move(cheese_target);
            } else {
                if (explore_target != null) {
                    if (loc.distanceSquaredTo(explore_target) <= 2) {
                        explore_target = null;
                    }
                }

                if (explore_target == null) {
                    explore_target = new MapLocation(Rng.xss() % W, Rng.xss() % H);
                }

                nav.move(explore_target);
            }

            pick_or_give_cheese();
        }
    }

    public void pick_or_give_cheese() throws GameActionException {
        MapLocation loc = rc.getLocation();
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            } else {
                int raw_cheese = rc.getRawCheese();
                if (rc.canTransferCheese(cur, raw_cheese)) {
                    rc.transferCheese(cur, raw_cheese);
                }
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
}
