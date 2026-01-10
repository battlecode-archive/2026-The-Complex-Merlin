package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Unit;

public class Endgame {
    public static boolean is_centre, did_gather;
    public static MapLocation new_king;

    public static boolean active() {
        return lactosetolerantalexa.Unit.rc.getRoundNum() >= 1850;
    }

    public static boolean good_loc() throws GameActionException {
        if (active()) {
            RobotController rc = lactosetolerantalexa.Unit.rc;
            MapLocation home = lactosetolerantalexa.Unit.home;
            if (rc.canSenseLocation(home)) {
                home = rc.senseRobotAtLocation(home).getLocation();
                int dist = rc.getLocation().distanceSquaredTo(home);
                if (dist >= 9 && dist <= 16) {
                    return Bfs.clear;
                }
            }
        }

        return false;
    }

    public static void update() throws GameActionException {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        int hash = rc.readSharedArray(61);
        if (hash > 0) {
            --hash;
            new_king = new MapLocation((hash >>> 5) << 1, (hash & 31) << 1);
            Unit.debug(new_king);
            if (rc.getLocation().isAdjacentTo(new_king)) {
                is_centre = did_gather;
            } else {
                is_centre = false;
            }
        }

        for (Message msg: rc.readSqueaks(rc.getRoundNum() - 1)) {
            if (msg.getBytes() == 1) {
                new_king = msg.getSource();
            }
        }

        for (Message msg: rc.readSqueaks(rc.getRoundNum())) {
            if (msg.getBytes() == 1) {
                new_king = msg.getSource();
            }
        }
    }
}
