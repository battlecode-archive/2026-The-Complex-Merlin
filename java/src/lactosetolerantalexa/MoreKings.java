package lactosetolerantalexa;

import battlecode.common.*;

public class MoreKings {
    public static int predicted_cheese_difference() {
        RobotController rc = Unit.rc;
        int cur_turn = rc.getRoundNum();
        int turns_left = (2000 - rc.getRoundNum());
        int cheese = rc.getGlobalCheese();
        int approximate_cheese_per_round = Math.min(rc.getCurrentRatCost() / 10, Unit.mines.length());
        int x = rc.getRoundNum() / 400;
        approximate_cheese_per_round = ((5 - x) * approximate_cheese_per_round + x * (cheese / cur_turn)) / 5;
        if(!EconHeuristic.difficult_locs.isEmpty() && Unit.num_kings == 1) approximate_cheese_per_round += 1;
        return cheese + turns_left * (approximate_cheese_per_round - (2 + 3 * (Unit.num_kings + 1))) - 500;
    }

    public static boolean right_time() {
        RobotController rc = Unit.rc;
        int num_kings = Unit.num_kings;
        if (rc.getRoundNum() > 1200 && num_kings >= 2) return false;
        if(num_kings == 5) return false;
        int turns_left = (2000 - rc.getRoundNum());
        int turns_trying = rc.getRoundNum() - Unit.make_king_start_time;
        if(turns_left < 22 + 2 * (5 - num_kings) && rc.getGlobalCheese() >= 50) return true;
        if(100 < turns_trying && turns_trying < 180) return false;
        if(num_kings >= Unit.mines.length() && turns_left > 100) return false;
        if(rc.getGlobalCheese() < 400) return false;
//        if(!EconHeuristic.difficult_locs.isEmpty() && rc.getGlobalCheese() >= 1200) return true;
        return predicted_cheese_difference() >= 0;
    }

    public static void build_king_if_good() throws Exception {
        RobotController rc = Unit.rc;
        if (rc.getRoundNum() > 1200 && Unit.num_kings >= 2) return;
        var loc = rc.getLocation();
        var new_king_loc = Unit.new_king_location;
        if ((rc.getRoundNum() > 1975 && Unit.num_kings < 2) || new_king_loc != null && new_king_loc.isAdjacentTo(loc)) {
            if (new_king_loc != null) {
                rc.setIndicatorLine(rc.getLocation(), new_king_loc, 0, 0, 255);
            }
            Direction[] directions = Unit.directions;
            int buffer = predicted_cheese_difference();
            for (int i = 8; --i >= 0;) {
                MapLocation cur = loc.add(directions[i]);
                if (rc.canRemoveDirt(cur)) {
                    if (buffer >= 10) {
                        rc.removeDirt(cur);
                        buffer -= 10;
                    } else break;
                }
            }
            if(rc.canBecomeRatKing()) {
                rc.becomeRatKing();
                Unit.king_index = 0;
                for(int i = 0; i < 5; i++) {
                    if(Unit.kings[i] == null) {
                        Unit.king_index = i;
                        break;
                    }
                }
                Unit.num_kings++;
                Communications.write_king_loc();
                rc.writeSharedArray(60, 0);
            }
        }
    }

    public static MapLocation furthest_mine() {
        var kings = Unit.kings;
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
                int dist = kings[j].distanceSquaredTo(mine);
                if (dist < closest_dist) {
                    closest_dist = dist;
                }
            }
            if(closest_dist > bestdist) {
                furthest_mine = mine;
                bestdist = closest_dist;
            }
        }

        return furthest_mine;
    }

    public static MapLocation closest_mine() {
        var kings = Unit.kings;
        MapLocation closest_mine = null;
        int bestdist = 10000;
        for (int i = 0; i < Unit.mines.length(); i++) {
            int hash = Unit.mines.charAt(i);
            int x = hash >>> 5 << 1;
            int y = (hash & 31) << 1;
            MapLocation mine = new MapLocation(x, y);
            int furthest_dist = 0;
            boolean fails = false;
            for(int j = 0; j < 5; j++) {
                if(Unit.kings[j] == null) continue;
                int dist = kings[j].distanceSquaredTo(mine);
                if(dist <= 8) {
                    fails = true;
                    break;
                }
                if (dist > furthest_dist) {
                    furthest_dist = dist;
                }
            }
            if(fails) continue;
            if(furthest_dist < bestdist) {
                closest_mine = mine;
                bestdist = furthest_dist;
            }
        }

        return closest_mine;
    }

}
