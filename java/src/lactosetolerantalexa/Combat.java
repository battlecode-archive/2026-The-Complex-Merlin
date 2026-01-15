package lactosetolerantalexa;

import battlecode.common.*;

public class Combat {
    public static class EnemyMicroInfo {
        public MapLocation loc;
        public Direction dir;
        public int dist, health;
        public boolean can_see;

        public void attack() throws GameActionException {
            RobotController rc = Unit.rc;
            if (rc.canAttack(loc)) {
                int cheese_score = cheese_score(rc.senseRobotAtLocation(loc).getRawCheeseAmount());
                if (rc.getHealth() <= 12) {
                    // Go all in
                    cheese_score = rc.getRawCheese();
                }
                if (health > 10) {
                    int max = (health - 11) * (health - 11) + 1;
                    if (cheese_score > max) {
                        cheese_score = max;
                    }
                }
                int my_cheese = rc.getAllCheese();
                int[] log_num = Unit.log_num;
                for (int i = log_num.length - 1; i >= 0; i--) {
                    if (cheese_score >= log_num[i] && my_cheese >= log_num[i]) {
                        rc.attack(loc, log_num[i]);
                        break;
                    }
                }
            }
        }
    }

    public static boolean allowed_turn;
    public static EnemyMicroInfo[] em_infos, king_infos = new EnemyMicroInfo[5];
    public static int n_enemies, n_kings;
    public static MapLocation danger;
    public static int danger_expiry = 0, health;
    public static MapLocation carried_loc = null;

    public static boolean update_is_carried() throws GameActionException {
        RobotController rc = Unit.rc;
        if (rc.isBeingCarried()) {
            carried_loc = rc.getLocation();
            Unit.debug("CARRIED", carried_loc);
            return true;
        } else {
            int health = rc.getHealth();
            int diff = Combat.health - health;
            if (diff > 40 && diff < 50) {
                carried_loc = rc.getLocation();
            }
            Combat.health = health;
            return rc.isBeingThrown();
        }
    }

    public static void compute_em_infos() throws GameActionException {
        MapLocation loc = Unit.rc.getLocation();
        RobotInfo[] enemy_infos = Unit.enemy_infos;
        EnemyMicroInfo[] em_infos = new EnemyMicroInfo[enemy_infos.length], king_infos = Combat.king_infos;
        int x = loc.x, y = loc.y, n_enemies = 0, n_kings = 0;
        for (int i = enemy_infos.length; --i >= 0;) {
            RobotInfo enemy_info = enemy_infos[i];
            MapLocation cur = enemy_info.getLocation();
            Direction dir = enemy_info.getDirection();
            int dist = loc.distanceSquaredTo(cur);
            int dot = dir.getDeltaX() * (x - cur.x) + dir.getDeltaY() * (y - cur.y);
            EnemyMicroInfo em_info = new EnemyMicroInfo();
            em_info.loc = cur;
            em_info.dir = dir;
            em_info.dist = dist;
            em_info.health = enemy_info.getHealth();
            em_info.can_see = dot >= 0 && dot * dot * 2 >= dist;
            switch (enemy_info.getType()) {
                case RAT_KING:
                    king_infos[n_kings++] = em_info;
                    break;
                case BABY_RAT:
                    // TODO: why does checking reachability make our bot so bad??
//                    if (Bfs.can_reach(cur)) {
                        em_infos[n_enemies++] = em_info;
//                    }
            }
        }
        Combat.em_infos = em_infos;
        Combat.n_enemies = n_enemies;
        Combat.n_kings = n_kings;
    }

    public static void update() throws Exception {
        RobotController rc = Unit.rc;
        boolean pacifist = false;
        if (rc.isCooperation() && pacifist) return;

        Combat.allowed_turn = true;

        Unit.enemy_infos = Unit.rc.senseNearbyRobots(-1, Unit.rc.getTeam().opponent());
        Combat.compute_em_infos();
        Throwing.compute_throw_locs();
        Combat.handle_throwing();

        Combat.detect_enemies();
    }

    public static boolean is_visible(MapLocation loc, MapLocation from, Direction dir) throws Exception {
        int x0 = loc.x, y0 = loc.y, x1 = from.x, y1 = from.y;
        switch (dir) {
            case NORTH: {
                int dx = x0 - x1;
                if (dx < 0) dx *= -1;
                return dx <= y0 - y1;
            }
            case NORTHEAST:
                return x0 >= x1 && y0 >= y1;
            case EAST: {
                int dy = y0 - y1;
                if (dy < 0) dy *= -1;
                return dy <= x0 - x1;
            }
            case SOUTHEAST:
                return x0 >= x1 && y0 <= y1;
            case SOUTH: {
                int dx = x0 - x1;
                if (dx < 0) dx *= -1;
                return dx <= y1 - y0;
            }
            case SOUTHWEST:
                return x0 <= x1 && y0 <= y1;
            case WEST: {
                int dy = y0 - y1;
                if (dy < 0) dy *= -1;
                return dy <= x1 - x0;
            }
            case NORTHWEST:
                return x0 <= x1 && y0 >= y1;
            default:
                throw new Exception("Weird direction");
        }
    }

    public static boolean combat() throws Exception {
        RobotController rc = Unit.rc;
        Team team = rc.getTeam();

        if (Combat.carried_loc != null) escape_thrower: {
            Unit.debug("Escape thrower");
            EnemyMicroInfo[] em_infos = Combat.em_infos;
            for (int i = n_enemies; --i >= 0;) {
                EnemyMicroInfo em_info = em_infos[i];
                if (em_info.can_see && em_info.dist <= 8) {
                    // This guy pretty dangerous anyways
                    carried_loc = null;
                    break escape_thrower;
                }
            }

            if (rc.canTurn()) {
                MapLocation my_loc = rc.getLocation();
                if (my_loc.equals(carried_loc)) {
                    // TODO: figure out which direction we came from based on walls?
                    rc.turn(rc.getDirection().opposite());
                } else {
                    Unit.debug("Turn towards thrower");
                    rc.turn(rc.getLocation().directionTo(carried_loc));
                    Unit.enemy_infos = rc.senseNearbyRobots(-1, team.opponent());
                    Combat.compute_em_infos();
                }
                carried_loc = null;
            }
        }
        if (rc.getRoundNum() < danger_expiry) {
            // TODO: make this a lot more sophisticated lol
            MapLocation danger = Combat.danger, my_loc = rc.getLocation();

            Direction dir = my_loc.directionTo(danger).opposite();
            if (rc.canMove(dir)) {
                rc.move(dir);
                return false;
            } else if (rc.canMove(dir.rotateLeft())) {
                rc.move(dir.rotateLeft());
                return false;
            } else if (rc.canMove(dir.rotateRight())) {
                rc.move(dir.rotateRight());
                return false;
            }
        }

        Direction[] directions = Unit.directions;
        int my_health = rc.getHealth();
        boolean movement_ready = rc.isMovementReady();
        boolean action_ready = rc.isActionReady();
        boolean turning_ready = rc.isTurningReady();

//        RobotInfo carrying = rc.getCarrying();
//        if (carrying != null && carrying.getTeam() != rc.getTeam()) {
//            Combat.handle_throwing();
//            return true;
//        } else if (Unit.danger != null) {
//            Combat.attack_danger();
//            return true;
//        }
        main_loop: while (true) {
            MapLocation my_loc = rc.getLocation();
            Direction my_dir = rc.getDirection();
            int my_dir_ordinal = my_dir.ordinal();
            EnemyMicroInfo[] em_infos = Combat.em_infos;
            int len = Combat.n_enemies, n_kings = Combat.n_kings;
            RobotInfo carrying = rc.getCarrying();
            Unit.debug(len + " enemies, " + n_kings + " king(s)");

            if (len == 0) {
                if (n_kings > 0) {
                    Combat.allowed_turn = false;

                    // TODO: account for multiple kings
                    EnemyMicroInfo king_info = Combat.king_infos[0];
                    MapLocation k_loc = king_info.loc;
                    MapLocation target = k_loc;
                    int closest = king_info.dist;
                    boolean can_sense = rc.canSenseLocation(target);

                    for (int i = 8; --i >= 0;) {
                        Direction dir = directions[i];
                        MapLocation cur = k_loc.add(dir);
                        int dist = my_loc.distanceSquaredTo(cur);
                        if (rc.canSenseLocation(cur)) {
                            if (can_sense) {
                                if (dist < closest) {
                                    target = cur;
                                    closest = dist;
                                }
                            } else {
                                target = cur;
                                closest = dist;
                                can_sense = true;
                            }
                        } else if (!can_sense && dist < closest) {
                            target = cur;
                            closest = dist;
                        }
                    }

                    if (rc.canAttack(target)) {
                        rc.attack(target);
                        action_ready = false;
                    }

                    if (action_ready) {
                        Unit.debug("Move to adj " + target);
                        Bfs.move_to_adj(target);
                        movement_ready = rc.isMovementReady();
                    }

                    my_loc = rc.getLocation();
                    if (!rc.canSenseLocation(target)) {
                        Direction dir = my_loc.directionTo(target);
                        if (rc.canTurn()) {
                            rc.turn(dir);
                        }
                    }

                    if (rc.canAttack(target)) {
                        rc.attack(target);
                        action_ready = false;
                    } else {
                        return false;
                    }

                    continue;
                } else if (carrying == null || carrying.getTeam() == team) return true;
            }
            Unit.debug("M: " + movement_ready + " A: " + action_ready + " T: " + turning_ready);

            if (movement_ready) {
                if (action_ready) {
                    if (turning_ready) {
                        // Can do everything
                        // TODO: place trap, turn, run
                        // TODO: pickup, move, turn
                        // TODO: pickup, turn, move
                        // TODO: sob
                        if (len == 1) {
                            EnemyMicroInfo em_info = em_infos[0];
                            MapLocation e_loc = em_info.loc;
                            if (em_info.health <= 12) {
                                // Can just one-shot
                                Unit.debug("Try one-shot");
                                if (my_loc.isAdjacentTo(e_loc)) {
                                    em_info.attack();
                                    return true;
                                }

                                if (rc.canMove(my_dir)) {
                                    MapLocation next = my_loc.add(my_dir);
                                    if (next.isAdjacentTo(e_loc)) {
                                        switch (next.directionTo(e_loc).ordinal() - my_dir_ordinal) {
                                            case -1:
                                            case 7:
                                            case 0:
                                            case 1:
                                            case -7:
                                                rc.move(my_dir);
                                                rc.attack(e_loc);
                                                return false;
                                        }
                                    }
                                }

                                long left_score = 0;
                                Direction dir = my_dir.rotateLeft();
                                if (rc.canMove(dir)) {
                                    MapLocation next = my_loc.add(dir);
                                    if (next.isAdjacentTo(e_loc)) {
                                        switch (next.directionTo(e_loc).ordinal() - my_dir_ordinal) {
                                            case -2:
                                            case 6:
                                            case -1:
                                            case 7:
                                            case 0:
                                                left_score = 2L << 31 | Rng.mcg();
                                                break;
                                            default:
                                                left_score = 1L << 31 | Rng.mcg();
                                        }
                                    }
                                }

                                long right_score = 0;
                                dir = my_dir.rotateRight();
                                if (rc.canMove(dir)) {
                                    MapLocation next = my_loc.add(dir);
                                    if (next.isAdjacentTo(e_loc)) {
                                        switch (next.directionTo(e_loc).ordinal() - my_dir_ordinal) {
                                            case 0:
                                            case 1:
                                            case -7:
                                            case 2:
                                            case -6:
                                                right_score = 2L << 31 | Rng.mcg();
                                                break;
                                            default:
                                                right_score = 1L << 31 | Rng.mcg();
                                        }
                                    }
                                }

                                if (left_score > right_score) {
                                    dir = my_dir.rotateLeft();
                                    if ((left_score >> 31) == 1) {
                                        rc.move(dir);
                                        my_loc = rc.getLocation();
                                        rc.turn(my_loc.directionTo(e_loc));
                                        rc.attack(e_loc);
                                    } else {
                                        rc.turn(dir);
                                        rc.move(dir);
                                        rc.attack(e_loc);
                                    }
                                    return false;
                                } else if (right_score > left_score) {
                                    dir = my_dir.rotateRight();
                                    if ((right_score >> 31) == 1) {
                                        rc.move(dir);
                                        my_loc = rc.getLocation();
                                        rc.turn(my_loc.directionTo(e_loc));
                                        rc.attack(e_loc);
                                    } else {
                                        rc.turn(dir);
                                        rc.move(dir);
                                        rc.attack(e_loc);
                                    }
                                    return false;
                                }
                            }

//                            if (rc.senseRobotAtLocation(e_loc).getRawCheeseAmount() > 20) try_trap: {
//                                MapLocation next = e_loc.add(em_info.dir);
//                                for (int i = 8; --i >= 0;) {
//                                    MapLocation pot = next.add(directions[i]);
//                                    if (rc.canSenseLocation(pot) && rc.senseMapInfo(pot).getTrap() == TrapType.RAT_TRAP) {
//                                        Unit.debug("Already has trap");
//                                        break try_trap;
//                                    }
//                                }
//                                Unit.debug("Worthy target. Try trap");
//                                if (rc.canSenseLocation(next) && rc.senseRobotAtLocation(next) == null) {
//                                    MapInfo map_info = rc.senseMapInfo(next);
//                                    Unit.debug("Can sense " + next + " not occupied");
//                                    if (map_info.isPassable() && map_info.getTrap() == TrapType.NONE) {
//                                        Direction best = null;
//                                        int score = 0;
//                                        Unit.debug("Feasible, try directions");
//                                        // TODO: randomise
//                                        for (int i = 8; --i >= 0; ) {
//                                            Direction dir = directions[i];
//                                            if (rc.canMove(dir)) {
//                                                MapLocation loc = my_loc.add(dir);
//                                                if (loc.isAdjacentTo(next) && !loc.isAdjacentTo(e_loc)) {
//                                                    switch (dir.ordinal() - loc.directionTo(next).ordinal()) {
//                                                        case -1:
//                                                        case 7:
//                                                        case 0:
//                                                        case 1:
//                                                        case -7:
//                                                            int cur_score = dir == my_dir ? 2 : 1;
//                                                            if (cur_score > score) {
//                                                                best = dir;
//                                                                score = cur_score;
//                                                            }
//                                                    }
//                                                }
//                                            }
//                                        }
//
//                                        if (best != null) {
//                                            if (best != my_dir) {
//                                                rc.turn(best);
//                                                turning_ready = false;
//                                            }
//
//                                            rc.move(best);
//                                            movement_ready = false;
//                                            if (rc.canPlaceRatTrap(next)) {
//                                                rc.placeRatTrap(next);
//                                                action_ready = false;
//                                            } else {
//                                                Unit.debug("I got scammed");
//                                            }
//
//                                            continue;
//                                        }
//                                    }
//                                }
//                            }
                        } else if (len >= 3) {
                            try_trap: {
                                // Lots of enemies. Definitely want to trap.
                                MapLocation best = null;
                                double max_ev = 0;

//                                for (Direction dir: new Direction[]{my_dir, my_dir.rotateLeft(), my_dir.rotateRight()}) {
//                                    MapLocation loc = my_loc.add(dir);
//                                    if (rc.canPlaceRatTrap(loc)) {
//                                        double ev = 0;
//                                        for (int i = len; --i >= 0; ) {
//                                            EnemyMicroInfo em_info = em_infos[i];
//                                            MapLocation e_loc = em_info.loc;
//                                            // No point in placing trap if they're adjacent to us?
//                                            if (!e_loc.isAdjacentTo(my_loc)) {
//                                                if (em_info.health > my_health) {
//                                                    if (e_loc.add(e_loc.directionTo(my_loc)).isAdjacentTo(loc)) {
//                                                        // They have more health so it's likely they'll come to us
//                                                        ev += 1;
//                                                        continue;
//                                                    }
//                                                }
//
//                                                Direction e_dir = em_info.dir;
//                                                if (e_loc.add(e_dir).isAdjacentTo(loc)) {
//                                                    ev += 0.9;
//                                                } else if (e_loc.add(e_dir.rotateLeft()).isAdjacentTo(loc)) {
//                                                    ev += 0.6;
//                                                } else if (e_loc.add(e_dir.rotateRight()).isAdjacentTo(loc)) {
//                                                    ev += 0.6;
//                                                }
//                                                // TODO: consider more cases if bytecode allows
//                                            }
//                                        }
//
//                                        if (ev > max_ev) {
//                                            best = loc;
//                                            max_ev = ev;
//                                        }
//                                    } else if (rc.canSenseLocation(loc) && rc.senseMapInfo(loc).getTrap() != TrapType.NONE) {
//                                        break try_trap;
//                                    }
//                                }
//
//                                if (max_ev >= 1.9) {
//                                    rc.placeRatTrap(best);
//                                    return false;
//                                }
//
                            }

                            // Treat as dangerous
                            EnemyMicroInfo best = null;
                            int closest = 10000;

                            for (int i = len; --i >= 0;) {
                                EnemyMicroInfo em_info = em_infos[i];
                                if (!em_info.loc.equals(my_loc)) {
                                    int dist = em_info.dist;
                                    if (dist < closest) {
                                        best = em_info;
                                        closest = dist;
                                    }
                                }
                            }

                            Direction dir = my_loc.directionTo(best.loc).opposite();
                            danger = best.loc;

                            if (rc.canAttack(danger)) {
                                best.attack();
                            }

                            danger_expiry = rc.getRoundNum() + 5;
                            if (rc.canMove(dir)) {
                                rc.move(dir);
                            } else if (rc.canMove(dir.rotateLeft())) {
                                rc.move(dir.rotateLeft());
                            } else if (rc.canMove(dir.rotateRight())) {
                                rc.move(dir.rotateRight());
                            } else {
                                danger_expiry = 0;
                                Unit.debug("Can't run");
                                attack_danger(best.loc);
                            }
                        }

                        // Just find closest for now... I'll optimise at some point
                        EnemyMicroInfo best = null;
                        int closest = 10000;

                        for (int i = len; --i >= 0;) {
                            EnemyMicroInfo em_info = em_infos[i];
                            int dist = em_info.dist;
                            if (dist < closest) {
                                best = em_info;
                                closest = dist;
                            }
                        }

                        if (best == null) {
                            if (carrying == null) {
                                return true;
                            }

                            handle_throwing();
                            return false;
                        } else {
                            if (best.health - 12 > my_health) {
                                attack_danger(best.loc);
                            } else {
                                System.out.println(n_enemies);
                                System.out.println(em_infos[0].loc);
                                attack(best.loc);
                            }
                            return false;
                        }
                    } else {
                        // Can move and act but not turn
                        // TODO: write actual code
                        if (carrying != null && carrying.getTeam() != team) {
                            if (Throwing.good_dir_dir[8][my_dir_ordinal] && rc.canThrowRat()) {
                                rc.throwRat();
                                action_ready = false;
                                continue;
                            }

                            // TODO: wtf is this
                            Combat.handle_throwing();
                            return false;
                        }

                        EnemyMicroInfo best = null;
                        int closest = 10000;

                        for (int i = len; --i >= 0;) {
                            EnemyMicroInfo em_info = em_infos[i];
                            int dist = em_info.dist;
                            if (dist < closest) {
                                best = em_info;
                                closest = dist;
                            }
                        }

                        if (best == null) {
                            return true;
                        } else {
                            if (best.health - 12 > my_health) {
                                attack_danger(best.loc);
                            } else {
                                attack(best.loc);
                            }
                            return false;
                        }
                    }
                } else {
                    if (turning_ready) {
                        // Can move and turn but not act
                        // TODO: actually write specific code for this
                        // Priority: minimise # of enemies that can reach us
                        // If this is 0, minimise closest enemy
                        // Otherwise maximise closest enemy
                        int[] score = new int[9];
                        score[my_dir_ordinal] = 1;
                        score[8] = 2;
                        long best_score = 0;
                        Direction best = null;
                        boolean[] dangerous = new boolean[9];
                        for (int i = 9; --i >= 0;) {
                            Direction dir = directions[i];
                            if (rc.canMove(dir)) {
                                MapLocation loc = my_loc.add(dir);
                                long closest = 10000, can_reach_us = 0;
                                for (int j = len; --j >= 0;) {
                                    EnemyMicroInfo em_info = em_infos[j];
                                    MapLocation e_loc = em_info.loc;
                                    int dist = e_loc.distanceSquaredTo(loc);
                                    if (dist <= 8 && is_visible(loc, e_loc, em_info.dir)) {
                                        if (can_reach_us == 0) {
                                            closest = dist;
                                        } else if (dist < closest) {
                                            closest = dist;
                                        }
                                        ++can_reach_us;
                                    } else if (can_reach_us == 0) {
                                        if (dist < closest) {
                                            closest = dist;
                                        }
                                    }
                                }
                                long cur_score = (100 - can_reach_us) * 10000;
                                if (can_reach_us == 0) {
                                    cur_score += 10000 - closest;
                                } else {
                                    cur_score += closest;
                                    dangerous[i] = true;
                                }
                                score[i] += cur_score;
                                cur_score = score[i];
                                cur_score = cur_score << 31 | Rng.mcg();
                                if (cur_score > best_score) {
                                    best = dir;
                                    best_score = cur_score;
                                }
                            }
                        }

                        if (carrying != null && carrying.getTeam() != team) {
                            boolean[] good_dir = Throwing.good_dir;
                            if (!dangerous[8] && good_dir[8]) {
                                movement_ready = false;
                                continue;
                            }
                            if (!dangerous[my_dir_ordinal] && good_dir[my_dir_ordinal]) {
                                rc.move(my_dir);
                                movement_ready = false;
                                continue;
                            }
                            // TODO: choose random
                            for (int i = 8; --i >= 0;) {
                                if (!dangerous[i] && good_dir[i]) {
                                    rc.move(directions[i]);
                                    movement_ready = false;
                                    continue main_loop;
                                }
                            }
                        }

                        if (best != null) {
                            rc.move(best);
                        }

                        movement_ready = false;
                    } else {
                        // Can only move
                        // Priority: minimise # of enemies that can reach us
                        // If this is 0, minimise closest enemy
                        // Otherwise maximise closest enemy
                        int[] score = new int[9];
                        score[my_dir_ordinal] = 1;
                        score[8] = 2;
                        long best_score = 0;
                        Direction best = null;
                        boolean[] dangerous = new boolean[9];
                        for (int i = 9; --i >= 0;) {
                            Direction dir = directions[i];
                            if (rc.canMove(dir)) {
                                MapLocation loc = my_loc.add(dir);
                                long closest = 10000, can_reach_us = 0;
                                for (int j = len; --j >= 0;) {
                                    EnemyMicroInfo em_info = em_infos[j];
                                    MapLocation e_loc = em_info.loc;
                                    int dist = e_loc.distanceSquaredTo(loc);
                                    if (dist <= 8 && is_visible(loc, e_loc, em_info.dir)) {
                                        if (can_reach_us == 0) {
                                            closest = dist;
                                        } else if (dist < closest) {
                                            closest = dist;
                                        }
                                        ++can_reach_us;
                                    } else if (can_reach_us == 0) {
                                        if (dist < closest) {
                                            closest = dist;
                                        }
                                    }
                                }
                                long cur_score = (100 - can_reach_us) * 10000;
                                if (can_reach_us == 0) {
                                    cur_score += 10000 - closest;
                                } else {
                                    cur_score += closest;
                                    dangerous[i] = true;
                                }
                                score[i] += cur_score;
                                cur_score = score[i];
                                cur_score = cur_score << 31 | Rng.mcg();
                                if (cur_score > best_score) {
                                    best = dir;
                                    best_score = cur_score;
                                }
                            }
                        }

                        if (carrying != null && carrying.getTeam() != team) {
                            boolean[] good_dir = Throwing.good_dir;
                            if (!dangerous[8] && good_dir[8]) {
                                return false;
                            }
                            if (!dangerous[my_dir_ordinal] && good_dir[my_dir_ordinal]) {
                                rc.move(my_dir);
                                return false;
                            }
                            // TODO: choose random
                            for (int i = 8; --i >= 0;) {
                                if (!dangerous[i] && good_dir[i]) {
                                    rc.move(directions[i]);
                                    return false;
                                }
                            }
                        }

                        if (best != null) {
                            rc.move(best);
                        }

                        return false;
                    }
                }
            } else {
                if (action_ready) {
                    if (turning_ready) {
                        // Can act and turn but not move
                        if (carrying == null) {
                            // Probably don't need anything special?
                        } else if (carrying.getTeam() != team) {
                            // Same as only act, but try two adjacent directions too
                            MapLocation loc = my_loc.add(my_dir);
                            if (rc.onTheMap(loc) && rc.senseMapInfo(loc).isPassable() && rc.senseRobotAtLocation(loc) == null) try_throw: {
                                loc = loc.add(my_dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.throwRat();
                                    action_ready = false;
                                    continue;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null) {
                                        if (rinfo.getTeam() != team) {
                                            rc.throwRat();
                                            action_ready = false;
                                            continue;
                                        }
                                        break try_throw;
                                    }
                                }

                                // Hitting after two squares is worth it too
                                loc = loc.add(my_dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.throwRat();
                                    action_ready = false;
                                    continue;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null && rinfo.getTeam() != team) {
                                        rc.throwRat();
                                        action_ready = false;
                                        continue;
                                    }
                                }
                            }

                            // TODO: randomise this but I genuinely cbb
                            // TODO: check that turning doesn't expose us to being picked up
                            Direction dir = my_dir.rotateLeft();
                            loc = my_loc.add(dir);
                            if (rc.onTheMap(loc) && rc.senseMapInfo(loc).isPassable() && rc.senseRobotAtLocation(loc) == null) try_throw: {
                                loc = loc.add(dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.turn(dir);
                                    rc.throwRat();
                                    return false;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null) {
                                        if (rinfo.getTeam() != team) {
                                            rc.turn(dir);
                                            rc.throwRat();
                                            return false;
                                        }
                                        break try_throw;
                                    }
                                }

                                // Hitting after two squares is worth it too
                                loc = loc.add(dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.turn(dir);
                                    rc.throwRat();
                                    return false;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null && rinfo.getTeam() != team) {
                                        rc.turn(dir);
                                        rc.throwRat();
                                        return false;
                                    }
                                }
                            }

                            dir = my_dir.rotateRight();
                            loc = my_loc.add(dir);
                            if (rc.onTheMap(loc) && rc.senseMapInfo(loc).isPassable() && rc.senseRobotAtLocation(loc) == null) try_throw: {
                                loc = loc.add(dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.turn(dir);
                                    rc.throwRat();
                                    return false;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null) {
                                        if (rinfo.getTeam() != team) {
                                            rc.turn(dir);
                                            rc.throwRat();
                                            return false;
                                        }
                                        break try_throw;
                                    }
                                }

                                // Hitting after two squares is worth it too
                                loc = loc.add(dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.turn(dir);
                                    rc.throwRat();
                                    return false;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null && rinfo.getTeam() != team) {
                                        rc.turn(dir);
                                        rc.throwRat();
                                        return false;
                                    }
                                }
                            }
                        }

                        if (len > 0) find_better_pov: {
                            boolean left_empty = true, right_empty = true;
                            for (int i = len; --i >= 0; ) {
                                MapLocation loc = em_infos[i].loc;
                                if (!my_loc.equals(loc)) {
                                    switch (my_loc.directionTo(em_infos[i].loc).ordinal() - my_dir_ordinal) {
                                        case -3:
                                        case 5:
                                        case -2:
                                        case 6:
                                        case -1:
                                        case 7:
                                            left_empty = false;
                                            break;
                                        case 0:
                                            turning_ready = false;
                                            break find_better_pov;
                                        case 1:
                                        case -7:
                                        case 2:
                                        case -6:
                                        case 3:
                                        case -5:
                                            right_empty = false;
                                            break;
                                    }
                                }
                            }

                            if (left_empty && right_empty) {
                                // No enemies
                            } else if (left_empty) {
                                rc.turn(my_dir.rotateLeft());
                                Sensing.sense(false);
                                Combat.compute_em_infos();
                            } else if (right_empty) {
                                rc.turn(my_dir.rotateRight());
                                Sensing.sense(false);
                                Combat.compute_em_infos();
                            }

                            turning_ready = false;
                        } else {
                            return true;
                        }
                    } else {
                        // Can only act
                        if (carrying == null) try_carry: {
                            // Find someone to pick up
                            MapLocation carry_loc = null;
                            boolean has_danger = false;
                            for (int i = len; --i >= 0;) {
                                EnemyMicroInfo em_info = em_infos[i];
                                int dist = em_info.dist;
                                boolean can_carry_us = em_info.can_see && dist <= 8;
                                if (can_carry_us && em_info.health <= my_health) {
                                    if ((my_dir_ordinal & 1) == 0) {
                                        can_carry_us = dist <= 2;
                                    } else {
                                        can_carry_us = dist == 1;
                                    }
                                }

                                MapLocation loc = em_info.loc;
                                boolean can_carry_them = rc.canCarryRat(loc);
                                if (can_carry_us) {
                                    if (has_danger || !can_carry_them) {
                                        break try_carry;
                                    }

                                    has_danger = true;
                                }

                                if (can_carry_them) {
                                    carry_loc = loc;
                                }
                            }

                            if (carry_loc != null) {
                                // TODO: maybe don't carry if too low health
                                rc.canCarryRat(carry_loc);
                                return false;
                            }
                        } else if (carrying.getTeam() != team) try_throw: {
                            // TODO: if throwing against edge is bad, maybe don't do that?
                            // Probably wanna throw this guy
                            MapLocation loc = my_loc.add(my_dir);
                            if (rc.onTheMap(loc) && rc.senseMapInfo(loc).isPassable() && rc.senseRobotAtLocation(loc) == null) {
                                loc = loc.add(my_dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.throwRat();
                                    return false;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null) {
                                        if (rinfo.getTeam() != team) {
                                            rc.throwRat();
                                            return false;
                                        }
                                        break try_throw;
                                    }
                                }

                                // Hitting after two squares is worth it too
                                loc = loc.add(my_dir);
                                if (!rc.onTheMap(loc) || !rc.senseMapInfo(loc).isPassable()) {
                                    rc.throwRat();
                                    return false;
                                } else {
                                    RobotInfo rinfo = rc.senseRobotAtLocation(loc);
                                    if (rinfo != null && rinfo.getTeam() != team) {
                                        rc.throwRat();
                                        return false;
                                    }
                                }
                            }
                        } else {
                            // We are carrying an ally?
                            int max_enemy_health = 0;
                            for (int i = len; --i >= 0; ) {
                                EnemyMicroInfo em_info = em_infos[i];
                                if (em_info.can_see) {
                                    int health = em_infos[i].health;
                                    if (health > max_enemy_health) {
                                        max_enemy_health = health;
                                    }
                                }
                            }

                            if (my_health >= max_enemy_health && carrying.getHealth() >= max_enemy_health) {
                                // TODO: drop after nine rounds
                                // TODO: figure out optimal drop location
                                // Drop them behind us
                                if (rc.canDropRat(my_dir.opposite())) {
                                    rc.dropRat(my_dir.opposite());
                                }

                                return false;
                            }
                        }

                        // Try trap?
                        MapLocation best = null;
                        double max_ev = 0;

//                        for (Direction dir: new Direction[]{my_dir, my_dir.rotateLeft(), my_dir.rotateRight()}) {
//                            MapLocation loc = my_loc.add(dir);
//                            if (rc.canPlaceRatTrap(loc)) {
//                                double ev = 0;
//                                for (int i = len; --i >= 0; ) {
//                                    EnemyMicroInfo em_info = em_infos[i];
//                                    MapLocation e_loc = em_info.loc;
//                                    // No point in placing trap if they're adjacent to us?
//                                    if (!e_loc.isAdjacentTo(my_loc)) {
//                                        if (em_info.health > my_health && em_info.can_see) {
//                                            if (e_loc.add(e_loc.directionTo(my_loc)).isAdjacentTo(loc)) {
//                                                // They have more health so it's likely they'll come to us
//                                                ev += 1;
//                                                continue;
//                                            }
//                                        }
//
//                                        Direction e_dir = em_info.dir;
//                                        if (e_loc.add(e_dir).isAdjacentTo(loc)) {
//                                            ev += 0.9;
//                                        } else if (e_loc.add(e_dir.rotateLeft()).isAdjacentTo(loc)) {
//                                            ev += 0.6;
//                                        } else if (e_loc.add(e_dir.rotateRight()).isAdjacentTo(loc)) {
//                                            ev += 0.6;
//                                        }
//                                        // TODO: consider more cases if bytecode allows
//                                    }
//                                }
//
//                                if (ev > max_ev) {
//                                    best = loc;
//                                    max_ev = ev;
//                                }
//                            }
//                        }
//
//                        if (max_ev >= 1) {
//                            Unit.debug("Max ev", max_ev);
//                            rc.placeRatTrap(best);
//                            return false;
//                        }

                        // Plain old attacking
                        // TODO: more sophisticated priorities
                        EnemyMicroInfo best_enemy = null;
                        long score = 0;
                        for (int i = len; --i >= 0;) {
                            EnemyMicroInfo em_info = em_infos[i];
                            MapLocation loc = em_info.loc;
                            if (rc.canAttack(loc)) {
                                int health = em_info.health;
                                int cur_score = -health;
                                if (health < rc.getHealth()) {
                                    cur_score += 200;
                                } else {
                                    cur_score += 1000;
                                }
                                if (cur_score < score) {
                                    best_enemy = em_info;
                                    score = cur_score;
                                }
                            }
                        }

                        if (best_enemy != null) {
                            best_enemy.attack();
                        }

                        return false;
                    }
                } else {
                    if (turning_ready) {
                        // Can only turn
                        // This seems like extremely not useful
                        long left_count = 0, mid_count = 0, right_count = 0;
                        for (int i = len; --i >= 0;) {
                            EnemyMicroInfo em_info = em_infos[i];
                            if (em_info.can_see) {
                                switch (em_info.dist) {
                                    case 1:
                                    case 2:
                                        break;
                                    case 4:
                                    case 5:
                                    case 8:
                                        // I can't even do anything sophisticated involving enemy cooldowns...
                                        break;
                                    default:
                                        continue;
                                }

                                MapLocation cur = em_info.loc;
                                dirs_loop: for (int j = 8; --j >= 0;) {
                                    MapLocation next = cur.add(directions[j]);
                                    switch (next.distanceSquaredTo(my_loc)) {
                                        case 1:
                                        case 2:
                                            switch (my_loc.directionTo(next).ordinal() - my_dir_ordinal) {
                                                case 1:
                                                case -7:
                                                case 2:
                                                case -6:
                                                case 3:
                                                case -5:
                                                    ++left_count;
                                                    break dirs_loop;
                                            }
                                    }
                                }
                                dirs_loop: for (int j = 8; --j >= 0;) {
                                    MapLocation next = cur.add(directions[j]);
                                    switch (next.distanceSquaredTo(my_loc)) {
                                        case 1:
                                        case 2:
                                            switch (my_loc.directionTo(next).ordinal() - my_dir_ordinal) {
                                                default:
                                                    ++mid_count;
                                                    break dirs_loop;
                                                case -1:
                                                case 7:
                                                case 0:
                                                case 1:
                                                case -7:
                                            }
                                    }
                                }
                                dirs_loop: for (int j = 8; --j >= 0;) {
                                    MapLocation next = cur.add(directions[j]);
                                    switch (next.distanceSquaredTo(my_loc)) {
                                        case 1:
                                        case 2:
                                            switch (my_loc.directionTo(next).ordinal() - my_dir_ordinal) {
                                                case -3:
                                                case 5:
                                                case -2:
                                                case 6:
                                                case -1:
                                                case 7:
                                                    ++right_count;
                                                    break dirs_loop;
                                            }
                                    }
                                }
                            }
                        }

                        Unit.debug("L: " + left_count + " M: " + mid_count + " R: " + right_count);
                        if (mid_count <= left_count && mid_count <= right_count) {
                            // Might as well not turn to save cooldown
                            Unit.debug("Don't turn");
                            Combat.allowed_turn = false;
                            return false;
                        } else if (left_count == right_count) {
                            if (Rng.xss() < 0x40000000) {
                                rc.turn(my_dir.rotateLeft());
                            } else {
                                rc.turn(my_dir.rotateRight());
                            }
                        } else if (left_count < right_count) {
                            rc.turn(my_dir.rotateLeft());
                        } else {
                            rc.turn(my_dir.rotateRight());
                        }

                        return false;
                    } else {
                        // Ggs can't do anything
                        return false;
                    }
                }
            }
        }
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

        if (rc.isActionReady()) {
            // Prioritise throwing at enemy robots
            EnemyMicroInfo[] em_infos = Combat.em_infos;
            for (int i = n_enemies; --i >= 0; ) {
                // TODO: try more directions
                EnemyMicroInfo em_info = em_infos[i];
                MapLocation e_loc = em_info.loc;
                if (!rc.canSenseLocation(e_loc)) continue;
                if (rc.senseRobotAtLocation(e_loc) == null) continue;

                Direction dir = loc.directionTo(e_loc);
                MapLocation mid = e_loc.subtract(dir);
                if (rc.senseMapInfo(mid).isPassable()) {
                    RobotInfo robot_info = rc.senseRobotAtLocation(mid);
                    if (robot_info == null || robot_info.getID() == rc.getID()) {
                        MapLocation throw_loc = mid.subtract(dir);
                        Direction dir0 = loc.directionTo(throw_loc);
                        if (throw_loc.equals(loc)) {
                            if (rc.canTurn() || my_dir == dir0) {
                                Unit.debug("Throw at " + e_loc);
                                Unit.wall_target = e_loc;
                                Unit.throw_target = throw_loc;
                                best = e_loc;
                                break;
                            }
                        } else if (throw_loc.isAdjacentTo(loc)) {
                            if (rc.canMove(dir0)) {
                                if (rc.canTurn() || (my_dir == dir0 && my_dir == dir)) {
                                    Unit.debug("Throw at " + e_loc);
                                    Unit.wall_target = e_loc;
                                    Unit.throw_target = throw_loc;
                                    best = e_loc;
                                    break;
                                }
                            }
                        }
                    }
                }

                dir = loc.directionTo(e_loc).rotateLeft();
                mid = e_loc.subtract(dir);
                if (rc.canSenseLocation(mid) && rc.senseMapInfo(mid).isPassable()) {
                    RobotInfo robot_info = rc.senseRobotAtLocation(mid);
                    if (robot_info == null || robot_info.getID() == rc.getID()) {
                        MapLocation throw_loc = mid.subtract(dir);
                        Direction dir0 = loc.directionTo(throw_loc);
                        if (throw_loc.equals(loc)) {
                            if (rc.canTurn() || my_dir == dir0) {
                                Unit.debug("Throw at " + e_loc);
                                Unit.wall_target = e_loc;
                                Unit.throw_target = throw_loc;
                                best = e_loc;
                                break;
                            }
                        } else if (throw_loc.isAdjacentTo(loc)) {
                            if (rc.canMove(dir0)) {
                                if (rc.canTurn() || (my_dir == dir0 && my_dir == dir)) {
                                    Unit.debug("Throw at " + e_loc);
                                    Unit.wall_target = e_loc;
                                    Unit.throw_target = throw_loc;
                                    best = e_loc;
                                    break;
                                }
                            }
                        }
                    }
                }

                dir = loc.directionTo(e_loc).rotateRight();
                mid = e_loc.subtract(dir);
                if (rc.canSenseLocation(mid) && rc.senseMapInfo(mid).isPassable()) {
                    RobotInfo robot_info = rc.senseRobotAtLocation(mid);
                    if (robot_info == null || robot_info.getID() == rc.getID()) {
                        MapLocation throw_loc = mid.subtract(dir);
                        Direction dir0 = loc.directionTo(throw_loc);
                        if (throw_loc.equals(loc)) {
                            if (rc.canTurn() || my_dir == dir0) {
                                Unit.debug("Throw at " + e_loc);
                                Unit.wall_target = e_loc;
                                Unit.throw_target = throw_loc;
                                best = e_loc;
                                break;
                            }
                        } else if (throw_loc.isAdjacentTo(loc)) {
                            if (rc.canMove(dir0)) {
                                if (rc.canTurn() || (my_dir == dir0 && my_dir == dir)) {
                                    Unit.debug("Throw at " + e_loc);
                                    Unit.wall_target = e_loc;
                                    Unit.throw_target = throw_loc;
                                    best = e_loc;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (best == null) {
            long score = 1L << 31;
            for (Direction cur : Unit.directions) {
                MapLocation mid = loc.add(cur);
                if (rc.onTheMap(mid)) {
                    if (pass[mid.y].charAt(mid.x) == '1') {
                        MapLocation wall = mid.add(cur);
                        if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                            Unit.debug("Considering " + wall);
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
        } else {
            Direction dir1 = Unit.throw_target.directionTo(Unit.wall_target);
            if (!loc.equals(Unit.throw_target)) {
                Direction dir0 = loc.directionTo(Unit.throw_target);
                if (dir0 == dir1) {
                    if (my_dir != dir0) {
                        rc.turn(dir0);
                    }

                    rc.move(dir0);
                } else {
                    rc.move(dir0);

                    if (my_dir != dir1) {
                        rc.turn(dir1);
                    }
                }
            } else {
                if (my_dir != dir1) {
                    rc.turn(dir1);
                }
            }

            rc.throwRat();
            return;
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
                boolean[] good_dir = Throwing.good_dir;
                int i = my_dir.ordinal();
                if (good_dir[i]) {
                    if (rc.canMove(my_dir)) {
                        rc.move(my_dir);
                    }
                } else if (rc.canTurn()) {
                    if (throw_target != null) {
                    boolean[][] good_dir_dir = Throwing.good_dir_dir;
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
                        Unit.debug("Correct dir for " + wall_target);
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

        if (!rc.canCarryRat(enemy_target) && rc.isMovementReady()) movement: {
            MapLocation my_loc = rc.getLocation();
            Direction my_dir = rc.getDirection();

            if (rc.isActionReady() && enemy_info.getHealth() < rc.getHealth()) {
                Direction[] directions = Unit.directions;
                Unit.debug("Try going straight");
                long score = 0;
                Direction best = null;
                boolean[] good_dir = Throwing.good_dir;
                if (rc.canTurn()) {
                    for (int i = 8; --i >= 0; ) {
                        Direction dir = directions[i];
                        if (rc.canMove(dir)) {
                            MapLocation next = my_loc.add(dir);
                            if (next.isAdjacentTo(enemy_target)) {
                                long cur_score = Rng.mcg();
                                if (dir == my_dir) {
                                    cur_score |= 1L << 31;
                                }
                                switch (next.directionTo(enemy_target).ordinal() - dir.ordinal()) {
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                        cur_score |= 2L << 33;
                                        break;
                                    default:
                                        cur_score |= 1L << 33;
                                }
                                if (good_dir[dir.ordinal()]) {
                                    cur_score |= 1L << 32;
                                }
                            }
                        }
                    }
                } else {
                    for (int i = 8; --i >= 0; ) dir_loop: {
                        Direction dir = directions[i];
                        if (rc.canMove(dir)) {
                            MapLocation next = my_loc.add(dir);
                            if (next.isAdjacentTo(enemy_target)) {
                                switch (next.directionTo(enemy_target).ordinal() - my_dir.ordinal()) {
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                        long cur_score = Rng.mcg();
                                        if (good_dir[dir.ordinal()]) {
                                            cur_score |= 1L << 32;
                                        }
                                        if (dir == my_dir) {
                                            cur_score |= 1L << 31;
                                        }
                                        if (cur_score >= score) {
                                            best = dir;
                                            score = cur_score;
                                        }
                                }
                            }
                        }
                    }
                }

                if (best != null) {
                    if (rc.canTurn() && best != my_dir) {
                        MapLocation next = my_loc.add(best);
                        switch (next.directionTo(enemy_target).ordinal() - best.ordinal()) {
                            case -1:
                            case 7:
                            case 0:
                            case 1:
                            case -7:
                                rc.turn(best);
                        }
                    }

                    rc.move(best);
                    my_loc = rc.getLocation();
                    if (!rc.canSenseLocation(enemy_target)) {
                        rc.turn(my_loc.directionTo(enemy_target));
                    }
                    my_dir = rc.getDirection();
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

        if (rc.canCarryRat(enemy_target)) {
            rc.carryRat(enemy_target);
            for (int i = n_enemies; --i >= 0;) {
                if (em_infos[i].loc.equals(enemy_target)) {
                    --n_enemies;
                    em_infos[i] = em_infos[n_enemies];
                    break;
                }
            }
            System.out.println("Picked up " + enemy_target + " from " + rc.getLocation());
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
//        return Math.min(2 * (raw_cheese + num_enemy_cheese + Math.min(1, Unit.cost_when_born)), global_cheese / 10);
        return 0;
    }

    public static void attack(MapLocation target) throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        if (try_pick_up_enemy(target, false)) return;

        RobotInfo[] enemy_infos = Unit.enemy_infos;
        MapLocation best = null;
        double bestscore = 0;
        Unit.debug("Try trap " + target);
//        for(MapInfo map_info : Unit.map_infos) {
//            MapLocation temp = map_info.getMapLocation();
//            if(rc.canPlaceRatTrap(temp)) {
//                double score = 0;
//                for(RobotInfo enemy_info : enemy_infos) {
//                    MapLocation e_loc = enemy_info.getLocation();
//                    Direction e_dir = enemy_info.getDirection();
//                    int val = enemy_info.getRawCheeseAmount() + 15;
//                    if (temp.isAdjacentTo(e_loc)) {
//                        int diff = e_dir.ordinal() - e_loc.directionTo(temp).ordinal();
//                        switch (diff) {
//                            case 0:
//                                score += val;
//                                break;
//                            case 1:
//                            case -1:
//                            case 7:
//                            case -7:
//                                score += 0.9 * val;
//                                break;
//                            case 2:
//                            case -2:
//                            case 6:
//                            case -6:
//                                score += 0.6 * val;
//                                break;
//                            case 3:
//                            case -3:
//                            case 5:
//                            case -5:
//                                score += 0.2 * val;
//                        }
//                    } else {
//                        MapLocation next = e_loc.add(e_dir);
//                        if (next.isAdjacentTo(temp)) {
//                            int diff = e_dir.ordinal() - next.directionTo(temp).ordinal();
//                            switch (diff) {
//                                case 0:
//                                    score += 0.6 * val;
//                                    break;
//                                case 1:
//                                case -1:
//                                case 7:
//                                case -7:
//                                    score += 0.4 * val;
//                                    break;
//                                case 2:
//                                case -2:
//                                case 6:
//                                case -6:
//                                    score += 0.2 * val;
//                            }
//                        }
//                    }
//                }
//                if(score > bestscore) {
//                    bestscore = score;
//                    best = temp;
//                }
//            }
//        }
        boolean should_move = true;
//        if(bestscore + rc.getRawCheese() >= 32 && best != null) {
//            rc.placeRatTrap(best);
//            Unit.debug("Placed trap " + best);
//            should_move = false;
//        }

        RobotInfo enemy_info = null;
        if(rc.canSenseLocation(target)) {
            enemy_info = rc.senseRobotAtLocation(target);
            if (enemy_info != null) {
                if (enemy_info.type == UnitType.RAT_KING) {
                    target = enemy_info.getLocation().subtract(loc.directionTo(target));
                }
            }
        }

        int cheese_score = cheese_score(enemy_info == null ? 0 : enemy_info.getRawCheeseAmount());
        Unit.debug("Cheese score: " + cheese_score);

        Direction[] directions = Unit.directions;
        if (loc.isAdjacentTo(target)) {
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

            if (!should_move) return;

            // TODO: randomise
            for (int i = 8; --i >= 0;) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation next = loc.add(dir);
                    if (next.distanceSquaredTo(target) == 4) {
                        // Two cardinal away. Perfect
                        rc.move(dir);
                        dir = next.directionTo(target);
                        if (rc.getDirection() != dir && rc.canTurn()) {
                            rc.turn(dir);
                        }
                        return;
                    }
                }
            }

            // TODO: randomise
            for (int i = 8; --i >= 0;) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation next = loc.add(dir);
                    if (next.distanceSquaredTo(target) == 2) {
                        // Diagonal is pretty good
                        rc.move(dir);
                        dir = next.directionTo(target);
                        if (rc.getDirection() != dir && rc.canTurn()) {
                            rc.turn(dir);
                        }
                        return;
                    }
                }
            }
        } else if (should_move) {
            // TODO: randomise
            EnemyMicroInfo[] em_infos = Combat.em_infos;
            dir_loop: for (int i = 8; --i >= 0;) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation next = loc.add(dir);
                    if (next.distanceSquaredTo(target) == 2) {
                        // Diagonal is pretty good
                        Direction will_face = next.directionTo(target);
                        for (int j = Combat.n_enemies; --j >= 0;) {
                            EnemyMicroInfo em_info = em_infos[j];
                            if (is_visible(next, em_info.loc, em_info.dir) && !is_visible(em_info.loc, next, will_face)) {
                                continue dir_loop;
                            }
                        }
                        rc.move(dir);
                        loc = next;
                        break;
                    }
                }
            }

            if (loc.distanceSquaredTo(target) == 4) try_move_cardinal: {
                Direction dir = loc.directionTo(target);
                if (rc.canMove(dir)) {
                    should_move = enemy_info != null && !is_visible(loc, target, enemy_info.getDirection());
                    if (!should_move) {
                        MapLocation left = loc.add(dir.rotateLeft());
                        MapLocation right = loc.add(dir.rotateRight());
                        boolean left_otm = rc.onTheMap(left), right_otm = rc.onTheMap(right);
                        if ((left_otm && !rc.canSenseLocation(left)) || (right_otm && !rc.canSenseLocation(right))) {
                            if (rc.canTurn()) {
                                rc.turn(dir);
                            } else {
                                break try_move_cardinal;
                            }
                        }

                        should_move = (!left_otm || !rc.senseMapInfo(left).isPassable()) && (!right_otm || !rc.senseMapInfo(right).isPassable());
                    }

                    if (should_move) {
                        if (rc.getDirection() != dir && rc.canTurn()) {
                            rc.turn(dir);
                        }

                        rc.move(dir);
                    }
                }
            } else {
                // TODO: randomise
                for (int i = 8; --i >= 0;) {
                    Direction dir = directions[i];
                    if (rc.canMove(dir)) {
                        MapLocation next = loc.add(dir);
                        if (next.distanceSquaredTo(target) == 4) {
                            // Move to cardinal two away. If we're in a tunnel, can move forward next turn
                            if (rc.canTurn() && dir != rc.getDirection()) {
                                if (is_visible(target, next, dir) && enemy_info != null && !is_visible(next, target, enemy_info.getDirection())) {
                                    rc.turn(dir);
                                }
                            }
                            rc.move(dir);
                            loc = next;
                            break;
                        }
                    }
                }
            }

            if (loc.distanceSquaredTo(target) > 4) {
                if (!Bfs.move_to_adj(target)) {
                    Unit.debug("Can't move");
                }
            }
        }

        if (!rc.canSenseLocation(target)) {
            Direction dir = loc.directionTo(target);
            if (rc.getDirection() != dir && rc.canTurn()) {
                rc.turn(dir);
            }
        }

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

    public static void attack_danger(MapLocation danger) throws Exception {
        RobotController rc = Unit.rc;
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

                    attack(danger);
                }
            }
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
