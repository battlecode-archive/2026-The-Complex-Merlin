package oldlactosetolerantalexa;

import battlecode.common.Direction;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Throwing {
    public static boolean[][] good_dir_dir;
    public static boolean[] good_dir;

    public static void compute_throw_locs() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();
        boolean[][] good_dir_dir = new boolean[9][8];
        boolean[] good_dir = new boolean[9];
        StringBuilder[] pass = Unit.pass;
        if (rc.isMovementReady()) {
            
            if (rc.canMove(Direction.NORTH)) {
                boolean[] cur_good_dir = good_dir_dir[0];
                
                {
                    MapLocation wall = loc.translate(0, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(0, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[0] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[0] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.NORTHEAST)) {
                boolean[] cur_good_dir = good_dir_dir[1];
                
                {
                    MapLocation wall = loc.translate(1, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[1] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[1] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.EAST)) {
                boolean[] cur_good_dir = good_dir_dir[2];
                
                {
                    MapLocation wall = loc.translate(1, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 0);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 0);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[2] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.WEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[2] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.SOUTHEAST)) {
                boolean[] cur_good_dir = good_dir_dir[3];
                
                {
                    MapLocation wall = loc.translate(1, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(3, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[3] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHWEST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[3] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.SOUTH)) {
                boolean[] cur_good_dir = good_dir_dir[4];
                
                {
                    MapLocation wall = loc.translate(0, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(0, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[4] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[4] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.SOUTHWEST)) {
                boolean[] cur_good_dir = good_dir_dir[5];
                
                {
                    MapLocation wall = loc.translate(-1, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[5] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.NORTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[5] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.WEST)) {
                boolean[] cur_good_dir = good_dir_dir[6];
                
                {
                    MapLocation wall = loc.translate(-1, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 0);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 0);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[6] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.EAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[6] = true;
                        }
                    }
                }
            }
            if (rc.canMove(Direction.NORTHWEST)) {
                boolean[] cur_good_dir = good_dir_dir[7];
                
                {
                    MapLocation wall = loc.translate(-1, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(1, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-1, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, -1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 1);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[7] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-3, 3);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTHEAST);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[7] = true;
                        }
                    }
                }
            }
            {
                boolean[] cur_good_dir = good_dir_dir[8];
                
                {
                    MapLocation wall = loc.translate(0, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[0] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[1] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, 0);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[2] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(2, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[3] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(0, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[4] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, -2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[5] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 0);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[6] = true;
                            good_dir[8] = true;
                        }
                    }
                }
                {
                    MapLocation wall = loc.translate(-2, 2);
                    if (!rc.onTheMap(wall) || pass[wall.y].charAt(wall.x) >= '2') {
                        MapLocation mid = wall.add(Direction.SOUTH);
                        if (rc.onTheMap(mid) && pass[mid.y].charAt(mid.x) == '1') {
                            cur_good_dir[7] = true;
                            good_dir[8] = true;
                        }
                    }
                }
            }
        }
        Throwing.good_dir_dir = good_dir_dir;
        Throwing.good_dir = good_dir;
    }
}