package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Bug2;
import lactosetolerantalexa.Movement;
import lactosetolerantalexa.Nav;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Sensing;
import lactosetolerantalexa.Unit;

public class VirtualBug2Unrolled implements Nav {
    MapLocation target;
    MapLocation[] locs = new MapLocation[500];
    MapLocation[] start = new MapLocation[500];
    boolean[] turn = new boolean[500];
    int len, last_reach;
    StringBuilder path;
    lactosetolerantalexa.Bug2 backup = new Bug2();
    int backup_turns;
    MapLocation end;

    @Override
    public void reset() {
        System.out.println("Lol reset");
        target = null;
    }

    @Override
    public void move(MapLocation target) throws Exception {
        Movement.urgent = true;
        RobotController rc = lactosetolerantalexa.Unit.rc;
        System.out.println(Clock.getBytecodesLeft());

        MapLocation my_loc = rc.getLocation();
        if (my_loc.isAdjacentTo(target)) {
            lactosetolerantalexa.Bfs.move(target, true);
            return;
        }

        MapLocation[] locs = this.locs, start = this.start;
        boolean[] turn = this.turn;

        if (!target.equals(this.target)) {
            this.target = target;
            len = 1;
            locs[0] = my_loc;
            start[len - 1] = null;
            last_reach = 0;
            path = new StringBuilder();
            backup_turns = 0;
        }

        int len = this.len;
        StringBuilder path = this.path;

        if (rc.onTheMap(target)) {
            rc.setIndicatorLine(my_loc, target, 255, 0, 0);
        } else {
//            System.out.println("Target " + target + " not on map??");
        }

        StringBuilder[] pass = lactosetolerantalexa.Unit.pass;
        walk: for (int t = 5; --t >= 0;) {
            if (Clock.getBytecodeNum() <= 2000) break;
            MapLocation loc = locs[len - 1];
            rc.setIndicatorDot(loc, 0, t * 50, 0);
            if (loc.isAdjacentTo(target)) break;

            int idx = path.length();
            if (idx >= 8) {
                idx -= 6;
                if (path.indexOf(path.substring(idx)) < idx) {
                    if (rc.getLocation().equals(loc)) {
                        reset();
                        return;
                    }
                    break;
                }
            }

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                char c = pass[next.y].charAt(next.x);
                if (c == '0') {
                    if (my_loc.distanceSquaredTo(next) <= 20) {
                        if (rc.canTurn()) {
                            rc.turn(my_loc.directionTo(next));
                            if (Clock.getBytecodesLeft() > 5000) {
                                lactosetolerantalexa.Sensing.sense(true);
                                move(target);
                                return;
                            }
                        }
                    }
                    break;
                }
                can_move = c == '1';
            }

            Direction cur_dir;
            if (start[len - 1] == null) {
                if (can_move) {
                    locs[len] = next;
                    start[len] = null;
                    ++len;
                    path.append((char) next.x);
                    path.append((char) next.y);
                    continue;
                } else {
                    start[len - 1] = loc;
                    if (Clock.getBytecodesLeft() >= 3500) {
                        System.out.println(Clock.getBytecodesLeft());
                        int left_score = lookahead_left(len);
                        MapLocation left_end = end;
                        System.out.println(Clock.getBytecodesLeft());

                        int right_score = lookahead_right(len);
                        MapLocation right_end = end;
                        System.out.println(Clock.getBytecodesLeft());

                        if (left_score > right_score) {
                            lactosetolerantalexa.Unit.debug("Left better");
                            turn[len - 1] = true;
                        } else if (right_score > left_score) {
                            lactosetolerantalexa.Unit.debug("Right better");
                            turn[len - 1] = false;
                        } else {
                            lactosetolerantalexa.Unit.debug("Random direction " + left_end + " " + right_end);
                            turn[len - 1] = lactosetolerantalexa.Rng.xss() < 0x40000000;
                        }
                    } else {
                        turn[len - 1] = Rng.xss() < 0x40000000;
                    }
                    if (turn[len - 1]) {
                        cur_dir = dir.rotateLeft();
                    } else {
                        cur_dir = dir.rotateRight();
                    }
                }
            } else {
                if (len > 1 && start[len - 2] != null) {
                    cur_dir = locs[len - 2].directionTo(loc);
                    if (turn[len - 1]) {
                        cur_dir = cur_dir.rotateRight().rotateRight();
                    } else {
                        cur_dir = cur_dir.rotateLeft().rotateLeft();
                    }
                } else {
                    if (turn[len - 1]) {
                        cur_dir = dir.rotateLeft();
                    } else {
                        cur_dir = dir.rotateRight();
                    }
                }
            }

            MapLocation cur_start = start[len - 1];
            int x0 = cur_start.x, y0 = cur_start.y;
            int dx = target.x - x0, dy = target.y - y0;
            int prod = dx * (loc.y - y0) - (loc.x - x0) * dy;

            if (can_move && loc.distanceSquaredTo(target) < cur_start.distanceSquaredTo(target)) {
                int x = loc.x, y = loc.y;
                if (turn[len - 1]) {
                    // Generated using codegen4.py
                    dir_switch: switch (cur_dir) {
                        case Direction.NORTH:
                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            break;
                        case Direction.NORTHEAST:
                            ++x;
                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.EAST:
                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.SOUTHEAST:
                            ++x;
                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.SOUTH:
                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.SOUTHWEST:
                            --x;
                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.WEST:
                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            break;
                        case Direction.NORTHWEST:
                            --x;
                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            break;
                    }
                } else {
                    // Generated using codegen5.py
                    dir_switch: switch (cur_dir) {
                        case Direction.NORTH:
                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.NORTHEAST:
                            ++x;
                            ++y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.EAST:
                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            break;
                        case Direction.SOUTHEAST:
                            ++x;
                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            break;
                        case Direction.SOUTH:
                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            break;
                        case Direction.SOUTHWEST:
                            --x;
                            --y;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.WEST:
                            --x;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.WEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.WEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                        case Direction.NORTHWEST:
                            --x;
                            ++y;
                            if (x >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.NORTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTH);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTH);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            ++x;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.NORTHEAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.NORTHEAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    next = loc.add(Direction.EAST);
                                    if (my_loc.distanceSquaredTo(next) <= 20) {
                                        if (rc.canTurn()) {
                                            rc.turn(my_loc.directionTo(next));
                                            if (Clock.getBytecodesLeft() > 5000) {
                                                lactosetolerantalexa.Sensing.sense(true);
                                                move(target);
                                                return;
                                            }
                                        }
                                    }
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        start[len] = null;
                                    } else {
                                        start[len] = cur_start;
                                        turn[len] = turn[len - 1];
                                    }
                                    locs[len] = loc.add(Direction.EAST);
                                    ++len;
                                    path.append((char) x);
                                    path.append((char) y);

                                    break dir_switch;
                            }

                            --y;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHEAST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTH);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTH);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            --x;
                            if (x >= 0 && y >= 0) {
                                switch (pass[y].charAt(x)) {
                                    case '0':
                                        next = loc.add(Direction.SOUTHWEST);
                                        if (my_loc.distanceSquaredTo(next) <= 20) {
                                            if (rc.canTurn()) {
                                                rc.turn(my_loc.directionTo(next));
                                                if (Clock.getBytecodesLeft() > 5000) {
                                                    lactosetolerantalexa.Sensing.sense(true);
                                                    move(target);
                                                    return;
                                                }
                                            }
                                        }
                                        break walk;
                                    case '1':
                                        if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                            start[len] = null;
                                        } else {
                                            start[len] = cur_start;
                                            turn[len] = turn[len - 1];
                                        }
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                        ++len;
                                        path.append((char) x);
                                        path.append((char) y);

                                        break dir_switch;
                                }
                            }

                            break;
                    }
                }
            } else {
                if (turn[len - 1]) {
                    if (trace_left_no_leave(loc, cur_dir, len)) {
                        len = this.len;
                        break;
                    } else {
                        len = this.len;
                    }
                } else {
                    if (trace_right_no_leave(loc, cur_dir, len)) {
                        len = this.len;
                        break;
                    } else {
                        len = this.len;
                    }
                }
            }
        }

        this.len = len;

        if (!rc.isMovementReady() || rc.isBeingCarried()) return;

        if (my_loc.equals(backup.target)) {
            backup_turns = 0;
        }

        if (--backup_turns > 0) {
            backup.move(backup.target);
            return;
        }

        int T = Math.min(10, len);
        for (int i = 0; i < T; ++i) {
            MapLocation cur = locs[len - 1 - i];
            if (cur.equals(my_loc)) {
                break;
            }

            if (lactosetolerantalexa.Bfs.move(cur, true)) {
                last_reach = len - 1 - i;
                return;
            }
        }

        while (last_reach + 1 < len) {
            if (locs[last_reach].equals(my_loc) || lactosetolerantalexa.Bfs.can_reach(locs[last_reach + 1])) {
                ++last_reach;
            } else {
                break;
            }
        }

        for (int t = 10; --t >= 0 && last_reach > 0;) {
            if (lactosetolerantalexa.Bfs.can_reach(locs[last_reach])) {
                break;
            } else {
                if (locs[last_reach - 1].equals(my_loc)) {
                    break;
                }

                --last_reach;
            }
        }

        MapLocation cur = locs[last_reach];
        rc.setIndicatorDot(cur, 255, 0, 0);
        if (!Bfs.move(cur)) {
            // Ggs
            backup.move(cur);
            lactosetolerantalexa.Unit.debug("ggs" + rc.getDirection());
            backup_turns = 5;
        }
    }
    
    public boolean trace_right_no_leave(MapLocation loc, Direction cur_dir, int len) throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation my_loc = rc.getLocation();
        StringBuilder[] pass = lactosetolerantalexa.Unit.pass;
        int x = loc.x, y = loc.y;
        MapLocation[] start = this.start;
        MapLocation cur_start = start[len - 1], next;
        // Generated using codegen1.py
        dir_switch: switch (cur_dir) {
            case Direction.NORTH:
                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.NORTHEAST:
                ++x;
                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.EAST:
                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                break;
            case Direction.SOUTHEAST:
                ++x;
                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                break;
            case Direction.SOUTH:
                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                break;
            case Direction.SOUTHWEST:
                --x;
                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.WEST:
                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.NORTHWEST:
                --x;
                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --x;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
        }
        
        return false;
    }

    public boolean trace_left_no_leave(MapLocation loc, Direction cur_dir, int len) throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation my_loc = rc.getLocation();
        StringBuilder[] pass = lactosetolerantalexa.Unit.pass;
        int x = loc.x, y = loc.y;
        MapLocation[] start = this.start;
        MapLocation cur_start = start[len - 1], next;
        // Generated using codegen0.py
        dir_switch: switch (cur_dir) {
            case Direction.NORTH:
                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                break;
            case Direction.NORTHEAST:
                ++x;
                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.EAST:
                ++x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.SOUTHEAST:
                ++x;
                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.SOUTH:
                --y;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.SOUTHWEST:
                --x;
                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                break;
            case Direction.WEST:
                --x;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                --x;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTH);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTH);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                break;
            case Direction.NORTHWEST:
                --x;
                ++y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.NORTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.NORTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.WEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.WEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                --y;
                if (x >= 0 && y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHWEST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHWEST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTH);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTH);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++x;
                if (y >= 0) {
                    switch (pass[y].charAt(x)) {
                        case '0':
                            next = loc.add(Direction.SOUTHEAST);
                            if (my_loc.distanceSquaredTo(next) <= 20) {
                                if (rc.canTurn()) {
                                    rc.turn(my_loc.directionTo(next));
                                    if (Clock.getBytecodesLeft() > 5000) {
                                        lactosetolerantalexa.Sensing.sense(true);
                                        move(target);
                                    }
                                }
                            }
                            return true;
                        case '1':
                            locs[len] = loc.add(Direction.SOUTHEAST);
                            start[len] = cur_start;
                            turn[len] = turn[len - 1];
                            ++this.len;
                            path.append((char) x);
                            path.append((char) y);

                            break dir_switch;
                    }
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.EAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    lactosetolerantalexa.Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.EAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                ++y;
                switch (pass[y].charAt(x)) {
                    case '0':
                        next = loc.add(Direction.NORTHEAST);
                        if (my_loc.distanceSquaredTo(next) <= 20) {
                            if (rc.canTurn()) {
                                rc.turn(my_loc.directionTo(next));
                                if (Clock.getBytecodesLeft() > 5000) {
                                    Sensing.sense(true);
                                    move(target);
                                }
                            }
                        }
                        return true;
                    case '1':
                        locs[len] = loc.add(Direction.NORTHEAST);
                        start[len] = cur_start;
                        turn[len] = turn[len - 1];
                        ++this.len;
                        path.append((char) x);
                        path.append((char) y);

                        break dir_switch;
                }

                break;
        }

        return false;
    }

    public int lookahead_right(int len) throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation target = this.target;
        StringBuilder[] pass = lactosetolerantalexa.Unit.pass;

        walk: for (int t = 8; --t >= 0;) {
            MapLocation loc = locs[len - 1];
            if (loc.isAdjacentTo(target)) {
                return t;
            }

            end = loc;
            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                char c = pass[next.y].charAt(next.x);
                if (c == '0') break;
                can_move = c == '1';
            }

            Direction cur_dir;
            if (start[len - 1] == null) {
                throw new Exception("Impossible");
            } else {
                if (len > 1 && start[len - 2] != null) {
                    cur_dir = locs[len - 2].directionTo(loc);
                    cur_dir = cur_dir.rotateLeft().rotateLeft();
                } else {
                    cur_dir = dir.rotateRight();
                }
            }

            MapLocation cur_start = start[len - 1];
            int x0 = cur_start.x, y0 = cur_start.y;
            int dx = target.x - x0, dy = target.y - y0;
            int prod = dx * (loc.y - y0) - (loc.x - x0) * dy;

            int x = loc.x, y = loc.y;
            if (can_move && loc.distanceSquaredTo(target) < cur_start.distanceSquaredTo(target)) {
                // Generated using codegen7.py
                dir_switch: switch (cur_dir) {
                    case Direction.NORTH:
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.NORTHEAST:
                        ++x;
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.EAST:
                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.SOUTHEAST:
                        ++x;
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.SOUTHWEST:
                        --x;
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.NORTHWEST:
                        --x;
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                }
            } else {
                // Generated using codegen3.py
                dir_switch: switch (cur_dir) {
                    case Direction.NORTH:
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.NORTHEAST:
                        ++x;
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.EAST:
                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.SOUTHEAST:
                        ++x;
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.SOUTHWEST:
                        --x;
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.NORTHWEST:
                        --x;
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                }
            }
        }

        return -1;
    }

    public int lookahead_left(int len) throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation target = this.target;
        StringBuilder[] pass = Unit.pass;

        walk: for (int t = 8; --t >= 0;) {
            MapLocation loc = locs[len - 1];
            if (loc.isAdjacentTo(target)) {
                return t;
            }

            end = loc;
            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                char c = pass[next.y].charAt(next.x);
                if (c == '0') break;
                can_move = c == '1';
            }

            Direction cur_dir;
            if (start[len - 1] == null) {
                throw new Exception("Impossible");
            } else {
                if (len > 1 && start[len - 2] != null) {
                    cur_dir = locs[len - 2].directionTo(loc);
                    cur_dir = cur_dir.rotateRight().rotateRight();
                } else {
                    cur_dir = dir.rotateLeft();
                }
            }

            MapLocation cur_start = start[len - 1];
            int x0 = cur_start.x, y0 = cur_start.y;
            int dx = target.x - x0, dy = target.y - y0;
            int prod = dx * (loc.y - y0) - (loc.x - x0) * dy;

            int x = loc.x, y = loc.y;
            if (can_move && loc.distanceSquaredTo(target) < cur_start.distanceSquaredTo(target)) {
                // Generated using codegen6.py
                dir_switch: switch (cur_dir) {
                    case Direction.NORTH:
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.NORTHEAST:
                        ++x;
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.EAST:
                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.SOUTHEAST:
                        ++x;
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.SOUTHWEST:
                        --x;
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTH);
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.NORTHWEST:
                        --x;
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.WEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTH);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    break walk;
                                case '1':
                                    if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        return t;
                                    }
                                    start[len] = cur_start;
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.EAST);
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                break walk;
                            case '1':
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    return t;
                                }
                                start[len] = cur_start;
                                locs[len] = loc.add(Direction.NORTHEAST);
                                ++len;

                                break dir_switch;
                        }

                        break;
                }
            } else {
                // Generated using codegen2.py
                dir_switch: switch (cur_dir) {
                    case Direction.NORTH:
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.NORTHEAST:
                        ++x;
                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.EAST:
                        ++x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.SOUTHEAST:
                        ++x;
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.SOUTHWEST:
                        --x;
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        --x;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTH);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        break;
                    case Direction.NORTHWEST:
                        --x;
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.NORTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.WEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHWEST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTH);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return -1;
                                case '1':
                                    locs[len] = loc.add(Direction.SOUTHEAST);
                                    start[len] = cur_start;
                                    ++len;

                                    break dir_switch;
                            }
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.EAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        ++y;
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                locs[len] = loc.add(Direction.NORTHEAST);
                                start[len] = cur_start;
                                ++len;

                                break dir_switch;
                        }

                        break;
                }
            }
        }

        return -1;
    }
}
