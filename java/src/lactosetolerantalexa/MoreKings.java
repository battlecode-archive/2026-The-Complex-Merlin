package lactosetolerantalexa;

import battlecode.common.*;

public class MoreKings {
    public static int predicted_end_cheese() {
        RobotController rc = Unit.rc;
        int cur_turn = rc.getRoundNum();
        int turns_left = (2000 - rc.getRoundNum());
        int cheese = rc.getGlobalCheese();
        int approximate_cheese_per_round = Math.min(rc.getCurrentRatCost() / 10, Unit.mines.length());
        int x = rc.getRoundNum() / 400;
        approximate_cheese_per_round = ((5 - x) * approximate_cheese_per_round + x * (cheese / cur_turn)) / 5;
        return cheese + turns_left * approximate_cheese_per_round;
    }

    public static int required_end_cheese() {
        RobotController rc = Unit.rc;
        int turns_left = (2000 - rc.getRoundNum());
        return 2 * turns_left + (turns_left * 2) * 5 + 50 * (5 - Unit.num_kings);
    }

    public static boolean right_time() {
        RobotController rc = Unit.rc;
        int turns_left = (2000 - rc.getRoundNum());
        int num_kings = Unit.num_kings;
        if(num_kings == 5) return false;
        if(turns_left < 22 + 2 * (5 - num_kings)) return true;
        if(num_kings >= Unit.mines.length() && turns_left > 100) return false;
        return predicted_end_cheese() >= required_end_cheese();
    }

    public static void build_king_if_good() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        if((rc.getRoundNum() > 1975 && Unit.num_kings < 5)
                || (MoreKings.right_time() && Unit.new_king_location != null)) {
            if(Unit.new_king_location != null) {
                rc.setIndicatorLine(rc.getLocation(), Unit.new_king_location, 0, 0, 255);
            }
            Direction[] directions = Unit.directions;
            for (int i = 9; --i >= 0;) {
                MapLocation cur = loc.add(directions[i]);
                if(predicted_end_cheese() - 10 >= required_end_cheese()) {
                    if (rc.canRemoveDirt(cur)) {
                        rc.removeDirt(cur);
                    }
                }
                else break;
            }
            if(rc.canBecomeRatKing()) {
                rc.becomeRatKing();
                Unit.king_index = Unit.num_kings;
                Unit.num_kings++;
                Communications.write_loc();
                rc.writeSharedArray(60, 0);
            }
        } else {
            Unit.new_king_location = null;
        }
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
            for(int j = 0; j < 5; j++) {
                if(Unit.kings[j] == null) continue;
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
