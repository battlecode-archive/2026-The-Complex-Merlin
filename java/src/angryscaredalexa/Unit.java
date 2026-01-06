package angryscaredalexa;

import battlecode.common.*;

public class Unit {
    public static RobotController rc;
    public static String indicator = "";
    public static Direction[] directions = Direction.allDirections();
    public static Nav nav = new Bug2();
    public static MapInfo[] map_infos;
    public static RobotInfo[] ally_infos, enemy_infos;
    public static MapLocation cheese_target, explore_target, enemy_target, danger;
    public static int enemy_chase_start_time;
    public static int W, H;
    public static StringBuilder[] pass, seen;
    public static MapLocation home;
    public static int start_time;
    public static StringBuilder cheeses = new StringBuilder();

    public static StringBuilder mines = new StringBuilder();
    public static StringBuilder mines_visit_time = new StringBuilder();

    Unit(RobotController rc) throws Exception {
        Unit.rc = rc;
        Rng.seed();
        W = rc.getMapWidth();
        H = rc.getMapHeight();
        explore_target = new MapLocation(W / 2, H / 2);
        pass = new StringBuilder[H];
        seen = new StringBuilder[H];
        String s = "0".repeat(W);
        for (int i = H; --i >= 0;) {
            pass[i] = new StringBuilder(s);
            seen[i] = new StringBuilder(s);
        }
        ally_infos = rc.senseNearbyRobots(20, rc.getTeam());
        for (RobotInfo ally_info : ally_infos) {
            if (ally_info.getType() == UnitType.RAT_KING) {
                home = ally_info.getLocation();
                break;
            }
        }

        if (rc.getType() != UnitType.RAT_KING) {
            if (home == null) {
                home = rc.getLocation();
            }
        }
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
                    char c = (char) (W * loc.y + loc.x);
                    String val = String.valueOf(c);
                    if(mines.indexOf(val) == -1) {
                        mines.append(c);
                        mines_visit_time.append((char) 0);
                    }
                    mines_visit_time.setCharAt(mines.indexOf(val), (char) rc.getRoundNum());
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
        enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
    }

    void run() throws Exception {
        Rng.init_xss();
        MapLocation loc = rc.getLocation();

        sense();
        Symmetry.update();

        if(rc.isBeingCarried()) {
            rc.squeak(1);
            return;
        }

        if(rc.canThrowRat()) {
            rc.throwRat();
        }

        if (rc.getType() == UnitType.RAT_KING) {
            if ((rc.getCurrentRatCost() <= 10 && rc.canTurn() && rc.getGlobalCheese() >= 300)
                || (rc.getCurrentRatCost() <= 20 && rc.canTurn() && rc.getGlobalCheese() >= 1200)) {
                for (int i = 8; --i >= 0; ) {
                    Direction dir = Direction.allDirections()[i];
                    MapLocation cur = loc.add(dir).add(dir);
                    System.out.println(rc.getGlobalCheese());
                    if (rc.canBuildRat(cur)) {
                        rc.turn(dir.opposite());
                        rc.buildRat(cur);
                        break;
                    }
                }
            }
        } else {
            for(RobotInfo enemy_info : enemy_infos) {
                if(enemy_info.getHealth() <= rc.getHealth()) {
                    enemy_target = enemy_info.getLocation();
                    enemy_chase_start_time = rc.getRoundNum();
                }
                else {
                    danger = enemy_info.getLocation();
                }
            }

            for (MapInfo map_info : map_infos) {
                if (map_info.getCheeseAmount() > 0 && map_info.isPassable()) {
                    if (cheeses.length() == 20) break;
                    MapLocation cur = map_info.getMapLocation();
                    char c = (char) (cur.x << 6 | cur.y);
                    if (cheeses.indexOf(String.valueOf(c)) == -1) {
                        cheeses.append(c);
                    }
                }
            }

            if (rc.getRoundNum() - start_time > 40) {
                cheese_target = null;
            }

            while (true) {
                if (cheese_target != null) {
                    if (rc.canSenseLocation(cheese_target)) {
                        if (rc.senseMapInfo(cheese_target).getCheeseAmount() == 0) {
                            cheese_target = null;
                        }
                    }

                    if (rc.getRoundNum() - start_time > 40) {
                        cheese_target = null;
                    }

                    if (cheese_target != null) break;
                }

                if (cheeses.isEmpty()) break;

                int len = cheeses.length();
                int hash = cheeses.charAt(len - 1);
                cheeses.deleteCharAt(len - 1);
                cheese_target = new MapLocation(hash >> 6, hash & 63);
                start_time = rc.getRoundNum();
            }

            if(danger != null) {
                if(!rc.canSenseRobotAtLocation(danger)) {
                    danger = null;
                }
                else if(rc.senseRobotAtLocation(danger).getTeam() == rc.getTeam()) {
                    danger = null;
                }
            }

            if(enemy_target != null) {
                if (!rc.canSenseRobotAtLocation(enemy_target)) {
                    enemy_target = null;
                }
                else if(rc.senseRobotAtLocation(enemy_target).getTeam() == rc.getTeam()) {
                    enemy_target = null;
                }
                if (rc.getRoundNum() - enemy_chase_start_time > 30) {
                    enemy_target = null;
                }
            }

            int raw_cheese = rc.getRawCheese();
            if(enemy_target != null) {
                if(rc.canCarryRat(enemy_target)) {
                    rc.carryRat(enemy_target);
                    enemy_target = null;
                }
            }
            if(danger != null) {
                if(rc.canAttack(danger, 1)) {
                    rc.attack(danger, 1);
                }
                MapLocation tloc = danger.add(danger.directionTo(rc.getLocation()));
                if(rc.canPlaceRatTrap(tloc)) {
                    rc.placeRatTrap(tloc);
                }
                nav.move(rc.getLocation().add(danger.directionTo(rc.getLocation())));
            }
            else if(enemy_target != null) {
                nav.move(enemy_target);
                if(rc.canPlaceRatTrap(enemy_target.add(rc.getDirection()))) {
                    rc.placeRatTrap(enemy_target.add(rc.getDirection()));
                }
                if(rc.canAttack(enemy_target, 1)) {
                    rc.attack(enemy_target, 1);
                }
            }
            else if (raw_cheese >= 50 || (cheese_target == null && raw_cheese >= 15)) {
                nav.move(home);
            } else {
                if (cheese_target != null) {
                    rc.setIndicatorLine(loc, cheese_target, 255, 255, 0);
                    nav.move(cheese_target);
                } else {
                    if (explore_target != null) {
                        if (loc.distanceSquaredTo(explore_target) <= 2) {
                            explore_target = null;
                        }
                    }

                    if(explore_target == null) {
                        for(int i = 0; i < mines.length(); i++) {
                            if(rc.getRoundNum() - (int)mines_visit_time.charAt(i) >= 15) {
                                explore_target = new MapLocation(mines.charAt(i) % W, mines.charAt(i) / W);
                                break;
                            }
                        }
                    }

                    if (explore_target == null) {
                        explore_target = new MapLocation(Rng.xss() % W, Rng.xss() % H);
                    }

                    nav.move(explore_target);
                    rc.setIndicatorLine(loc, explore_target, 255, 0, 0 );
                }
            }

            if (rc.canTurn()) {
                if(danger != null) {
                    rc.turn(rc.getLocation().directionTo(danger));
                }
                else if(enemy_target != null) {
                    rc.turn(rc.getLocation().directionTo(enemy_target));
                }
                else {
                    rc.turn(rc.getDirection().rotateLeft().rotateLeft());
                }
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
