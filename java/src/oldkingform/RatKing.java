package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.*;
import lactosetolerantalexa.Endgame;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Stats;
import lactosetolerantalexa.Unit;

public class RatKing {
    public static void run() throws Exception {
        if (lactosetolerantalexa.Unit.born_turn > 1) {
            KingMicro.retreat_from_king();
            return;
        }

        RobotController rc = lactosetolerantalexa.Unit.rc;

        Communications.read_squeaks();
        if (lactosetolerantalexa.Endgame.new_king != null) {
            rc.setIndicatorLine(rc.getLocation(), Endgame.new_king, 0, 0, 0);
        }

        if (lactosetolerantalexa.Unit.cat_infos.length > 0) {
            RobotInfo cat_info = lactosetolerantalexa.Unit.cat_infos[0];
            AttackCat.cat_loc = cat_info.getLocation();
            lactosetolerantalexa.Stats.adrenaline = 6;
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(AttackCat.cat_loc));
            }
        }
        MapLocation cat_loc = AttackCat.cat_loc;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        MapLocation loc = rc.getLocation();

        lactosetolerantalexa.Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        RobotInfo[] ally_infos = lactosetolerantalexa.Unit.ally_infos;

        MapLocation closest_enemy = null;
        int bestdist = 100000;
        for(RobotInfo enemy_info : lactosetolerantalexa.Unit.enemy_infos) {
            int curdist = enemy_info.getLocation().distanceSquaredTo(lactosetolerantalexa.Unit.centre);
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
            Direction[] directions = lactosetolerantalexa.Unit.directions;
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
        rc.writeSharedArray(62, hash);
    }
}
