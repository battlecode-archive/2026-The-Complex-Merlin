package lactosetolerantalexa;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;

public class RatKing {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;

        Communications.read_squeaks();

        if (Unit.cat_infos.length > 0) {
            RobotInfo cat_info = Unit.cat_infos[0];
            AttackCat.cat_loc = cat_info.getLocation();
            AttackCat.adrenaline = 8;
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(AttackCat.cat_loc));
            }
        }
        MapLocation cat_loc = AttackCat.cat_loc;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());

        if (--AttackCat.adrenaline >= 0) {
            int x = cat_loc.x, y = cat_loc.y;
            ++x;
            ++y;
            int hash = (x >>> 1 << 5) | (y >>> 1);
            rc.writeSharedArray(63, hash);
            Spawning.cat_defence_spawn(cat_loc);

            KingMicro.do_micro();
        }
        else if(enemy_infos.length > 0) {
            rc.setIndicatorDot(enemy_infos[0].getLocation(), 255, 0, 255);
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(enemy_infos[0].getLocation()));
            }
            Spawning.enemy_defence_spawn();
        }
        else {
            if(rc.isCooperation()) {
                RobotInfo[] ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
                if (ally_infos.length > 0) {
                    Unit.nav.move(ally_infos[Rng.xss() % ally_infos.length].getLocation());
                }
            }


            rc.writeSharedArray(63, 0);
            Spawning.econ_spawn();
        }

        MapLocation loc = rc.getLocation();
        int x = loc.x >>> 1;
        int y = loc.y >>> 1;
        int hash = x << 5 | y;
        rc.writeSharedArray(62, hash);
    }
}
