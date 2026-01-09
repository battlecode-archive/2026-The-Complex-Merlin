package lactosetolerantalexa;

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
        if (Endgame.active()) return;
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
            rc.squeak(msg << 2);
        }
    }

    public static void gather() {
        Unit.debug("Home at " + Unit.home);
        RobotController rc = Unit.rc;
        rc.squeak(1);
        Endgame.did_gather = true;
    }

    public static void read_squeaks() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder mines = Unit.mines;
        Message[] msgs = rc.readSqueaks(rc.getRoundNum() - 1);
        StringBuilder DEVS_FIX_THIS_PLS = new StringBuilder();
        for (Message msg : msgs) {
            char c = (char) msg.getSenderID();
            if (DEVS_FIX_THIS_PLS.indexOf(String.valueOf(c)) != -1) continue;
            DEVS_FIX_THIS_PLS.append(c);
            int info = msg.getBytes();
            switch (info & 3) {
                case 0:
                    for (info >>= 2; info > 0; info >>>= 10) {
                        if (mines.length() == 60) return;
                        int hash = info & 1023;
                        c = (char) hash;
                        --c;
                        int idx = mines.indexOf(String.valueOf(c));
                        if (idx == -1) {
                            rc.writeSharedArray(mines.length(), hash);
                            mines.append(c);
                        }
                    }
                    break;
                case 1:
                    if (Endgame.new_king == null) {
                        MapLocation loc = msg.getSource();
                        Endgame.new_king = loc;
                        Unit.debug(msg.getSenderID() + " at " + loc);
                        rc.writeSharedArray(61, ((loc.x >>> 1) << 5 | (loc.y >>> 1)) + 1);
                    } else {
                        if (rc.readSharedArray(61) == 0) {
                            Unit.debug("reset " + msg.getSenderID());
                            Endgame.new_king = null;
                        }
                    }
            }
        }
    }
}
