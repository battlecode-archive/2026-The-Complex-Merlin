package oldkingform;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import lactosetolerantalexa.Movement;
import lactosetolerantalexa.Nav;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Unit;
import org.hibernate.mapping.IdentifierBag;

/**
 * ~290 bytecode
 */
public class Bug2 implements Nav {
    MapLocation target;
    boolean turn = false, force_turn = false;
    MapLocation start;
    Direction prev_dir;
    StringBuilder path = new StringBuilder();

    @Override
    public void reset() {
        target = null;
    }

    public void move(MapLocation target) throws GameActionException {
        RobotController rc = Unit.rc;

        if (!rc.isMovementReady() || rc.isBeingCarried()) return;

        MapLocation loc = rc.getLocation();
        if (loc.equals(target)) return;

        if (path.length() >= 8) {
            int idx = path.length() - 6;
            if (path.indexOf(path.substring(idx)) < idx) {
//                System.out.println("Cycle!");
                this.target = null;
            }
        }

        if (!target.equals(this.target)) {
            this.target = target;
            start = null;
            path = new StringBuilder();
            int x = loc.x, y = loc.y;
            path.append((char) x);
            path.append((char) y);
        }

        Direction dir = loc.directionTo(target), cur_dir;
        boolean can_move = rc.canMove(dir);
        if (start == null) {
            if (can_move) {
                Movement.move(dir);

                loc = rc.getLocation();
                int x = loc.x, y = loc.y;
                path.append((char) x);
                path.append((char) y);

                return;
            } else {
                if (force_turn) {
                    force_turn = false;
                } else {
                    turn = Rng.xss() < 0x40000000;
                    Unit.debug(turn);
                }

                if (turn) {
                    cur_dir = dir.rotateLeft();
                } else {
                    cur_dir = dir.rotateRight();
                }
                prev_dir = cur_dir;
                start = loc;
            }
        } else {
            if (turn) {
                cur_dir = prev_dir.rotateRight().rotateRight();
            } else {
                cur_dir = prev_dir.rotateLeft().rotateLeft();
            }
        }
        Unit.debug(cur_dir);

        int x0 = start.x, y0 = start.y;
        int dx = target.x - x0, dy = target.y - y0;
        int prod = dx * (loc.y - y0) - (loc.x - x0) * dy;

        if (can_move && loc.distanceSquaredTo(target) < start.distanceSquaredTo(target)) {
            if (turn) {
                for (int i = 0; i < 7; ++i) {
                    if (rc.canMove(cur_dir)) {
                        MapLocation cur = loc.add(cur_dir);
                        if (prod * ((dx * (cur.y - y0)) - (cur.x - x0) * dy) <= 0) {
                            Movement.move(dir);
                            start = null;
                        } else {
                            Movement.move(cur_dir);
                            prev_dir = cur_dir;
                        }

                        loc = rc.getLocation();
                        int x = loc.x, y = loc.y;
                        path.append((char) x);
                        path.append((char) y);

                        break;
                    }

                    cur_dir = cur_dir.rotateLeft();
                }
            } else {
                for (int i = 0; i < 7; ++i) {
                    if (rc.canMove(cur_dir)) {
                        MapLocation cur = loc.add(cur_dir);
                        if (prod * ((dx * (cur.y - y0)) - (cur.x - x0) * dy) <= 0) {
                            Movement.move(dir);
                            start = null;
                        } else {
                            Movement.move(cur_dir);
                            prev_dir = cur_dir;
                        }

                        loc = rc.getLocation();
                        int x = loc.x, y = loc.y;
                        path.append((char) x);
                        path.append((char) y);

                        break;
                    }

                    cur_dir = cur_dir.rotateRight();
                }
            }
        } else {
            if (turn) {
                for (int i = 0; i < 7; ++i) {
                    if (rc.canMove(cur_dir)) {
                        Movement.move(cur_dir);
                        prev_dir = cur_dir;

                        loc = rc.getLocation();
                        int x = loc.x, y = loc.y;
                        path.append((char) x);
                        path.append((char) y);

                        break;
                    }

                    cur_dir = cur_dir.rotateLeft();
                }
            } else {
                for (int i = 0; i < 7; ++i) {
                    if (rc.canMove(cur_dir)) {
                        Movement.move(cur_dir);
                        prev_dir = cur_dir;

                        loc = rc.getLocation();
                        int x = loc.x, y = loc.y;
                        path.append((char) x);
                        path.append((char) y);

                        break;
                    }

                    cur_dir = cur_dir.rotateRight();
                }
            }
        }
    }
}
