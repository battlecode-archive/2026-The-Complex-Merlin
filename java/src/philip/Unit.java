package philip;

import battlecode.common.*;

public class Unit {
    public static RobotController rc;
    public static String indicator = "";
    public static Direction[] directions = Direction.allDirections();
    public static Nav nav = new GreedyNav();
    public static MapInfo[] map_infos;
    public static MapLocation cheese_target;

    Unit(RobotController rc) {
        Unit.rc = rc;
        Rng.seed();
    }

    void sense() {
        map_infos = rc.senseNearbyMapInfos();
    }

    void run() throws Exception {
        Rng.init_xss();
        MapLocation loc = rc.getLocation();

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
            }
        }

        int score = 0;
        Direction best = null;
        if (rc.canTurn()) {
            for (int i = 8; --i >= 0; ) {
                Direction dir = directions[i];
                int cur = Rng.xss();
                if (cur >= score) {
                    score = cur;
                    best = dir;
                }
            }
            rc.turn(best);
            score = 0;
            best = null;
        }

        for (int i = 8; --i >= 0; ) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                int cur = Rng.xss();
                if (cur >= score) {
                    score = cur;
                    best = dir;
                }
            }
        }

        if (best != null) {
            rc.move(best);
        }

        for (int i = 8; --i >= 0;) {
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
