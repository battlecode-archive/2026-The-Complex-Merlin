package lactosetolerantalexa;

import battlecode.common.*;

public class Sensing {
    public static void sense(boolean basic) throws GameActionException {
        RobotController rc = Unit.rc;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        Unit.map_infos = map_infos;
        StringBuilder[] pass = Unit.pass, seen = Unit.seen;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue, cheeses = Unit.cheeses;
        int[] mines_visit_time = Unit.mines_visit_time;
        int W = Unit.W, H = Unit.H;

        if (basic) {
            for (int i = map_infos.length; --i >= 0;) {
                MapInfo map_info = map_infos[i];
                MapLocation loc = map_info.getMapLocation();
                int x = loc.x, y = loc.y;
                if (map_info.isPassable()) {
                    if (map_info.hasCheeseMine()) {
                        char c = (char) (loc.x << 6 | loc.y);
                        int idx = mines.indexOf(String.valueOf(c));
                        if (idx == -1) {
                            c = (char) ((loc.x >>> 1) << 5 | (loc.y >>> 1));
                            idx = mines_queue.indexOf(String.valueOf(c));
                            if (idx == -1) {
                                mines_queue.append(c);

                                if (Symmetry.rot) {
                                    Unit.explore_target = new MapLocation(W - 1 - x, H - 1 - y);
                                } else if (Symmetry.hor) {
                                    Unit.explore_target = new MapLocation(W - 1 - x, y);
                                } else if (Symmetry.ver) {
                                    Unit.explore_target = new MapLocation(x, H - 1 - y);
                                }
                            }
                        } else {
                            mines_visit_time[idx] = rc.getRoundNum();
                        }
                    }
                    pass[y].setCharAt(x, '1');
                } else if (map_info.isDirt()) {
                    pass[y].setCharAt(x, '2');
                } else {
                    pass[y].setCharAt(x, '3');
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
                        int hash = (loc.x >>> 1) << 5 | loc.y >>> 1;
                        char c = (char) hash;
                        String val = String.valueOf(c);
                        int idx = mines.indexOf(val);
                        if (idx == -1) {
                            idx = mines_queue.indexOf(val);
                            if (idx == -1) {
                                mines_queue.append(c);

                                if (Symmetry.rot) {
                                    Unit.explore_target = new MapLocation(W - 1 - x, H - 1 - y);
                                } else if (Symmetry.hor) {
                                    Unit.explore_target = new MapLocation(W - 1 - x, y);
                                } else if (Symmetry.ver) {
                                    Unit.explore_target = new MapLocation(x, H - 1 - y);
                                }
                            }
                        } else {
                            mines_visit_time[idx] = rc.getRoundNum();
                        }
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
                } else {
                    pass[y].setCharAt(x, '3');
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
        for (int i = ally_infos.length; --i >= 0;) {
            RobotInfo ally_info = ally_infos[i];
            if (ally_info.getType() == UnitType.RAT_KING && ally_info.getID() < 10000) {
                MapLocation temp = ally_info.getLocation();
                int idx = 0;
                for(int j = 0; j < Unit.num_kings; j++) {
                    if(temp.distanceSquaredTo(Unit.kings[j]) < temp.distanceSquaredTo(Unit.kings[idx])) {
                        idx = j;
                    }
                }
                Unit.kings[idx] = temp;
                break;
            }
        }
    }
}
