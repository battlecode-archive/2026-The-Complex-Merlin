package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;

public class Communications {
    public static void read_array() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue;
        while (mines.length() < 60) {
            int hash = rc.readSharedArray(mines.length());
            if (hash == 0) break;
            --hash;
            char c = (char) hash;
            mines.append(c);
            int idx = mines_queue.indexOf(String.valueOf(c));
            if (idx != -1) {
                mines_queue.deleteCharAt(idx);
            }
        }
        for (int i = mines.length(); --i >= 0;) {
            int hash = mines.charAt(i);
            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
            rc.setIndicatorLine(rc.getLocation(), new MapLocation(x, y), 200, 200, 0);
        }

        int hash = rc.readSharedArray(62);
        int x = hash >>> 5 << 1, y = (hash & 31) << 1;
        Unit.home = new MapLocation(x, y);
//        rc.setIndicatorLine(rc.getLocation(), home, 0, 255, 0);
    }

    public static void broadcast_queue() {
        StringBuilder mines_queue = Unit.mines_queue;
        if (mines_queue.isEmpty()) return;

        RobotController rc = Unit.rc;
        if (rc.getLocation().distanceSquaredTo(Unit.home) <= 16) {
            int msg = 0;
            for (int i = Math.min(3, mines_queue.length()); --i >= 0;) {
                char c = mines_queue.charAt(0);
                mines_queue.deleteCharAt(0);
                ++c;
                msg = msg << 10 | c;
            }
            rc.squeak(msg);
        }
    }

    public static void read_squeaks() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder mines = Unit.mines;
        Message[] msgs = rc.readSqueaks(rc.getRoundNum() - 1);
        for (Message msg : msgs) {
            for (int info = msg.getBytes(); info > 0; info >>>= 10) {
                if (mines.length() == 60) return;
                int hash = info & 1023;
                char c = (char) hash;
                --c;
                int idx = mines.indexOf(String.valueOf(c));
                if (idx == -1) {
                    rc.writeSharedArray(mines.length(), hash);
                    mines.append(c);
                }
            }
        }
    }
}
