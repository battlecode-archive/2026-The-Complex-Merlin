package lactosetolerantalexa;

import battlecode.common.*;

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
                    long dist = cur.distanceSquaredTo(closest_enemy);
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
                Movement.move(best);
            }

            Spawning.enemy_defence_spawn(closest_enemy);

            if(rc.canAttack(closest_enemy, 5)) {
                rc.attack(closest_enemy, 5);
            }
        } else {
            if (rc.isCooperation() && rc.isMovementReady()) {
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

        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(Unit.directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
        }

        MapLocation cur = loc.add(Direction.NORTH).add(Direction.NORTHWEST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.WEST).add(Direction.SOUTHWEST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.SOUTH).add(Direction.SOUTHEAST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.EAST).add(Direction.NORTHEAST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.NORTH).add(Direction.NORTHEAST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.WEST).add(Direction.NORTHWEST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.SOUTH).add(Direction.SOUTHWEST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }
        cur = loc.add(Direction.EAST).add(Direction.SOUTHEAST);
        if (rc.canPlaceCatTrap(cur)) {
            rc.placeCatTrap(cur);
        }

        if (!rc.isCooperation()) {
            AttackCat.king_place_traps();
        }

        loc = rc.getLocation();
        int x = loc.x >>> 1;
        int y = loc.y >>> 1;
        int hash = x << 5 | y;
        rc.writeSharedArray(62, hash);
    }
}
