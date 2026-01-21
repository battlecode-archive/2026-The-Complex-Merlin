package lactosetolerantalexa;

import battlecode.common.*;
import com.fasterxml.jackson.core.JsonStreamContext;

/**
 * If carrying ally:
 * - You should put them down
 * If carrying enemy:
 * - If you can move to a location where you can throw at a known enemy and not be picked up by anyone, do that
 * - If there is an enemy you remember but can't see and you can move to a location where you can throw at them, turn first and check again
 * - If there is an enemy you remember but can't see but you can't move to a location where you can throw, turn towards them
 * - If you only have ~5 turns left of carrying nav to wall and throw
 * - Otherwise walk in the general direction of enemy

// * If you can see a trap
// * - try to go to a location where the enemy coming toward you would activate the trap
// * Else if there are a lot of enemies
// * - Put a trap between you and them
 // ?? maybe

 * For each enemy you can see:
 * - If you have more health than them, try move to an adj safe pose
 * For each enemy you can see:
 * - Try move to an adj safe pose where they can't see you
 * If we can carry an enemy, do so
 * If we can attack an enemy, do so
 * If we can act:
 * - Move to a safe loc
 * - If we can't reach anyone, minimise distance to closest
 * - Tiebreak: maximise sum of enemy distances
 * - Attack
 * Else:
 * - Move to a safe loc that maximises sum of enemy distances
 */

public class Combat {
    public static boolean allowed_turn;
    public static EnemyMicroInfo[] em_infos = new EnemyMicroInfo[30], king_infos = new EnemyMicroInfo[5];
    public static int n_enemies, n_kings;
    public static MapLocation danger;
    public static int danger_expiry = 0, health;
    public static MapLocation carried_loc = null;
    public static StringBuilder ids = new StringBuilder();
    public static MapLocation wall_target, throw_target, predicted_king, prev;
    public static int idleness;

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

    public static void compute_em_infos(boolean sense) throws GameActionException {
        var rc = Unit.rc;
        var my_loc = Unit.rc.getLocation();
        if (sense) {
            Unit.enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        }
        var enemy_infos = Unit.enemy_infos;
        var em_infos = Combat.em_infos;
        var king_infos = Combat.king_infos;
        var ids = Combat.ids;
        int n_enemies = Combat.n_enemies, n_kings = 0;

        for (int i = enemy_infos.length; --i >= 0;) {
            if(n_enemies >= 30) break;
            var enemy_info = enemy_infos[i];
            switch (enemy_info.getType()) {
                case RAT_KING:
                    king_infos[n_kings++] = new EnemyMicroInfo(enemy_info);
                    predicted_king = enemy_info.getLocation();
                    break;
                case BABY_RAT:
                    // TODO: why does checking reachability make our bot so bad??
                    char id = (char) (enemy_info.getID() - 10000);
                    int idx = ids.indexOf(String.valueOf(id));
                    switch (idx) {
                        default:
                            em_infos[idx] = new EnemyMicroInfo(enemy_info);
                            break;
                        case -1:
                            em_infos[n_enemies++] = new EnemyMicroInfo(enemy_info);
                            ids.append(id);
                    }
            }
        }

        // Check all remembered enemies still exist, if possible
        for (int i = n_enemies; --i >= 0;) {
            var em_info = em_infos[i];
            var e_loc = em_info.loc;
            var remove = !e_loc.isWithinDistanceSquared(my_loc, 20);
            if (!remove && rc.canSenseLocation(e_loc)) {
                // TODO: this is weird
                if(!rc.canSenseRobotAtLocation(e_loc)) remove = true;
                else {
                    var r_info = rc.senseRobotAtLocation(e_loc);
                    remove = r_info == null || ids.charAt(i) + 10000 != r_info.getID()
                            || e_loc.equals(my_loc) || e_loc.isWithinDistanceSquared(my_loc, 2) && rc.canMove(my_loc.directionTo(e_loc));
                }
            }

            if (remove) {
                --n_enemies;
                em_infos[i] = em_infos[n_enemies];
                ids.setCharAt(i, ids.charAt(n_enemies));
                ids.deleteCharAt(n_enemies);
            }
        }

        assert(ids.length() == n_enemies);
        Unit.indicator += "\n";
        for(int i = 0; i < n_enemies; i++) {
            Unit.indicator += ((int)ids.charAt(i)) + " ";
        }
        Unit.indicator += "\n";

        Combat.n_enemies = n_enemies;
        Combat.n_kings = n_kings;
    }

    public static void update() throws Exception {
        RobotController rc = Unit.rc;

        Combat.allowed_turn = true;

        var my_loc = rc.getLocation();
        if (my_loc.equals(prev)) {
            ++idleness;
        } else {
            idleness = 0;
            prev = my_loc;
        }

        AttackCommunication.read_squeaks();
        Combat.compute_em_infos(true);
    }

    public static boolean combat() throws Exception {
        RobotController rc = Unit.rc;
        Team team = rc.getTeam();
        Direction[] directions = Unit.directions;
        int my_health = rc.getHealth();
        MapLocation my_loc = rc.getLocation();
        Direction my_dir = rc.getDirection();
        int my_dir_ord = my_dir.ordinal();
        int my_id = rc.getID();
        int n_enemies = Combat.n_enemies;
        var em_infos = Combat.em_infos;
        int n_kings = Combat.n_kings;
        var king_infos = Combat.king_infos;

        RobotInfo carrying = rc.getCarrying();
        if ((carrying == null || carrying.getTeam() == rc.getTeam()) && n_enemies == 0) return true;

        Safety.update(rc, my_loc.x, my_loc.y);
        var safe_pose = Safety.safe_pose;
        var safe_loc = Safety.safe_loc;

        Throwing.compute_throw_locs();
        var throw_pose = Throwing.throw_pose;
        var throw_loc = Throwing.throw_loc;

        if (carrying != null) {
            if (carrying.getTeam() == team) {
                // Try and put them down
                int furthest = 0;
                Direction best = null;
                for (int i = 8; --i >= 0;) {
                    Direction dir = directions[i];
                    if (rc.canDropRat(dir)) {
                        MapLocation next = my_loc.add(dir);
                        int score = 0;
                        for (int j = n_enemies; --j >= 0; ) {
                            score += em_infos[j].loc.distanceSquaredTo(next);
                        }
                        if (score > furthest) {
                            best = dir;
                            furthest = score;
                        }
                    }
                }

                if (best != null) {
                    Carrying.drop(best);
                }
            } else {
                Unit.debug("Carrying enemy");
                if (rc.isActionReady()) {
                    Unit.debug("Try throw at enemy");
                    if (rc.canTurn()) try_throw: {
                        for (int i = n_kings; --i >= 0;) {
                            var k_info = king_infos[i];
                            var k_loc = k_info.loc;
                            for (int j = 9; --j >= 0;) {
                                var dir0 = directions[j];
                                if (safe_loc[j]) {
                                    var throw_target = my_loc.add(dir0);
                                    var dir1 = throw_target.directionTo(k_loc);
                                    var safe_dir = safe_pose[j];
                                    switch (throw_target.distanceSquaredTo(k_loc)) {
                                        case 10:
                                            // 10 is special lol
                                            // This will be different to dir1
                                            var dir = throw_target.directionTo(k_loc.subtract(dir1));
                                            var mid = throw_target.add(dir);
                                            if (safe_dir[dir.ordinal()] && rc.canSenseLocation(mid) && rc.sensePassability(mid)) {
                                                var r_info = rc.senseRobotAtLocation(mid);
                                                if (r_info == null || r_info.getID() == my_id) {
                                                    if (j < 8) {
                                                        rc.move(dir0);
                                                    }
                                                    if (my_dir != dir) {
                                                        rc.turn(dir);
                                                    }
                                                    rc.throwRat();
                                                    return false;
                                                }
                                            }
                                        case 9:
                                        case 13:
                                        case 18:
                                            mid = throw_target.add(dir1);
                                            if (safe_dir[dir1.ordinal()] && rc.canSenseLocation(mid) && rc.sensePassability(mid)) {
                                                var r_info = rc.senseRobotAtLocation(mid);
                                                if (r_info == null || r_info.getID() == my_id) {
                                                    if (j < 8) {
                                                        rc.move(dir0);
                                                    }
                                                    if (my_dir != dir1) {
                                                        rc.turn(dir1);
                                                    }
                                                    rc.throwRat();
                                                    return false;
                                                }
                                            }
                                    }
                                }
                            }
                        }

                        for (int i = n_enemies; --i >= 0; ) {
                            var em_info = em_infos[i];
                            var loc = em_info.loc;
                            var dir = my_loc.directionTo(loc);
                            long mask = Safety.get_mask(loc.x - my_loc.x, loc.y - my_loc.y);
                            for (Direction dir0 : new Direction[]{dir, dir.rotateLeft(), dir.rotateRight()}) {
                                var mid = loc.subtract(dir0);
                                var throw_target = mid.subtract(dir0);
                                if (throw_target.isAdjacentTo(my_loc)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid)) {
                                        if (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc)) {
                                            Direction dir1 = my_loc.directionTo(throw_target);
                                            // Check safety
                                            Unit.debug("Try", dir1, dir0, "at", loc);
                                            int diff = em_info.health - my_health;
                                            if (diff > 0) {
                                                if (diff <= 46 && rc.canMove(dir1) && Safety.safe_excluding_higher(dir1.ordinal(), dir0.ordinal(), mask)) {
                                                    // Is safe!
                                                    if (dir1 != Direction.CENTER) {
                                                        rc.move(dir1);
                                                    }
                                                    if (my_dir != dir0) {
                                                        rc.turn(dir0);
                                                    }
                                                    var r_info = rc.senseRobotAtLocation(loc);
                                                    if (r_info == null || r_info.getTeam() == team) {
                                                        return false;
                                                    } else {
                                                        Throwing.throwRat();
                                                        break try_throw;
                                                    }
                                                }
                                            } else {
                                                if (safe_pose[dir1.ordinal()][dir0.ordinal()]) {
                                                    // Is safe!
                                                    if (dir1 != Direction.CENTER) {
                                                        rc.move(dir1);
                                                    }
                                                    if (my_dir != dir0) {
                                                        rc.turn(dir0);
                                                    }
                                                    var r_info = rc.senseRobotAtLocation(loc);
                                                    if (r_info == null || r_info.getTeam() == team) {
                                                        return false;
                                                    } else {
                                                        Throwing.throwRat();
                                                        break try_throw;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        for (int i = n_kings; --i >= 0;) {
                            var k_info = king_infos[i];
                            var k_loc = k_info.loc;
                            for (int j = 9; --j >= 0;) {
                                var dir0 = directions[j];
                                if (safe_pose[j][my_dir_ord]) {
                                    var throw_target = my_loc.add(dir0);
                                    var mid = throw_target.add(my_dir);
                                    if (mid.add(dir0).isAdjacentTo(k_loc) && rc.onTheMap(mid) && rc.sensePassability(mid)) {
                                        if (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc)) {
                                            rc.move(dir0);
                                            rc.throwRat();
                                            return false;
                                        }
                                    }
                                }
                            }
                        }

                        // No need to check existence since these should all be sensible
                        for (int i = n_enemies; --i >= 0; ) {
                            var em_info = em_infos[i];
                            var loc = em_info.loc;
                            var mid = loc.subtract(my_dir);
                            var throw_target = mid.subtract(my_dir);
                            long mask = Safety.get_mask(loc.x - my_loc.x, loc.y - my_loc.y);
                            if (throw_target.isAdjacentTo(my_loc)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                    Direction dir1 = my_loc.directionTo(throw_target);
                                    // Check safety
                                    int diff = em_info.health - my_health;
                                    if (diff > 0) {
                                        if (diff <= 46 && rc.canMove(dir1) && Safety.safe_excluding_higher(dir1.ordinal(), my_dir_ord, mask)) {
                                            // Is safe!
                                            if (dir1 != Direction.CENTER) {
                                                rc.move(dir1);
                                            }
                                            Throwing.throwRat();
                                            break;
                                        }
                                    } else {
                                        if (safe_pose[dir1.ordinal()][my_dir_ord]) {
                                            // Is safe!
                                            if (dir1 != Direction.CENTER) {
                                                rc.move(dir1);
                                            }
                                            Throwing.throwRat();
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!rc.isMovementReady()) return false;

                // TODO: turn towards enemies you can't see
                if (rc.getRoundNum() + 3 >= Carrying.expiry || (predicted_king == null && n_enemies == 0)) {
                    Unit.debug("Must find wall, expiry at", Carrying.expiry);
                    if (!rc.isActionReady()) return false;

                    // Find wall
                    if (throw_loc[8]) {
                        var mid = my_loc.add(my_dir);
                        var wall = mid.add(my_dir);
                        if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                            if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                Throwing.throwRat();
                                return false;
                            }
                        }

                        if (rc.canTurn()) {
                            var dir = my_dir.rotateLeft();
                            mid = my_loc.add(dir);
                            wall = mid.add(dir);
                            if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                    rc.turn(dir);
                                    Throwing.throwRat();
                                    return false;
                                }
                            }

                            dir = my_dir.rotateRight();
                            mid = my_loc.add(dir);
                            wall = mid.add(dir);
                            if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                    rc.turn(dir);
                                    Throwing.throwRat();
                                    return false;
                                }
                            }

                            var cur_throw_pose = throw_pose[8];
                            dirs_loop: for (int i = 8; --i >= 0;) {
                                if (cur_throw_pose[i]) {
                                    switch (i - my_dir_ord) {
                                        default:
                                            my_dir = directions[i];
                                            rc.turn(my_dir);
                                            mid = my_loc.add(my_dir);
                                            wall = mid.add(my_dir);
                                            if (rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                                    Throwing.throwRat();
                                                    return false;
                                                }
                                            }
                                            break dirs_loop;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                            }
                        }
                    }

                    if (rc.canTurn()) {
                        if (!rc.isMovementReady()) throw new Exception("Impossib");
                        for (int i = 9; --i >= 0;) {
                            if (throw_loc[i] && !rc.canMove(directions[i])) {
                                throw new Exception("Impossible");
                            }
                        }
                        for (int i = 8; --i >= 0; ) {
                            if (throw_pose[i][i]) {
                                my_dir = directions[i];
                                rc.turn(my_dir);
                                rc.move(my_dir);
                                var mid = my_loc.add(my_dir);
                                if (rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                    var wall = mid.add(my_dir);
                                    if (rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                        Throwing.throwRat();
                                    }
                                }

                                return false;
                            }

                            if (throw_loc[i]) {
                                rc.move(directions[i]);

                                var mid = my_loc.add(my_dir);
                                var wall = mid.add(my_dir);
                                if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                        Throwing.throwRat();
                                        return false;
                                    }
                                }

                                var dir = my_dir.rotateLeft();
                                mid = my_loc.add(dir);
                                wall = mid.add(dir);
                                if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                        rc.turn(dir);
                                        Throwing.throwRat();
                                        return false;
                                    }
                                }

                                dir = my_dir.rotateRight();
                                mid = my_loc.add(dir);
                                wall = mid.add(dir);
                                if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                        rc.turn(dir);
                                        Throwing.throwRat();
                                        return false;
                                    }
                                }

                                var cur_throw_pose = throw_pose[i];
                                dirs_loop: for (int j = 8; --j >= 0;) {
                                    if (cur_throw_pose[i]) {
                                        switch (j - my_dir_ord) {
                                            default:
                                                my_dir = directions[j];
                                                rc.turn(my_dir);
                                                mid = my_loc.add(my_dir);
                                                wall = mid.add(my_dir);
                                                if (rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                                        Throwing.throwRat();
                                                        return false;
                                                    }
                                                }
                                                break dirs_loop;
                                            case -1:
                                            case 7:
                                            case 0:
                                            case 1:
                                            case -7:
                                        }
                                    }
                                }

                                return false;
                            }
                        }
                    } else {
                        for (int i = 8; --i >= 0;) {
                            if (throw_pose[i][my_dir_ord]) {
                                rc.move(directions[i]);
                                var mid = my_loc.add(my_dir);
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                    var wall = mid.add(my_dir);
                                    if (rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                        Throwing.throwRat();
                                        return false;
                                    }
                                }

                                return false;
                            }
                        }
                    }

                    if (wall_target == null) {
                        wall_target = WallFinder.find_wall();
                        if (wall_target != null) {
                            MapLocation best = null;
                            int closest = 10000;
                            var pass = Unit.pass;
                            for (int i = 8; --i >= 0;) {
                                var dir = directions[i];
                                var throw_target = wall_target.subtract(dir).subtract(dir);
                                if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                    int dist = my_loc.distanceSquaredTo(throw_target);
                                    if (dist < closest) {
                                        best = throw_target;
                                        closest = dist;
                                    }
                                }
                            }

                            throw_target = best;
                        }
                    }

                    if (throw_target != null) {
                        Movement.urgent = true;
                        if (!Bfs.move(throw_target)) {
                            Unit.nav.move(throw_target);
                        }
                    } else if (rc.isActionReady()) {
                        // Just yeet them
                        var next = my_loc.add(my_dir);
                        if (rc.onTheMap(next) && rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null) {
                            next = next.add(my_dir);
                            if (!rc.onTheMap(next) || (rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null)) {
                                Throwing.throwRat();
                                return false;
                            }
                        }

                        if (rc.canTurn()) {
                            var dir = my_dir.rotateLeft();
                            next = my_loc.add(dir);
                            if (rc.onTheMap(next) && rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null) {
                                next = next.add(dir);
                                if (!rc.onTheMap(next) || (rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null)) {
                                    rc.turn(dir);
                                    Throwing.throwRat();
                                    return false;
                                }
                            }

                            dir = my_dir.rotateRight();
                            next = my_loc.add(dir);
                            if (rc.onTheMap(next) && rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null) {
                                next = next.add(dir);
                                if (!rc.onTheMap(next) || (rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null)) {
                                    rc.turn(dir);
                                    Throwing.throwRat();
                                    return false;
                                }
                            }
                        }
                    }

                    return false;
                } else {
                    // Move towards enemy
                    if (n_enemies == 0) {
                        Movement.urgent = true;
                        Unit.nav.move(predicted_king);
                    } else {
                        int closest = 1000000;
                        Direction best = null;
                        dirs_loop: for (int i = 9; --i >= 0;) {
                            Direction dir = directions[i];
                            if (safe_loc[i] && (safe_pose[i][my_dir_ord] || rc.canTurn())) {
                                int score = 0;
                                MapLocation next = my_loc.add(dir);
                                for (int j = n_enemies; --j >= 0;) {
                                    int dist = em_infos[j].loc.distanceSquaredTo(next);
                                    if (dist < 8) continue dirs_loop;
                                    score += dist;
                                }
                                if (score < closest) {
                                    best = dir;
                                    closest = score;
                                }
                            }
                        }

                        if (best != null) {
                            var safe_dir = safe_pose[best.ordinal()];
                            if (best != Direction.CENTER) {
                                rc.move(best);
                            }

                            if (!safe_dir[my_dir_ord]) {
                                // TODO: pick the best
                                for (int i = 8; --i >= 0;) {
                                    if (safe_dir[i]) {
                                        rc.turn(directions[i]);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (n_enemies == 0) return false;

        if (rc.isActionReady()) {
            if (rc.isMovementReady()) {
                if (rc.canTurn()) {
                    long best_score = 0;
                    MapLocation best_e_loc = null;
                    Direction best_dir0 = null, best_dir1 = null;
                    for (int i = n_enemies; --i >= 0; ) {
                        var em_info = em_infos[i];
                        var e_loc = em_info.loc;
                        int health = em_info.health;
                        long mask = Safety.get_mask(e_loc.x - my_loc.x, e_loc.y - my_loc.y);
                        if (health > my_health) {
                            Direction dir = my_loc.directionTo(e_loc);
                            if (my_loc.isAdjacentTo(e_loc)) {
                                int ordinal = dir.ordinal();
                                switch (ordinal - em_info.dir.ordinal()) {
                                    default:
                                        if (Safety.safe_excluding_higher(8, ordinal, mask)) {
                                            long score = 5L << 31;
                                            if (dir == my_dir) {
                                                score |= 1L << 37;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = Direction.CENTER;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir;
                                                best_score = score;
                                            }
                                        }

                                        if (Safety.safe_excluding_higher(8, (ordinal + 1) % 8, mask)) {
                                            long score = 4L << 31;
                                            var dir1 = dir.rotateRight();
                                            if (dir1 == my_dir) {
                                                score |= 1L << 37;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = Direction.CENTER;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir1;
                                                best_score = score;
                                            }
                                        }

                                        if (Safety.safe_excluding_higher(8, (ordinal + 7) % 8, mask)) {
                                            long score = 4L << 31;
                                            var dir1 = dir.rotateLeft();
                                            if (dir1 == my_dir) {
                                                score |= 1L << 37;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = Direction.CENTER;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir1;
                                                best_score = score;
                                            }
                                        }
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                }
                            }
                            for (Direction dir0: new Direction[]{dir, dir.rotateLeft(), dir.rotateRight()}) {
                                if (rc.canMove(dir0)) {
                                    var next = my_loc.add(dir0);
                                    if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                        Direction dir1 = next.directionTo(e_loc);
                                        int ord0 = dir0.ordinal(), ord1 = dir1.ordinal();
                                        switch (ord1 - em_info.dir.ordinal()) {
                                            default:
                                                if (Safety.safe_excluding_higher(ord0, ord1, mask)) {
                                                    long score = 5L << 31;
                                                    if (dir0 == dir1 || dir0 == my_dir) {
                                                        score |= 1L << 36;
                                                    }
                                                    if (score > best_score) {
                                                        best_dir0 = dir0;
                                                        best_e_loc = e_loc;
                                                        best_dir1 = dir1;
                                                        best_score = score;
                                                    }
                                                }

                                                if (Safety.safe_excluding_higher(ord0, (ord1 + 1) % 8, mask)) {
                                                    long score = 4L << 31;
                                                    var cur_dir1 = dir1.rotateRight();
                                                    if (dir0 == cur_dir1 || dir0 == my_dir) {
                                                        score |= 1L << 36;
                                                    }
                                                    if (score > best_score) {
                                                        best_dir0 = dir0;
                                                        best_e_loc = e_loc;
                                                        best_dir1 = cur_dir1;
                                                        best_score = score;
                                                    }
                                                }

                                                if (Safety.safe_excluding_higher(ord0, (ord1 + 7) % 8, mask)) {
                                                    long score = 4L << 31;
                                                    var cur_dir1 = dir1.rotateLeft();
                                                    if (dir0 == cur_dir1 || dir0 == my_dir) {
                                                        score |= 1L << 36;
                                                    }
                                                    if (score > best_score) {
                                                        best_dir0 = dir0;
                                                        best_e_loc = e_loc;
                                                        best_dir1 = cur_dir1;
                                                        best_score = score;
                                                    }
                                                }
                                            case -5:
                                            case -4:
                                            case -3:
                                            case 3:
                                            case 4:
                                            case 5:
                                        }
                                    }
                                }
                            }
                        } else if (health < my_health) {
                            Direction dir = my_loc.directionTo(e_loc);
                            if (my_loc.isAdjacentTo(e_loc)) {
                                int ordinal = dir.ordinal();
                                if (Safety.safe_excluding_lower(8, ordinal, mask)) {
                                    long score = 5L << 31;
                                    if (dir == my_dir) {
                                        score |= 1L << 37;
                                    }
                                    if (score > best_score) {
                                        best_dir0 = Direction.CENTER;
                                        best_e_loc = e_loc;
                                        best_dir1 = dir;
                                        best_score = score;
                                    }
                                }

                                if (Safety.safe_excluding_lower(8, (ordinal + 1) % 8, mask)) {
                                    long score = 4L << 31;
                                    var dir1 = dir.rotateRight();
                                    if (dir1 == my_dir) {
                                        score |= 1L << 37;
                                    }
                                    if (score > best_score) {
                                        best_dir0 = Direction.CENTER;
                                        best_e_loc = e_loc;
                                        best_dir1 = dir1;
                                        best_score = score;
                                    }
                                }

                                if (Safety.safe_excluding_lower(8, (ordinal + 7) % 8, mask)) {
                                    long score = 4L << 31;
                                    var dir1 = dir.rotateLeft();
                                    if (dir1 == my_dir) {
                                        score |= 1L << 37;
                                    }
                                    if (score > best_score) {
                                        best_dir0 = Direction.CENTER;
                                        best_e_loc = e_loc;
                                        best_dir1 = dir1;
                                        best_score = score;
                                    }
                                }
                            }
                            for (Direction dir0: new Direction[]{dir, dir.rotateLeft(), dir.rotateRight()}) {
                                if (rc.canMove(dir0)) {
                                    var next = my_loc.add(dir0);
                                    if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                        Direction dir1 = next.directionTo(e_loc);
                                        int ord0 = dir0.ordinal(), ord1 = dir1.ordinal();
                                        if (Safety.safe_excluding_lower(ord0, ord1, mask)) {
                                            long score = 5L << 31;
                                            if (dir0 == dir1 || dir0 == my_dir) {
                                                score |= 1L << 36;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = dir0;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir1;
                                                best_score = score;
                                            }
                                        }

                                        if (Safety.safe_excluding_lower(ord0, (ord1 + 1) % 8, mask)) {
                                            long score = 4L << 31;
                                            var cur_dir1 = dir1.rotateRight();
                                            if (dir0 == cur_dir1 || dir0 == my_dir) {
                                                score |= 1L << 36;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = dir0;
                                                best_e_loc = e_loc;
                                                best_dir1 = cur_dir1;
                                                best_score = score;
                                            }
                                        }

                                        if (Safety.safe_excluding_lower(ord0, (ord1 + 7) % 8, mask)) {
                                            long score = 4L << 31;
                                            var cur_dir1 = dir1.rotateLeft();
                                            if (dir0 == cur_dir1 || dir0 == my_dir) {
                                                score |= 1L << 36;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = dir0;
                                                best_e_loc = e_loc;
                                                best_dir1 = cur_dir1;
                                                best_score = score;
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Direction dir = my_loc.directionTo(e_loc);
                            int e_ordinal = em_info.dir.ordinal();
                            if (my_loc.isAdjacentTo(e_loc)) {
                                int ordinal = dir.ordinal();
                                switch (ordinal - e_ordinal) {
                                    default:
                                        if (Safety.safe_excluding_lower(8, ordinal, mask)) {
                                            long score = 5L << 31;
                                            if (dir == my_dir) {
                                                score |= 1L << 37;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = Direction.CENTER;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir;
                                                best_score = score;
                                            }
                                        }

                                        if (Safety.safe_excluding_lower(8, (ordinal + 1) % 8, mask)) {
                                            long score = 4L << 31;
                                            var dir1 = dir.rotateRight();
                                            if (dir1 == my_dir) {
                                                score |= 1L << 37;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = Direction.CENTER;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir1;
                                                best_score = score;
                                            }
                                        }

                                        if (Safety.safe_excluding_lower(8, (ordinal + 7) % 8, mask)) {
                                            long score = 4L << 31;
                                            var dir1 = dir.rotateLeft();
                                            if (dir1 == my_dir) {
                                                score |= 1L << 37;
                                            }
                                            if (score > best_score) {
                                                best_dir0 = Direction.CENTER;
                                                best_e_loc = e_loc;
                                                best_dir1 = dir1;
                                                best_score = score;
                                            }
                                        }
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                }
                            }
                            for (Direction dir0: new Direction[]{dir, dir.rotateLeft(), dir.rotateRight()}) {
                                if (rc.canMove(dir0)) {
                                    var next = my_loc.add(dir0);
                                    if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                        Direction dir1 = next.directionTo(e_loc);
                                        int ord0 = dir0.ordinal(), ord1 = dir1.ordinal();
                                        switch (ord1 - e_ordinal) {
                                            default:
                                                if (Safety.safe_excluding_lower(ord0, ord1, mask)) {
                                                    long score = 5L << 31;
                                                    if (dir0 == dir1 || dir0 == my_dir) {
                                                        score |= 1L << 36;
                                                    }
                                                    if (score > best_score) {
                                                        best_dir0 = dir0;
                                                        best_e_loc = e_loc;
                                                        best_dir1 = dir1;
                                                        best_score = score;
                                                    }
                                                }

                                                if (Safety.safe_excluding_lower(ord0, (ord1 + 1) % 8, mask)) {
                                                    long score = 4L << 31;
                                                    var cur_dir1 = dir1.rotateRight();
                                                    if (dir0 == cur_dir1 || dir0 == my_dir) {
                                                        score |= 1L << 36;
                                                    }
                                                    if (score > best_score) {
                                                        best_dir0 = dir0;
                                                        best_e_loc = e_loc;
                                                        best_dir1 = cur_dir1;
                                                        best_score = score;
                                                    }
                                                }

                                                if (Safety.safe_excluding_lower(ord0, (ord1 + 7) % 8, mask)) {
                                                    long score = 4L << 31;
                                                    var cur_dir1 = dir1.rotateLeft();
                                                    if (dir0 == cur_dir1 || dir0 == my_dir) {
                                                        score |= 1L << 36;
                                                    }
                                                    if (score > best_score) {
                                                        best_dir0 = dir0;
                                                        best_e_loc = e_loc;
                                                        best_dir1 = cur_dir1;
                                                        best_score = score;
                                                    }
                                                }
                                            case -5:
                                            case -4:
                                            case -3:
                                            case 3:
                                            case 4:
                                            case 5:
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (best_e_loc != null) {
                        if (best_dir0 != Direction.CENTER) {
                            rc.move(best_dir0);
                        }

                        if (best_dir1 != my_dir) {
                            rc.turn(best_dir1);
                        }

                        Carrying.carry_maybe(best_e_loc);

                        return false;
                    }
                } else {
                    // Can move but not turn. Try each direction and see if any are nice.
                    for (int i = 9; --i >= 0;) {
                        var dir0 = directions[i];
                        if (rc.canMove(dir0)) {
                            var next = my_loc.add(dir0);
                            for (int j = n_enemies; --j >= 0;) {
                                var em_info = em_infos[j];
                                var e_loc = em_info.loc;
                                if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                    long mask = Safety.get_mask(e_loc.x - my_loc.x, e_loc.y - my_loc.y);
                                    switch (my_dir_ord - next.directionTo(e_loc).ordinal()) {
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            int health = em_info.health;
                                            if (health > my_health) {
                                                switch (my_dir_ord - em_info.dir.ordinal()) {
                                                    default:
                                                        if (Safety.safe_excluding_higher(dir0.ordinal(), my_dir_ord, mask)) {
                                                            rc.move(dir0);
                                                            Carrying.carry_maybe(e_loc);
                                                            return false;
                                                        }
                                                    case -5:
                                                    case -4:
                                                    case -3:
                                                    case 3:
                                                    case 4:
                                                    case 5:
                                                }
                                            } else {
                                                switch (my_dir_ord - em_info.dir.ordinal()) {
                                                    case -5:
                                                    case -4:
                                                    case -3:
                                                    case 3:
                                                    case 4:
                                                    case 5:
                                                        continue;
                                                }

                                                if (Safety.safe_excluding_lower(dir0.ordinal(), my_dir_ord, mask)) {
                                                    rc.move(dir0);
                                                    Carrying.carry_maybe(e_loc);
                                                    return false;
                                                }
                                            }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (rc.canTurn()) {
                    for (int i = n_enemies; --i >= 0; ) {
                        var em_info = em_infos[i];
                        var e_loc = em_info.loc;
                        if (e_loc.isAdjacentTo(my_loc)) {
                            Direction dir = my_loc.directionTo(e_loc);
                            int ordinal = dir.ordinal();
                            int health = em_info.health;
                            long mask = Safety.get_mask(e_loc.x - my_loc.x, e_loc.y - my_loc.y);
                            if (health > my_health) {
                                switch (ordinal - em_info.dir.ordinal()) {
                                    default:
                                        if (Safety.safe_excluding_higher(8, ordinal, mask)) {
                                            rc.turn(dir);
                                            Carrying.carry_maybe(e_loc);
                                            return false;
                                        }

                                        if (Safety.safe_excluding_higher(8, (ordinal + 1) % 8, mask)) {
                                            rc.turn(dir.rotateRight());
                                            Carrying.carry_maybe(e_loc);
                                            return false;
                                        }

                                        if (Safety.safe_excluding_higher(8, (ordinal + 7) % 8, mask)) {
                                            rc.turn(dir.rotateLeft());
                                            Carrying.carry_maybe(e_loc);
                                            return false;
                                        }
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                }
                            } else {
                                switch (dir.ordinal() - em_info.dir.ordinal()) {
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                        continue;
                                }

                                if (Safety.safe_excluding_lower(8, ordinal, mask)) {
                                    rc.turn(dir);
                                    Carrying.carry_maybe(e_loc);
                                    return false;
                                }

                                if (Safety.safe_excluding_lower(8, (ordinal + 1) % 8, mask)) {
                                    rc.turn(dir.rotateRight());
                                    Carrying.carry_maybe(e_loc);
                                    return false;
                                }

                                if (Safety.safe_excluding_lower(8, (ordinal + 7) % 8, mask)) {
                                    rc.turn(dir.rotateLeft());
                                    Carrying.carry_maybe(e_loc);
                                    return false;
                                }
                            }
                        }
                    }
                } else {
                    // Can't turn or move. Try carry someone in front of us.
                    for (int i = n_enemies; --i >= 0;) {
                        var em_info = em_infos[i];
                        var e_loc = em_info.loc;
                        if (rc.canCarryRat(e_loc)) {
                            Direction dir = my_loc.directionTo(e_loc);
                            int ordinal = dir.ordinal();
                            int health = em_info.health;
                            long mask = Safety.get_mask(e_loc.x - my_loc.x, e_loc.y - my_loc.y);
                            if (health > my_health) {
                                switch (ordinal - em_info.dir.ordinal()) {
                                    default:
                                        if (Safety.safe_excluding_higher(8, ordinal, mask)) {
                                            Carrying.carry(e_loc);
                                            return false;
                                        }
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                }
                            } else {
                                switch (dir.ordinal() - em_info.dir.ordinal()) {
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                        continue;
                                }

                                if (Safety.safe_excluding_lower(8, ordinal, mask)) {
                                    Carrying.carry(e_loc);
                                    return false;
                                }
                            }
                        }
                    }
                }
            }
        }

        attack_enemy();

        if (rc.canTurn()) see_unseen: {
            for (int i = n_enemies; --i >= 0;) {
                if (rc.canSenseLocation(em_infos[i].loc)) {
                    break see_unseen;
                }
            }

            Direction best = null;
            int max = 0;
            for (int i = 8; --i >= 0;) {
                var dir = directions[i];
                int count = 0;
                for (int j = n_enemies; --j >= 0;) {
                    if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, dir, 90)) {
                        ++count;
                    }
                }
                if (count > max) {
                    best = dir;
                    max = count;
                }
            }

            // best should not be null
            rc.turn(best);
        }

        if (!rc.isMovementReady()) return false;

        if (rc.isActionReady()) {
            if (rc.canTurn()) {
                long best_score = 0;
                Direction best = null;

                for (int i = 9; --i >= 0; ) {
                    var dir = directions[i];
                    if (rc.canMove(dir)) {
                        var next = my_loc.add(dir);
                        boolean adj = false;
                        int sum = 0, min = 10000;
                        for (int j = n_enemies; --j >= 0; ) {
                            var e_loc = em_infos[j].loc;
                            int dist = next.distanceSquaredTo(e_loc);
                            if (dist < min) {
                                min = dist;
                            }
                            sum += dist;
                            if (dist <= 2) {
                                if (dist == 0) {
                                    // ???
                                } else {
                                    var ord = next.directionTo(e_loc).ordinal();
                                    var safe_dir = safe_pose[i];
                                    adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                                }
                            }
                        }
                        long score = sum;
                        if (adj) {
                            score += 1L << 61;
                        } else {
                            score += (10000 - min) << 15;
                        }
                        if (safe_loc[i]) {
                            score |= 1L << 62;
                        }
                        if (score >= best_score) {
                            best = dir;
                            best_score = score;
                        }
                    }
                }

                // best should not be null
                int ord = best.ordinal();
                var safe_dir = safe_pose[ord];
                // BESTIEST TODO: fix this! :(
                if (best != Direction.CENTER && rc.canMove(best)) {
                    if (safe_dir[ord]) {
                        rc.turn(best);
                        my_dir_ord = ord;
                    }

                    rc.move(best);
                }

                if (!safe_dir[my_dir_ord]) {
                    for (int i = 8; --i >= 0;) {
                        if (safe_dir[i]) {
                            rc.turn(directions[i]);
                            break;
                        }
                    }
                }
            } else {
                long best_score = 0;
                Direction best = null;

                for (int i = 9; --i >= 0; ) {
                    var dir = directions[i];
                    if (rc.canMove(dir)) {
                        var next = my_loc.add(dir);
                        boolean adj = false;
                        int sum = 0, min = 10000;
                        for (int j = n_enemies; --j >= 0; ) {
                            var e_loc = em_infos[j].loc;
                            int dist = next.distanceSquaredTo(e_loc);
                            if (dist < min) {
                                min = dist;
                            }
                            sum += dist;
                            if (dist <= 2) {
                                if (dist == 0) {
                                    // ???
                                } else {
                                    switch (next.directionTo(e_loc).ordinal() - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            adj = true;
                                    }
                                }
                            }
                        }
                        long score = sum;
                        if (adj) {
                            score += 1L << 61;
                        } else {
                            score += (10000 - min) << 15;
                        }
                        if (safe_pose[i][my_dir_ord]) {
                            score |= 1L << 62;
                        }
                        if (score >= best_score) {
                            best = dir;
                            best_score = score;
                        }
                    }
                }

                // best should not be null
                // BESTIEST TODO: FIX THIS
                if (best != Direction.CENTER && rc.canMove(best)) {
                    Unit.debug("Score:", best_score);
                    rc.move(best);
                    my_loc = rc.getLocation();
                }
            }

            attack_enemy();
        } else {
            if (rc.canTurn()) {
                int best_score = 0;
                Direction best = null;

                for (int i = 9; --i >= 0; ) {
                    var dir = directions[i];
                    if (rc.canMove(dir)) {
                        var next = my_loc.add(dir);
                        int sum = 0;
                        for (int j = n_enemies; --j >= 0; ) {
                            var e_loc = em_infos[j].loc;
                            int dist = next.distanceSquaredTo(e_loc);
                            sum += dist;
                        }
                        if (safe_loc[i]) {
                            sum |= 1 << 30;
                        }
                        if (sum >= best_score) {
                            best = dir;
                            best_score = sum;
                        }
                    }
                }

                if (best == null) {
                    throw new Exception("Impos");
                } else {
                    if (best_score < (1 << 30)) {
                        Unit.debug("Nowhere is safe");
                    }
                    int ord = best.ordinal();
                    var safe_dir = safe_pose[ord];
                    if (best != Direction.CENTER) {
                        if (safe_dir[ord]) {
                            rc.turn(best);
                            my_dir_ord = ord;
                        }

                        rc.move(best);
                    }

                    if (!safe_dir[my_dir_ord]) {
                        for (int i = 8; --i >= 0; ) {
                            if (safe_dir[i]) {
                                rc.turn(directions[i]);
                                break;
                            }
                        }
                    }
                }
            } else {
                int best_score = 0;
                Direction best = null;

                for (int i = 9; --i >= 0; ) {
                    var dir = directions[i];
                    if (rc.canMove(dir)) {
                        var next = my_loc.add(dir);
                        int sum = 0;
                        for (int j = n_enemies; --j >= 0; ) {
                            var e_loc = em_infos[j].loc;
                            int dist = next.distanceSquaredTo(e_loc);
                            sum += dist;
                        }
                        if (safe_pose[i][my_dir_ord]) {
                            sum |= 1 << 30;
                        }
                        if (sum >= best_score) {
                            best = dir;
                            best_score = sum;
                        }
                    }
                }

                if (best == null) {
                    throw new Exception("Impos");
                } else {
                    if (best_score < (1 << 30)) {
                        Unit.debug("Nowhere is safe");
                    }
                    if (best != Direction.CENTER) {
                        rc.move(best);
                    }
                }
            }
        }

        return false;
    }

    public static void attack_enemy() throws GameActionException {
        RobotController rc = Unit.rc;
        EnemyMicroInfo best = null;
        int bestscore = 0;
        for (int i = n_enemies; --i >= 0;) {
            var em_info = em_infos[i];
            var e_loc = em_info.loc;
            if (rc.canAttack(e_loc)) {
                int score = em_info.health;
                if(score > bestscore) {
                    bestscore = score;
                    best = em_info;
                }
            }
        }
        if(best != null) {
            best.attack();
        }
    }

    public static void life_support() {
        // TODO
    }
}
