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
        StringBuilder[] has_mine = Symmetry.has_mine;
        int W = Unit.W, H = Unit.H;
        int half_W_minus_1 = W / 2 - 1, half_H_minus_1 = H / 2 - 1;
        long[] t_seen = TileManager.seen, t_dirt = TileManager.dirt, t_wall = TileManager.wall;

        if (basic) {
            for (int i = map_infos.length; --i >= 0;) {
                MapInfo map_info = map_infos[i];
                MapLocation loc = map_info.getMapLocation();
                int x = loc.x, y = loc.y;
                long bit = 1L << x;
                t_seen[y] |= bit;
                if (map_info.isPassable()) {
                    t_dirt[y] &= ~bit;
                    if (map_info.hasCheeseMine()) {
                        int half_x = x >>> 1, half_y = y >>> 1;
                        char c = (char) (half_x << 5 | half_y);
                        String s = String.valueOf(c);
                        int idx = mines.indexOf(s);
                        if (idx == -1) {
                            idx = mines_queue.indexOf(s);
                            if (idx == -1) {
                                mines_queue.append(c);

                                int oppx, oppy;
                                switch (Symmetry.symmetry) {
                                    case 0:
                                    case 3:
                                        // Rotational
                                        oppx = half_W_minus_1 - half_x;
                                        oppy = half_H_minus_1 - half_y;
                                        c = (char) (oppx << 5 | oppy);
                                        s = String.valueOf(c);
                                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                                            Exploration.queue.append(c);
                                        }
                                        break;
                                    case 1:
                                        // Vertical
                                        oppy = half_H_minus_1 - half_y;
                                        c = (char) (half_x << 5 | oppy);
                                        s = String.valueOf(c);
                                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                                            Exploration.queue.append(c);
                                        }
                                        break;
                                    case 2:
                                        // Horizontal
                                        oppx = half_W_minus_1 - half_x;
                                        c = (char) (oppx << 5 | half_y);
                                        s = String.valueOf(c);
                                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                                            Exploration.queue.append(c);
                                        }
                                }
                            }
                        } else {
                            mines_visit_time[idx] = rc.getRoundNum();
                        }
                        has_mine[y].setCharAt(x, '1');
                    } else {
                        has_mine[y].setCharAt(x, '2');
                    }
                    pass[y].setCharAt(x, '1');
                } else if (map_info.isDirt()) {
                    pass[y].setCharAt(x, '2');
                    has_mine[y].setCharAt(x, '2');
                    t_dirt[y] |= bit;
                } else {
                    pass[y].setCharAt(x, '3');
                    has_mine[y].setCharAt(x, '2');
                    t_wall[y] |= bit;
                }
                seen[y].setCharAt(x, '1');
            }
        } else {
            var has_trap = false;
            for (int i = cheeses.length(); --i >= 0; ) {
                int hash = cheeses.charAt(i);
                int x = hash >>> 6, y = hash & 63;
                MapLocation cur = new MapLocation(x, y);
                if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                    cheeses.deleteCharAt(i);
                }
            }

            var mines_seen = EconHeuristic.mines_seen;

            for (int i = map_infos.length; --i >= 0; ) {
                MapInfo map_info = map_infos[i];
                MapLocation loc = map_info.getMapLocation();
                int x = loc.x, y = loc.y;
                long bit = 1L << x;
                t_seen[y] |= bit;
                if (map_info.isPassable()) {
                    t_dirt[y] &= ~bit;
                    if (map_info.hasCheeseMine()) {
                        int half_x = x >>> 1, half_y = y >>> 1;
                        char c = (char) (half_x << 5 | half_y);
                        String s = String.valueOf(c);

                        int idx2 = mines_seen.indexOf(s);
                        if(idx2 == -1) {
                            EconHeuristic.time[mines_seen.length()] = 0;
                            mines_seen.append(s);
                        }

                        int idx = mines.indexOf(s);
                        if (idx == -1) {
                            idx = mines_queue.indexOf(s);
                            if (idx == -1) {
                                mines_queue.append(c);

                                int oppx, oppy;
                                switch (Symmetry.symmetry) {
                                    case 0:
                                    case 3:
                                        // Rotational
                                        oppx = half_W_minus_1 - half_x;
                                        oppy = half_H_minus_1 - half_y;
                                        c = (char) (oppx << 5 | oppy);
                                        s = String.valueOf(c);
                                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                                            Exploration.queue.append(c);
                                        }
                                        break;
                                    case 1:
                                        // Vertical
                                        oppy = half_H_minus_1 - half_y;
                                        c = (char) (half_x << 5 | oppy);
                                        s = String.valueOf(c);
                                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                                            Exploration.queue.append(c);
                                        }
                                        break;
                                    case 2:
                                        // Horizontal
                                        oppx = half_W_minus_1 - half_x;
                                        c = (char) (oppx << 5 | half_y);
                                        s = String.valueOf(c);
                                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                                            Exploration.queue.append(c);
                                        }
                                }
                            }
                        } else {
                            mines_visit_time[idx] = rc.getRoundNum();
                        }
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

                    if (map_info.getTrap() == TrapType.RAT_TRAP) {
                        has_trap = true;
                    }
                } else if (map_info.isDirt()) {
                    pass[y].setCharAt(x, '2');
                    has_mine[y].setCharAt(x, '2');
                    t_dirt[y] |= bit;
                } else {
                    pass[y].setCharAt(x, '3');
                    has_mine[y].setCharAt(x, '2');
                    t_wall[y] |= bit;
                }
                seen[y].setCharAt(x, '1');
            }

            Combat.has_trap = has_trap;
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
