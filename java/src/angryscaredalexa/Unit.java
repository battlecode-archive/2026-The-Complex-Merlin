package angryscaredalexa;

import battlecode.common.*;

public class Unit {
    public static RobotController rc;
    public static String indicator = "";
    public static Direction[] directions = Direction.allDirections();
    public static Nav nav = new Bug2();
    public static MapInfo[] map_infos;
    public static RobotInfo[] ally_infos, enemy_infos;
    public static RobotInfo enemy_robotinfo;
    public static MapLocation cheese_target, explore_target, enemy_target, danger, throw_target, wall_target;
    public static int enemy_chase_start_time;
    public static int enemy_pickup_time;
    public static int W, H;
    public static StringBuilder[] pass, seen;
    public static MapLocation home;
    public static int start_time;
    public static StringBuilder cheeses = new StringBuilder();

    public static StringBuilder mines = new StringBuilder(), mines_queue = new StringBuilder();
    public static int[] mines_visit_time = new int[100];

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
                    int hash = (loc.x >>> 1) << 5 | loc.y >>> 1;
                    char c = (char) hash;
                    String val = String.valueOf(c);
                    int idx = mines.indexOf(val);
                    if (idx == -1) {
                        mines_queue.append(c);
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
        enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
    }

    public static void read_array() throws GameActionException {
        while (mines.length() < 60) {
            int hash = rc.readSharedArray(mines.length());
            if (hash == 0) break;
            --hash;
            char c = (char) hash;
            mines.append(c);
            int idx = mines_queue.indexOf(String.valueOf(c));
            if (idx != -1) {
                mines_queue.deleteCharAt(idx);
            }
        }
        indicator += mines.length();
    }

    public static void broadcast_queue() {
        if (mines_queue.isEmpty()) return;

        if (rc.getLocation().distanceSquaredTo(home) <= 16) {
            int msg = 0;
            for (int i = Math.min(3, mines_queue.length()); --i >= 0;) {
                char c = mines_queue.charAt(0);
                mines_queue.deleteCharAt(0);
                ++c;
                msg = msg << 10 | c;
            }
            rc.squeak(msg);
        }
    }

    public static void read_squeaks() throws GameActionException {
        Message[] msgs = rc.readSqueaks(rc.getRoundNum() - 1);
        for (Message msg : msgs) {
            for (int info = msg.getBytes(); info > 0; info >>>= 10) {
                if (mines.length() == 60) return;
                int hash = info & 1023;
                char c = (char) hash;
                --c;
                int idx = mines.indexOf(String.valueOf(c));
                if (idx == -1) {
                    rc.writeSharedArray(mines.length(), hash);
                    mines.append(c);
                }
            }
        }
    }

    void run() throws Exception {
        Rng.init_xss();
        MapLocation loc = rc.getLocation();

        if(enemy_target != null) rc.setIndicatorDot(enemy_target, 255, 0, 0);
        if(throw_target != null) rc.setIndicatorDot(throw_target, 0, 255, 0);

        sense();
        Symmetry.update();
        if (rc.getType() == UnitType.BABY_RAT) {
            read_array();
            broadcast_queue();
        }

        if (rc.isBeingCarried()) {
            return;
        }

        if(rc.getCarrying() != null) {
            if(rc.canThrowRat()) {
                if (rc.getRoundNum() - enemy_pickup_time >= 10
                || !rc.senseMapInfo(rc.getLocation().add(rc.getDirection()).add(rc.getDirection())).isPassable()) {
                    rc.throwRat();
                }
            }
        }

        if (rc.getType() == UnitType.RAT_KING) {
            read_squeaks();

            if ((rc.getCurrentRatCost() <= 10 && rc.canTurn() && rc.getGlobalCheese() >= 300)
                || (rc.getCurrentRatCost() <= 20 && rc.canTurn() && rc.getGlobalCheese() >= 1200)) {
                for (int i = 8; --i >= 0; ) {
                    Direction dir = Direction.allDirections()[i];
                    MapLocation cur = loc.add(dir).add(dir);
                    if (rc.canBuildRat(cur)) {
                        rc.turn(dir.opposite());
                        rc.buildRat(cur);
                        break;
                    }
                }
            }
        } else {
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

                    if (cheese_target != null) break;
                }

                if (cheeses.isEmpty()) break;

                int len = cheeses.length();
                int hash = cheeses.charAt(len - 1);
                cheeses.deleteCharAt(len - 1);
                cheese_target = new MapLocation(hash >> 6, hash & 63);
                start_time = rc.getRoundNum();
            }

            enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
            for(RobotInfo enemy_info : enemy_infos) {
                if(enemy_info.getType() == UnitType.RAT_KING) {
                    enemy_target = enemy_info.getLocation();
                    enemy_robotinfo = enemy_info;
                    enemy_chase_start_time = rc.getRoundNum();
                    break;
                }
                if(enemy_info.getHealth() <= rc.getHealth()) {
                    enemy_target = enemy_info.getLocation();
                    enemy_robotinfo = enemy_info;
                    enemy_chase_start_time = rc.getRoundNum();
                }
                else {
                    danger = enemy_info.getLocation();
                }
            }

            if(danger != null) {
                if(!rc.canSenseRobotAtLocation(danger)) {
                    danger = null;
                }
                else if(rc.senseRobotAtLocation(danger).getTeam() == rc.getTeam()) {
                    danger = null;
                }
                else if(rc.senseRobotAtLocation(danger).getHealth() <= rc.getHealth()) {
                    if(enemy_target == null) enemy_target = danger;
                    danger = null;
                }
            }

            if(enemy_target != null) {
                if (!rc.canSenseRobotAtLocation(enemy_target)) {
                    enemy_target = null;
                }
                else if (rc.senseRobotAtLocation(enemy_target).getTeam() == rc.getTeam()) {
                    enemy_target = null;
                }
                else if(rc.senseRobotAtLocation(enemy_target).getHealth() > rc.getHealth()) {
                    if(danger == null) danger = enemy_target;
                    enemy_target = null;
                }
            }
            if(enemy_target != null) {
                if (rc.senseRobotAtLocation(enemy_target).getType() != UnitType.RAT_KING
                        && rc.getRoundNum() - enemy_chase_start_time > 40) {
                    enemy_target = null;
                }
            }
            if(enemy_target != null) enemy_robotinfo = rc.senseRobotAtLocation(enemy_target);

            if(throw_target != null && rc.getCarrying() == null) {
                MapLocation potential_thrown_guy = throw_target.add(throw_target.directionTo(wall_target));
                RobotInfo temp_robot = null;
                if(rc.canSenseRobotAtLocation(potential_thrown_guy)) {
                    temp_robot = rc.senseRobotAtLocation(potential_thrown_guy);
                }
                if(temp_robot != null && temp_robot.getTeam() != rc.getTeam()) {
                    enemy_target = temp_robot.getLocation();
                }
                else {
                    wall_target = null;
                    throw_target = null;
                }
            }

            int raw_cheese = rc.getRawCheese();
            if(enemy_target != null) {
                if(rc.canCarryRat(enemy_target)) {
                    rc.carryRat(enemy_target);
                    enemy_target = null;
                    enemy_pickup_time = rc.getRoundNum();
                    wall_target = WallFinder.find_wall();
                    if(wall_target != null) {
                        Direction temp_dir = rc.getLocation().directionTo(wall_target);
                        throw_target = wall_target.subtract(temp_dir).subtract(temp_dir);
                    }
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
            else if(throw_target != null) {
                nav.move(throw_target);
            }
            else if(enemy_target != null) {
                UnitType enemy_type = enemy_robotinfo.getType();
                int enemy_cheese = enemy_robotinfo.getRawCheeseAmount();
                nav.move(enemy_target);
                MapLocation traploc = enemy_target.add(rc.getDirection());
                if(enemy_type == UnitType.RAT_KING) {
                    traploc = enemy_target.add(rc.getDirection()).add(rc.getDirection());
                }
                if(rc.canPlaceRatTrap(traploc) && rc.getRawCheese() >= 5) {
                    rc.placeRatTrap(traploc);
                }
                MapLocation atkloc = enemy_target;
                if(enemy_type == UnitType.RAT_KING) {
                    atkloc = enemy_target.subtract(rc.getDirection());
                }
                if(enemy_cheese + rc.getRawCheese() > 40) {
                    if(rc.canAttack(atkloc, 10)) {
                        rc.attack(atkloc, 10);
                    }
                }
                if(rc.canAttack(atkloc, 1)) {
                    rc.attack(atkloc, 1);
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

                    if (explore_target == null) {
                        for (int i = 0; i < mines.length(); i++) {
                            if (rc.getRoundNum() - mines_visit_time[i] >= 15) {
                                int hash = mines.charAt(i);
                                int x = hash >>> 5 << 1;
                                int y = (hash & 31) << 1;
                                explore_target = new MapLocation(x, y);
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
                else if(wall_target != null) {
                    rc.turn(rc.getLocation().directionTo(wall_target));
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
