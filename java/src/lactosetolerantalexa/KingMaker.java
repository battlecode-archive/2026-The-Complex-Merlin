package lactosetolerantalexa;

import battlecode.common.*;

public class KingMaker {
    // TODO: possibly bad if the king who wrote it dies
    public static int expiry;

    public static void try_make_king() throws Exception {
        var rc = Unit.rc;
        var kings = Unit.kings;
        if (rc.readSharedArray(60) != 0) {
            if (expiry != 0 && rc.getRoundNum() >= expiry) {
                // We wrote this, and it's expired. Remove it.
                rc.writeSharedArray(60, 0);
            } else invalidate: {
                Unit.debug("e", expiry);
                // Check if closeness invalidates it
                var new_loc = Unit.new_king_location;
                for (int i = 5; --i >= 0;) {
                    var k_loc = kings[i];
                    if (k_loc != null && new_loc.isWithinDistanceSquared(k_loc, 50)) {
                        rc.writeSharedArray(60, 0);
                        break invalidate;
                    }
                }

                return;
            }
        }

        // First priority is at a difficult mine
        int time = 20 + (Unit.W + Unit.H) * 2;
        if (rc.getRoundNum() >= time) {
            var difficult_locs = EconHeuristic.difficult_locs;
            try_difficult_loc: for (int i = difficult_locs.length(); --i >= 0; ) {
                int hash = difficult_locs.charAt(i);
                int x = hash >>> 5 << 1;
                int y = (hash & 31) << 1;
                var loc = new MapLocation(x, y);
                for (int j = 5; --j >= 0; ) {
                    MapLocation king = kings[j];
                    if (king != null && loc.isWithinDistanceSquared(king, 50)) {
                        difficult_locs.deleteCharAt(i);
                        break try_difficult_loc;
                    }
                }

                // No kings are nearby. Green light.
                ++hash;
                rc.writeSharedArray(60, hash);
                expiry = rc.getRoundNum() + 50;
                return;
            }
        }

        // Next make kings for points
        /*if (Unit.num_kings < (rc.getRoundNum() >= 1200 ? 2 : 5) && candidate != null && candidate.distanceSquaredTo(rc.getLocation()) > 100) {
            Communications.write_loc(candidate, 60);
        } else */ if (MoreKings.right_time() || KingSacrifice.do_sacrifice) {
            // Try making at the furthest mine
            MapLocation candidate = MoreKings.furthest_mine();
            for (int i = 5; --i >= 0;) {
                var k_loc = kings[i];
                if (k_loc != null && candidate.isWithinDistanceSquared(k_loc, 50)) {
                    candidate = null;
                    break;
                }
            }

            var my_loc = rc.getLocation();
            var directions = Unit.directions;

            if (candidate == null || (rc.getRoundNum() > 1850 && Unit.num_kings < 2)) find_close: {
                // Backup (forced if endgame) — cardinally adjacent
//                try_adj: for (int i = 0; i < 8; i += 2) {
//                    Direction big_dir = directions[i];
//                    MapLocation cur = my_loc.add(big_dir).add(big_dir).add(big_dir);
//                    for (int j = 9; --j >= 0; ) {
//                        Direction dir = directions[j];
//                        var adj = cur.add(dir);
//                        if (!rc.onTheMap(adj)) continue try_adj;
//                        MapInfo cur_info = rc.senseMapInfo(adj);
//                        RobotInfo cur_robot = rc.senseRobotAtLocation(adj);
//                        if (!cur_info.isPassable() || (cur_robot != null && cur_robot.getType() == UnitType.RAT_KING)) {
//                            continue try_adj;
//                        }
//                    }
//
//                    candidate = cur;
//                    break find_close;
//                }

                // Final backup — closest mine
                candidate = MoreKings.closest_mine();
            }

            if (candidate != null) {
                Communications.write_loc(candidate, 60);
                expiry = rc.getRoundNum() + 50;
            }
        }
    }
}
