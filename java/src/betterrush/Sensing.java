package betterrush;

import battlecode.common.*;

public class Sensing {
    public static void sense(boolean basic) throws GameActionException {
        RobotController rc = Unit.rc;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        Unit.map_infos = map_infos;
        StringBuilder[] pass = Unit.pass, seen = Unit.seen;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue, cheeses = Unit.cheeses;
        int[] mines_visit_time = Unit.mines_visit_time;
        StringBuilder[] has_mine = Symmetry.has_mine;
        int W = Unit.W, H = Unit.H;
        int half_W_minus_1 = W / 2 - 1, half_H_minus_1 = H / 2 - 1;

        if (basic) {
            for (int i = map_infos.length; --i >= 0;) {
                MapInfo map_info = map_infos[i];
                MapLocation loc = map_info.getMapLocation();
                int x = loc.x, y = loc.y;
                if (map_info.isPassable()) {
                    if (map_info.hasCheeseMine()) {
                        has_mine[y].setCharAt(x, '1');
                    } else {
                        has_mine[y].setCharAt(x, '2');
                    }
                    pass[y].setCharAt(x, '1');
                } else if (map_info.isDirt()) {
                    pass[y].setCharAt(x, '2');
                    has_mine[y].setCharAt(x, '2');
                } else {
                    pass[y].setCharAt(x, '3');
                    has_mine[y].setCharAt(x, '2');
                }
                seen[y].setCharAt(x, '1');
            }
        } else {
            for (int i = cheeses.length(); --i >= 0; ) {
                int hash = cheeses.charAt(i);
                int x = hash >>> 6, y = hash & 63;
                MapLocation cur = new MapLocation(x, y);
                if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                    cheeses.deleteCharAt(i);
                }
            }

            for (int i = map_infos.length; --i >= 0; ) {
                MapInfo map_info = map_infos[i];
                MapLocation loc = map_info.getMapLocation();
                int x = loc.x, y = loc.y;
                if (map_info.isPassable()) {
                    if (map_info.hasCheeseMine()) {
                        has_mine[y].setCharAt(x, '1');
                    } else {
                        has_mine[y].setCharAt(x, '2');
                    }
                    pass[y].setCharAt(x, '1');

                    if (map_info.getCheeseAmount() > 0) {
                        rc.setIndicatorLine(loc, rc.getLocation(), 255, 255, 255);
                        char c = (char) (x << 6 | y);
                        if (cheeses.indexOf(String.valueOf(c)) == -1) {
                            cheeses.append(c);
                        }
                    }
                } else if (map_info.isDirt()) {
                    pass[y].setCharAt(x, '2');
                    has_mine[y].setCharAt(x, '2');
                } else {
                    pass[y].setCharAt(x, '3');
                    has_mine[y].setCharAt(x, '2');
                }
                seen[y].setCharAt(x, '1');
            }
        }
        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        Unit.enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

        Exploration.update();
    }

    public static void update_home() {
        RobotInfo[] ally_infos = Unit.ally_infos;
        MapLocation[] kings = Unit.kings;
        ally_loop: for (int i = ally_infos.length; --i >= 0;) {
            RobotInfo ally_info = ally_infos[i];
            if (ally_info.getType() == UnitType.RAT_KING) {
                MapLocation cur = ally_info.getLocation();
                for (int j = 5; --j >= 0;) {
                    if (kings[j] != null && kings[j].isAdjacentTo(cur)) {
                        kings[j] = cur;
                        continue ally_loop;
                    }
                }
            }
        }
    }
}
