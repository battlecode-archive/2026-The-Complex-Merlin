package lactosetolerantalexa;

import battlecode.common.*;

import java.awt.*;

public class AttackCat {
    public static MapLocation[] cat_loc = new MapLocation[5];
    public static Direction[] cat_dir = new Direction[5];
    public static int[] cat_id = new int[5];
    public static int[] last_time_seen = new int[5];
    public static int num_cats = 0;

    public static MapLocation closest_cat_loc = null;
    public static Direction closest_cat_dir = null;
    public static int fear = 0;

//    public static void squeak_cat_info() throws Exception {
////        if (!SqueakManager.can_squeak) return;
//        var rc = Unit.rc;
//
//        MapLocation cloc = null;
//        Direction dir = null;
//        int cid = 0;
//        int lastseen = 0;
//        int closestdist = 10000;
//        for(int i = 0; i < 5; i++) {
//            MapLocation tloc = cat_loc[i];
//            if(tloc == null) continue;
//            Direction tdir = cat_dir[i];
//            if(tdir == null) continue;
//            int dist = rc.getLocation().distanceSquaredTo(tloc);
//            if(dist < closestdist) {
//                closestdist = dist;
//                cloc = tloc;
//                dir = tdir;
//                cid = cat_id[i];
//                lastseen = last_time_seen[i];
//            }
//        }
//        if(cloc == null) return;
//
//        int msg = 1;
//        msg |= dir.ordinal() << 2;
//        msg |= (cloc.y * 60 + cloc.x) << 5;
//        msg |= cid << 17;
//        msg |= Math.max(0, rc.getRoundNum() - lastseen - 1) << 29;
//        rc.squeak(msg);
//    }
//
//    public static void read_squeaks() throws Exception {
//        var msgs = SqueakManager.msgs;
//        int freeix = 0;
//        for (int i = SqueakManager.seen.length(); --i >= 0;) {
//            while (freeix < 5 && cat_loc[freeix] != null) freeix++;
//            if (freeix >= 5) break;
//            var msg = msgs[i];
//            int content = msg.getBytes();
//            if(content == 1) continue;
//            if ((content & 3) == 1) {
//                int ord = content >> 2 & 7;
//                int lochash = content >> 5 & 4095;
//                int id = content >> 17 & 4095;
//                int seenrounds = content >> 29 & 7;
//                int lastseen = msg.getRound() - (seenrounds + 1);
//                if(Unit.rc.getRoundNum() - lastseen > 8) continue;
//                Direction dir = Unit.directions[ord];
//                MapLocation cloc = new MapLocation(lochash % 60, lochash / 60);
//
//                boolean seen = false;
//                for(int j = 0; j < 5; j++) {
//                    if(cat_id[j] == id) seen = true;
//                }
//                if(seen) continue;
//
//                cat_loc[freeix] = cloc;
//                cat_dir[freeix] = dir;
//                last_time_seen[freeix] = lastseen;
//                cat_id[freeix] = id;
//            }
//        }
//    }

    public static void detect_cats() throws Exception {
        RobotController rc = Unit.rc;
        RobotInfo[] cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        int cur_turn = rc.getRoundNum();

        for(int i = 4; --i >= 0; ) {
            if(cur_turn - last_time_seen[i] > 8) {
                cat_loc[i] = null;
                cat_dir[i] = null;
                cat_id[i] = -1;
            }
            MapLocation cloc = cat_loc[i];
            if(cloc != null && rc.canSenseLocation(cloc)) {
                RobotInfo rinfo = rc.senseRobotAtLocation(cloc);
                if(rinfo == null || rinfo.getType() != UnitType.CAT) {
                    cat_loc[i] = null;
                    cat_dir[i] = null;
                    cat_id[i] = -1;
                }
            }
        }

        int freeix = 0;
        for(RobotInfo cat : cat_infos) {
            MapLocation cur = cat.getLocation();
            Direction dir = cat.getDirection();
            if(rc.getType() == UnitType.BABY_RAT &&
                cur.isWithinDistanceSquared(Unit.closest_king, 25)) continue;
            // king should put in global array if he wants us to deal with this cat
            int id = cat.getID();
            int idx = -1;
            for(int i = 0; i < 5; i++) {
                if(id == cat_id[i]) {
                    idx = i;
                }
            }
            switch (idx) {
                default:
                    cat_loc[idx] = cur;
                    cat_dir[idx] = dir;
                    last_time_seen[idx] = cur_turn;
                    break;
                case -1:
                    while(freeix < 5 && cat_loc[freeix] != null) freeix++;
                    if(freeix >= 5) break;
                    cat_loc[freeix] = cur;
                    cat_dir[freeix] = dir;
                    cat_id[freeix] = id;
                    last_time_seen[freeix] = cur_turn;
            }
        }

        int hash = rc.readSharedArray(62) - 1;
        ummm:
        {
            if (hash >= 0) {
                int x = hash >>> 5 << 1, y = (hash & 31) << 1;
                MapLocation temp = new MapLocation(x, y);
                if (rc.getLocation().distanceSquaredTo(temp) <= 50) {
                    freeix = 0;
                    while (freeix < 5 && cat_loc[freeix] != null) freeix++;
                    if (freeix >= 5) break ummm;
                    cat_loc[freeix] = temp;
                    System.out.println("heard cat at " + temp);
                    cat_dir[freeix] = null;
                    cat_id[freeix] = 0;
                    last_time_seen[freeix] = cur_turn;
                }
            }
        }

        for(int i = 4; --i >= 0; ) {
            if(cat_loc[i] != null) {
                Unit.debug("loc: " + cat_loc[i]);
                Unit.debug("dir: " + cat_dir[i]);
                Unit.debug("id: " + cat_id[i]);
                Unit.debug("last seen: " + last_time_seen[i]);
            }
        }

        num_cats = 0;
        for(int i = 4; --i >= 0; ) {
            if(cat_loc[i] != null) {
                num_cats++;
            }
        }
        fear++;
        if(num_cats == 0) fear = 0;
    }

    public static boolean king_cat_strat(MapLocation closest_enemy) throws GameActionException {
        if(num_cats == 0) return false;

        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        if(fear > 15 && rc.getHealth() < 350) {
            Unit.i_will_die_for_the_greater_good = true;
            MoreKings.try_make_new_king();
            return true;
        }

        distancetoclosestcat(loc);
        MapLocation closest_cat_loc = AttackCat.closest_cat_loc;

        if(Unit.ally_infos.length < 4) {
            if (rc.getRoundNum() < 100 || rc.getGlobalCheese() < 200) Communications.write_loc(closest_cat_loc.add(Direction.NORTHEAST), 62);
            else if (Unit.enemy_infos.length > 0) Spawning.enemy_defence_spawn(closest_enemy);
            else Spawning.cat_defence_spawn(closest_cat_loc);
        }

        if(rc.getGlobalCheese() > 100) {
            int mydist = loc.distanceSquaredTo(closest_cat_loc);
            MapInfo[] map_infos = rc.senseNearbyMapInfos();
            for (MapInfo map_info : map_infos) {
                MapLocation tloc = map_info.getMapLocation();
                if(tloc.distanceSquaredTo(closest_cat_loc) < mydist) continue;
                if (map_info.isDirt() && tloc.isWithinDistanceSquared(loc, 8)) {
                    if(rc.canRemoveDirt(tloc)) {
                        rc.removeDirt(tloc);
                        break;
                    }
                }
            }
        }

        Direction best = null;
        int bestscore = 0;
        for (int i = 8; --i >= 0; ) {
            Direction dir = Unit.directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir);
                if (rc.onTheMap(cur.add(dir).add(dir))) {
                    int score = 0;
                    for(RobotInfo enemy_info : Unit.enemy_infos) {
                        score += enemy_info.getLocation().distanceSquaredTo(loc);
                    }
                    score += 10 * distancetoclosestcat(cur);
                    if(score > bestscore) {
                        bestscore = score;
                        best = dir;
                    }
                }
            }
        }
        if (best != null) {
            Movement.move(best);
            return true;
        }
        return false;
    }

    public static boolean cat_strat() throws Exception {
        if(num_cats == 0) return false;

        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        MapLocation closest_king = Unit.closest_king;

        MapLocation closest_cat_to_king_loc = null;
        Direction closest_cat_to_king_dir = null;
        int dist_cat_king = 10000;
        for(int i = 0; i < 5; i++) {
            MapLocation cloc = cat_loc[i];
            if(cloc == null) continue;
            int dist = cloc.distanceSquaredTo(closest_king);
            if(dist < dist_cat_king) {
                dist_cat_king = dist;
                closest_cat_to_king_loc = cloc;
                closest_cat_to_king_dir = cat_dir[i];
            }
        }
        int dist_me_cat = distancetoclosestcat(loc);

        MapLocation ifsqueak = closest_cat_to_king_loc.add(closest_cat_to_king_loc.directionTo(loc));
        MapLocation ifnot = (closest_cat_to_king_dir == null ? closest_cat_to_king_loc 
            : closest_cat_to_king_loc.add(closest_cat_to_king_dir));
        if(ifsqueak.distanceSquaredTo(closest_king) > ifnot.distanceSquaredTo(closest_king)
                && dist_me_cat <= 18 && dist_cat_king <= 40) {
            rc.squeak(1);
        }
        else if(!cat_can_see(loc) && closest_cat_dir != null && rc.getGlobalCheese() > 2000 && dist_me_cat <= 30) {
            if(dist_me_cat <= 14) {
                Direction best = null;
                int bestscore = -100000;
                Direction[] directions = Unit.directions;
                for (int i = 9; --i >= 0; ) {
                    Direction dir = directions[i];
                    if (rc.canMove(dir)) {
                        MapLocation cur = loc.add(dir);

                        int dist_cat = Math.max(Math.max(cur.distanceSquaredTo(closest_cat_loc),
                                    cur.distanceSquaredTo(closest_cat_loc.add(Direction.NORTH))),
                            Math.max(cur.distanceSquaredTo(closest_cat_loc.add(Direction.EAST)),
                                    cur.distanceSquaredTo(closest_cat_loc.add(Direction.NORTHEAST))));

                        int score = -1 * dist_cat;
                        if(cat_can_see(cur)) score -= -10000;
                        if (score > bestscore) {
                            bestscore = score;
                            best = dir;
                        }
                    }
                }
                if (best != null && best != Direction.CENTER) {
                    Movement.urgent = true;
                    Movement.move(best);
                }
            }
            else {
                MapLocation behind_cat = closest_cat_loc.subtract(closest_cat_dir);
                if (!Bfs.move(behind_cat)) {
                    Unit.nav.move(behind_cat);
                }
            }
            return true;
        }

        MapLocation target;
        if(fear > 10) target = Exploration.random_target();
        else if(Unit.summon_location != null) target = Unit.summon_location;
        else if(Unit.new_king_location != null) target = Unit.new_king_location;
        else if(Unit.go_home) target = Unit.closest_king;
        else { Exploration.find_target(); target = Unit.explore_target; }

        Direction best = null;
        int bestscore = -1000000;
        Direction[] directions = Unit.directions;
        for (int i = 8; --i >= 0; ) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir);
                int dist_king = cur.distanceSquaredTo(closest_king);
                int dist_cat = Math.min(60, distancetoclosestcat(cur));
                int dist_target = cur.distanceSquaredTo(target);

                int sqrt_dist_king = (int) Math.sqrt(100 * dist_king);
                int sqrt_dist_cat = (int) Math.sqrt(100 * dist_cat);
                int sqrt_dist_target = (int) Math.sqrt(100 * dist_target);

                int score;
                if(rc.isCooperation()) {
                    if (dist_cat_king <= 30) {
                        if(rc.getGlobalCheese() < 200) {
                            score = sqrt_dist_king - sqrt_dist_cat;
                            if (dist_cat > 20) score -= 10000;
                        }
                        else {
                            score = -1 * sqrt_dist_cat;
                        }
                    }
                    else if(rc.getGlobalCheese() >= 1500) {
                        score = -1 * sqrt_dist_cat;
                    }
                    // if we have enough cheese, should try to put traps in front of the cat
                    else {
                        score = -1 * cur.distanceSquaredTo(target);
                    }
                }
                else {
                    if (dist_cat_king <= 30) {
                        score = sqrt_dist_king - sqrt_dist_cat;
                        if (dist_cat > 20) score -= 10000;
                        if (dist_cat <= 15) score -= 10000;
                    } else {
                        score = sqrt_dist_cat - sqrt_dist_target;
                        if (dist_cat <= 17) score -= 10000;
                    }
                }
                if (dist_cat <= 5) score -= 50000;
                if(closest_cat_dir != null) {
                    int dist_next_cat = 10000;
                    for(int j = 0; j < 5; j++) {
                        MapLocation cloc = cat_loc[j];
                        Direction cdir = cat_dir[j];
                        if(cloc == null || cdir == null) continue;
                        MapLocation next_cat = cloc.add(cdir);
                        dist_next_cat = Math.min(dist_next_cat, Math.max(Math.max(cur.distanceSquaredTo(next_cat),
                                        cur.distanceSquaredTo(next_cat.add(Direction.NORTH))),
                                Math.max(cur.distanceSquaredTo(next_cat.add(Direction.EAST)),
                                        cur.distanceSquaredTo(next_cat.add(Direction.NORTHEAST)))));

                    }
                    if(dist_next_cat <= 5) score -= 50000;
                }
                if (score > bestscore) {
                    bestscore = score;
                    best = dir;
                }
            }
        }
        if (best != null) {
            Movement.urgent = true;
            Movement.move(best);
            return true;
        }

        return false;
    }

    private static boolean cat_can_see(MapLocation loc) {
        boolean cat_can_see_me = false;
        for(int i = 0; i < 5; i++) {
            MapLocation cloc = cat_loc[i];
            if(cloc == null) continue;
            Direction dir = cat_dir[i];
            Direction cat_to_me = cloc.directionTo(loc);
            if (cat_dir[i] == null) {
                cat_can_see_me = false;
            } else {
                if (cat_to_me == dir) cat_can_see_me = true;
                if (cat_to_me == dir.rotateLeft()) cat_can_see_me = true;
                if (cat_to_me == dir.rotateRight()) cat_can_see_me = true;
                if (cat_to_me == dir.rotateLeft().rotateLeft()) cat_can_see_me = true;
                if (cat_to_me == dir.rotateRight().rotateRight()) cat_can_see_me = true;
            }
        }
        return cat_can_see_me;
    }

    private static int distancetoclosestcat(MapLocation cur) {
        int dist_cat = 10000;
        for(int j = 0; j < 5; j++) {
            MapLocation cloc = cat_loc[j];
            if(cloc == null) continue;
            int dist = Math.max(Math.max(cur.distanceSquaredTo(cloc),
                            cur.distanceSquaredTo(cloc.add(Direction.NORTH))),
                    Math.max(cur.distanceSquaredTo(cloc.add(Direction.EAST)),
                            cur.distanceSquaredTo(cloc.add(Direction.NORTHEAST))));
            if(dist < dist_cat) {
                dist_cat = dist;
                closest_cat_loc = cloc;
                closest_cat_dir = cat_dir[j];
            }
        }
        return dist_cat;
    }

    public static void king_place_traps() throws GameActionException {
        RobotController rc = Unit.rc;
        if (!rc.isActionReady()) return;
        MapLocation loc = rc.getLocation();

        MapLocation[] locs = new MapLocation[16];
        int sz = 0;

        MapLocation cur = loc.translate(-2, -1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-1, 2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(1, -2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, 1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        if (sz > 0) {
            rc.placeCatTrap(locs[Rng.xss() % sz]);
            return;
        }

        cur = loc.translate(-2, 1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(-1, -2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(2, -1);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        cur = loc.translate(1, 2);
        if (rc.canPlaceCatTrap(cur)) {
            locs[sz++] = cur;
        }

        if (sz > 0) {
            rc.placeCatTrap(locs[Rng.xss() % sz]);
        }
    }

    public static void place_trap_around_cat() throws GameActionException {
        RobotController rc = Unit.rc;

        int cnt_traps = 0;
        for (MapInfo map_info : Unit.map_infos) {
            if (map_info.getTrap().equals(TrapType.CAT_TRAP)) {
                cnt_traps++;
            }
        }
        if (cnt_traps > 4) return;

        for(int i = 0; i < 5; i++) {
            MapLocation loc = cat_loc[i];
            if (loc == null) continue;
            if(!rc.canSenseLocation(loc)) cat_dir[i] = null;
            Direction dir = cat_dir[i];
            if (dir == null) continue;
            var cat_info = rc.senseRobotAtLocation(loc);
            if (cat_info != null && cat_info.getType() == UnitType.CAT) {
                int health = rc.senseRobotAtLocation(loc).getHealth();
                if (health <= 80) continue;
                int cheese = rc.getGlobalCheese();
                if (cheese < 200) continue;
                if (cheese < 1000 && rc.getLocation().distanceSquaredTo(Unit.closest_king) > 50) continue;
                if (health - cnt_traps * 100 < 80) continue;
                place_trap_around(loc, dir);
                place_trap_around(loc.add(dir), dir);
            }
        }
    }

    public static void place_trap_around(MapLocation loc, Direction dir) throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation temp_loc;
        MapLocation[][] grid = new MapLocation[4][4];
        grid[0][0] = loc.add(Direction.NORTH).add(Direction.NORTHWEST);
        grid[0][1] = loc.add(Direction.NORTH).add(Direction.NORTH);
        grid[0][2] = loc.add(Direction.NORTH).add(Direction.NORTHEAST);
        grid[0][3] = loc.add(Direction.NORTHEAST).add(Direction.NORTHEAST);

        grid[1][0] = loc.add(Direction.NORTHWEST);
        grid[2][0] = loc.add(Direction.WEST);

        grid[1][3] = loc.add(Direction.NORTHEAST).add(Direction.EAST);
        grid[2][3] = loc.add(Direction.EAST).add(Direction.EAST);

        grid[3][0] = loc.add(Direction.SOUTHWEST);
        grid[3][1] = loc.add(Direction.SOUTH);
        grid[3][2] = loc.add(Direction.SOUTHEAST);
        grid[3][3] = loc.add(Direction.SOUTHEAST).add(Direction.EAST);
        if(dir == Direction.NORTH) {
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.NORTHEAST) {
            temp_loc = grid[0][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.EAST) {
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.SOUTHEAST) {
            temp_loc = grid[3][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.SOUTH) {
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][3];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.SOUTHWEST) {
            temp_loc = grid[3][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.WEST) {
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[3][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
        if(dir == Direction.NORTHWEST) {
            temp_loc = grid[0][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][1];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[1][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[0][2];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
            temp_loc = grid[2][0];
            if(rc.canPlaceCatTrap(temp_loc)) {
                rc.placeCatTrap(temp_loc);
            }
        }
    }

    public static void passive_attack() throws GameActionException {
        var rc = Unit.rc;
        for (int i = 0; i < 5; i++) {
            var loc = cat_loc[i];
            if (loc != null) {
                if (rc.canAttack(loc)) {
                    rc.attack(loc);
                    return;
                }

                loc = loc.add(Direction.NORTH);
                if (rc.canAttack(loc)) {
                    rc.attack(loc);
                    return;
                }

                loc = loc.add(Direction.EAST);
                if (rc.canAttack(loc)) {
                    rc.attack(loc);
                    return;
                }

                loc = loc.add(Direction.SOUTH);
                if (rc.canAttack(loc)) {
                    rc.attack(loc);
                }
            }
        }
    }
}
