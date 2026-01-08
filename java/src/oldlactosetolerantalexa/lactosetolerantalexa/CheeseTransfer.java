package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class CheeseTransfer {
    public static void pick_or_give_cheese() throws GameActionException {
        RobotController rc = Unit.rc;
        int raw_cheese = rc.getRawCheese();
        MapLocation home = Unit.home;
        if (rc.canTransferCheese(home, raw_cheese)) {
            rc.transferCheese(home, raw_cheese);
        }
        MapLocation loc = rc.getLocation();
        Direction[] directions = Unit.directions;
        boolean aged = rc.getRoundNum() - Unit.born_turn > 50;
        for (int i = 9; --i >= 0;) {
            MapLocation cur = loc.add(directions[i]);
            if (rc.canPickUpCheese(cur)) {
                rc.pickUpCheese(cur);
            }
            if(rc.canRemoveCatTrap(cur) && aged && Unit.cat_infos.length == 0) {
                rc.removeCatTrap(cur);
            }
        }
    }

}
