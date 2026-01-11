package oldlactosetolerantalexa;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class CheeseTransfer {
    public static void pick_or_give_cheese() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder cheeses = Unit.cheeses;
        MapLocation loc = rc.getLocation();
        MapLocation[] cheese_locs = new MapLocation[cheeses.length()];
        int sz = 0;
        for (int i = cheeses.length(); --i >= 0;) {
            int hash = cheeses.charAt(i);
            MapLocation cur = new MapLocation(hash >>> 6, hash & 63);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            } else if (cur.distanceSquaredTo(loc) <= 4 && !rc.canSenseLocation(cur)) {
                cheese_locs[sz++] = cur;
            }
        }
        int raw_cheese = rc.getRawCheese();
        MapLocation home = Unit.closest_king;
        if (rc.canTransferCheese(home, raw_cheese)) {
            rc.transferCheese(home, raw_cheese);
        }
        Direction[] directions = Unit.directions;
        boolean aged = rc.getRoundNum() - Unit.born_turn > 50;
        if (rc.canTurn() && sz > 0) {
            rc.turn(loc.directionTo(cheese_locs[0]));
            for (int i = sz; --i >= 0;) {
                MapLocation cur = cheese_locs[i];
                if (rc.canPickUpCheese(cur)) {
                    rc.pickUpCheese(cur);
                }
            }
        }
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
            if(rc.isCooperation()) {
                if(rc.canRemoveCatTrap(cur) && aged && Unit.cat_infos.length == 0 && cur.distanceSquaredTo(Unit.closest_king) > 8) {
                    rc.removeCatTrap(cur);
                }
            }
        }
    }

}
