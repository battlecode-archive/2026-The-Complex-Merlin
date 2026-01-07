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
//        for (int i = mines.length(); --i >= 0;) {
//            int hash = mines.charAt(i);
//            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
//            rc.setIndicatorLine(rc.getLocation(), new MapLocation(x, y), 200, 200, 0);
//        }

        int hash = rc.readSharedArray(62);
        int x = hash >>> 5 << 1, y = (hash & 31) << 1;
        home = new MapLocation(x, y);
//        rc.setIndicatorLine(rc.getLocation(), home, 0, 255, 0);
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

        sense();
        Symmetry.update();
        if (rc.getType() == UnitType.BABY_RAT) {
            update_home();
            read_array();
            broadcast_queue();
        }

        if (rc.isBeingCarried()) {
            return;
        }

        if (rc.getType() == UnitType.RAT_KING) {
            read_squeaks();

            if (cat_infos.length > 0) {
                RobotInfo cat_info = cat_infos[0];
                cat_loc = cat_info.getLocation();
                adrenaline = 8;
                if(rc.canTurn()) {
                    rc.turn(rc.getLocation().directionTo(cat_loc));
                }
                AttackCat.cat_loc = cat_info.getLocation();
                AttackCat.adrenaline = 8;
            }
            MapLocation cat_loc = AttackCat.cat_loc;

            if (--AttackCat.adrenaline >= 0) {
                int x = cat_loc.x, y = cat_loc.y;
                ++x;
                ++y;
                int hash = (x >>> 1 << 5) | (y >>> 1);
                rc.writeSharedArray(63, hash);
                Spawning.defence_spawn(cat_loc);
                Direction dir = loc.directionTo(cat_loc).opposite();
                if (rc.canMove(dir)) {
                    rc.move(dir);
                } else if (rc.canMove(dir.rotateLeft())) {
                    rc.move(dir.rotateLeft());
                } else if (rc.canMove(dir.rotateRight())) {
                    rc.move(dir.rotateRight());
                }

                loc = rc.getLocation();
                x = loc.x >>> 1;
                y = loc.y >>> 1;
                hash = x << 5 | y;
                rc.writeSharedArray(62, hash);
            } else {
                rc.writeSharedArray(63, 0);
                Spawning.econ_spawn();
            }
        } else {
            Bfs.compute_pass();
            Bfs.calculate_reach();

            if (!rc.isCooperation() && AttackCat.check()) {
                AttackCat.attack_cat();
                return;
            }

            if (rc.canThrowRat() && rc.getCarrying().getTeam() != rc.getTeam()) {
                rc.throwRat();
            }

            pick_or_give_cheese();

            enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
            for (RobotInfo enemy_info : enemy_infos) {
                if (enemy_info.getType() == UnitType.RAT_KING) {
                    enemy_target = enemy_info.getLocation();
                    enemy_robotinfo = enemy_info;
                    enemy_chase_start_time = rc.getRoundNum();
                    break;
                }
                if (enemy_info.getHealth() <= rc.getHealth()) {
                    enemy_target = enemy_info.getLocation();
                    enemy_robotinfo = enemy_info;
                    enemy_chase_start_time = rc.getRoundNum();
                }
                else {
                    danger = enemy_info.getLocation();
                }
            }

            for (int i = cheeses.length(); --i >= 0;) {
                int hash = cheeses.charAt(i);
                int x = hash >>> 6, y = hash & 63;
                MapLocation cur = new MapLocation(x, y);
                if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                    cheeses.deleteCharAt(i);
                }
            }

            for (MapInfo map_info : map_infos) {
                if (map_info.getCheeseAmount() > 0 && map_info.isPassable()) {
                    MapLocation cur = map_info.getMapLocation();
                    char c = (char) (cur.x << 6 | cur.y);
                    if (cheeses.indexOf(String.valueOf(c)) == -1) {
                        cheeses.append(c);
                    }
                }
            }

            if (cheeses.length() > 20) {
                cheeses.delete(0, cheeses.length() - 20);
            }

            enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
            if(!rc.isCooperation()) {
                for (RobotInfo enemy_info : enemy_infos) {
                    if (enemy_info.getType() == UnitType.RAT_KING) {
                        enemy_target = enemy_info.getLocation();
                        enemy_robotinfo = enemy_info;
                        enemy_chase_start_time = rc.getRoundNum();
                        break;
                    }
                    if (enemy_info.getHealth() <= rc.getHealth()) {
                        enemy_target = enemy_info.getLocation();
                        enemy_robotinfo = enemy_info;
                        enemy_chase_start_time = rc.getRoundNum();
                    }
                    else {
                        danger = enemy_info.getLocation();
                    }
                }
            }

            if (danger != null) {
                if (!rc.canSenseRobotAtLocation(danger)) {
                    danger = null;
                }
                else if (rc.senseRobotAtLocation(danger).getTeam() == rc.getTeam()) {
                    danger = null;
                }
            }

            if (enemy_target != null) {
                if (!rc.canSenseRobotAtLocation(enemy_target)) {
                    enemy_target = null;
                } else if (rc.senseRobotAtLocation(enemy_target).getTeam() == rc.getTeam()) {
                    enemy_target = null;
                }
            }
            if (enemy_target != null) {
                if (rc.senseRobotAtLocation(enemy_target).getType() != UnitType.RAT_KING
                        && rc.getRoundNum() - enemy_chase_start_time > 30) {
                    enemy_target = null;
                }
            }
            if (enemy_target != null) enemy_robotinfo = rc.senseRobotAtLocation(enemy_target);

            if(rc.isCooperation()) {
                enemy_target = null;
                danger = null;
            }

            int raw_cheese = rc.getRawCheese();
            if (enemy_target != null) {
                if (rc.canCarryRat(enemy_target)) {
                    rc.carryRat(enemy_target);
                    enemy_target = null;
                    enemy_pickup_time = rc.getRoundNum();
                }
            }

            cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
            RobotInfo cat_info = null;
            if(cat_infos.length > 0) cat_info = cat_infos[0];

            if(!(!rc.isCooperation() && AttackCat.check()) && cat_info != null) {
                MapLocation cat_location = cat_info.getLocation();
                if(rc.getRoundNum() - born_turn <= 25) {
                    Direction dirL = (new MapLocation(home.x << 1, home.y << 1)).directionTo(new MapLocation(cat_location.x << 1 | 1, cat_location.y << 1 | 1));
                    Direction dirR = dirL;
                    for (int i = 0; i < 4; i++) {
                        MapLocation temp_loc = home.add(dirL).add(dirL);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        temp_loc = home.add(dirR).add(dirR);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        dirL = dirL.rotateLeft();
                        dirR = dirR.rotateRight();
                    }
                    dirL = (new MapLocation(cat_location.x << 1, cat_location.y << 1)).directionTo(new MapLocation(home.x << 1 | 1, home.y << 1 | 1));
                    dirR = dirL;
                    for (int i = 0; i < 3; i++) {
                        MapLocation temp_loc = cat_location.add(dirL);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        temp_loc = cat_location.add(dirR);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        dirL = dirL.rotateLeft();
                        dirR = dirR.rotateRight();
                    }
                    dirL = (new MapLocation(cat_location.x << 1, cat_location.y << 1)).directionTo(new MapLocation(home.x << 1 | 1, home.y << 1 | 1));
                    dirR = dirL;
                    for (int i = 0; i < 3; i++) {
                        MapLocation temp_loc = cat_location.add(dirL).add(dirL);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        temp_loc = cat_location.add(dirR).add(dirR);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        dirL = dirL.rotateLeft();
                        dirR = dirR.rotateRight();
                    }
                }
                boolean seen_by_cat = false;
                Direction cat_to_me = cat_location.directionTo(rc.getLocation());
                if(cat_to_me == cat_info.getDirection()) seen_by_cat = true;
                if(cat_to_me == cat_info.getDirection().rotateLeft()) seen_by_cat = true;
                if(cat_to_me == cat_info.getDirection().rotateLeft().rotateLeft()) seen_by_cat = true;
                if(cat_to_me == cat_info.getDirection().rotateRight()) seen_by_cat = true;
                if(cat_to_me == cat_info.getDirection().rotateRight().rotateRight()) seen_by_cat = true;
                if(seen_by_cat) {
                    nav.move(rc.getLocation().subtract(rc.getLocation().directionTo(home)));

                    Direction dirL = cat_to_me;
                    Direction dirR = cat_to_me;
                    for (int i = 0; i < 4; i++) {
                        MapLocation temp_loc = cat_location.add(dirL);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        temp_loc = cat_location.add(dirR);
                        if (rc.canPlaceCatTrap(temp_loc)) {
                            rc.placeCatTrap(temp_loc);
                            break;
                        }
                        dirL = dirL.rotateLeft();
                        dirR = dirR.rotateRight();
                    }
                }
                else {
                    nav.move(cat_location.subtract(cat_info.getDirection()));
                }
                if (rc.getRawCheese() >= 55 && rc.canAttack(cat_location, 55)) {
                    rc.attack(cat_location, 55);
                }
                if (rc.getRawCheese() >= 21 && rc.canAttack(cat_location, 21)) {
                    rc.attack(cat_location, 21);
                }
                if (rc.getRawCheese() >= 8 && rc.canAttack(cat_location, 8)) {
                    rc.attack(cat_location, 8);
                }
                if (rc.getRawCheese() >= 3 && rc.canAttack(cat_location, 3)) {
                    rc.attack(cat_location, 3);
                }
            }
            else if (danger != null) {
                if (rc.getAllCheese() >= 200 && rc.getRawCheese() >= 45 && rc.canAttack(danger, 55)) {
                    rc.attack(danger, 55);
                }
                if (rc.getAllCheese() >= 100 && rc.getRawCheese() >= 18 && rc.canAttack(danger, 21)) {
                    rc.attack(danger, 21);
                }
                if (rc.getAllCheese() >= 50 && rc.getRawCheese() >= 8 && rc.canAttack(danger, 8)) {
                    rc.attack(danger, 8);
                }
                if (rc.getAllCheese() >= 10 && rc.canAttack(danger, 3)) {
                    rc.attack(danger, 3);
                }
                if(rc.canAttack(enemy_target)) {
                    rc.attack(enemy_target);
                }
                Direction dirL = danger.directionTo(rc.getLocation());
                Direction dirR = danger.directionTo(rc.getLocation());
                for (int i = 0; i < 4; i++) {
                    MapLocation temp_loc = danger.add(dirL);
                    if (rc.canPlaceRatTrap(temp_loc)) {
                        rc.placeRatTrap(temp_loc);
                        break;
                    }
                    temp_loc = danger.add(dirR);
                    if (rc.canPlaceRatTrap(temp_loc)) {
                        rc.placeRatTrap(temp_loc);
                        break;
                    }
                    dirL = dirL.rotateLeft();
                    dirR = dirR.rotateRight();
                }
                nav.move(rc.getLocation().add(danger.directionTo(rc.getLocation())));
                explore_last_gain = rc.getRoundNum();
            }
            else if (enemy_target != null) {
                nav.move(enemy_target);
                Direction dirL = rc.getLocation().directionTo(enemy_target);
                Direction dirR = rc.getLocation().directionTo(enemy_target);
                for (int i = 0; i < 4; i++) {
                    MapLocation temp_loc = enemy_target.add(dirL);
                    if (rc.canPlaceRatTrap(temp_loc)) {
                        rc.placeRatTrap(temp_loc);
                        break;
                    }
                    temp_loc = enemy_target.add(dirR);
                    if (rc.canPlaceRatTrap(temp_loc)) {
                        rc.placeRatTrap(temp_loc);
                        break;
                    }
                    dirL = dirL.rotateLeft();
                    dirR = dirR.rotateRight();
                }
                if (rc.canSenseRobotAtLocation(enemy_target) &&
                        rc.senseRobotAtLocation(enemy_target).getRawCheeseAmount() >= 70) {
                    if (rc.getAllCheese() >= 200 && rc.canAttack(enemy_target, 55)) {
                        rc.attack(enemy_target, 55);
                    }
                }
                if (rc.canSenseRobotAtLocation(enemy_target) &&
                        rc.senseRobotAtLocation(enemy_target).getRawCheeseAmount() >= 30) {
                    if (rc.getAllCheese() >= 100 && rc.canAttack(enemy_target, 21)) {
                        rc.attack(enemy_target, 21);
                    }
                }
                if (rc.canSenseRobotAtLocation(enemy_target) &&
                    rc.senseRobotAtLocation(enemy_target).getRawCheeseAmount() >= 15) {
                    if (rc.getAllCheese() >= 50 && rc.getAllCheese() >= 8 && rc.canAttack(enemy_target, 8)) {
                        rc.attack(enemy_target, 8);
                    }
                }
                if (rc.getAllCheese() >= 10 && rc.canAttack(enemy_target, 3) && rc.getAllCheese() >= 3) {
                    rc.attack(enemy_target, 3);
                }
                if(rc.canAttack(enemy_target)) {
                    rc.attack(enemy_target);
                }
                explore_last_gain = rc.getRoundNum();
            }
            else if (raw_cheese >= Math.max(5, (50 + (W + H - 60) / 3 + ((int)Math.sqrt(rc.getLocation().distanceSquaredTo(home))) / 2
                - Math.max(0, (int)(Math.sqrt(300 - rc.getGlobalCheese())) * 5)))
                    || (cheese_target == null && raw_cheese >= 20)) {
                nav.move(home);
                explore_last_gain = rc.getRoundNum();
            } else {
                if (rc.getRoundNum() - start_time > 40) {
                    cheese_target = null;
                }

                for (int i = cheeses.length(); --i >= 0;) {
                    if (cheese_target != null) {
                        if (rc.canSenseLocation(cheese_target)) {
                            if (rc.senseMapInfo(cheese_target).getCheeseAmount() == 0) {
                                cheese_target = null;
                            }
                        }

                        if (cheese_target != null) break;
                    }

                    int hash = cheeses.charAt(i);

                    cheese_target = new MapLocation(hash >> 6, hash & 63);
                    if (cheese_target.distanceSquaredTo(loc) > 50) {
                        cheese_target = null;
                        cheeses.deleteCharAt(i);
                    } else {
                        start_time = rc.getRoundNum();
                    }
                }

                if (rc.isMovementReady()) {
                    long[] mask = Bfs.compute_adj_mask(cheeses);
                    if (Bfs.move(mask[0], mask[1])) {
                        // Yay
                    } else if (cheese_target != null) {
                        rc.setIndicatorLine(loc, cheese_target, 255, 255, 0);
                        nav.move(cheese_target);
                    } else {
                        if (explore_target != null) {
                            if (loc.distanceSquaredTo(explore_target) <= 2) {
                                explore_target = null;
                            }
                        }

                        if (explore_target == null && cost_when_born <= 10 * mines.length() / 4) {
                            int cnt = 0;
                            for (int i = 0; i < mines.length(); i++) {
                                if (rc.getRoundNum() - mines_visit_time[i] >= 30) {
                                    cnt++;
                                }
                            }
                            if(cnt > 0) {
                                int num = (Rng.lcg() % cnt) + 1;
                                for (int i = 0; i < mines.length(); i++) {
                                    if (rc.getRoundNum() - mines_visit_time[i] >= 30) {
                                        num--;
                                    }
                                    if (num == 0) {
                                        int hash = mines.charAt(i);
                                        int x = hash >>> 5 << 1;
                                        int y = (hash & 31) << 1;
                                        explore_target = new MapLocation(x, y);
                                        bestdist = rc.getLocation().distanceSquaredTo(explore_target);
                                        explore_last_gain = rc.getRoundNum();
                                        break;
                                    }
                                }
                            }
                        }

                        if (explore_target == null) {
                            explore_target = new MapLocation(Rng.xss() % W, Rng.xss() % H);
                            bestdist = rc.getLocation().distanceSquaredTo(explore_target);
                            explore_last_gain = rc.getRoundNum();
                        }

                        nav.move(explore_target);
                        rc.setIndicatorLine(loc, explore_target, 255, 0, 0);
                        if (rc.getLocation().distanceSquaredTo(explore_target) < bestdist) {
                            bestdist = rc.getLocation().distanceSquaredTo(explore_target);
                            explore_last_gain = rc.getRoundNum();
                        } else if (rc.getRoundNum() - explore_last_gain > 80) {
                            explore_target = null;
                        }
                    }
                }
            }

            if (rc.canTurn()) {
                if (danger != null) {
                    rc.turn(rc.getLocation().directionTo(danger));
                }
                else if (enemy_target != null) {
                    rc.turn(rc.getLocation().directionTo(enemy_target));
                }
                else {
                    rc.turn(rc.getDirection().rotateLeft().rotateLeft());
                }
            }

            pick_or_give_cheese();
        }
    }

    public void update_home() {
        for (int i = ally_infos.length; --i >= 0;) {
            RobotInfo ally_info = ally_infos[i];
            if (ally_info.getType() == UnitType.RAT_KING) {
                home = ally_info.getLocation();
                break;
            }
        }
    }

    public void pick_or_give_cheese() throws GameActionException {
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
