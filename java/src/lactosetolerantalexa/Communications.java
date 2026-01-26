package lactosetolerantalexa;

import battlecode.common.*;

public class Communications {
    public static int[] king_parity = {-1, -1, -1, -1, -1};

    public static void read_array() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue;
        StringBuilder[] has_mine = Symmetry.has_mine;
        if (mines.length() < 55) {
            int hash = rc.readSharedArray(mines.length());
            if (hash > 0) {
                --hash;
                char c = (char) hash;
                mines.append(c);
                int idx = mines_queue.indexOf(String.valueOf(c));
                if (idx != -1) {
                    mines_queue.deleteCharAt(idx);
                }

                int half_x = hash >>> 5, half_y = hash & 31;
                int x = half_x << 1, y = half_y << 1;
                has_mine[y].setCharAt(x, '1');

                StringBuilder queue = Exploration.queue;
                int half_W_minus_1 = Unit.W / 2 - 1, half_H_minus_1 = Unit.H / 2 - 1;

                String s;
                int oppx, oppy;
                switch (Symmetry.symmetry) {
                    case 0:
                    case 3:
                        // Rotational
                        oppx = half_W_minus_1 - half_x;
                        oppy = half_H_minus_1 - half_y;
                        c = (char) (oppx << 5 | oppy);
                        s = String.valueOf(c);
                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1 && queue.indexOf(s) == -1) {
                            queue.append(c);
                        }
                        break;
                    case 1:
                        // Vertical
                        oppy = half_H_minus_1 - half_y;
                        c = (char) (half_x << 5 | oppy);
                        s = String.valueOf(c);
                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1 && queue.indexOf(s) == -1) {
                            queue.append(c);
                        }
                        break;
                    case 2:
                        // Horizontal
                        oppx = half_W_minus_1 - half_x;
                        c = (char) (oppx << 5 | half_y);
                        s = String.valueOf(c);
                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1 && queue.indexOf(s) == -1) {
                            queue.append(c);
                        }
                }
            }
        }

        Unit.num_kings = 0;
        MapLocation[] kings = Unit.kings;
        int[] king_parity = Communications.king_parity;
        for (int i = 0; i < 5; ++i) {
            int hash = rc.readSharedArray(i + 55);
            if (hash > 0) {
                int bit = hash & 1;
                if (bit != king_parity[i]) {
                    king_parity[i] = bit;
                    hash >>= 1;
                    --hash;
                    int x = hash / 20 * 3, y = hash % 20 * 3;
                    kings[i] = new MapLocation(x, y);
                    rc.setIndicatorLine(rc.getLocation(), kings[i], 0, 255, 0);
                    ++Unit.num_kings;
                    continue;
                }

                if (rc.getType() == UnitType.RAT_KING) {
                    rc.writeSharedArray(55 + i, 0);
                }
            }

            king_parity[i] = -1;
            kings[i] = null;
        }

        int hash = rc.readSharedArray(60) - 1;
        if (hash < 0) {
            Unit.new_king_location = null;
            Unit.ignore_new_king = null;
        } else {
            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
            if (Unit.new_king_location == null) {
                Unit.make_king_start_time = rc.getRoundNum();
            }
            if (rc.getRoundNum() == Unit.born_turn) {
                Unit.ignore_new_king = new MapLocation(x, y);
            } else {
                Unit.new_king_location = new MapLocation(x, y);
                if (Unit.new_king_location.equals(Unit.ignore_new_king)) {
                    Unit.new_king_location = null;
                }
            }
            if (Unit.new_king_location != null) {
                rc.setIndicatorLine(rc.getLocation(), Unit.new_king_location, 0, 0, 255);
            }
        }

        hash = rc.readSharedArray(61) - 1;
        Unit.summon_location = null;
        if(hash >= 0) {
            int x = hash >>> 5 << 1, y = (hash & 31) << 1;
            Unit.summon_location = new MapLocation(x, y);
        }
    }

    public static void broadcast_queue() {
        StringBuilder mines_queue = Unit.mines_queue;
        if (mines_queue.isEmpty()) return;

        RobotController rc = Unit.rc;
        if (rc.getLocation().distanceSquaredTo(Unit.closest_king) <= 16) {
            int msg = 0;
            for (int i = Math.min(2, mines_queue.length()); --i >= 0; ) {
                char c = mines_queue.charAt(0);

                int time = EconHeuristic.time[EconHeuristic.mines_seen.indexOf(String.valueOf(c))];

                mines_queue.deleteCharAt(0);
                ++c;
                msg = msg << 12 | (c << 2) | ((time > EconHeuristic.far ? 1 : 0) << 1) | (time > EconHeuristic.extra_far ? 1 : 0);
            }
            SqueakManager.squeak(msg << 2);
        }
    }

    public static void read_squeaks() throws GameActionException {
        RobotController rc = Unit.rc;
        StringBuilder mines = Unit.mines;
        Message[] msgs = rc.readSqueaks(rc.getRoundNum() - 1);
        StringBuilder DEVS_FIX_THIS_PLS = new StringBuilder();

        long first = ChunkManager.first, second = ChunkManager.second;
        for (Message msg : msgs) {
            char c = (char) msg.getSenderID();
            if (DEVS_FIX_THIS_PLS.indexOf(String.valueOf(c)) != -1) continue;
            DEVS_FIX_THIS_PLS.append(c);
            int info = msg.getBytes();
            switch (info & 3) {
                case 0:
                    for (info >>= 2; info > 0; info >>>= 12) {
                        if (mines.length() == 45) return;
                        int extra_difficulty = info & 1;
                        int difficulty = (info >> 1) & 1;
                        int hash = (info >> 2) & 1023;
                        c = (char) hash;
                        --c;
                        int idx = mines.indexOf(String.valueOf(c));
                        if (idx == -1) {
                            rc.writeSharedArray(mines.length(), hash);
                            mines.append(c);
                        }
                        if(extra_difficulty == 1) {
                            var extra_difficult_locs = EconHeuristic.extra_difficult_locs;
                            int idx2 = extra_difficult_locs.indexOf(String.valueOf(c));
                            if(idx2 == -1) {
                                extra_difficult_locs.append(c);
                            }
                        }
                        else if(difficulty == 1) {
                            var difficult_locs = EconHeuristic.difficult_locs;
                            int idx2 = difficult_locs.indexOf(String.valueOf(c));
                            if(idx2 == -1) {
                                difficult_locs.append(c);
                            }
                        }
                    }
                    break;
                case 2:
                    for (info >>= 2; info > 0; info >>= 7) {
                        int hash = info & 127;
                        --hash;
                        if (hash < 50) {
                            first |= 1L << hash;
                        } else {
                            second |= 1L << (hash - 50);
                        }
                    }
            }
        }

        ChunkManager.first = first;
        ChunkManager.second = second;
        for (int i = 45; i < 50; ++i) {
            long group = first & 1023;
            if (group != rc.readSharedArray(i)) {
                rc.writeSharedArray(i, (int) group);
            }
            first >>= 10;
        }
        for (int i = 50; i < 55; ++i) {
            long group = second & 1023;
            if (group != rc.readSharedArray(i)) {
                rc.writeSharedArray(i, (int) group);
            }
            second >>= 10;
        }
    }

    public static void write_king_loc() throws GameActionException {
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

    public static void write_loc(MapLocation loc, int index) throws GameActionException {
        RobotController rc = Unit.rc;
        int x = loc.x >>> 1;
        int y = loc.y >>> 1;
        int hash = x << 5 | y;
        ++hash;
        rc.writeSharedArray(index, hash);
    }
}