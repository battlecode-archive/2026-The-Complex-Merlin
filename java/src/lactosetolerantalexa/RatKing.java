package lactosetolerantalexa;

import battlecode.common.*;

public class RatKing {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;

        if (rc.getRoundNum() == 1) {
            Unit.king_index = 0;
            Unit.num_kings = 1;
        }

        Communications.check_dead_kings();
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

        if(!MoreKings.right_time()) {
            rc.writeSharedArray(60, 0);
        }

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        MapLocation loc = rc.getLocation();

        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        RobotInfo[] ally_infos = Unit.ally_infos;

        MapLocation closest_enemy = null;
        int bestdist = 10000;
        for(RobotInfo enemy_info : enemy_infos) {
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
            int bestscore = 0;

            Direction[] directions = Unit.directions;
            for (int i = 8; --i >= 0; ) {
                Direction dir = directions[i];
                if (rc.canMove(dir)) {
                    MapLocation cur = loc.add(dir);
                    if (rc.onTheMap(cur.add(dir).add(dir))) {
                        int score = 0;
                        for(RobotInfo ally_info : ally_infos) {
                            score += (30 - ally_info.getLocation().distanceSquaredTo(loc));
                        }
                        for(RobotInfo enemy_info : enemy_infos) {
                            score += enemy_info.getLocation().distanceSquaredTo(loc);
                        }
                        if (cat_loc != null) score += 2 * cur.distanceSquaredTo(cat_loc);
                        if(score > bestscore) {
                            bestscore = score;
                            best = dir;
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

        Communications.write_loc();
    }
}
