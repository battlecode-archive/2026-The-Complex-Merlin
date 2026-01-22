package lactosetolerantalexa;

import battlecode.common.*;

public class Sensing {
    public static void sense(boolean basic) throws GameActionException {
        RobotController rc = Unit.rc;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        Unit.map_infos = map_infos;
        StringBuilder[] pass = Unit.pass;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue, cheeses = Unit.cheeses;
        int[] mines_visit_time = Unit.mines_visit_time;
        int W = Unit.W, H = Unit.H;
        int half_W_minus_1 = W / 2 - 1, half_H_minus_1 = H / 2 - 1;
        long[] t_seen = TileManager.seen, t_dirt = TileManager.dirt, t_wall = TileManager.wall;

        if (basic) { 
            MapInfo map_info;
            MapLocation loc;
            int x, y;
            long bit;
            switch (map_infos.length) { 
                case 22:
                    map_info = map_infos[21];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 21:
                    map_info = map_infos[20];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 20:
                    map_info = map_infos[19];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 19:
                    map_info = map_infos[18];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 18:
                    map_info = map_infos[17];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 17:
                    map_info = map_infos[16];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 16:
                    map_info = map_infos[15];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 15:
                    map_info = map_infos[14];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 14:
                    map_info = map_infos[13];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 13:
                    map_info = map_infos[12];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 12:
                    map_info = map_infos[11];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 11:
                    map_info = map_infos[10];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 10:
                    map_info = map_infos[9];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 9:
                    map_info = map_infos[8];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 8:
                    map_info = map_infos[7];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 7:
                    map_info = map_infos[6];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 6:
                    map_info = map_infos[5];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 5:
                    map_info = map_infos[4];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 4:
                    map_info = map_infos[3];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 3:
                    map_info = map_infos[2];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 2:
                    map_info = map_infos[1];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 1:
                    map_info = map_infos[0];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
                    t_seen[y] |= bit;
                    if (map_info.isPassable()) {
                        t_dirt[y] &= ~bit;
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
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
            
            MapInfo map_info;
            MapLocation loc;
            int x, y;
            long bit;
            switch (map_infos.length) { 
                case 22:
                    map_info = map_infos[21];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 21:
                    map_info = map_infos[20];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 20:
                    map_info = map_infos[19];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 19:
                    map_info = map_infos[18];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 18:
                    map_info = map_infos[17];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 17:
                    map_info = map_infos[16];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 16:
                    map_info = map_infos[15];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 15:
                    map_info = map_infos[14];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 14:
                    map_info = map_infos[13];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 13:
                    map_info = map_infos[12];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 12:
                    map_info = map_infos[11];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 11:
                    map_info = map_infos[10];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 10:
                    map_info = map_infos[9];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 9:
                    map_info = map_infos[8];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 8:
                    map_info = map_infos[7];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 7:
                    map_info = map_infos[6];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 6:
                    map_info = map_infos[5];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 5:
                    map_info = map_infos[4];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 4:
                    map_info = map_infos[3];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 3:
                    map_info = map_infos[2];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 2:
                    map_info = map_infos[1];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
                case 1:
                    map_info = map_infos[0];
                    loc = map_info.getMapLocation();
                    x = loc.x;
                    y = loc.y;
                    bit = 1L << x;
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
                        }

                        if (map_info.getCheeseAmount() > 0) {
                            char c = (char) (x << 6 | y);
                            if (cheeses.indexOf(String.valueOf(c)) == -1) {
                                cheeses.append(c);
                            }
                        }

                        if (map_info.getTrap() == TrapType.RAT_TRAP) {
                            has_trap = true;
                        }
                        
                        pass[y].setCharAt(x, '1');
                    } else if (map_info.isDirt()) {
                        pass[y].setCharAt(x, '2');
                        t_dirt[y] |= bit;
                    } else {
                        pass[y].setCharAt(x, '3');
                        t_wall[y] |= bit;
                    }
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

    public static void king_sense() throws GameActionException {
        RobotController rc = Unit.rc;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        Unit.map_infos = map_infos;
        StringBuilder[] pass = Unit.pass;
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue, cheeses = Unit.cheeses;
        int[] mines_visit_time = Unit.mines_visit_time;
        int W = Unit.W, H = Unit.H;
        int half_W_minus_1 = W / 2 - 1, half_H_minus_1 = H / 2 - 1;
        long[] t_seen = TileManager.seen, t_dirt = TileManager.dirt, t_wall = TileManager.wall;

        for (int i = cheeses.length(); --i >= 0; ) {
            int hash = cheeses.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            MapLocation cur = new MapLocation(x, y);
            if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                cheeses.deleteCharAt(i);
            }
        }

        MapInfo map_info;
        MapLocation loc;
        int x, y;
        long bit;
        for (int i = map_infos.length; --i >= 0;) {
            map_info = map_infos[i];
            loc = map_info.getMapLocation();
            x = loc.x;
            y = loc.y;
            bit = 1L << x;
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
                }

                if (map_info.getCheeseAmount() > 0) {
                    char c = (char) (x << 6 | y);
                    if (cheeses.indexOf(String.valueOf(c)) == -1) {
                        cheeses.append(c);
                    }
                }

                pass[y].setCharAt(x, '1');
            } else if (map_info.isDirt()) {
                pass[y].setCharAt(x, '2');
                t_dirt[y] |= bit;
            } else {
                pass[y].setCharAt(x, '3');
                t_wall[y] |= bit;
            }
        }

        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        Unit.enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

        Exploration.update();
    }
}