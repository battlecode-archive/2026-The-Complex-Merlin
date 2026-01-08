package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;

public class RatKing {
    public static void run() throws GameActionException {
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

        if (--AttackCat.adrenaline >= 0) {
            int x = cat_loc.x, y = cat_loc.y;
            ++x;
            ++y;
            int hash = (x >>> 1 << 5) | (y >>> 1);
            rc.writeSharedArray(63, hash);
            Spawning.defence_spawn(cat_loc);

            KingMicro.do_micro();

            MapLocation loc = rc.getLocation();
            x = loc.x >>> 1;
            y = loc.y >>> 1;
            hash = x << 5 | y;
            rc.writeSharedArray(62, hash);
        } else {
            RobotInfo[] ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
            if(ally_infos.length > 0) {
                Unit.nav.move(ally_infos[Rng.xss() % ally_infos.length].getLocation());
                MapLocation loc = rc.getLocation();
                int x = loc.x >>> 1;
                int y = loc.y >>> 1;
                int hash = x << 5 | y;
                rc.writeSharedArray(62, hash);
            }

            rc.writeSharedArray(63, 0);
            Spawning.econ_spawn();
        }

    }
}
