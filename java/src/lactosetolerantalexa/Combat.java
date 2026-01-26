package lactosetolerantalexa;

import battlecode.common.*;

/**
 * If carrying ally:
 * - You should put them down
 * If carrying enemy:
 * - If you can move to a location where you can throw at a known enemy and not be picked up by anyone, do that
 * - If there is an enemy you remember but can't see and you can move to a location where you can throw at them, turn first and check again
 * - If there is an enemy you remember but can't see but you can't move to a location where you can throw, turn towards them
 * - If you only have ~5 turns left of carrying nav to wall and throw
 * - Otherwise walk in the general direction of enemy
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
    public static StringBuilder ids = new StringBuilder(), banned = new StringBuilder();
    public static MapLocation wall_target, throw_target, predicted_king, prev;
    public static int idleness, ban_expiry;
    public static boolean has_trap;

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
                            var em_info = em_infos[idx];
                            em_info.loc = enemy_info.getLocation();
                            em_info.dir = enemy_info.getDirection();
                            em_info.health = enemy_info.getHealth();
                            break;
                        case -1:
                            em_infos[n_enemies++] = new EnemyMicroInfo(enemy_info);
                            ids.append(id);
                    }
            }
        }

        // Check all remembered enemies still exist, if possible
        var banned = Combat.banned;
        for (int i = n_enemies; --i >= 0;) {
            var em_info = em_infos[i];
            var e_loc = em_info.loc;
            if (e_loc.isWithinDistanceSquared(my_loc, 20)) {
                if (Bfs.can_reach_adj_greedy(e_loc)) {
                    char id = ids.charAt(i);
                    if (banned.indexOf(String.valueOf(id)) == -1) {
                        if (rc.canSenseLocation(e_loc)) {
                            var r_info = rc.senseRobotAtLocation(e_loc);
                            if (r_info != null && id + 10000 == r_info.getID()) {
                                continue;
                            }
                        } else {
                            if (!my_loc.isAdjacentTo(e_loc) || !rc.canMove(my_loc.directionTo(e_loc))) {
                                continue;
                            }
                        }
                    }
                }
            }

            --n_enemies;
            em_infos[i] = em_infos[n_enemies];
            ids.setCharAt(i, ids.charAt(n_enemies));
            ids.deleteCharAt(n_enemies);
        }

        Combat.n_enemies = n_enemies;
        Combat.n_kings = n_kings;
    }

    public static void update() throws Exception {
        RobotController rc = Unit.rc;

        Combat.allowed_turn = true;

        int round = rc.getRoundNum();
        if (round >= ban_expiry) {
            // Don't wanna ban for too long in case we get jumped
            banned.setLength(0);
        }

        var my_loc = rc.getLocation();
        if (my_loc.equals(prev)) {
            ++idleness;

            if (idleness >= 10) {
                // Probably stuck against a wall. Ban everyone.
                // TODO: if this is problematic check reachability?
                /*banned = new StringBuilder(ids);
                ban_expiry = round + 5;
                ids.setLength(0);
                n_enemies = 0;
                idleness = 0;*/
            }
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
        if (n_enemies == 0) {
            if (carrying == null || carrying.getTeam() == team) {
                return true;
            } else if (predicted_king != null) {
                Movement.urgent = true;
                Unit.nav.move(predicted_king);
                return false;
            }
        }

        Safety.update(rc, my_loc.x, my_loc.y);
        var safe_pose = Safety.safe_pose;
        var safe_loc = Safety.safe_loc;
        if (n_enemies > 0) {
            Unit.debug(em_infos[0].loc);
        }

        Throwing.compute_throw_locs();
        var throw_pose = Throwing.throw_pose;
        var throw_loc = Throwing.throw_loc;

        if (carrying != null) {
            if (carrying.getTeam() == team) {
                // Try and put them down
                int furthest = 0;
                Direction best = null;
                if (rc.canDropRat(Direction.NORTH)) {
                    MapLocation next = my_loc.add(Direction.NORTH);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.NORTH;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.NORTHEAST)) {
                    MapLocation next = my_loc.add(Direction.NORTHEAST);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.NORTHEAST;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.EAST)) {
                    MapLocation next = my_loc.add(Direction.EAST);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.EAST;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.SOUTHEAST)) {
                    MapLocation next = my_loc.add(Direction.SOUTHEAST);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.SOUTHEAST;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.SOUTH)) {
                    MapLocation next = my_loc.add(Direction.SOUTH);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.SOUTH;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.SOUTHWEST)) {
                    MapLocation next = my_loc.add(Direction.SOUTHWEST);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.SOUTHWEST;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.WEST)) {
                    MapLocation next = my_loc.add(Direction.WEST);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.WEST;
                        furthest = score;
                    }
                }
                if (rc.canDropRat(Direction.NORTHWEST)) {
                    MapLocation next = my_loc.add(Direction.NORTHWEST);
                    int score = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        score += em_infos[j].loc.distanceSquaredTo(next);
                    }
                    if (score > furthest) {
                        best = Direction.NORTHWEST;
                        furthest = score;
                    }
                }

                if (best != null) {
                    Carrying.drop(best);
                }
            } else {
                if (rc.isActionReady()) {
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
                                                        Movement.raw_move(dir0);
                                                    }
                                                    if (my_dir != dir) {
                                                        rc.turn(dir);
                                                    }
                                                    Throwing.throw_rat();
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
                                                        Movement.raw_move(dir0);
                                                    }
                                                    if (my_dir != dir1) {
                                                        rc.turn(dir1);
                                                    }
                                                    Throwing.throw_rat();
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
                            Direction dir0;
                            MapLocation mid, throw_target;
                            mid = loc.subtract(dir);
                            throw_target = mid.subtract(dir);
                            if (throw_target.isAdjacentTo(my_loc)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid)) {
                                    if (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc)) {
                                        Direction dir1 = my_loc.directionTo(throw_target);
                                        // Check safety
                                        int diff = em_info.health - my_health;
                                        if (diff > 0) {
                                            if (diff <= 46 && rc.canMove(dir1) && Safety.safe_excluding_higher(dir1.ordinal(), dir.ordinal(), mask)) {
                                                // Is safe!
                                                if (dir1 != Direction.CENTER) {
                                                    Movement.raw_move(dir1);
                                                }
                                                if (my_dir != dir) {
                                                    rc.turn(dir);
                                                }
                                                var r_info = rc.senseRobotAtLocation(loc);
                                                if (r_info == null || r_info.getTeam() == team) {
                                                    return false;
                                                } else {
                                                    Throwing.throw_rat();
                                                    break try_throw;
                                                }
                                            }
                                        } else {
                                            if (safe_pose[dir1.ordinal()][dir.ordinal()]) {
                                                // Is safe!
                                                if (dir1 != Direction.CENTER) {
                                                    Movement.raw_move(dir1);
                                                }
                                                if (my_dir != dir) {
                                                    rc.turn(dir);
                                                }
                                                var r_info = rc.senseRobotAtLocation(loc);
                                                if (r_info == null || r_info.getTeam() == team) {
                                                    return false;
                                                } else {
                                                    Throwing.throw_rat();
                                                    break try_throw;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            dir0 = dir.rotateLeft();
                            mid = loc.subtract(dir0);
                            throw_target = mid.subtract(dir0);
                            if (throw_target.isAdjacentTo(my_loc)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid)) {
                                    if (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc)) {
                                        Direction dir1 = my_loc.directionTo(throw_target);
                                        // Check safety
                                        int diff = em_info.health - my_health;
                                        if (diff > 0) {
                                            if (diff <= 46 && rc.canMove(dir1) && Safety.safe_excluding_higher(dir1.ordinal(), dir0.ordinal(), mask)) {
                                                // Is safe!
                                                if (dir1 != Direction.CENTER) {
                                                    Movement.raw_move(dir1);
                                                }
                                                if (my_dir != dir0) {
                                                    rc.turn(dir0);
                                                }
                                                var r_info = rc.senseRobotAtLocation(loc);
                                                if (r_info == null || r_info.getTeam() == team) {
                                                    return false;
                                                } else {
                                                    Throwing.throw_rat();
                                                    break try_throw;
                                                }
                                            }
                                        } else {
                                            if (safe_pose[dir1.ordinal()][dir0.ordinal()]) {
                                                // Is safe!
                                                if (dir1 != Direction.CENTER) {
                                                    Movement.raw_move(dir1);
                                                }
                                                if (my_dir != dir0) {
                                                    rc.turn(dir0);
                                                }
                                                var r_info = rc.senseRobotAtLocation(loc);
                                                if (r_info == null || r_info.getTeam() == team) {
                                                    return false;
                                                } else {
                                                    Throwing.throw_rat();
                                                    break try_throw;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            dir0 = dir.rotateRight();
                            mid = loc.subtract(dir0);
                            throw_target = mid.subtract(dir0);
                            if (throw_target.isAdjacentTo(my_loc)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid)) {
                                    if (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc)) {
                                        Direction dir1 = my_loc.directionTo(throw_target);
                                        // Check safety
                                        int diff = em_info.health - my_health;
                                        if (diff > 0) {
                                            if (diff <= 46 && rc.canMove(dir1) && Safety.safe_excluding_higher(dir1.ordinal(), dir0.ordinal(), mask)) {
                                                // Is safe!
                                                if (dir1 != Direction.CENTER) {
                                                    Movement.raw_move(dir1);
                                                }
                                                if (my_dir != dir0) {
                                                    rc.turn(dir0);
                                                }
                                                var r_info = rc.senseRobotAtLocation(loc);
                                                if (r_info == null || r_info.getTeam() == team) {
                                                    return false;
                                                } else {
                                                    Throwing.throw_rat();
                                                    break try_throw;
                                                }
                                            }
                                        } else {
                                            if (safe_pose[dir1.ordinal()][dir0.ordinal()]) {
                                                // Is safe!
                                                if (dir1 != Direction.CENTER) {
                                                    Movement.raw_move(dir1);
                                                }
                                                if (my_dir != dir0) {
                                                    rc.turn(dir0);
                                                }
                                                var r_info = rc.senseRobotAtLocation(loc);
                                                if (r_info == null || r_info.getTeam() == team) {
                                                    return false;
                                                } else {
                                                    Throwing.throw_rat();
                                                    break try_throw;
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
                            var MID = my_loc.add(my_dir);
                            var HIT = MID.add(my_dir);
                            if (safe_pose[8][my_dir_ord]) {
                                if (HIT.isAdjacentTo(k_loc) && rc.sensePassability(MID) && rc.senseRobotAtLocation(MID) == null) {
                                    Throwing.throw_rat();
                                    return false;
                                }
                            }
                            if (safe_pose[0][my_dir_ord]) {
                                if (HIT.add(Direction.NORTH).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.NORTH);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.NORTH);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[1][my_dir_ord]) {
                                if (HIT.add(Direction.NORTHEAST).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.NORTHEAST);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.NORTHEAST);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[2][my_dir_ord]) {
                                if (HIT.add(Direction.EAST).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.EAST);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.EAST);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[3][my_dir_ord]) {
                                if (HIT.add(Direction.SOUTHEAST).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.SOUTHEAST);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.SOUTHEAST);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[4][my_dir_ord]) {
                                if (HIT.add(Direction.SOUTH).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.SOUTH);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.SOUTH);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[5][my_dir_ord]) {
                                if (HIT.add(Direction.SOUTHWEST).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.SOUTHWEST);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.SOUTHWEST);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[6][my_dir_ord]) {
                                if (HIT.add(Direction.WEST).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.WEST);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.WEST);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }
                            }
                            if (safe_pose[7][my_dir_ord]) {
                                if (HIT.add(Direction.NORTHWEST).isAdjacentTo(k_loc)) {
                                    var mid = MID.add(Direction.NORTHWEST);
                                    if (rc.sensePassability(mid) && (rc.senseRobotAtLocation(mid) == null || mid.equals(my_loc))) {
                                        Movement.raw_move(Direction.NORTHWEST);
                                        Throwing.throw_rat();
                                        return false;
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
                                                Movement.raw_move(dir1);
                                            }
                                            Throwing.throw_rat_and_update();
                                            carrying = null;
                                            break;
                                        }
                                    } else {
                                        if (safe_pose[dir1.ordinal()][my_dir_ord]) {
                                            // Is safe!
                                            if (dir1 != Direction.CENTER) {
                                                Movement.raw_move(dir1);
                                            }
                                            Throwing.throw_rat_and_update();
                                            carrying = null;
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
                    if (!rc.isActionReady()) return false;

                    // Find wall
                    if (throw_loc[8]) find_wall: {
                        var mid = my_loc.add(my_dir);
                        var wall = mid.add(my_dir);
                        if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                            if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                Throwing.throw_rat();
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
                                    Throwing.throw_rat();
                                    return false;
                                }
                            }

                            dir = my_dir.rotateRight();
                            mid = my_loc.add(dir);
                            wall = mid.add(dir);
                            if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                    rc.turn(dir);
                                    Throwing.throw_rat();
                                    return false;
                                }
                            }

                            var throw_dir = throw_pose[8];
                            if (throw_dir[0]) {
                                switch (-my_dir_ord) {
                                    default:
                                        my_dir = Direction.NORTH;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[1]) {
                                switch (1 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.NORTHEAST;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[2]) {
                                switch (2 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.EAST;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[3]) {
                                switch (3 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.SOUTHEAST;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[4]) {
                                switch (4 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.SOUTH;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[5]) {
                                switch (5 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.SOUTHWEST;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[6]) {
                                switch (6 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.WEST;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                            if (throw_dir[7]) {
                                switch (7 - my_dir_ord) {
                                    default:
                                        my_dir = Direction.NORTHWEST;
                                        rc.turn(my_dir);
                                        mid = my_loc.add(my_dir);
                                        wall = mid.add(my_dir);
                                        if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                            if (rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                                return false;
                                            }
                                        }
                                        break find_wall;
                                    case -1:
                                    case 7:
                                    case 0:
                                    case 1:
                                    case -7:
                                }
                            }
                        }
                    }

                    if (rc.canTurn()) {
                        if (!rc.isMovementReady()) throw new Exception("Impossib");
                        
                        if (throw_pose[0][0]) {
                            rc.turn(Direction.NORTH);
                            Movement.raw_move(Direction.NORTH);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(0, 2);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[1][1]) {
                            rc.turn(Direction.NORTHEAST);
                            Movement.raw_move(Direction.NORTHEAST);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(2, 2);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[2][2]) {
                            rc.turn(Direction.EAST);
                            Movement.raw_move(Direction.EAST);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(2, 0);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[3][3]) {
                            rc.turn(Direction.SOUTHEAST);
                            Movement.raw_move(Direction.SOUTHEAST);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(2, -2);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[4][4]) {
                            rc.turn(Direction.SOUTH);
                            Movement.raw_move(Direction.SOUTH);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(0, -2);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[5][5]) {
                            rc.turn(Direction.SOUTHWEST);
                            Movement.raw_move(Direction.SOUTHWEST);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(-2, -2);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[6][6]) {
                            rc.turn(Direction.WEST);
                            Movement.raw_move(Direction.WEST);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(-2, 0);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }
                        if (throw_pose[7][7]) {
                            rc.turn(Direction.NORTHWEST);
                            Movement.raw_move(Direction.NORTHWEST);
                            if (rc.canThrowRat()) {
                                var wall = my_loc.translate(-2, 2);
                                if (rc.onTheMap(wall) && !rc.sensePassability(wall)) {
                                    Throwing.throw_rat();
                                }
                            }

                            return false;
                        }

                        for (int i = 8; --i >= 0;) {
                            if (throw_loc[i]) {
                                var dir = directions[i];
                                Movement.raw_move(dir);
                                my_loc = my_loc.add(dir);

                                var mid = my_loc.add(my_dir);
                                var wall = mid.add(my_dir);
                                if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }

                                dir = my_dir.rotateLeft();
                                mid = my_loc.add(dir);
                                wall = mid.add(dir);
                                if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                        rc.turn(dir);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }

                                dir = my_dir.rotateRight();
                                mid = my_loc.add(dir);
                                wall = mid.add(dir);
                                if (rc.onTheMap(wall) && rc.canSenseLocation(wall) && !rc.sensePassability(wall)) {
                                    if (rc.canSenseLocation(mid) && rc.sensePassability(mid) && rc.senseRobotAtLocation(mid) == null) {
                                        rc.turn(dir);
                                        Throwing.throw_rat();
                                        return false;
                                    }
                                }

                                var throw_dir = throw_pose[i];
                                if (throw_dir[0]) {
                                    switch (0 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.NORTH;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(0, 2);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[1]) {
                                    switch (1 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.NORTHEAST;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(2, 2);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[2]) {
                                    switch (2 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.EAST;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(2, 0);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[3]) {
                                    switch (3 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.SOUTHEAST;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(2, -2);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[4]) {
                                    switch (4 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.SOUTH;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(0, -2);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[5]) {
                                    switch (5 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.SOUTHWEST;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(-2, -2);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[6]) {
                                    switch (6 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.WEST;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(-2, 0);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }
                                if (throw_dir[7]) {
                                    switch (7 - my_dir_ord) {
                                        default:
                                            my_dir = Direction.NORTHWEST;
                                            rc.turn(my_dir);
                                            wall = my_loc.translate(-2, 2);
                                            if (!rc.sensePassability(wall) && rc.canThrowRat()) {
                                                Throwing.throw_rat();
                                            }
                                            return false;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                    }
                                }

                                return false;
                            }
                        }
                    } else { 
                        if (throw_pose[0][my_dir_ord]) {
                            Movement.raw_move(Direction.NORTH);
                            my_loc = my_loc.add(Direction.NORTH);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[1][my_dir_ord]) {
                            Movement.raw_move(Direction.NORTHEAST);
                            my_loc = my_loc.add(Direction.NORTHEAST);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[2][my_dir_ord]) {
                            Movement.raw_move(Direction.EAST);
                            my_loc = my_loc.add(Direction.EAST);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[3][my_dir_ord]) {
                            Movement.raw_move(Direction.SOUTHEAST);
                            my_loc = my_loc.add(Direction.SOUTHEAST);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[4][my_dir_ord]) {
                            Movement.raw_move(Direction.SOUTH);
                            my_loc = my_loc.add(Direction.SOUTH);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[5][my_dir_ord]) {
                            Movement.raw_move(Direction.SOUTHWEST);
                            my_loc = my_loc.add(Direction.SOUTHWEST);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[6][my_dir_ord]) {
                            Movement.raw_move(Direction.WEST);
                            my_loc = my_loc.add(Direction.WEST);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                        if (throw_pose[7][my_dir_ord]) {
                            Movement.raw_move(Direction.NORTHWEST);
                            my_loc = my_loc.add(Direction.NORTHWEST);
                            if (rc.canThrowRat() && !rc.sensePassability(my_loc.add(my_dir).add(my_dir))) {
                                Throwing.throw_rat();
                            }
                            return false;
                        }
                    }

                    if (wall_target == null) {
                        wall_target = WallFinder.find_wall();
                        if (wall_target != null) {
                            MapLocation best = null;
                            int closest = 10000;
                            var pass = Unit.pass;
                            MapLocation throw_target;
                            throw_target = wall_target.subtract(Direction.NORTH).subtract(Direction.NORTH);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.NORTHEAST).subtract(Direction.NORTHEAST);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.EAST).subtract(Direction.EAST);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.SOUTHEAST).subtract(Direction.SOUTHEAST);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.SOUTH).subtract(Direction.SOUTH);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.SOUTHWEST).subtract(Direction.SOUTHWEST);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.WEST).subtract(Direction.WEST);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }
                            throw_target = wall_target.subtract(Direction.NORTHWEST).subtract(Direction.NORTHWEST);
                            if (rc.onTheMap(throw_target) && pass[throw_target.y].charAt(throw_target.x) == '1') {
                                int dist = my_loc.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = throw_target;
                                    closest = dist;
                                }
                            }

                            Combat.throw_target = best;
                        }
                    }

                    if (throw_target != null) {
                        Movement.urgent = true;
                        if (!Bfs.move(throw_target)) {
                            // Greedy should be fine if there's no walls
                            Direction best = null;
                            int closest = 10000;
                            if (rc.canMove(Direction.NORTH)) {
                                var next = my_loc.add(Direction.NORTH);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.NORTH;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.NORTHEAST)) {
                                var next = my_loc.add(Direction.NORTHEAST);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.NORTHEAST;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.EAST)) {
                                var next = my_loc.add(Direction.EAST);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.EAST;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.SOUTHEAST)) {
                                var next = my_loc.add(Direction.SOUTHEAST);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.SOUTHEAST;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.SOUTH)) {
                                var next = my_loc.add(Direction.SOUTH);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.SOUTH;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.SOUTHWEST)) {
                                var next = my_loc.add(Direction.SOUTHWEST);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.SOUTHWEST;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.WEST)) {
                                var next = my_loc.add(Direction.WEST);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.WEST;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.NORTHWEST)) {
                                var next = my_loc.add(Direction.NORTHWEST);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.NORTHWEST;
                                    closest = dist;
                                }
                            }
                            if (rc.canMove(Direction.CENTER)) {
                                var next = my_loc.add(Direction.CENTER);
                                int dist = next.distanceSquaredTo(throw_target);
                                if (dist < closest) {
                                    best = Direction.CENTER;
                                    closest = dist;
                                }
                            }

                            if (best != null && best != Direction.CENTER) {
                                Movement.urgent = true;
                                Movement.move(best);
                                return false;
                            }
                        }
                    } else if (rc.isActionReady()) {
                        // Just yeet them
                        var next = my_loc.add(my_dir);
                        if (rc.onTheMap(next) && rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null) {
                            next = next.add(my_dir);
                            if (!rc.onTheMap(next) || rc.senseRobotAtLocation(next) == null) {
                                Throwing.throw_rat();
                                return false;
                            }
                        }

                        if (rc.canTurn()) {
                            var dir = my_dir.rotateLeft();
                            next = my_loc.add(dir);
                            if (rc.onTheMap(next) && rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null) {
                                next = next.add(dir);
                                if (!rc.onTheMap(next) || rc.senseRobotAtLocation(next) == null) {
                                    rc.turn(dir);
                                    Throwing.throw_rat();
                                    return false;
                                }
                            }

                            dir = my_dir.rotateRight();
                            next = my_loc.add(dir);
                            if (rc.onTheMap(next) && rc.sensePassability(next) && rc.senseRobotAtLocation(next) == null) {
                                next = next.add(dir);
                                if (!rc.onTheMap(next) || rc.senseRobotAtLocation(next) == null) {
                                    rc.turn(dir);
                                    Throwing.throw_rat();
                                    return false;
                                }
                            }
                        }
                    }

                    return false;
                } else {
                    // Move towards enemy
                    int closest = 1000000;
                    Direction best = null;
                    try_dir: {
                        if (safe_loc[0] && (safe_pose[0][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.NORTH);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.NORTH;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[1] && (safe_pose[1][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.NORTHEAST);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.NORTHEAST;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[2] && (safe_pose[2][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.EAST);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.EAST;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[3] && (safe_pose[3][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.SOUTHEAST);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.SOUTHEAST;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[4] && (safe_pose[4][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.SOUTH);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.SOUTH;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[5] && (safe_pose[5][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.SOUTHWEST);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.SOUTHWEST;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[6] && (safe_pose[6][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.WEST);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.WEST;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[7] && (safe_pose[7][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.NORTHWEST);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.NORTHWEST;
                                closest = score;
                            }
                        }
                    }
                    try_dir: {
                        if (safe_loc[8] && (safe_pose[8][my_dir_ord] || rc.canTurn())) {
                            int score = 0;
                            MapLocation next = my_loc.add(Direction.CENTER);
                            for (int j = n_enemies; --j >= 0;) {
                                int dist = em_infos[j].loc.distanceSquaredTo(next);
                                if (dist <= 8) break try_dir;
                                score += dist;
                            }
                            if (score < closest) {
                                best = Direction.CENTER;
                                closest = score;
                            }
                        }
                    }

                    if (best != null) {
                        var safe_dir = safe_pose[best.ordinal()];
                        if (best != Direction.CENTER) {
                            Movement.raw_move(best);
                        }

                        if (safe_dir[my_dir_ord]) {
                            if (best == Direction.CENTER && rc.getTurningCooldownTurns() < (carrying == null ? 10 : 5)) {
                                Direction best_dir = null;
                                long best_score = 0;
                                if (safe_dir[0]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (-my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.NORTH;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[1]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (1 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.NORTHEAST;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[2]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (2 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.EAST;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[3]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (3 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.SOUTHEAST;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[4]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (4 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.SOUTH;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[5]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (5 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.SOUTHWEST;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[6]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (6 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.WEST;
                                        best_score = score;
                                    }
                                }
                                if (safe_dir[7]) check_dir: {
                                    long score = Rng.mcg();
                                    switch (7 - my_dir_ord) {
                                        case -1:
                                        case 7:
                                        case 1:
                                        case -7:
                                            score |= 1L << 31;
                                            break;
                                        case -2:
                                        case 6:
                                        case 2:
                                        case -6:
                                            score |= 2L << 31;
                                            break;
                                        default:
                                            break check_dir;
                                    }
                                    if (score > best_score) {
                                        best_dir = Direction.NORTHWEST;
                                        best_score = score;
                                    }
                                }

                                if (best_dir != my_dir && best_dir != null) {
                                    rc.turn(best_dir);
                                }
                            }
                        } else {
                            // TODO: pick the best
                            if (safe_dir[0]) rc.turn(Direction.NORTH);
                            else if (safe_dir[1]) rc.turn(Direction.NORTHEAST);
                            else if (safe_dir[2]) rc.turn(Direction.EAST);
                            else if (safe_dir[3]) rc.turn(Direction.SOUTHEAST);
                            else if (safe_dir[4]) rc.turn(Direction.SOUTH);
                            else if (safe_dir[5]) rc.turn(Direction.SOUTHWEST);
                            else if (safe_dir[6]) rc.turn(Direction.WEST);
                            else if (safe_dir[7]) rc.turn(Direction.NORTHWEST);
                        }
                    }
                }
            }
        }

        if (n_enemies == 0) return false;

        if (rc.isActionReady() && carrying == null) {
            if (rc.isMovementReady()) {
                if (rc.canTurn()) {
                    long best_score = 0;
                    MapLocation best_e_loc = null;
                    Direction best_dir0 = null, best_dir1 = null;
                    for (int i = n_enemies; --i >= 0; ) {
                        var em_info = em_infos[i];
                        var e_loc = em_info.loc;
                        if (my_loc.distanceSquaredTo(e_loc) > 8) continue;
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
                            Direction dir0;
                            if (rc.canMove(dir)) {
                                var next = my_loc.add(dir);
                                if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                    Direction dir1 = next.directionTo(e_loc);
                                    int ord0 = dir.ordinal(), ord1 = dir1.ordinal();
                                    switch (ord1 - em_info.dir.ordinal()) {
                                        default:
                                            if (Safety.safe_excluding_higher(ord0, ord1, mask)) {
                                                long score = 5L << 31;
                                                if (dir == dir1 || dir == my_dir) {
                                                    score |= 1L << 36;
                                                }
                                                if (score > best_score) {
                                                    best_dir0 = dir;
                                                    best_e_loc = e_loc;
                                                    best_dir1 = dir1;
                                                    best_score = score;
                                                }
                                            }

                                            if (Safety.safe_excluding_higher(ord0, (ord1 + 1) % 8, mask)) {
                                                long score = 4L << 31;
                                                var cur_dir1 = dir1.rotateRight();
                                                if (dir == cur_dir1 || dir == my_dir) {
                                                    score |= 1L << 36;
                                                }
                                                if (score > best_score) {
                                                    best_dir0 = dir;
                                                    best_e_loc = e_loc;
                                                    best_dir1 = cur_dir1;
                                                    best_score = score;
                                                }
                                            }

                                            if (Safety.safe_excluding_higher(ord0, (ord1 + 7) % 8, mask)) {
                                                long score = 4L << 31;
                                                var cur_dir1 = dir1.rotateLeft();
                                                if (dir == cur_dir1 || dir == my_dir) {
                                                    score |= 1L << 36;
                                                }
                                                if (score > best_score) {
                                                    best_dir0 = dir;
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
                            dir0 = dir.rotateLeft();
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
                            dir0 = dir.rotateRight();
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
                            Direction dir0;
                            if (rc.canMove(dir)) {
                                var next = my_loc.add(dir);
                                if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                    Direction dir1 = next.directionTo(e_loc);
                                    int ord0 = dir.ordinal(), ord1 = dir1.ordinal();
                                    if (Safety.safe_excluding_lower(ord0, ord1, mask)) {
                                        long score = 5L << 31;
                                        if (dir == dir1 || dir == my_dir) {
                                            score |= 1L << 36;
                                        }
                                        if (score > best_score) {
                                            best_dir0 = dir;
                                            best_e_loc = e_loc;
                                            best_dir1 = dir1;
                                            best_score = score;
                                        }
                                    }

                                    if (Safety.safe_excluding_lower(ord0, (ord1 + 1) % 8, mask)) {
                                        long score = 4L << 31;
                                        var cur_dir1 = dir1.rotateRight();
                                        if (dir == cur_dir1 || dir == my_dir) {
                                            score |= 1L << 36;
                                        }
                                        if (score > best_score) {
                                            best_dir0 = dir;
                                            best_e_loc = e_loc;
                                            best_dir1 = cur_dir1;
                                            best_score = score;
                                        }
                                    }

                                    if (Safety.safe_excluding_lower(ord0, (ord1 + 7) % 8, mask)) {
                                        long score = 4L << 31;
                                        var cur_dir1 = dir1.rotateLeft();
                                        if (dir == cur_dir1 || dir == my_dir) {
                                            score |= 1L << 36;
                                        }
                                        if (score > best_score) {
                                            best_dir0 = dir;
                                            best_e_loc = e_loc;
                                            best_dir1 = cur_dir1;
                                            best_score = score;
                                        }
                                    }
                                }
                            }
                            dir0 = dir.rotateLeft();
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
                            dir0 = dir.rotateRight();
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
                            Direction dir0;
                            if (rc.canMove(dir)) {
                                var next = my_loc.add(dir);
                                if (next.isAdjacentTo(e_loc) && !next.equals(e_loc)) {
                                    Direction dir1 = next.directionTo(e_loc);
                                    int ord0 = dir.ordinal(), ord1 = dir1.ordinal();
                                    switch (ord1 - e_ordinal) {
                                        default:
                                            if (Safety.safe_excluding_lower(ord0, ord1, mask)) {
                                                long score = 5L << 31;
                                                if (dir == dir1 || dir == my_dir) {
                                                    score |= 1L << 36;
                                                }
                                                if (score > best_score) {
                                                    best_dir0 = dir;
                                                    best_e_loc = e_loc;
                                                    best_dir1 = dir1;
                                                    best_score = score;
                                                }
                                            }

                                            if (Safety.safe_excluding_lower(ord0, (ord1 + 1) % 8, mask)) {
                                                long score = 4L << 31;
                                                var cur_dir1 = dir1.rotateRight();
                                                if (dir == cur_dir1 || dir == my_dir) {
                                                    score |= 1L << 36;
                                                }
                                                if (score > best_score) {
                                                    best_dir0 = dir;
                                                    best_e_loc = e_loc;
                                                    best_dir1 = cur_dir1;
                                                    best_score = score;
                                                }
                                            }

                                            if (Safety.safe_excluding_lower(ord0, (ord1 + 7) % 8, mask)) {
                                                long score = 4L << 31;
                                                var cur_dir1 = dir1.rotateLeft();
                                                if (dir == cur_dir1 || dir == my_dir) {
                                                    score |= 1L << 36;
                                                }
                                                if (score > best_score) {
                                                    best_dir0 = dir;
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
                            dir0 = dir.rotateLeft();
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
                            dir0 = dir.rotateRight();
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

                    if (best_e_loc != null) {
                        if (best_dir0 != Direction.CENTER) {
                            Movement.raw_move(best_dir0);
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
                                                            Movement.raw_move(dir0);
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
                                                    Movement.raw_move(dir0);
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
            } else if (rc.canTurn()) {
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
                            switch (ordinal - em_info.dir.ordinal()) {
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
                            if (health == my_health) {
                                switch (ordinal - em_info.dir.ordinal()) {
                                    case -5:
                                    case -4:
                                    case -3:
                                    case 3:
                                    case 4:
                                    case 5:
                                        continue;
                                }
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

        if (rc.isActionReady() && !has_trap) try_trap: {
            // Only trap if everyone's health is too high
            switch (n_enemies) { 
                case 30: if (em_infos[29].health < my_health) break try_trap;
                case 29: if (em_infos[28].health < my_health) break try_trap;
                case 28: if (em_infos[27].health < my_health) break try_trap;
                case 27: if (em_infos[26].health < my_health) break try_trap;
                case 26: if (em_infos[25].health < my_health) break try_trap;
                case 25: if (em_infos[24].health < my_health) break try_trap;
                case 24: if (em_infos[23].health < my_health) break try_trap;
                case 23: if (em_infos[22].health < my_health) break try_trap;
                case 22: if (em_infos[21].health < my_health) break try_trap;
                case 21: if (em_infos[20].health < my_health) break try_trap;
                case 20: if (em_infos[19].health < my_health) break try_trap;
                case 19: if (em_infos[18].health < my_health) break try_trap;
                case 18: if (em_infos[17].health < my_health) break try_trap;
                case 17: if (em_infos[16].health < my_health) break try_trap;
                case 16: if (em_infos[15].health < my_health) break try_trap;
                case 15: if (em_infos[14].health < my_health) break try_trap;
                case 14: if (em_infos[13].health < my_health) break try_trap;
                case 13: if (em_infos[12].health < my_health) break try_trap;
                case 12: if (em_infos[11].health < my_health) break try_trap;
                case 11: if (em_infos[10].health < my_health) break try_trap;
                case 10: if (em_infos[9].health < my_health) break try_trap;
                case 9: if (em_infos[8].health < my_health) break try_trap;
                case 8: if (em_infos[7].health < my_health) break try_trap;
                case 7: if (em_infos[6].health < my_health) break try_trap;
                case 6: if (em_infos[5].health < my_health) break try_trap;
                case 5: if (em_infos[4].health < my_health) break try_trap;
                case 4: if (em_infos[3].health < my_health) break try_trap;
                case 3: if (em_infos[2].health < my_health) break try_trap;
                case 2: if (em_infos[1].health < my_health) break try_trap;
                case 1: if (em_infos[0].health < my_health) break try_trap;
            }

            if (rc.isMovementReady()) {
                if (rc.isTurningReady()) {
                    // Conservative — only put traps directly in front of enemies
                    for (int i = n_enemies; --i > 0;) {
                        var em_info = em_infos[i];
                        var e_loc = em_info.loc;
                        var dir = em_info.dir;
                        var trap_loc = e_loc.add(dir);
                        if (rc.canPlaceRatTrap(trap_loc)) {
                            var mid = trap_loc.add(dir);
                            var dir0 = my_loc.directionTo(trap_loc.add(dir).add(dir));
                            int ord = dir0.ordinal();
                            if (safe_loc[ord]) {
                                var target = my_loc.add(dir0);
                                if (target.isAdjacentTo(mid) && !target.equals(mid)) {
                                    switch (mid.directionTo(target).ordinal() - dir.ordinal()) {
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            rc.placeRatTrap(trap_loc);
                                            var safe_dir = safe_pose[ord];

                                            if (dir0 != Direction.CENTER) {
                                                if (safe_dir[ord] && dir0 != my_dir) {
                                                    rc.turn(dir0);
                                                    my_dir_ord = ord;
                                                }

                                                Movement.raw_move(dir0);
                                            }

                                            if (!safe_dir[my_dir_ord]) { 
                                                if (safe_dir[0]) rc.turn(Direction.NORTH);
                                                else if (safe_dir[1]) rc.turn(Direction.NORTHEAST);
                                                else if (safe_dir[2]) rc.turn(Direction.EAST);
                                                else if (safe_dir[3]) rc.turn(Direction.SOUTHEAST);
                                                else if (safe_dir[4]) rc.turn(Direction.SOUTH);
                                                else if (safe_dir[5]) rc.turn(Direction.SOUTHWEST);
                                                else if (safe_dir[6]) rc.turn(Direction.WEST);
                                                else if (safe_dir[7]) rc.turn(Direction.NORTHWEST);
                                            }

                                            return false;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (rc.isActionReady()) {
            EnemyMicroInfo best = null;
            int best_score = 0;
            switch (n_enemies) { 
                case 30: {
                    var em_info = em_infos[29];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 29: {
                    var em_info = em_infos[28];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 28: {
                    var em_info = em_infos[27];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 27: {
                    var em_info = em_infos[26];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 26: {
                    var em_info = em_infos[25];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 25: {
                    var em_info = em_infos[24];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 24: {
                    var em_info = em_infos[23];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 23: {
                    var em_info = em_infos[22];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 22: {
                    var em_info = em_infos[21];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 21: {
                    var em_info = em_infos[20];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 20: {
                    var em_info = em_infos[19];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 19: {
                    var em_info = em_infos[18];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 18: {
                    var em_info = em_infos[17];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 17: {
                    var em_info = em_infos[16];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 16: {
                    var em_info = em_infos[15];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 15: {
                    var em_info = em_infos[14];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 14: {
                    var em_info = em_infos[13];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 13: {
                    var em_info = em_infos[12];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 12: {
                    var em_info = em_infos[11];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 11: {
                    var em_info = em_infos[10];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 10: {
                    var em_info = em_infos[9];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 9: {
                    var em_info = em_infos[8];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 8: {
                    var em_info = em_infos[7];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 7: {
                    var em_info = em_infos[6];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 6: {
                    var em_info = em_infos[5];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 5: {
                    var em_info = em_infos[4];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 4: {
                    var em_info = em_infos[3];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 3: {
                    var em_info = em_infos[2];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 2: {
                    var em_info = em_infos[1];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
                case 1: {
                    var em_info = em_infos[0];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > best_score) {
                            best_score = score;
                            best = em_info;
                        }
                    }
                }
            }
            if (best != null) {
                best.attack();
            }
        }

        if (rc.canTurn()) see_unseen: {
            switch (n_enemies) { 
                case 30:
                    if (rc.canSenseLocation(em_infos[29].loc)) {
                        break see_unseen;
                    }
                case 29:
                    if (rc.canSenseLocation(em_infos[28].loc)) {
                        break see_unseen;
                    }
                case 28:
                    if (rc.canSenseLocation(em_infos[27].loc)) {
                        break see_unseen;
                    }
                case 27:
                    if (rc.canSenseLocation(em_infos[26].loc)) {
                        break see_unseen;
                    }
                case 26:
                    if (rc.canSenseLocation(em_infos[25].loc)) {
                        break see_unseen;
                    }
                case 25:
                    if (rc.canSenseLocation(em_infos[24].loc)) {
                        break see_unseen;
                    }
                case 24:
                    if (rc.canSenseLocation(em_infos[23].loc)) {
                        break see_unseen;
                    }
                case 23:
                    if (rc.canSenseLocation(em_infos[22].loc)) {
                        break see_unseen;
                    }
                case 22:
                    if (rc.canSenseLocation(em_infos[21].loc)) {
                        break see_unseen;
                    }
                case 21:
                    if (rc.canSenseLocation(em_infos[20].loc)) {
                        break see_unseen;
                    }
                case 20:
                    if (rc.canSenseLocation(em_infos[19].loc)) {
                        break see_unseen;
                    }
                case 19:
                    if (rc.canSenseLocation(em_infos[18].loc)) {
                        break see_unseen;
                    }
                case 18:
                    if (rc.canSenseLocation(em_infos[17].loc)) {
                        break see_unseen;
                    }
                case 17:
                    if (rc.canSenseLocation(em_infos[16].loc)) {
                        break see_unseen;
                    }
                case 16:
                    if (rc.canSenseLocation(em_infos[15].loc)) {
                        break see_unseen;
                    }
                case 15:
                    if (rc.canSenseLocation(em_infos[14].loc)) {
                        break see_unseen;
                    }
                case 14:
                    if (rc.canSenseLocation(em_infos[13].loc)) {
                        break see_unseen;
                    }
                case 13:
                    if (rc.canSenseLocation(em_infos[12].loc)) {
                        break see_unseen;
                    }
                case 12:
                    if (rc.canSenseLocation(em_infos[11].loc)) {
                        break see_unseen;
                    }
                case 11:
                    if (rc.canSenseLocation(em_infos[10].loc)) {
                        break see_unseen;
                    }
                case 10:
                    if (rc.canSenseLocation(em_infos[9].loc)) {
                        break see_unseen;
                    }
                case 9:
                    if (rc.canSenseLocation(em_infos[8].loc)) {
                        break see_unseen;
                    }
                case 8:
                    if (rc.canSenseLocation(em_infos[7].loc)) {
                        break see_unseen;
                    }
                case 7:
                    if (rc.canSenseLocation(em_infos[6].loc)) {
                        break see_unseen;
                    }
                case 6:
                    if (rc.canSenseLocation(em_infos[5].loc)) {
                        break see_unseen;
                    }
                case 5:
                    if (rc.canSenseLocation(em_infos[4].loc)) {
                        break see_unseen;
                    }
                case 4:
                    if (rc.canSenseLocation(em_infos[3].loc)) {
                        break see_unseen;
                    }
                case 3:
                    if (rc.canSenseLocation(em_infos[2].loc)) {
                        break see_unseen;
                    }
                case 2:
                    if (rc.canSenseLocation(em_infos[1].loc)) {
                        break see_unseen;
                    }
                case 1:
                    if (rc.canSenseLocation(em_infos[0].loc)) {
                        break see_unseen;
                    }
            }

            Direction best = null;
            int max = 0, count;
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.NORTH, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.NORTH;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.NORTHEAST, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.NORTHEAST;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.EAST, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.EAST;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.SOUTHEAST, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.SOUTHEAST;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.SOUTH, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.SOUTH;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.SOUTHWEST, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.SOUTHWEST;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.WEST, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.WEST;
                max = count;
            }
            count = 0;
            for (int j = n_enemies; --j >= 0;) {
                if (my_loc.isWithinDistanceSquared(em_infos[j].loc, 20, Direction.NORTHWEST, 90)) {
                    ++count;
                }
            }
            if (count > max) {
                best = Direction.NORTHWEST;
                max = count;
            }

            // best should not be null
            rc.turn(best);
        }

        if (!rc.isMovementReady()) {
            if (rc.canTurn()) {
                var safe_dir = safe_pose[8];
                if (!safe_dir[my_dir_ord]) { 
                    if (safe_dir[0]) rc.turn(Direction.NORTH);
                    else if (safe_dir[1]) rc.turn(Direction.NORTHEAST);
                    else if (safe_dir[2]) rc.turn(Direction.EAST);
                    else if (safe_dir[3]) rc.turn(Direction.SOUTHEAST);
                    else if (safe_dir[4]) rc.turn(Direction.SOUTH);
                    else if (safe_dir[5]) rc.turn(Direction.SOUTHWEST);
                    else if (safe_dir[6]) rc.turn(Direction.WEST);
                    else if (safe_dir[7]) rc.turn(Direction.NORTHWEST);
                }
            }

            return false;
        }

        if (rc.isActionReady()) {
            if (rc.canTurn()) {
                long best_score = 0;
                Direction best = null;
                
                if (rc.canMove(Direction.NORTH)) {
                    var next = my_loc.add(Direction.NORTH);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[0];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[0]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHEAST)) {
                    var next = my_loc.add(Direction.NORTHEAST);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[1];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[1]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.EAST)) {
                    var next = my_loc.add(Direction.EAST);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[2];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[2]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.EAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHEAST)) {
                    var next = my_loc.add(Direction.SOUTHEAST);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[3];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[3]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTH)) {
                    var next = my_loc.add(Direction.SOUTH);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[4];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[4]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHWEST)) {
                    var next = my_loc.add(Direction.SOUTHWEST);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[5];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[5]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHWEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.WEST)) {
                    var next = my_loc.add(Direction.WEST);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[6];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[6]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.WEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHWEST)) {
                    var next = my_loc.add(Direction.NORTHWEST);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[7];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[7]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHWEST;
                        best_score = score;
                    }
                }
                {
                    var next = my_loc.add(Direction.CENTER);
                    boolean adj = false;
                    double sum = 0;
                    long min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
                        if (dist <= 2) {
                            var ord = next.directionTo(e_loc).ordinal();
                            var safe_dir = safe_pose[8];
                            adj |= safe_dir[ord] || safe_dir[(ord + 1) % 8] || safe_dir[(ord + 7) % 8];
                        }
                    }
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_loc[8]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.CENTER;
                        best_score = score;
                    }
                }

                // best should not be null
                int ord = best.ordinal();
                var safe_dir = safe_pose[ord];
                if (best != Direction.CENTER) {
                    if (safe_dir[ord]) {
                        rc.turn(best);
                        my_dir_ord = ord;
                    }

                    Movement.raw_move(best);
                }

                if (safe_dir[my_dir_ord]) {
                    if (best == Direction.CENTER && rc.getTurningCooldownTurns() < (carrying == null ? 10 : 5)) {
                        Direction best_dir = null;
                        best_score = 0;
                        if (safe_dir[0]) check_dir: {
                            long score = Rng.mcg();
                            switch (-my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.NORTH;
                                best_score = score;
                            }
                        }
                        if (safe_dir[1]) check_dir: {
                            long score = Rng.mcg();
                            switch (1 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.NORTHEAST;
                                best_score = score;
                            }
                        }
                        if (safe_dir[2]) check_dir: {
                            long score = Rng.mcg();
                            switch (2 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.EAST;
                                best_score = score;
                            }
                        }
                        if (safe_dir[3]) check_dir: {
                            long score = Rng.mcg();
                            switch (3 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.SOUTHEAST;
                                best_score = score;
                            }
                        }
                        if (safe_dir[4]) check_dir: {
                            long score = Rng.mcg();
                            switch (4 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.SOUTH;
                                best_score = score;
                            }
                        }
                        if (safe_dir[5]) check_dir: {
                            long score = Rng.mcg();
                            switch (5 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.SOUTHWEST;
                                best_score = score;
                            }
                        }
                        if (safe_dir[6]) check_dir: {
                            long score = Rng.mcg();
                            switch (6 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.WEST;
                                best_score = score;
                            }
                        }
                        if (safe_dir[7]) check_dir: {
                            long score = Rng.mcg();
                            switch (7 - my_dir_ord) {
                                case -1:
                                case 7:
                                case 1:
                                case -7:
                                    score |= 1L << 31;
                                    break;
                                case -2:
                                case 6:
                                case 2:
                                case -6:
                                    score |= 2L << 31;
                                    break;
                                default:
                                    break check_dir;
                            }
                            if (score > best_score) {
                                best_dir = Direction.NORTHWEST;
                                best_score = score;
                            }
                        }

                        if (best_dir != my_dir && best_dir != null) {
                            rc.turn(best_dir);
                        }
                    }
                } else {
                    // TODO: pick the best
                    if (safe_dir[0]) rc.turn(Direction.NORTH);
                    else if (safe_dir[1]) rc.turn(Direction.NORTHEAST);
                    else if (safe_dir[2]) rc.turn(Direction.EAST);
                    else if (safe_dir[3]) rc.turn(Direction.SOUTHEAST);
                    else if (safe_dir[4]) rc.turn(Direction.SOUTH);
                    else if (safe_dir[5]) rc.turn(Direction.SOUTHWEST);
                    else if (safe_dir[6]) rc.turn(Direction.WEST);
                    else if (safe_dir[7]) rc.turn(Direction.NORTHWEST);
                }
            } else {
                long best_score = 0;
                Direction best = null;
                
                if (rc.canMove(Direction.NORTH)) {
                    var next = my_loc.add(Direction.NORTH);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[0][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHEAST)) {
                    var next = my_loc.add(Direction.NORTHEAST);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[1][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.EAST)) {
                    var next = my_loc.add(Direction.EAST);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[2][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.EAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHEAST)) {
                    var next = my_loc.add(Direction.SOUTHEAST);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[3][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTH)) {
                    var next = my_loc.add(Direction.SOUTH);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[4][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHWEST)) {
                    var next = my_loc.add(Direction.SOUTHWEST);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[5][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHWEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.WEST)) {
                    var next = my_loc.add(Direction.WEST);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[6][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.WEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHWEST)) {
                    var next = my_loc.add(Direction.NORTHWEST);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[7][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHWEST;
                        best_score = score;
                    }
                }
                {
                    var next = my_loc.add(Direction.CENTER);
                    boolean adj = false;
                    double sum = 0;
                    int min = 10000;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        if (dist < min) {
                            min = dist;
                        }
                        sum += Math.sqrt(dist);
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
                    long score = (long) (sum * 100);
                    if (adj) {
                        score += 1L << 61;
                    } else {
                        score += (10000 - min) << 17;
                    }
                    if (safe_pose[8][my_dir_ord]) {
                        score |= 1L << 62;
                    }
                    if (score >= best_score) {
                        best = Direction.CENTER;
                        best_score = score;
                    }
                }

                // best should not be null
                if (best != Direction.CENTER) {
                    Movement.raw_move(best);
                    my_loc = rc.getLocation();
                }
            }

            EnemyMicroInfo best = null;
            int bestscore = 0;
            switch (n_enemies) { 
                case 30: {
                    var em_info = em_infos[29];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 29: {
                    var em_info = em_infos[28];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 28: {
                    var em_info = em_infos[27];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 27: {
                    var em_info = em_infos[26];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 26: {
                    var em_info = em_infos[25];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 25: {
                    var em_info = em_infos[24];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 24: {
                    var em_info = em_infos[23];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 23: {
                    var em_info = em_infos[22];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 22: {
                    var em_info = em_infos[21];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 21: {
                    var em_info = em_infos[20];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 20: {
                    var em_info = em_infos[19];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 19: {
                    var em_info = em_infos[18];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 18: {
                    var em_info = em_infos[17];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 17: {
                    var em_info = em_infos[16];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 16: {
                    var em_info = em_infos[15];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 15: {
                    var em_info = em_infos[14];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 14: {
                    var em_info = em_infos[13];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 13: {
                    var em_info = em_infos[12];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 12: {
                    var em_info = em_infos[11];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 11: {
                    var em_info = em_infos[10];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 10: {
                    var em_info = em_infos[9];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 9: {
                    var em_info = em_infos[8];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 8: {
                    var em_info = em_infos[7];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 7: {
                    var em_info = em_infos[6];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 6: {
                    var em_info = em_infos[5];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 5: {
                    var em_info = em_infos[4];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 4: {
                    var em_info = em_infos[3];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 3: {
                    var em_info = em_infos[2];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 2: {
                    var em_info = em_infos[1];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
                case 1: {
                    var em_info = em_infos[0];
                    var e_loc = em_info.loc;
                    if (rc.canAttack(e_loc)) {
                        int score = em_info.health;
                        if (score > bestscore) {
                            bestscore = score;
                            best = em_info;
                        }
                    }
                }
            }
            if (best != null) {
                best.attack();
            }
        } else {
            if (rc.canTurn()) {
                long best_score = 0;
                Direction best = null;
                
                if (rc.canMove(Direction.NORTH)) {
                    var next = my_loc.add(Direction.NORTH);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[0]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHEAST)) {
                    var next = my_loc.add(Direction.NORTHEAST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[1]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.EAST)) {
                    var next = my_loc.add(Direction.EAST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[2]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.EAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHEAST)) {
                    var next = my_loc.add(Direction.SOUTHEAST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[3]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTH)) {
                    var next = my_loc.add(Direction.SOUTH);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[4]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHWEST)) {
                    var next = my_loc.add(Direction.SOUTHWEST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[5]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHWEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.WEST)) {
                    var next = my_loc.add(Direction.WEST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[6]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.WEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHWEST)) {
                    var next = my_loc.add(Direction.NORTHWEST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[7]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHWEST;
                        best_score = score;
                    }
                }
                {
                    var next = my_loc.add(Direction.CENTER);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_loc[8]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.CENTER;
                        best_score = score;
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

                        Movement.raw_move(best);
                    }

                    Unit.debug("a", safe_dir[my_dir_ord]);
                    if (safe_dir[my_dir_ord]) {
                        if (best == Direction.CENTER && rc.getTurningCooldownTurns() < (carrying == null ? 10 : 5)) {
                            Direction best_dir = null;
                            best_score = 0;
                            if (safe_dir[0]) check_dir: {
                                long score = Rng.mcg();
                                switch (-my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.NORTH;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[1]) check_dir: {
                                long score = Rng.mcg();
                                switch (1 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.NORTHEAST;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[2]) check_dir: {
                                long score = Rng.mcg();
                                switch (2 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.EAST;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[3]) check_dir: {
                                long score = Rng.mcg();
                                switch (3 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.SOUTHEAST;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[4]) check_dir: {
                                long score = Rng.mcg();
                                switch (4 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.SOUTH;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[5]) check_dir: {
                                long score = Rng.mcg();
                                switch (5 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.SOUTHWEST;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[6]) check_dir: {
                                long score = Rng.mcg();
                                switch (6 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.WEST;
                                    best_score = score;
                                }
                            }
                            if (safe_dir[7]) check_dir: {
                                long score = Rng.mcg();
                                switch (7 - my_dir_ord) {
                                    case -1:
                                    case 7:
                                    case 1:
                                    case -7:
                                        score |= 1L << 31;
                                        break;
                                    case -2:
                                    case 6:
                                    case 2:
                                    case -6:
                                        score |= 2L << 31;
                                        break;
                                    default:
                                        break check_dir;
                                }
                                if (score > best_score) {
                                    best_dir = Direction.NORTHWEST;
                                    best_score = score;
                                }
                            }

                            if (best_dir != my_dir && best_dir != null) {
                                rc.turn(best_dir);
                            }
                        }
                    } else {
                        // TODO: pick the best
                        if (safe_dir[0]) rc.turn(Direction.NORTH);
                        else if (safe_dir[1]) rc.turn(Direction.NORTHEAST);
                        else if (safe_dir[2]) rc.turn(Direction.EAST);
                        else if (safe_dir[3]) rc.turn(Direction.SOUTHEAST);
                        else if (safe_dir[4]) rc.turn(Direction.SOUTH);
                        else if (safe_dir[5]) rc.turn(Direction.SOUTHWEST);
                        else if (safe_dir[6]) rc.turn(Direction.WEST);
                        else if (safe_dir[7]) rc.turn(Direction.NORTHWEST);
                    }
                }
            } else {
                int best_score = 0;
                Direction best = null;
                
                if (rc.canMove(Direction.NORTH)) {
                    var next = my_loc.add(Direction.NORTH);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[0][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHEAST)) {
                    var next = my_loc.add(Direction.NORTHEAST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[1][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.EAST)) {
                    var next = my_loc.add(Direction.EAST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[2][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.EAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHEAST)) {
                    var next = my_loc.add(Direction.SOUTHEAST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[3][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHEAST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTH)) {
                    var next = my_loc.add(Direction.SOUTH);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[4][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTH;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.SOUTHWEST)) {
                    var next = my_loc.add(Direction.SOUTHWEST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[5][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.SOUTHWEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.WEST)) {
                    var next = my_loc.add(Direction.WEST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[6][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.WEST;
                        best_score = score;
                    }
                }
                if (rc.canMove(Direction.NORTHWEST)) {
                    var next = my_loc.add(Direction.NORTHWEST);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[7][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.NORTHWEST;
                        best_score = score;
                    }
                }
                {
                    var next = my_loc.add(Direction.CENTER);
                    double sum = 0;
                    for (int j = n_enemies; --j >= 0; ) {
                        var e_loc = em_infos[j].loc;
                        int dist = next.distanceSquaredTo(e_loc);
                        sum += Math.sqrt(dist);
                    }
                    int score = (int) (sum * 100);
                    if (safe_pose[8][my_dir_ord]) {
                        score |= 1 << 30;
                    }
                    if (score >= best_score) {
                        best = Direction.CENTER;
                        best_score = score;
                    }
                }

                if (best == null) {
                    throw new Exception("Impos");
                } else {
                    if (best_score < (1 << 30)) {
                        Unit.debug("Nowhere is safe");
                    }
                    if (best != Direction.CENTER) {
                        Movement.raw_move(best);
                    }
                }
            }
        }

        return false;
    }
}