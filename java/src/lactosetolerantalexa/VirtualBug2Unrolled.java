package lactosetolerantalexa;

import battlecode.common.*;

public class VirtualBug2Unrolled implements Nav{
    MapLocation target;
    MapLocation[] locs = new MapLocation[500];
    MapLocation start;
    boolean turn;
    int len, last_reach;
    StringBuilder path;
    Bug2 backup = new Bug2();
    int backup_turns;
    MapLocation end;

    @Override
    public void reset() {
        System.out.println("Lol reset");
        target = null;
    }

    @Override
    public void move(MapLocation target) throws Exception {
        RobotController rc = Unit.rc;
        if (rc.getRoundNum() <= 2000) {
            move_ignore_dirt(target);
            return;
        }

        MapLocation my_loc = rc.getLocation();

        if (!target.equals(this.target)) {
            this.target = target;
            len = 1;
            locs[0] = my_loc;
            start = null;
            last_reach = 0;
            path = new StringBuilder();
            backup_turns = 0;
        }

        Movement.urgent = true;
        if (my_loc.isAdjacentTo(target)) {
            Bfs.move(target, true);
            return;
        }

        if (rc.onTheMap(target)) {
            rc.setIndicatorLine(my_loc, target, 255, 0, 0);
        } else {
//            System.out.println("Target " + target + " not on map??");
        }

        MapLocation unknown = simulate(6);
        Unit.debug("unk", unknown);
        if (unknown != null && my_loc.distanceSquaredTo(unknown) <= 20) {
            if (rc.canTurn()) {
                if (Clock.getBytecodesLeft() >= 6500) {
                    Direction opt = my_loc.directionTo(unknown), cur = rc.getDirection();

                    Unit.debug("opt", opt);
                    // Prefer turning 90° as this allows us to sense more
                    if (opt == cur.rotateLeft()) {
                        opt = opt.rotateLeft();
                    } else if (opt == cur.rotateRight()) {
                        opt = opt.rotateRight();
                    }

                    rc.turn(opt);
                    Sensing.sense(true);
                    Bfs.compute_pass();
                    Bfs.compute_reach();
                    simulate(5);
                }
            }
        }

        if (!rc.isMovementReady() || rc.isBeingCarried()) return;

        if (my_loc.equals(backup.target)) {
            backup_turns = 0;
            backup.reset();
        }

        if (--backup_turns > 0) {
            backup.move(backup.target);
            if (rc.isMovementReady()) {
                backup.start = null;
            }
            return;
        }

        int T = Math.min(10, len);
        for (int i = 0; i < T; ++i) {
            MapLocation cur = locs[len - 1 - i];
            if (cur.equals(my_loc)) {
                break;
            }

            if (Bfs.move(cur, true)) {
                last_reach = len - 1 - i;
                return;
            }
        }

        while (last_reach + 1 < len) {
            if (locs[last_reach].equals(my_loc) || Bfs.can_reach(locs[last_reach + 1])) {
                ++last_reach;
            } else {
                break;
            }
        }

        for (int t = 10; --t >= 0 && last_reach > 0;) {
            if (Bfs.can_reach(locs[last_reach])) {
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
            if (rc.isMovementReady()) {
                backup.start = null;
            }
            Unit.debug("ggs" + rc.getDirection());
            backup_turns = 5;
        }
    }

    /**
     * Usually <3500 bytecode for six steps
     * @param t number of steps
     * @return the unseen cell blocking further progress, if any
     */
    public MapLocation simulate(int t) throws Exception {
        RobotController rc = Unit.rc;
        MapLocation[] locs = this.locs;
        StringBuilder path = this.path;
        StringBuilder[] pass = Unit.pass;

        loop: while (--t >= 0) {
            if (Clock.getBytecodesLeft() <= 2000) return null;
            int len = this.len;
            MapLocation loc = locs[len - 1];
            rc.setIndicatorDot(loc, 0, t * 50, 0);
            switch (loc.distanceSquaredTo(target)) {
                case 1:
                case 2:
                    locs[len] = target;
                    ++this.len;
                case 0:
                    break loop;
            }

            int idx = path.length();
            if (idx >= 8) {
                idx -= 6;
                if (path.indexOf(path.substring(idx)) < idx) {
                    if (rc.getLocation().equals(loc)) {
                        reset();
                    }
                    break;
                }
            }

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                switch (pass[next.y].charAt(next.x)) {
                    case '0': return next;
                    default: can_move = false;
                    case '1':
                }
            }

            Direction cur_dir;
            if (this.start == null) {
                if (can_move) {
                    locs[len] = next;
                    start = null;
                    ++this.len;
                    path.append((char) next.x);
                    path.append((char) next.y);
                    continue;
                } else {
                    start = loc;
                    if (Clock.getBytecodesLeft() >= 3000) {
                        // Running eight steps of lookahead in both directions uses <2000 bytecode
                        int left_score = lookahead_left();
                        MapLocation left_end = end;

                        int right_score = lookahead_right();
                        MapLocation right_end = end;
                        Unit.debug(left_score, left_end, "vs", right_score, right_end);

                        if (left_score > right_score) {
                            Unit.debug("Left better");
                            turn = true;
                        } else if (right_score > left_score) {
                            Unit.debug("Right better");
                            turn = false;
                        } else {
                            double diff = Math.sqrt(left_end.distanceSquaredTo(target)) - Math.sqrt(right_end.distanceSquaredTo(target));
                            Unit.debug("Diff", diff);
                            if (diff < -4) {
                                Unit.debug("Left closer");
                                turn = true;
                            } else if (diff > 4) {
                                Unit.debug("Right closer");
                                turn = false;
                            } else {
                                if (loc.distanceSquaredTo(rc.getLocation()) > 5) {
                                    start = null;
                                    return null;
                                }
                                turn = Rng.xss() < 0x40000000;
                                Unit.debug("Random direction " + left_end + " " + right_end + " " + turn);
                            }
                        }
                    } else {
                        turn = Rng.xss() < 0x40000000;
                        Unit.debug("No time " + turn);
                    }
                    if (turn) {
                        cur_dir = dir.rotateLeft();
                    } else {
                        cur_dir = dir.rotateRight();
                    }
                }
            } else {
                if (start.equals(loc)) {
                    if (turn) {
                        cur_dir = dir.rotateLeft();
                    } else {
                        cur_dir = dir.rotateRight();
                    }
                } else {
                    cur_dir = locs[len - 2].directionTo(loc);
                    if (turn) {
                        cur_dir = cur_dir.rotateRight().rotateRight();
                    } else {
                        cur_dir = cur_dir.rotateLeft().rotateLeft();
                    }
                }
            }

            MapLocation start = this.start;
            int x0 = start.x, y0 = start.y;
            int dx = target.x - x0, dy = target.y - y0;
            int prod = dx * (loc.y - y0) - (loc.x - x0) * dy;

            boolean close_enough = loc.distanceSquaredTo(target) < start.distanceSquaredTo(target);
            int x = loc.x, y = loc.y;
            if (turn) {
                dir_switch: switch (cur_dir) { 
                    case Direction.NORTH:
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.NORTHEAST:
                        ++x;++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.EAST:
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.SOUTHEAST:
                        ++x;--y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.SOUTHWEST:
                        --x;--y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.NORTHWEST:
                        --x;++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                    break;}
            } else {
                dir_switch: switch (cur_dir) { 
                    case Direction.NORTH:
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.NORTHEAST:
                        ++x;++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.EAST:
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.SOUTHEAST:
                        ++x;--y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.SOUTHWEST:
                        --x;--y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.NORTHWEST:
                        --x;++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;}
            }
        }
        
        return null;
    }

    public int lookahead_left() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = locs[len - 1], start = this.start, target = this.target;
        StringBuilder[] pass = Unit.pass;
        int dist = start.distanceSquaredTo(target);
        Direction cur_dir = null;

        int x0 = start.x, y0 = start.y;
        int dx = target.x - x0, dy = target.y - y0;
        int a = -dy, b = dx, c = dy * x0 - dx * y0;
        int x = loc.x, y = loc.y;
        int prod = a * x + b * y + c;

        for (int t = 8; --t >= 0;) {
            rc.setIndicatorDot(loc, 255, 150, 0);
            end = loc;
            if (loc.isAdjacentTo(target)) return t;

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                switch (pass[next.y].charAt(next.x)) {
                    case '0': return -1;
                    default: can_move = false;
                    case '1':
                }
            }

            if (cur_dir == null) {
                cur_dir = dir.rotateLeft();
            } else {
                cur_dir = cur_dir.rotateRight().rotateRight();
            }


            boolean close_enough = loc.distanceSquaredTo(target) < dist;
            dir_switch: switch (cur_dir) { 
                case Direction.NORTH:
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHEAST:
                    ++x; ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.EAST:
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHEAST:
                    ++x; --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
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
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHWEST:
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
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
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHWEST:
                    --x; ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    break;
            }
        }
        
        return -1;
    }

    public int lookahead_right() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = locs[len - 1], start = this.start, target = this.target;
        StringBuilder[] pass = Unit.pass;
        int dist = start.distanceSquaredTo(target);
        Direction cur_dir = null;

        int x0 = start.x, y0 = start.y;
        int dx = target.x - x0, dy = target.y - y0;
        int a = -dy, b = dx, c = dy * x0 - dx * y0;
        int x = loc.x, y = loc.y;
        int prod = a * x + b * y + c;

        for (int t = 8; --t >= 0;) {
            rc.setIndicatorDot(loc, 0, 0, 255);
            end = loc;
            if (loc.isAdjacentTo(target)) return t;

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                switch (pass[next.y].charAt(next.x)) {
                    case '0': return -1;
                    default: can_move = false;
                    case '1':
                }
            }

            if (cur_dir == null) {
                cur_dir = dir.rotateRight();
            } else {
                cur_dir = cur_dir.rotateLeft().rotateLeft();
            }

            boolean close_enough = loc.distanceSquaredTo(target) < dist;
            dir_switch: switch (cur_dir) { 
                case Direction.NORTH:
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHEAST:
                    ++x; ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.EAST:
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHEAST:
                    ++x; --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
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
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHWEST:
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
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
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHWEST:
                    --x; ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    break;
            }
        }
        
        return -1;
    }

    @Override
    public void move_ignore_dirt(MapLocation target) throws Exception {
        RobotController rc = Unit.rc;

        MapLocation my_loc = rc.getLocation();

        if (!target.equals(this.target)) {
            this.target = target;
            len = 1;
            locs[0] = my_loc;
            start = null;
            last_reach = 0;
            path = new StringBuilder();
            backup_turns = 0;
        }

        Movement.urgent = true;
        if (my_loc.isAdjacentTo(target)) {
            Bfs.move(target, true);
            return;
        }

        if (rc.onTheMap(target)) {
            rc.setIndicatorLine(my_loc, target, 255, 0, 0);
        } else {
//            System.out.println("Target " + target + " not on map??");
        }

        MapLocation unknown = simulate_ignore_dirt(6);
        Unit.debug("unk", unknown);
        if (unknown != null && my_loc.distanceSquaredTo(unknown) <= 20) {
            if (rc.canTurn()) {
                if (Clock.getBytecodesLeft() >= 6500) {
                    Direction opt = my_loc.directionTo(unknown), cur = rc.getDirection();

                    Unit.debug("opt", opt);
                    // Prefer turning 90° as this allows us to sense more
                    if (opt == cur.rotateLeft()) {
                        opt = opt.rotateLeft();
                    } else if (opt == cur.rotateRight()) {
                        opt = opt.rotateRight();
                    }

                    rc.turn(opt);
                    Sensing.sense(true);
                    Bfs.compute_pass();
                    Bfs.compute_reach();
                    simulate_ignore_dirt(5);
                }
            }
        }

        if (!rc.isMovementReady() || rc.isBeingCarried()) return;

        if (my_loc.equals(backup.target)) {
            backup_turns = 0;
            backup.reset();
        }

        if (--backup_turns > 0) {
            backup.move(backup.target);
            if (rc.isMovementReady()) {
                backup.start = null;
            }
            return;
        }

        int T = Math.min(10, len);
        for (int i = 0; i < T; ++i) {
            MapLocation cur = locs[len - 1 - i];
            if (cur.equals(my_loc)) {
                break;
            }

            if (Bfs.move_ignore_dirt(cur, true)) {
                last_reach = len - 1 - i;
                return;
            }
        }

        while (last_reach + 1 < len) {
            if (locs[last_reach].equals(my_loc) || Bfs.can_reach_ignore_dirt(locs[last_reach + 1])) {
                ++last_reach;
            } else {
                break;
            }
        }

        for (int t = 10; --t >= 0 && last_reach > 0;) {
            if (Bfs.can_reach_ignore_dirt(locs[last_reach])) {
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
        if (!Bfs.move_ignore_dirt(cur)) {
            // Ggs
            backup.move(cur);
            if (rc.isMovementReady()) {
                backup.start = null;
            }
            Unit.debug("ggs" + rc.getDirection());
            backup_turns = 5;
        }
    }

    /**
     * Usually <3500 bytecode for six steps
     * @param t number of steps
     * @return the unseen cell blocking further progress, if any
     */
    public MapLocation simulate_ignore_dirt(int t) throws Exception {
        RobotController rc = Unit.rc;
        MapLocation[] locs = this.locs;
        StringBuilder path = this.path;
        StringBuilder[] pass = Unit.pass;

        loop: while (--t >= 0) {
            if (Clock.getBytecodesLeft() <= 2000) return null;
            int len = this.len;
            MapLocation loc = locs[len - 1];
            rc.setIndicatorDot(loc, 0, t * 50, 0);
            switch (loc.distanceSquaredTo(target)) {
                case 1:
                case 2:
                    locs[len] = target;
                    ++this.len;
                case 0:
                    break loop;
            }

            int idx = path.length();
            if (idx >= 8) {
                idx -= 6;
                if (path.indexOf(path.substring(idx)) < idx) {
                    if (rc.getLocation().equals(loc)) {
                        reset();
                    }
                    break;
                }
            }

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                switch (pass[next.y].charAt(next.x)) {
                    case '0': return next;
                    default: can_move = false;
                    case '1':
                    case '2':
                }
            }

            Direction cur_dir;
            if (this.start == null) {
                if (can_move) {
                    locs[len] = next;
                    start = null;
                    ++this.len;
                    path.append((char) next.x);
                    path.append((char) next.y);
                    continue;
                } else {
                    start = loc;
                    if (Clock.getBytecodesLeft() >= 3000) {
                        // Running eight steps of lookahead in both directions uses <2000 bytecode
                        int left_score = lookahead_left_ignore_dirt();
                        MapLocation left_end = end;

                        int right_score = lookahead_right_ignore_dirt();
                        MapLocation right_end = end;
                        Unit.debug(left_score, left_end, "vs", right_score, right_end);

                        if (left_score > right_score) {
                            Unit.debug("Left better");
                            turn = true;
                        } else if (right_score > left_score) {
                            Unit.debug("Right better");
                            turn = false;
                        } else {
                            double diff = Math.sqrt(left_end.distanceSquaredTo(target)) - Math.sqrt(right_end.distanceSquaredTo(target));
                            Unit.debug("Diff", diff);
                            if (diff < -4) {
                                Unit.debug("Left closer");
                                turn = true;
                            } else if (diff > 4) {
                                Unit.debug("Right closer");
                                turn = false;
                            } else {
                                if (loc.distanceSquaredTo(rc.getLocation()) > 5) {
                                    start = null;
                                    return null;
                                }
                                turn = Rng.xss() < 0x40000000;
                                Unit.debug("Random direction " + left_end + " " + right_end + " " + turn);
                            }
                        }
                    } else {
                        turn = Rng.xss() < 0x40000000;
                        Unit.debug("No time " + turn);
                    }
                    if (turn) {
                        cur_dir = dir.rotateLeft();
                    } else {
                        cur_dir = dir.rotateRight();
                    }
                }
            } else {
                if (start.equals(loc)) {
                    if (turn) {
                        cur_dir = dir.rotateLeft();
                    } else {
                        cur_dir = dir.rotateRight();
                    }
                } else {
                    cur_dir = locs[len - 2].directionTo(loc);
                    if (turn) {
                        cur_dir = cur_dir.rotateRight().rotateRight();
                    } else {
                        cur_dir = cur_dir.rotateLeft().rotateLeft();
                    }
                }
            }

            MapLocation start = this.start;
            int x0 = start.x, y0 = start.y;
            int dx = target.x - x0, dy = target.y - y0;
            int prod = dx * (loc.y - y0) - (loc.x - x0) * dy;

            boolean close_enough = loc.distanceSquaredTo(target) < start.distanceSquaredTo(target);
            int x = loc.x, y = loc.y;
            if (turn) {
                dir_switch: switch (cur_dir) { 
                    case Direction.NORTH:
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.NORTHEAST:
                        ++x;++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.EAST:
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.SOUTHEAST:
                        ++x;--y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.SOUTHWEST:
                        --x;--y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                    break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        --x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.NORTHWEST:
                        --x;++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        --y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = false;
                            continue loop;
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = false;
                                    continue loop;
                            }
                        }
                    
                    break;}
            } else {
                dir_switch: switch (cur_dir) { 
                    case Direction.NORTH:
                        ++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.NORTHEAST:
                        ++x;++y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.EAST:
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.SOUTHEAST:
                        ++x;--y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.SOUTH:
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                    break;
                    case Direction.SOUTHWEST:
                        --x;--y;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.WEST:
                        --x;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.WEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.WEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;
                    case Direction.NORTHWEST:
                        --x;++y;
                        if (x >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        ++x;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.NORTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.NORTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.EAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.EAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        }
                    
                        --y;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHEAST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHEAST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTH);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTH);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                        --x;
                        if (x >= 0 && y >= 0) {
                            switch (pass[y].charAt(x)) {
                                case '0':
                                    return loc.add(Direction.SOUTHWEST);
                                case '1':
                                case '2':
                                    if (close_enough && prod * (dx * (y - y0) - (x - x0) * dy) <= 0) {
                                        this.start = null;
                                        if (can_move) {
                                            locs[len] = loc.add(dir);
                                        } else {
                                            return simulate_ignore_dirt(t + 1);
                                        }
                                    } else {
                                        locs[len] = loc.add(Direction.SOUTHWEST);
                                    }
                                    ++this.len;
                                    path.append((char) x);
                                    path.append((char) y);
                                    break dir_switch;
                                case '4':
                                    if (!start.equals(loc)) {
                                        locs[len] = locs[len - 2];
                                        ++this.len;
                                    }
                                    turn = true;
                                    continue loop;
                            }
                        } else {
                            if (!start.equals(loc)) {
                                locs[len] = locs[len - 2];
                                ++this.len;
                            }
                            turn = true;
                            continue loop;
                        }
                    
                    break;}
            }
        }
        
        return null;
    }

    public int lookahead_left_ignore_dirt() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = locs[len - 1], start = this.start, target = this.target;
        StringBuilder[] pass = Unit.pass;
        int dist = start.distanceSquaredTo(target);
        Direction cur_dir = null;

        int x0 = start.x, y0 = start.y;
        int dx = target.x - x0, dy = target.y - y0;
        int a = -dy, b = dx, c = dy * x0 - dx * y0;
        int x = loc.x, y = loc.y;
        int prod = a * x + b * y + c;

        for (int t = 8; --t >= 0;) {
            rc.setIndicatorDot(loc, 255, 150, 0);
            end = loc;
            if (loc.isAdjacentTo(target)) return t;

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                switch (pass[next.y].charAt(next.x)) {
                    case '0': return -1;
                    default: can_move = false;
                    case '1':
                    case '2':
                }
            }

            if (cur_dir == null) {
                cur_dir = dir.rotateLeft();
            } else {
                cur_dir = cur_dir.rotateRight().rotateRight();
            }


            boolean close_enough = loc.distanceSquaredTo(target) < dist;
            dir_switch: switch (cur_dir) { 
                case Direction.NORTH:
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHEAST:
                    ++x; ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.EAST:
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHEAST:
                    ++x; --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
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
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHWEST:
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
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
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHWEST:
                    --x; ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    break;
            }
        }
        
        return -1;
    }

    public int lookahead_right_ignore_dirt() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = locs[len - 1], start = this.start, target = this.target;
        StringBuilder[] pass = Unit.pass;
        int dist = start.distanceSquaredTo(target);
        Direction cur_dir = null;

        int x0 = start.x, y0 = start.y;
        int dx = target.x - x0, dy = target.y - y0;
        int a = -dy, b = dx, c = dy * x0 - dx * y0;
        int x = loc.x, y = loc.y;
        int prod = a * x + b * y + c;

        for (int t = 8; --t >= 0;) {
            rc.setIndicatorDot(loc, 0, 0, 255);
            end = loc;
            if (loc.isAdjacentTo(target)) return t;

            Direction dir = loc.directionTo(target);
            MapLocation next = loc.add(dir);
            boolean can_move = rc.onTheMap(next);
            if (can_move) {
                switch (pass[next.y].charAt(next.x)) {
                    case '0': return -1;
                    default: can_move = false;
                    case '1':
                    case '2':
                }
            }

            if (cur_dir == null) {
                cur_dir = dir.rotateRight();
            } else {
                cur_dir = cur_dir.rotateLeft().rotateLeft();
            }

            boolean close_enough = loc.distanceSquaredTo(target) < dist;
            dir_switch: switch (cur_dir) { 
                case Direction.NORTH:
                    ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHEAST:
                    ++x; ++y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.EAST:
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHEAST:
                    ++x; --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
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
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.SOUTHWEST:
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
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
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.WEST);
                                break dir_switch;
                        }
                    }
                
                    ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    break;
                case Direction.NORTHWEST:
                    --x; ++y; 
                    if (x >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHWEST);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTH);
                                break dir_switch;
                        }
                    }
                
                    ++x; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.NORTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.EAST);
                                break dir_switch;
                        }
                    }
                
                    --y; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHEAST);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTH);
                                break dir_switch;
                        }
                    }
                
                    --x; 
                    if (x >= 0 && y >= 0) {
                        switch (pass[y].charAt(x)) {
                            case '0':
                                return -1;
                            case '1':
                            case '2':
                                int cur_prod = a * x + b * y + c;
                                if (close_enough) {
                                    if (prod * cur_prod <= 0) {
                                        return t;
                                    }
                                }
                                prod = cur_prod;
                                loc = loc.add(cur_dir = Direction.SOUTHWEST);
                                break dir_switch;
                        }
                    }
                
                    break;
            }
        }
        
        return -1;
    }
}