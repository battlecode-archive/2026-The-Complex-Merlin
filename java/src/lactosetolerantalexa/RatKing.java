package lactosetolerantalexa;

import battlecode.common.*;

public class RatKing {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;

        if(rc.getRoundNum() == Unit.born_turn) {
            MapLocation loc = rc.getLocation();
            int x = loc.x >>> 1;
            int y = loc.y >>> 1;
            int hash = x << 5 | y;
            Unit.king_index = Unit.num_kings;
            Unit.num_kings++;
            rc.writeSharedArray(55 + Unit.king_index, hash + 1);
        }

        Communications.read_array();
        Communications.read_squeaks();

        if (Unit.cat_infos.length > 0) {
            RobotInfo cat_info = Unit.cat_infos[0];
            AttackCat.cat_loc = cat_info.getLocation();
            Stats.adrenaline = 6;
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(AttackCat.cat_loc));
            }
        }
        MapLocation cat_loc = AttackCat.cat_loc;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        MapLocation loc = rc.getLocation();

        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        RobotInfo[] ally_infos = Unit.ally_infos;

        MapLocation closest_enemy = null;
        int bestdist = 100000;
        for(RobotInfo enemy_info : Unit.enemy_infos) {
            int curdist = enemy_info.getLocation().distanceSquaredTo(Unit.centre);
            if(closest_enemy == null || curdist < bestdist) {
                bestdist = curdist;
                closest_enemy = enemy_info.getLocation();
            }
        }

        if (--Stats.adrenaline >= 0) {
            int x = cat_loc.x, y = cat_loc.y;
            ++x;
            ++y;
            int hash = (x >>> 1 << 5) | (y >>> 1);
            rc.writeSharedArray(63, hash);

            if(enemy_infos.length > 0) Spawning.enemy_defence_spawn(closest_enemy);
            else Spawning.cat_defence_spawn(cat_loc);

            KingMicro.do_micro();
        }
        else if(enemy_infos.length > 0) {
            Direction best = null;
            long cur_dist = loc.distanceSquaredTo(closest_enemy), score = 0;
            Direction[] directions = Unit.directions;
            for (int i = 8; --i >= 0; ) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    if (rc.onTheMap(cur.add(dir).add(dir))) {
                        long dist = cur.distanceSquaredTo(closest_enemy);
                        if (cat_loc != null) dist -= cur.distanceSquaredTo(cat_loc);
                        if (dist > cur_dist) {
                            dist = dist << 31 | Rng.xss();
                            if (dist > score) {
                                best = dir;
                                score = dist;
                            }
                        }
                    }
                }
            }
            if (best != null) {
                Movement.move(best);
            }

            Spawning.enemy_defence_spawn(closest_enemy);

            if(rc.canAttack(closest_enemy, 2)) {
                rc.attack(closest_enemy, 2);
            }
        } else {
            if(MoreKings.right_time()) {
                MapLocation temp = MoreKings.furthest_mine();
                if(Unit.new_king_location != null) temp = Unit.new_king_location;
                rc.setIndicatorLine(loc, temp, 0, 0, 255);
                if(temp != null) {
                    int x = temp.x >>> 1;
                    int y = temp.y >>> 1;
                    int hash = x << 5 | y;
                    rc.writeSharedArray(60, hash + 1);
                }
            } else {
                rc.writeSharedArray(60, 0);
            }
            KingMicro.hill_climb();

            rc.writeSharedArray(63, 0);
            Spawning.econ_spawn();

            Terraform.unstuck_king();
        }

        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(Unit.directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
        }

        if(rc.getRoundNum() <= 20) {
            AttackCat.king_place_traps();
        }

        loc = rc.getLocation();
        int x = loc.x >>> 1;
        int y = loc.y >>> 1;
        int hash = x << 5 | y;
        rc.writeSharedArray(55 + Unit.king_index, hash + 1);
    }
}
