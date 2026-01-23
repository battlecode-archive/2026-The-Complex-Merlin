package copy3;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Throwing {
    public static boolean[][] throw_pose;
    public static boolean[] throw_loc;

    public static void throw_rat_and_update() throws GameActionException {
        var rc = Unit.rc;
        var e_info = rc.getCarrying();
        Unit.debug("Throw", e_info);
        rc.throwRat();

        Combat.em_infos[Combat.n_enemies++] = new EnemyMicroInfo(e_info);
        Combat.ids.append(String.valueOf((char) e_info.getID()));

        var dir = rc.getDirection();
        if (!rc.canMove(dir)) {
            int ord = dir.ordinal();
            Safety.safe_loc[ord] = false;
            Safety.safe_pose[ord] = new boolean[8];
            throw_loc[ord] = false;
            throw_pose[ord] = new boolean[8];
        }
    }

    public static void throw_rat() throws GameActionException {
        Unit.rc.throwRat();
    }

    public static void compute_throw_locs() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        boolean[][] throw_pose = new boolean[9][8];
        boolean[] throw_loc = new boolean[9];
        StringBuilder[] pass = Unit.pass;
        if (rc.isMovementReady()) {
            
            if (rc.canMove(Direction.NORTH)) {
                boolean[] cur_throw_loc = throw_pose[0];
                
                {
                    MapLocation wall = loc.translate(0, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(0, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[0] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.NORTHEAST)) {
                boolean[] cur_throw_loc = throw_pose[1];
                
                {
                    MapLocation wall = loc.translate(1, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[1] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.EAST)) {
                boolean[] cur_throw_loc = throw_pose[2];
                
                {
                    MapLocation wall = loc.translate(1, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 0);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 0);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[2] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.SOUTHEAST)) {
                boolean[] cur_throw_loc = throw_pose[3];
                
                {
                    MapLocation wall = loc.translate(1, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[3] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.SOUTH)) {
                boolean[] cur_throw_loc = throw_pose[4];
                
                {
                    MapLocation wall = loc.translate(0, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(0, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[4] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.SOUTHWEST)) {
                boolean[] cur_throw_loc = throw_pose[5];
                
                {
                    MapLocation wall = loc.translate(-1, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[5] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.WEST)) {
                boolean[] cur_throw_loc = throw_pose[6];
                
                {
                    MapLocation wall = loc.translate(-1, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 0);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 0);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[6] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.NORTHWEST)) {
                boolean[] cur_throw_loc = throw_pose[7];
                
                {
                    MapLocation wall = loc.translate(-1, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 1);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 3);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[7] = true;
                        }
                    }
                }
            }
            {
                boolean[] cur_throw_loc = throw_pose[8];
                
                {
                    MapLocation wall = loc.translate(0, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[0] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[1] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 0);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[2] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[3] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(0, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[4] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[5] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 0);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[6] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 2);
                    if (rc.onTheMap(wall) && pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        switch (pass[mid.y].charAt(mid.x)) {
                            case '1':
                                cur_throw_loc[7] = true;
                                throw_loc[8] = true;
                        }
                    }
                }
            }
        }
        Throwing.throw_pose = throw_pose;
        Throwing.throw_loc = throw_loc;
    }
}