package lactosetolerantalexa;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class MoreKings {
    public static boolean right_time() {
        RobotController rc = Unit.rc;
        if(Unit.num_kings == 5) return false;
        int turns_left = (2000 - rc.getRoundNum());
        if(turns_left <= 50) return true;
        int approximate_cheese_per_round = Math.min(rc.getCurrentRatCost() / 10, Unit.mines.length());
        return (rc.getGlobalCheese() - (turns_left + 1000)) + turns_left * approximate_cheese_per_round
                >= (turns_left - 50) * (2 * (Unit.num_kings + 1));
    }

    public static MapLocation furthest_mine() {
        MapLocation furthest_mine = null;
        int bestdist = -1;
        for (int i = 0; i < Unit.mines.length(); i++) {
            int hash = Unit.mines.charAt(i);
            int x = hash >>> 5 << 1;
            int y = (hash & 31) << 1;
            MapLocation mine = new MapLocation(x, y);
            int closest_dist = 10000;
            for(int j = 0; j < Unit.num_kings; j++) {
                closest_dist = Math.min(closest_dist, Unit.kings[j].distanceSquaredTo(mine));
            }
            if(closest_dist > bestdist) {
                furthest_mine = mine;
                bestdist = closest_dist;
            }
        }

        return furthest_mine;
    }

}
