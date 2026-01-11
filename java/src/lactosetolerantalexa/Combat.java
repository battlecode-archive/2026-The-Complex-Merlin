package lactosetolerantalexa;

import battlecode.common.*;

public class Combat {
    public static boolean[][] good_dir_dir;
    public static boolean[] good_dir;

    public static void compute_throw_locs() {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        boolean[][] good_dir_dir = new boolean[9][8];
        boolean[] good_dir = new boolean[9];
        StringBuilder[] pass = Unit.pass;
        if (rc.isMovementReady()) {
            Direction[] directions = Unit.directions;
            for (int i = 9; --i >= 0; ) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    for (int j = 8; --j >= 0; ) {
                        Direction dir2 = directions[j];
                        MapLocation mid = cur.add(dir2);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            MapLocation wall = mid.add(dir2);
                            if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                                good_dir_dir[i][j] = true;
                                good_dir[i] = true;
                            }
                        }
                    }
                }
            }
        }
        Combat.good_dir_dir = good_dir_dir;
        Combat.good_dir = good_dir;
    }

    public static void handle_throwing() throws Exception {
        RobotController rc = Unit.rc;
        RobotInfo carrying = rc.getCarrying();
        if (carrying == null || carrying.getTeam() == rc.getTeam()) return;

        MapLocation loc = rc.getLocation();
        Direction my_dir = rc.getDirection();
        Unit.debug("Throw target " + Unit.throw_target);
        Unit.debug("Wall target " + Unit.wall_target);

        Team team = rc.getTeam();
        StringBuilder[] pass = Unit.pass;
        MapLocation best = null;
        long score = 1L << 31;
        for (Direction cur: Unit.directions) {
            MapLocation mid = loc.add(cur);
            if (rc.onTheMap(mid)) {
                if (pass[mid.y].charAt(mid.x) == '1') {
                    MapLocation wall = mid.add(cur);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        long cur_score = 0;
                        RobotInfo occupant;
                        switch (cur.ordinal() - my_dir.ordinal()) {
                            case 0:
                                occupant = rc.senseRobotAtLocation(mid);
                                if (occupant == null) {
                                    cur_score = 7L << 31;
                                } else if (occupant.getCarryingRobot() == null || occupant.getTeam() != team) {
                                    cur_score = 5L << 31;
                                }
                                break;
                            case 2:
                            case -2:
                            case 6:
                            case -6:
                                cur_score = 4L << 31;
                                break;
                            case 1:
                            case -1:
                            case 7:
                            case -7:
                                occupant = rc.senseRobotAtLocation(mid);
                                if (occupant == null) {
                                    cur_score = 6L << 31;
                                } else if (occupant.getCarryingRobot() == null || occupant.getTeam() != team) {
                                    cur_score = 3L << 31;
                                }
                                break;
                            case 3:
                            case -3:
                            case 5:
                            case -5:
                                cur_score = 2L << 31;
                                break;
                            case 4:
                            case -4:
                                cur_score = 1L << 31;
                        }
                        cur_score |= Rng.mcg();
                        if (cur_score >= score) {
                            best = wall;
                            score = cur_score;
                        }
                    }
                }
            }
        }

        if (best != null) {
            Unit.throw_target = loc;
            Unit.wall_target = best;
            Unit.debug("Reconsidered " + best);
        }

        MapLocation throw_target = Unit.throw_target, wall_target = Unit.wall_target;
        if (wall_target == null) {
            Direction should = loc.directionTo(Unit.closest_king).opposite();
            if (my_dir != should && rc.canTurn()) {
                rc.turn(should);
                my_dir = should;
            }
            if (my_dir == should) {
                if (rc.canThrowRat()) {
                    rc.throwRat();
                    Unit.debug("Throw away from king");
                    return;
                }
            }
        } else {
            Unit.debug("Nav to throw");
            if (!loc.equals(throw_target)) {
                int i = my_dir.ordinal();
                if (good_dir[i]) {
                    if (rc.canMove(my_dir)) {
                        rc.move(my_dir);
                    }
                } else if (rc.canTurn()) {
                    if (throw_target != null) {
                        if (loc.isAdjacentTo(throw_target)) {
                            Direction dir = loc.directionTo(throw_target);
                            int j = dir.ordinal();
                            if (good_dir_dir[j][j]) {
                                rc.turn(dir);
                                if (rc.canMove(dir)) {
                                    rc.move(dir);
                                }
                            } else if (good_dir[j]) {
                                if (rc.canMove(dir)) {
                                    rc.move(dir);
                                }
                            }
                        } else {
                            if (!Bfs.move(throw_target)) {
                                Unit.nav.move(throw_target);
                            }
                        }
                    }
                }
            }

            int dist = loc.distanceSquaredTo(wall_target);
            if (dist == 4 || dist == 8) {
                Unit.throw_target = loc;
                Direction should = loc.directionTo(wall_target);
                if (my_dir != should && rc.canTurn()) {
                    rc.turn(should);
                    my_dir = should;
                }
                if (my_dir == should) {
                    if (rc.canThrowRat()) {
                        rc.throwRat();
                        Unit.debug("Correct dir for " + loc);
                        return;
                    }
                }
            }
        }

        if (rc.canThrowRat()) {
            MapLocation thrown_loc = loc.add(my_dir).add(my_dir);
            if (rc.getRoundNum() - Unit.enemy_pickup_time >= 10) {
                rc.throwRat();
                Unit.debug("Waited too long");
            } else if ((rc.canSenseLocation(thrown_loc) && !rc.senseMapInfo(thrown_loc).isPassable())) {
                rc.throwRat();
                Unit.debug("Wall " + thrown_loc);
            }
        }
    }

    public static void detect_enemies() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation enemy_target = Unit.enemy_target;
        RobotInfo enemy_robotinfo = Unit.enemy_robotinfo;
        int enemy_chase_start_time = Unit.enemy_chase_start_time;
        MapLocation danger = Unit.danger;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        int mindist = 10000;
        for (RobotInfo enemy_info : enemy_infos) {
            if (enemy_info.getType() == UnitType.RAT_KING) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
                break;
            }
            if(enemy_info.getLocation().distanceSquaredTo(Unit.closest_king) <= 8) {
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
                break;
            }
            int dist = enemy_info.getLocation().distanceSquaredTo(rc.getLocation());
            if (enemy_info.getHealth() <= rc.getHealth() && dist < mindist) {
                mindist = dist;
                enemy_target = enemy_info.getLocation();
                enemy_robotinfo = enemy_info;
                enemy_chase_start_time = rc.getRoundNum();
            }
        }
        for (RobotInfo enemy_info : enemy_infos) {
            if (enemy_info.getHealth() > rc.getHealth()) {
                danger = enemy_info.getLocation();
            }
        }

        if (danger != null) {
            if (!rc.canSenseRobotAtLocation(danger)) {
                danger = null;
            } else if (rc.senseRobotAtLocation(danger).getTeam() == rc.getTeam()) {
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

        Unit.enemy_infos = enemy_infos;
        Unit.enemy_target = enemy_target;
        Unit.danger = danger;
        Unit.enemy_robotinfo = enemy_robotinfo;
        Unit.enemy_chase_start_time = enemy_chase_start_time;
    }

    public static boolean try_pick_up_enemy(MapLocation enemy_target, boolean try_hide) throws Exception {
        RobotController rc = Unit.rc;
        if (rc.getCarrying() != null) return false;
        if (!try_hide && !rc.isActionReady()) return false;
        if (!rc.canSenseLocation(enemy_target)) return false;
        RobotInfo enemy_info = rc.senseRobotAtLocation(enemy_target);
        if (enemy_info == null) return false;

        if (!rc.canCarryRat(enemy_target)) movement: {
            if (rc.isMovementReady()) {
                MapLocation my_loc = rc.getLocation();
                Direction my_dir = rc.getDirection();

                if (rc.isActionReady() && enemy_info.getHealth() < rc.getHealth()) {
                    Unit.debug("Try going straight");
                    boolean[] good_dir = Combat.good_dir;
                    if (good_dir[my_dir.ordinal()]) {
                        MapLocation next = my_loc.add(my_dir);
                        if (next.isAdjacentTo(enemy_target)) {
                            switch (my_dir.ordinal() - next.directionTo(enemy_target).ordinal()) {
                                case 0:
                                case 1:
                                case -1:
                                    rc.move(my_dir);
                                    break movement;
                            }
                        }
                    }

                    if (!rc.canTurn()) break movement;

                    Direction[] directions = Unit.directions;
                    boolean[][] good_dir_dir = Combat.good_dir_dir;
                    Direction best = null;
                    long score = 1L << 31;
                    for (int i = 8; --i >= 0;) {
                        Direction dir = directions[i];
                        MapLocation next = my_loc.add(dir);
                        if (!next.isAdjacentTo(enemy_target)) continue;

                        Direction dir2 = next.directionTo(enemy_target);
                        boolean[] cur_good_dir = good_dir_dir[i];
                        int j = dir2.ordinal();
                        long cur_score = 0;
                        switch (i - j) {
                            case 0:
                            case 1:
                            case -1:
                                if (cur_good_dir[i]) {
                                    // Turn, move, pick up, throw
                                    cur_score = 5L << 31;
                                } else if (good_dir[i]) {
                                    // Turn, move, pick up, turn, throw
                                    cur_score = 3L << 31;
                                }
                                break;
                            default:
                                if (cur_good_dir[j] || cur_good_dir[(j + 1) % 8] || cur_good_dir[(j + 7) % 8]) {
                                    // Move, turn, pick up, throw
                                    cur_score = 4L << 31;
                                } else if (good_dir[i]) {
                                    // Move, turn, pick up, turn, throw
                                    cur_score = 2L << 31;
                                }
                        }
                        cur_score |= Rng.mcg();
                        if (cur_score >= score) {
                            best = dir;
                            score = cur_score;
                        }
                    }

                    switch ((int) (score >> 31)) {
                        case 5:
                        case 3:
                            rc.turn(best);
                            rc.move(best);
                            break movement;
                        case 4:
                        case 2:
                            rc.move(best);
                            Direction dir = rc.getLocation().directionTo(enemy_target);
                            int i = dir.ordinal();
                            boolean[] cur_good_dir = good_dir_dir[best.ordinal()];
                            if (cur_good_dir[i]) {
                                rc.turn(dir);
                            } else if (cur_good_dir[(i + 1) % 8]) {
                                rc.turn(dir.rotateRight());
                            } else if (cur_good_dir[(i + 7) % 8]) {
                                rc.turn(dir.rotateLeft());
                            } else {
                                rc.turn(dir);
                            }
                            break movement;
                    }
                }

                Unit.debug("Try manoeuvre around");
                long[] good = new long[8];
                good[my_dir.ordinal()] = 1;
                good[my_dir.rotateLeft().ordinal()] = 1;
                good[my_dir.rotateRight().ordinal()] = 1;

                System.out.println(enemy_target);
                Direction best = null, face = rc.senseRobotAtLocation(enemy_target).getDirection();
                long score = 0;

                Direction dir0 = face.rotateLeft().rotateLeft();
                MapLocation cur = enemy_target.add(dir0);
                if (my_loc.isAdjacentTo(cur)) {
                    Direction dir1 = my_loc.directionTo(cur);
                    if (rc.canMove(dir1)) {
                        long cur_score = good[dir0.opposite().ordinal()] << 31 | Rng.mcg();
                        if (cur_score >= score) {
                            best = dir1;
                            score = cur_score;
                        }
                    }
                }

                dir0 = dir0.rotateLeft();
                cur = enemy_target.add(dir0);
                if (my_loc.isAdjacentTo(cur)) {
                    Direction dir1 = my_loc.directionTo(cur);
                    if (rc.canMove(dir1)) {
                        long cur_score = good[dir0.opposite().ordinal()] << 31 | Rng.mcg();
                        if (cur_score >= score) {
                            best = dir1;
                            score = cur_score;
                        }
                    }
                }

                dir0 = face.rotateRight().rotateRight();
                cur = enemy_target.add(dir0);
                if (my_loc.isAdjacentTo(cur)) {
                    Direction dir1 = my_loc.directionTo(cur);
                    if (rc.canMove(dir1)) {
                        long cur_score = good[dir0.opposite().ordinal()] << 31 | Rng.mcg();
                        if (cur_score >= score) {
                            best = dir1;
                            score = cur_score;
                        }
                    }
                }

                dir0 = dir0.rotateRight();
                cur = enemy_target.add(dir0);
                if (my_loc.isAdjacentTo(cur)) {
                    Direction dir1 = my_loc.directionTo(cur);
                    if (rc.canMove(dir1)) {
                        long cur_score = good[dir0.opposite().ordinal()] << 31 | Rng.mcg();
                        if (cur_score >= score) {
                            best = dir1;
                            score = cur_score;
                        }
                    }
                }

                if ((score >>> 31) > 0) {
                    rc.move(best);
                } else if (best != null && rc.canTurn()) {
                    rc.move(best);
                    rc.turn(rc.getLocation().directionTo(enemy_target));
                }
            }
        }

        if (rc.canCarryRat(enemy_target)) {
            rc.carryRat(enemy_target);
            Unit.debug("Picked!");
            Unit.enemy_pickup_time = rc.getRoundNum();
            MapLocation wall_target = WallFinder.find_wall();
            Unit.wall_target = wall_target;
            if (wall_target != null) {
                Unit.debug("Found wall " + wall_target);
                MapLocation loc = rc.getLocation(), home = Unit.closest_king;
                StringBuilder[] pass = Unit.pass;
                MapLocation best = null;
                long score = 1L << 60;

                for (int i = 8; --i >= 0;) {
                    Direction dir = Unit.directions[i];
                    MapLocation mid = wall_target.add(dir);
                    MapLocation cur = mid.add(dir);
                    if (rc.onTheMap(cur)) {
                        if (pass[cur.y].charAt(cur.x) == '1' && cur.distanceSquaredTo(home) > 2) {
                            if (pass[mid.y].charAt(mid.x) == '1' && mid.distanceSquaredTo(home) > 2) {
                                long cur_score = loc.distanceSquaredTo(cur);
                                cur_score = cur_score << 31 | Rng.mcg();
                                if (cur_score < score) {
                                    best = cur;
                                    score = cur_score;
                                }
                            }
                        }
                    }
                }

                Unit.throw_target = best;
                if (best == null) {
                    Unit.debug(loc + " no good target for " + wall_target);
                } else {
                    Unit.debug("selected " + Unit.throw_target);
                }

                if (Unit.throw_target != null) {
                    if (!Bfs.move(Unit.throw_target)) {
                        Unit.nav.move(Unit.throw_target);
                    }
                }
                Combat.handle_throwing();
            } else {
                Unit.debug("No wall target");
            }

            return true;
        }

        return false;
    }

    public static int cheese_score(int num_enemy_cheese) {
        RobotController rc = Unit.rc;
        int raw_cheese = rc.getRawCheese(), global_cheese = rc.getGlobalCheese();
        return Math.min(2 * (raw_cheese + num_enemy_cheese + Math.min(40, Unit.cost_when_born)), global_cheese / 10);
    }

    public static void attack(MapLocation target) throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        try_pick_up_enemy(target, false);

        RobotInfo[] enemy_infos = Unit.enemy_infos;
        MapLocation best = null;
        double bestscore = 0;
        Unit.debug("Try trap " + target);
        for(MapInfo map_info : Unit.map_infos) {
            MapLocation temp = map_info.getMapLocation();
            if(rc.canPlaceRatTrap(temp)) {
                double score = 0;
                for(RobotInfo enemy_info : enemy_infos) {
                    MapLocation e_loc = enemy_info.getLocation();
                    Direction e_dir = enemy_info.getDirection();
                    int val = enemy_info.getRawCheeseAmount() + 15;
                    if (temp.isAdjacentTo(e_loc)) {
                        int diff = e_dir.ordinal() - e_loc.directionTo(temp).ordinal();
                        switch (diff) {
                            case 0:
                                score += val;
                                break;
                            case 1:
                            case -1:
                            case 7:
                            case -7:
                                score += 0.9 * val;
                                break;
                            case 2:
                            case -2:
                            case 6:
                            case -6:
                                score += 0.6 * val;
                                break;
                            case 3:
                            case -3:
                            case 5:
                            case -5:
                                score += 0.2 * val;
                        }
                    } else {
                        MapLocation next = e_loc.add(e_dir);
                        if (next.isAdjacentTo(temp)) {
                            int diff = e_dir.ordinal() - next.directionTo(temp).ordinal();
                            switch (diff) {
                                case 0:
                                    score += 0.6 * val;
                                    break;
                                case 1:
                                case -1:
                                case 7:
                                case -7:
                                    score += 0.4 * val;
                                    break;
                                case 2:
                                case -2:
                                case 6:
                                case -6:
                                    score += 0.2 * val;
                            }
                        }
                    }
                }
                if(score > bestscore) {
                    bestscore = score;
                    best = temp;
                }
            }
        }
        if(bestscore + rc.getRawCheese() >= 32 && best != null) {
            rc.placeRatTrap(best);
        }

        RobotInfo enemy_info = null;
        if(rc.canSenseLocation(target)) {
            enemy_info = rc.senseRobotAtLocation(target);
        }
        int cheese_score = cheese_score(enemy_info == null ? 0 : enemy_info.getRawCheeseAmount());
        if (rc.canAttack(target)) {
            int[] log_num = Unit.log_num;
            for (int i = log_num.length - 1; i >= 0; i--) {
                if (cheese_score >= log_num[i]
                        && rc.getRawCheese() + rc.getGlobalCheese() >= log_num[i]) {
                    rc.attack(target, log_num[i]);
                    break;
                }
            }
        }
    }

    public static void attack_danger() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation danger = Unit.danger;
        Unit.debug("Attack danger at " + danger);
        MapLocation loc = rc.getLocation();

        if (rc.canSenseLocation(danger)) {
            if (try_pick_up_enemy(danger, true)) return;

            if (rc.isMovementReady() && rc.isActionReady()) try_move: {
                RobotInfo danger_info = rc.senseRobotAtLocation(danger);
                if (danger_info.getHealth() - 10 <= rc.getHealth()) {
                    Direction dir = loc.directionTo(danger), my_dir = rc.getDirection();
                    if (loc.add(dir).add(dir).equals(danger)) {
                        if ((dir.ordinal() & 1) > 0) {
                            if (rc.canMove(dir)) {
                                if (my_dir.equals(dir)) {
                                    rc.move(dir);
                                    break try_move;
                                } else {
                                    if (rc.canTurn()) {
                                        rc.turn(dir);
                                        rc.move(dir);
                                        break try_move;
                                    }
                                }
                            }
                        }
                    }

                    if (loc.isAdjacentTo(danger)) {
                        dir = loc.directionTo(danger);
                        if ((dir.ordinal() & 1) > 0) {
                            if (my_dir.equals(dir)) {
                                attack(danger);
                                return;
                            } else if (rc.canTurn()) {
                                rc.turn(dir);
                                attack(danger);
                                return;
                            }
                        }
                    }

                    if (rc.canTurn()) {
                        Direction[] directions = Unit.directions, candidates = new Direction[8];
                        int sz = 0;

                        for (int i = 8; --i >= 0; ) {
                            dir = directions[i];
                            if (rc.canMove(dir)) {
                                MapLocation next = loc.add(dir);
                                if (next.isAdjacentTo(danger)) {
                                    if ((next.directionTo(danger).ordinal() & 1) > 0) {
                                        candidates[sz++] = dir;
                                    }
                                }
                            }
                        }

                        if (sz > 0) {
                            rc.move(candidates[Rng.xss() % sz]);
                            loc = rc.getLocation();
                            rc.turn(loc.directionTo(danger));
                        }
                    }
                }
            }

            attack(danger);
        }

        Direction best = null;
        long cur_dist = loc.distanceSquaredTo(danger), score = 0;
        Direction[] directions = Unit.directions;
        for (int i = 8; --i >= 0; ) {
            Direction dir = directions[i];
            if (rc.canMove(dir)) {
                MapLocation cur = loc.add(dir);
                long dist = cur.distanceSquaredTo(danger);
                if (dist > cur_dist) {
                    dist = dist << 31 | Rng.xss();
                    if (dist > score) {
                        best = dir;
                        score = dist;
                    }
                }
            }
        }

        if (best != null) {
            Movement.urgent = cur_dist > 2;
            Movement.move(best);
        }
    }

    public static void attack_enemy() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation enemy_target = Unit.enemy_target;

        if (!Bfs.move(enemy_target)) {
            Unit.nav.move(enemy_target);
        }

        attack(enemy_target);
    }
}
