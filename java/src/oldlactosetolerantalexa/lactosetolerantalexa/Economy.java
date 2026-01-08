package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Economy {
    public static int dissatisfaction;

    public static void detect_cheese() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder cheeses = Unit.cheeses;
        for (int i = cheeses.length(); --i >= 0;) {
            int hash = cheeses.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            MapLocation cur = new MapLocation(x, y);
            if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                cheeses.deleteCharAt(i);
            }
        }

        MapInfo[] map_infos = Unit.map_infos;
        for (MapInfo map_info : map_infos) {
            if (map_info.getCheeseAmount() > 0 && map_info.isPassable()) {
                MapLocation cur = map_info.getMapLocation();
                char c = (char) (cur.x << 6 | cur.y);
                if (cheeses.indexOf(String.valueOf(c)) == -1) {
                    cheeses.append(c);
                }
            }
        }

        if (cheeses.length() > 20) {
            cheeses.delete(0, cheeses.length() - 20);
        }

        if (cheeses.length() >= 10) {
            dissatisfaction -= 5;
            if (dissatisfaction < 0) dissatisfaction = 0;
        } else {
            dissatisfaction++;
        }
    }
}
