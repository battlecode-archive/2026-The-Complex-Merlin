package lactosetolerantalexa;

import battlecode.common.*;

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
            rc.writeSharedArray(63, 0);
            Spawning.econ_spawn();

            Terraform.unstuck_king();
        }
        Unit.debug(rc.getGlobalCheese());
    }
}
