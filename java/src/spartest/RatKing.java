package spartest;

import battlecode.common.Direction;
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
            Stats.adrenaline = 6;
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(AttackCat.cat_loc));
            }
        }
        MapLocation cat_loc = AttackCat.cat_loc;

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        MapLocation loc = rc.getLocation();

        if (--Stats.adrenaline >= 0) {
            int x = cat_loc.x, y = cat_loc.y;
            ++x;
            ++y;
            int hash = (x >>> 1 << 5) | (y >>> 1);
            rc.writeSharedArray(63, hash);
            Spawning.cat_defence_spawn(cat_loc);

            KingMicro.do_micro();
        } else if(enemy_infos.length > 0) {
            rc.setIndicatorDot(enemy_infos[0].getLocation(), 255, 0, 255);
            if(rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(enemy_infos[0].getLocation()));
            }
            Spawning.enemy_defence_spawn();
        } else {
            if (rc.isCooperation() && rc.isMovementReady()) {
                RobotInfo[] ally_infos = Unit.ally_infos;
                Direction[] dirs = new Direction[ally_infos.length];
                int sz = 0;

                for (int i = ally_infos.length; --i >= 0;) {
                    RobotInfo ally_info = ally_infos[i];
                    if (ally_info.cheeseAmount > 0) {
                        rc.setIndicatorLine(loc, ally_info.getLocation(), 255, 255, 0);
                        Direction dir = loc.directionTo(ally_info.getLocation());
                        if (rc.canMove(dir)) {
                            dirs[sz++] = dir;
                        }
                    }
                }

                if (sz > 0) {
                    rc.move(dirs[Rng.xss() % sz]);
                }
            }

            rc.writeSharedArray(63, 0);
            Spawning.econ_spawn();

            Terraform.unstuck_king();
        }

        loc = rc.getLocation();
        int x = loc.x >>> 1;
        int y = loc.y >>> 1;
        int hash = x << 5 | y;
        rc.writeSharedArray(62, hash);
    }
}
