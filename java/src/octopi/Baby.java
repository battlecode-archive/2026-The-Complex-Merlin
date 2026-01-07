package octopi;

import battlecode.common.*;

import java.util.Random;

public class Baby {
    RobotController rc;
    static private Random rand = new Random();
    public Baby(RobotController rc) {
        this.rc = rc;
    }

    public void run() throws GameActionException {
        while (true) {
            if (rc.canBecomeRatKing()) {
                rc.becomeRatKing();
                int ratKingCount = rc.readSharedArray(0);
                rc.writeSharedArray(0, ratKingCount + 1);
                Clock.yield();
            }
            MapLocation trap = rc.getLocation().add(rc.getDirection()).add(rc.getDirection());
            if (rc.canPlaceCatTrap(trap)) {
                rc.placeCatTrap(trap);
                Clock.yield();
            }
            RobotInfo[] nearbyRobots = rc.senseNearbyRobots(10, rc.getTeam().opponent());
            for (RobotInfo robot : nearbyRobots) {
                if (robot.getType().equals(UnitType.CAT)) {
                    if (rc.canAttack(robot.getLocation())) {
                        rc.attack(robot.getLocation());
                        Clock.yield();
                    }
                }
            }
//            Clock.yield();
            if (rand.nextInt(3)==0 && rc.canMoveForward()) rc.moveForward();
        }
        /*
        MapInfo[] nearbyCheese = rc.senseNearbyMapInfos(rc.getLocation());
        for (MapInfo cheeseLoc : nearbyCheese) {
            if (rc.canPickUpCheese(cheeseLoc.getMapLocation())) {
                rc.pickUpCheese(cheeseLoc.getMapLocation());
                return;
            }
        }
        */
    }
}
