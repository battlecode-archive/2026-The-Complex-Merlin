package betterrush;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class CheeseTransfer {
    public static void pick_or_give_cheese() throws GameActionException {
        RobotController rc = Unit.rc;
        int raw_cheese = rc.getRawCheese();
        MapLocation home = Unit.closest_king;
        if (rc.canTransferCheese(home, raw_cheese)) {
            rc.transferCheese(home, raw_cheese);
        }
        MapLocation loc = rc.getLocation();
        Direction[] directions = Unit.directions;
        boolean aged = rc.getRoundNum() - Unit.born_turn > 50;
//        if (rc.canTurn()) {
//            StringBuilder cheeses = Unit.cheeses;
//            for (int i = cheeses.length(); --i >= 0; ) {
//                int hash = cheeses.charAt(i);
//                MapLocation cur = new MapLocation(hash >>> 6, hash & 63);
//                if (cur.isAdjacentTo(loc)) {
//                    Direction dir = loc.directionTo(cur);
//                    if (dir != Direction.CENTER) {
//                        if (rc.getDirection() != dir) {
//                            rc.turn(dir);
//                            break;
//                        }
//                    }
//                }
//            }
//        }
//        for (int i = 9; --i >= 0;) {
//            MapLocation cur = loc.add(directions[i]);
//            if (rc.canPickUpCheese(cur)) {
//                rc.pickUpCheese(cur);
//            }
//            if(rc.isCooperation()) {
//                if(rc.canRemoveCatTrap(cur) && aged && Unit.cat_infos.length == 0 && cur.distanceSquaredTo(Unit.closest_king) > 8) {
//                    rc.removeCatTrap(cur);
//                }
//            }
//        }
    }

}
