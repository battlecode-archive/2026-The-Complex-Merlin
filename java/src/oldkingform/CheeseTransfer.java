package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Unit;

public class CheeseTransfer {
    public static void pick_or_give_cheese() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        int raw_cheese = rc.getRawCheese();
        MapLocation home = lactosetolerantalexa.Unit.home;
        if (rc.canTransferCheese(home, raw_cheese)) {
            rc.transferCheese(home, raw_cheese);
        }
        MapLocation loc = rc.getLocation();
        Direction[] directions = lactosetolerantalexa.Unit.directions;
        boolean aged = rc.getRoundNum() - lactosetolerantalexa.Unit.born_turn > 50;
        if (rc.canTurn()) {
            StringBuilder cheeses = lactosetolerantalexa.Unit.cheeses;
            for (int i = cheeses.length(); --i >= 0; ) {
                int hash = cheeses.charAt(i);
                MapLocation cur = new MapLocation(hash >>> 6, hash & 63);
                if (cur.isAdjacentTo(loc)) {
                    Direction dir = loc.directionTo(cur);
                    if (dir != Direction.CENTER) {
                        if (rc.getDirection() != dir) {
                            rc.turn(dir);
                            break;
                        }
                    }
                }
            }
        }
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
            if(rc.isCooperation()) {
                if(rc.canRemoveCatTrap(cur) && aged && lactosetolerantalexa.Unit.cat_infos.length == 0 && cur.distanceSquaredTo(Unit.home) > 8) {
                    rc.removeCatTrap(cur);
                }
            }
        }
    }

}
