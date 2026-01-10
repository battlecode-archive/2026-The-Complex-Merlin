package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Bug2;
import lactosetolerantalexa.Movement;
import lactosetolerantalexa.Nav;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Sensing;
import lactosetolerantalexa.Unit;

public class VirtualBug2 implements Nav {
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

        MapLocation loc = rc.getLocation();
        if (loc.isAdjacentTo(target)) {
            lactosetolerantalexa.Bfs.move(target, true);
            return;
        }

        if (!target.equals(this.target)) {
            this.target = target;
            len = 1;
            locs[0] = loc;
            start[len - 1] = null;
            last_reach = 0;
            path = new StringBuilder();
            backup_turns = 0;
        }
        if (rc.onTheMap(target)) {
            rc.setIndicatorLine(loc, target, 255, 0, 0);
        } else {
            System.out.println("Target " + target + " not on map??");
        }

        StringBuilder[] pass = lactosetolerantalexa.Unit.pass;
        walk: for (int t = 5; --t >= 0;) {
            if (Clock.getBytecodeNum() <= 2000) break;
            loc = locs[len - 1];
            rc.setIndicatorDot(loc, 0, t * 10 + 165, 0);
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
                    if (rc.canTurn()) {
                        Direction face = rc.getLocation().directionTo(next);
                        if (!rc.getDirection().equals(face)) {
                            rc.turn(face);
                            if (Clock.getBytecodesLeft() > 5000) {
                                lactosetolerantalexa.Sensing.sense(true);
                                move(target);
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
                        int cur_len = len;
                        turn[len - 1] = true;
                        int left_score = lookahead();
                        MapLocation left_end = end;
                        len = cur_len;

                        turn[len - 1] = false;
                        int right_score = lookahead();
                        MapLocation right_end = end;
                        len = cur_len;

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
//                    System.out.println("Hit wall: turn " + turn[len - 1]);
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
                if (turn[len - 1]) {
                    for (int i = 0; i < 7; ++i) {
                        assert cur_dir != null;
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                if (rc.canTurn()) {
                                    Direction face = rc.getLocation().directionTo(next);
                                    if (!rc.getDirection().equals(face)) {
                                        rc.turn(face);
                                        if (Clock.getBytecodesLeft() > 5000) {
                                            lactosetolerantalexa.Sensing.sense(true);
                                            move(target);
                                        }
                                    }
                                }
                                break walk;
                            }

                            if (c == '1') {
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    // Crossed the m-line!
                                    next = loc.add(dir);
                                    locs[len] = next;
                                    start[len] = null;
                                } else {
                                    locs[len] = next;
                                    start[len] = cur_start;
                                    turn[len] = turn[len - 1];
                                }
                                ++len;
                                path.append((char) next.x);
                                path.append((char) next.y);

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateLeft();
                    }
                } else {
                    for (int i = 0; i < 7; ++i) {
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                if (rc.canTurn()) {
                                    Direction face = rc.getLocation().directionTo(next);
                                    if (!rc.getDirection().equals(face)) {
                                        rc.turn(face);
                                        if (Clock.getBytecodesLeft() > 5000) {
                                            lactosetolerantalexa.Sensing.sense(true);
                                            move(target);
                                        }
                                    }
                                }
                                break walk;
                            }

                            if (c == '1') {
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    // Crossed the m-line!
                                    next = loc.add(dir);
                                    locs[len] = next;
                                    start[len] = null;
                                } else {
                                    locs[len] = next;
                                    start[len] = cur_start;
                                    turn[len] = turn[len - 1];
                                }
                                ++len;
                                path.append((char) next.x);
                                path.append((char) next.y);

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateRight();
                    }
                }
            } else {
                if (turn[len - 1]) {
                    for (int i = 0; i < 7; ++i) {
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                if (rc.canTurn()) {
                                    Direction face = rc.getLocation().directionTo(next);
                                    if (!rc.getDirection().equals(face)) {
                                        rc.turn(face);
                                        if (Clock.getBytecodesLeft() > 5000) {
                                            lactosetolerantalexa.Sensing.sense(true);
                                            move(target);
                                        }
                                    }
                                }
                                break walk;
                            }

                            if (c == '1') {
                                locs[len] = next;
                                start[len] = cur_start;
                                turn[len] = turn[len - 1];
                                ++len;
                                path.append((char) next.x);
                                path.append((char) next.y);

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateLeft();
                    }
                } else {
//                    System.out.println("Try turning right");
                    for (int i = 0; i < 7; ++i) {
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                if (rc.canTurn()) {
                                    Direction face = rc.getLocation().directionTo(next);
                                    if (!rc.getDirection().equals(face)) {
                                        rc.turn(face);
                                        if (Clock.getBytecodesLeft() > 5000) {
                                            Sensing.sense(true);
                                            move(target);
                                        }
                                    }
                                }
                                break walk;
                            }

                            if (c == '1') {
                                locs[len] = next;
                                start[len] = cur_start;
                                turn[len] = turn[len - 1];
                                ++len;
                                path.append((char) next.x);
                                path.append((char) next.y);

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateRight();
                    }
                }
            }
        }

        if (!rc.isMovementReady() || rc.isBeingCarried()) return;

        if (--backup_turns > 0) {
            backup.move(backup.target);
            return;
        }

        loc = rc.getLocation();

        int T = Math.min(10, len);
        for (int i = 0; i < T; ++i) {
            MapLocation cur = locs[len - 1 - i];
            if (cur.equals(loc)) {
                break;
            }

            if (lactosetolerantalexa.Bfs.move(cur, true)) {
                lactosetolerantalexa.Unit.debug(cur);
                last_reach = len - 1 - i;
                return;
            }
        }

        while (last_reach + 1 < len) {
            if (locs[last_reach].equals(loc) || lactosetolerantalexa.Bfs.can_reach(locs[last_reach + 1])) {
                ++last_reach;
            } else {
                break;
            }
        }

        for (int t = 10; --t >= 0 && last_reach > 0;) {
            if (lactosetolerantalexa.Bfs.can_reach(locs[last_reach])) {
                break;
            } else {
                if (locs[last_reach - 1].equals(loc)) {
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
            lactosetolerantalexa.Unit.debug("ggs");
            backup_turns = 5;
        }
    }

    public int lookahead() throws Exception {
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
                if (turn[len - 1]) {
                    for (int i = 0; i < 7; ++i) {
                        assert cur_dir != null;
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                break walk;
                            }

                            if (c == '1') {
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    // Crossed the m-line!
                                    return t;
                                } else {
                                    locs[len] = next;
                                    start[len] = cur_start;
                                    turn[len] = turn[len - 1];
                                }
                                ++len;

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateLeft();
                    }
                } else {
                    for (int i = 0; i < 7; ++i) {
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                break walk;
                            }

                            if (c == '1') {
                                if (prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                    // Crossed the m-line!
                                    return t;
                                } else {
                                    locs[len] = next;
                                    start[len] = cur_start;
                                    turn[len] = turn[len - 1];
                                }
                                ++len;

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateRight();
                    }
                }
            } else {
                if (turn[len - 1]) {
                    for (int i = 0; i < 7; ++i) {
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                break walk;
                            }

                            if (c == '1') {
                                locs[len] = next;
                                start[len] = cur_start;
                                turn[len] = turn[len - 1];
                                ++len;

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateLeft();
                    }
                } else {
//                    System.out.println("Try turning right");
                    for (int i = 0; i < 7; ++i) {
                        next = loc.add(cur_dir);
                        if (rc.onTheMap(next)) {
                            int x = next.x, y = next.y;
                            char c = pass[y].charAt(x);
                            if (c == '0') {
                                break walk;
                            }

                            if (c == '1') {
                                locs[len] = next;
                                start[len] = cur_start;
                                turn[len] = turn[len - 1];
                                ++len;

                                break;
                            }
                        }

                        cur_dir = cur_dir.rotateRight();
                    }
                }
            }
        }

        return -1;
    }
}
