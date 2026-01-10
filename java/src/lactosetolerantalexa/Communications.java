package lactosetolerantalexa;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;

public class Communications {
    public static int[] king_parity = {-1, -1, -1, -1, -1};

    public static void check_dead_kings() throws GameActionException {
        RobotController rc = Unit.rc;
        for (int i = 5; --i >= 0;) {
            int hash = rc.readSharedArray(i + 55);
            if (hash > 0) {
                int bit = hash & 1;
                if (bit == king_parity[i]) {
                    // King died
                    rc.writeSharedArray(i + 55, 0);
                } else {
                    king_parity[i] = bit;
                }
            }
        }
    }

    public static void read_array() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue;
        while (mines.length() < 55) {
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

        Unit.num_kings = 0;
        MapLocation[] kings = Unit.kings;
        int[] king_parity = Communications.king_parity;
        for(int i = 0; i < 5; ++i) {
            int hash = rc.readSharedArray(i + 55);
            if(hash > 0) {
                int bit = hash & 1;
                if (bit != king_parity[i]) {
                    Unit.debug(hash);
                    king_parity[i] = bit;
                    hash >>= 1;
                    --hash;
                    int x = hash / 20 * 3, y = hash % 20 * 3;
                    kings[i] = new MapLocation(x, y);
                    System.out.println(kings[i]);
                    rc.setIndicatorLine(rc.getLocation(), kings[i], 0, 255, 0);
                    ++Unit.num_kings;
                    continue;
                }
            }

            king_parity[i] = -1;
            kings[i] = null;
        }

        int hash = rc.readSharedArray(60) - 1;
        if(hash < 0) {
            Unit.new_king_location = null;
        } else {
            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
            if(Unit.new_king_location == null) {
                Unit.make_king_start_time = rc.getRoundNum();
            }
            Unit.new_king_location = new MapLocation(x, y);
        }
    }

    public static void broadcast_queue() {
        StringBuilder mines_queue = Unit.mines_queue;
        if (mines_queue.isEmpty()) return;

        RobotController rc = Unit.rc;
        int mindist = 10000;
        for(int i = 0; i < Unit.num_kings; i++) {
            mindist = Math.min(mindist, rc.getLocation().distanceSquaredTo(Unit.kings[i]));
        }
        if (mindist <= 16) {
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
            for (info >>= 2; info > 0; info >>>= 10) {
                if (mines.length() == 55) return;
                int hash = info & 1023;
                c = (char) hash;
                --c;
                int idx = mines.indexOf(String.valueOf(c));
                if (idx == -1) {
                    rc.writeSharedArray(mines.length(), hash);
                    mines.append(c);
                }
            }
        }
    }

    public static void write_loc() throws GameActionException {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        int x = loc.x;
        ++x;
        int y = loc.y;
        ++y;
        int hash = x / 3 * 20 + y / 3;
        ++hash;
        hash <<= 1;
        hash |= rc.getRoundNum() & 1;
        rc.writeSharedArray(55 + Unit.king_index, hash);
    }
}
