package lactosetolerantalexa;

import battlecode.common.*;

public class Bfs {
    public static long pass0, pass1, reach0, reach1;
    public static long pass_ignore_dirt0, pass_ignore_dirt1, reach_ignore_dirt0, reach_ignore_dirt1;
    public static long ally0, ally1, enemy0, enemy1, cat0, cat1, king_pass0, king_pass1;
    public static boolean clear;

    public static long[] compute_mask(StringBuilder locs) {
        MapLocation loc = Unit.rc.getLocation();
        int x0 = loc.x, y0 = loc.y;

        long m0 = 0, m1 = 0;
        for (int i = locs.length(); --i >= 0;) {
            int hash = locs.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            int dx = x - x0, dy = y - y0;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    m0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    m1 |= 1L << (dx + dy * 10 - 16);
                }
            }
        }

        return new long[]{m0, m1};
    }

    public static long[] compute_adj_mask(StringBuilder locs) {
        MapLocation loc = Unit.rc.getLocation();
        int x0 = loc.x, y0 = loc.y;

        long m0 = 0, m1 = 0;
        for (int i = locs.length(); --i >= 0;) {
            int hash = locs.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            int dx = x - x0, dy = y - y0;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    m0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    m1 |= 1L << (dx + dy * 10 - 16);
                }
            }
        }

        m0 |= (m0 << 1) | (m0 >>> 1);
        m1 |= (m1 << 1) | (m1 >>> 1);
        m0 |= (m0 >>> 10) | (m1 << 54);
        m1 = (m1 >>> 10 | m1 | m1 << 10 | m0 >>> 54);
        m0 = (m0 << 10 | m0);

        return new long[]{m0, m1};
    }

    /**
     * ~800 bytecode
     */
    public static void compute_pass() {
        RobotController rc = Unit.rc;
        StringBuilder[] pass = Unit.pass;
        MapLocation loc = rc.getLocation();
        int x = loc.x, y = loc.y;
        long pass0 = 0, pass1 = 0, pass_ignore_dirt0 = 0, pass_ignore_dirt1 = 0;
        int a9 = 0b111111111, shift = x + 59 - Unit.W;
        String s;
        if (shift >= 0) {
            switch (y) {
                default:
                    s = pass[y - 4].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9) << 4;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9) << 4;
                case 3:
                    s = pass[y - 3].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9) << 14;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9) << 14;
                case 2:
                    s = pass[y - 2].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9) << 24;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9) << 24;
                case 1:
                    s = pass[y - 1].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9) << 34;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9) << 34;
                case 0:
                    s = pass[y].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9) << 44;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9) << 44;
            }
            switch (Unit.H - y) {
                default:
                    s = pass[y + 4].toString().replace('3', '0');
                    pass1 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >> shift & a9) << 20;
                    pass_ignore_dirt1 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >> shift & a9) << 20;
                case 4:
                    s = pass[y + 3].toString().replace('3', '0');
                    pass1 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >> shift & a9) << 10;
                    pass_ignore_dirt1 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >> shift & a9) << 10;
                case 3:
                    s = pass[y + 2].toString().replace('3', '0');
                    pass1 |= Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9;
                    pass_ignore_dirt1 |= Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9;
                case 2:
                    s = pass[y + 1].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >>> shift & a9) << 54;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >>> shift & a9) << 54;
                case 1:
            }
        } else {
            shift *= -1;
            switch (y) {
                default:
                    s = pass[y - 4].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9) << 4;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9) << 4;
                case 3:
                    s = pass[y - 3].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9) << 14;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9) << 14;
                case 2:
                    s = pass[y - 2].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9) << 24;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9) << 24;
                case 1:
                    s = pass[y - 1].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9) << 34;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9) << 34;
                case 0:
                    s = pass[y].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9) << 44;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9) << 44;
            }
            switch (Unit.H - y) {
                default:
                    s = pass[y + 4].toString().replace('3', '0');
                    pass1 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >> shift & a9) << 20;
                    pass_ignore_dirt1 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >> shift & a9) << 20;
                case 4:
                    s = pass[y + 3].toString().replace('3', '0');
                    pass1 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) >> shift & a9) << 10;
                    pass_ignore_dirt1 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) >> shift & a9) << 10;
                case 3:
                    s = pass[y + 2].toString().replace('3', '0');
                    pass1 |= Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9;
                    pass_ignore_dirt1 |= Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9;
                case 2:
                    s = pass[y + 1].toString().replace('3', '0');
                    pass0 |= (Long.reverse(Long.parseLong(s.replace('2', '0'), 2)) << shift & a9) << 54;
                    pass_ignore_dirt0 |= (Long.reverse(Long.parseLong(s.replace('2', '1'), 2)) << shift & a9) << 54;
                case 1:
            }
        }

        final long ADJ = 0b111000000011100000001110000000000000000000000000000000000000L;
        clear = (pass0 & ADJ) == ADJ;

        if (rc.getType() == UnitType.RAT_KING) {
            long king_pass0 = ~pass0 & 0x7fdff7fdff7fdff0L, king_pass1 = ~pass1 & 0x1ff7fdffL;

            king_pass0 |= (king_pass0 << 1) | (king_pass0 >>> 1);
            king_pass1 |= (king_pass1 << 1) | (king_pass1 >>> 1);
            king_pass0 |= (king_pass0 >>> 10) | (king_pass1 << 54);
            king_pass1 = (king_pass1 >>> 10 | king_pass1 | king_pass1 << 10 | king_pass0 >>> 54) & 0x1ff7fdffL;
            king_pass0 = (king_pass0 << 10 | king_pass0) & 0x7fdff7fdff7fdff0L;

            long temp0 = (king_pass0 << 1) | (king_pass0 >>> 1);
            long temp1 = (king_pass1 << 1) | (king_pass1 >>> 1);
            king_pass0 |= (king_pass0 >>> 10) | (king_pass1 << 54);
            king_pass1 = ~(king_pass1 >>> 10 | king_pass1 | king_pass1 << 10 | king_pass0 >>> 54 | temp1) & 0x1ff7fdffL;
            king_pass0 = ~(king_pass0 << 10 | king_pass0 | temp0) & 0x7fdff7fdff7fdff0L;

            Bfs.king_pass0 = king_pass0;
            Bfs.king_pass1 = king_pass1;
        }

        RobotInfo[] ally_infos = Unit.ally_infos;
        long ally0 = 0, ally1 = 0;
        for (int i = 0; i < ally_infos.length; ++i) {
            RobotInfo ally_info = ally_infos[i];

            MapLocation cur = ally_info.getLocation();
            int dx = cur.x - loc.x, dy = cur.y - loc.y;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    ally0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    ally1 |= 1L << (dx + dy * 10 - 16);
                }
            }

            if (ally_info.getType() == UnitType.RAT_KING) {
                ++dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                ++dx;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dx;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dx;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                ++dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                ++dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        ally0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        ally1 |= 1L << (dx + dy * 10 - 16);
                    }
                }
            }
        }
        Bfs.ally0 = ally0;
        Bfs.ally1 = ally1;

        RobotInfo[] enemy_infos = Unit.enemy_infos;
        long enemy0 = 0, enemy1 = 0;
        for (int i = 0; i < enemy_infos.length; ++i) {
            RobotInfo enemy_info = enemy_infos[i];

            MapLocation cur = enemy_info.getLocation();
            int dx = cur.x - loc.x, dy = cur.y - loc.y;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    enemy0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    enemy1 |= 1L << (dx + dy * 10 - 16);
                }
            }

            if (enemy_info.getType() == UnitType.RAT_KING) {
                ++dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                ++dx;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dx;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                --dx;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                ++dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }

                ++dy;
                if (dy <= 1) {
                    if (dy >= -4 && dx >= -4 && dx <= 4) {
                        enemy0 |= 1L << (dx + dy * 10 + 48);
                    }
                } else {
                    if (dy <= 4 && dx >= -4 && dx <= 4) {
                        enemy1 |= 1L << (dx + dy * 10 - 16);
                    }
                }
            }
        }
        Bfs.enemy0 = enemy0;
        Bfs.enemy1 = enemy1;

        RobotInfo[] cat_infos = Unit.cat_infos;
        long cat0 = 0, cat1 = 0;
        for (int i = 0; i < cat_infos.length; ++i) {
            RobotInfo cat_info = cat_infos[i];

            MapLocation cur = cat_info.getLocation();
            int dx = cur.x - loc.x, dy = cur.y - loc.y;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    cat0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    cat1 |= 1L << (dx + dy * 10 - 16);
                }
            }
            ++dy;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    cat0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    cat1 |= 1L << (dx + dy * 10 - 16);
                }
            }

            ++dx;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    cat0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    cat1 |= 1L << (dx + dy * 10 - 16);
                }
            }

            --dy;
            if (dy <= 1) {
                if (dy >= -4 && dx >= -4 && dx <= 4) {
                    cat0 |= 1L << (dx + dy * 10 + 48);
                }
            } else {
                if (dy <= 4 && dx >= -4 && dx <= 4) {
                    cat1 |= 1L << (dx + dy * 10 - 16);
                }
            }
        }
        Bfs.cat0 = cat0;
        Bfs.cat1 = cat1;

        if (rc.isMovementReady()) {
            long adj_robot = 0;
            if (!rc.canMove(Direction.NORTH)) {
                adj_robot |= 288230376151711744L;
            }
            if (!rc.canMove(Direction.NORTHEAST)) {
                adj_robot |= 576460752303423488L;
            }
            if (!rc.canMove(Direction.EAST)) {
                adj_robot |= 562949953421312L;
            }
            if (!rc.canMove(Direction.SOUTHEAST)) {
                adj_robot |= 549755813888L;
            }
            if (!rc.canMove(Direction.SOUTH)) {
                adj_robot |= 274877906944L;
            }
            if (!rc.canMove(Direction.SOUTHWEST)) {
                adj_robot |= 137438953472L;
            }
            if (!rc.canMove(Direction.WEST)) {
                adj_robot |= 140737488355328L;
            }
            if (!rc.canMove(Direction.NORTHWEST)) {
                adj_robot |= 144115188075855872L;
            }
            pass_ignore_dirt0 &= ~(pass0 & adj_robot);
            pass0 &= ~adj_robot;
        }

        Safety.pass = pass0 >>> 20 | pass1 << 44;
        Bfs.pass0 = pass0 & ~ally0 & ~enemy0 & ~cat0;
        Bfs.pass1 = pass1 & ~ally1 & ~enemy1 & ~cat1;
        Bfs.pass_ignore_dirt0 = pass_ignore_dirt0 & ~ally0 & ~enemy0 & ~cat0;
        Bfs.pass_ignore_dirt1 = pass_ignore_dirt1 & ~ally1 & ~enemy1 & ~cat1;
    }

    /**
     * ~800 bytecode
     */
    public static void compute_reach() {
        long reach0 = 1L << 48, reach1 = 0, pass0 = Bfs.pass0, pass1 = Bfs.pass1;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        reach0 |= (reach0 << 1) | (reach0 >>> 1);
        reach1 |= (reach1 << 1) | (reach1 >>> 1);
        reach0 |= (reach0 >>> 10) | (reach1 << 54);
        reach1 = (reach1 >>> 10 | reach1 | reach1 << 10 | reach0 >>> 54) & pass1;
        reach0 = (reach0 << 10 | reach0) & pass0;

        Bfs.reach0 = reach0;
        Bfs.reach1 = reach1;
        long reach_ignore_dirt0 = 1L << 48, reach_ignore_dirt1 = 0, pass_ignore_dirt0 = Bfs.pass_ignore_dirt0, pass_ignore_dirt1 = Bfs.pass_ignore_dirt1;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        reach_ignore_dirt0 |= (reach_ignore_dirt0 << 1) | (reach_ignore_dirt0 >>> 1);
        reach_ignore_dirt1 |= (reach_ignore_dirt1 << 1) | (reach_ignore_dirt1 >>> 1);
        reach_ignore_dirt0 |= (reach_ignore_dirt0 >>> 10) | (reach_ignore_dirt1 << 54);
        reach_ignore_dirt1 = (reach_ignore_dirt1 >>> 10 | reach_ignore_dirt1 | reach_ignore_dirt1 << 10 | reach_ignore_dirt0 >>> 54) & pass_ignore_dirt1;
        reach_ignore_dirt0 = (reach_ignore_dirt0 << 10 | reach_ignore_dirt0) & pass_ignore_dirt0;

        Bfs.reach_ignore_dirt0 = reach_ignore_dirt0;
        Bfs.reach_ignore_dirt1 = reach_ignore_dirt1;
    }

    public static boolean can_reach(MapLocation target) {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return (reach0 >> (dx + dy * 10 + 48) & 1) > 0;
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return (reach1 >> (dx + dy * 10 - 16) & 1) > 0;
            }
        }

        return false;
    }

    public static boolean move(MapLocation target) throws Exception {
        return move(target, false);
    }

    public static boolean move(MapLocation target, boolean greedy) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return move(1L << (dx + dy * 10 + 48), 0, greedy);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return move(0, 1L << (dx + dy * 10 - 16), greedy);
            }
        }

        return false;
    }

    public static boolean move_to_adj(MapLocation target) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                long r0 = 1L << (dx + dy * 10 + 48), r1 = 0;
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
                r0 = (r0 << 10 | r0) & reach0;

                return move(r0, r1, false);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                long r0 = 0, r1 = 1L << (dx + dy * 10 - 16);
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
                r0 = (r0 << 10 | r0) & reach0;

                return move(r0, r1, false);
            }
        }

        return false;
    }

    public static void move_adj(long r0, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return;

        RobotController rc = Unit.rc;
        Direction my_dir = rc.getDirection();

        long score = 0;
        Direction best = null;

        if (rc.canTurn()) { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                        case Direction.EAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHWEST:
                        case Direction.NORTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                        case Direction.SOUTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTH:
                        case Direction.EAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                        case Direction.SOUTH:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHEAST:
                        case Direction.SOUTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.EAST:
                        case Direction.SOUTH:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                        case Direction.WEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                        case Direction.NORTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTH:
                        case Direction.WEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                        case Direction.NORTH:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHWEST:
                        case Direction.NORTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                        case Direction.NORTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.WEST:
                        case Direction.NORTH:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                }
            }
        } else { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                }
            }
        }

        if (best != null) {
            Movement.move(best);
        }
    }

    public static boolean can_reach_ignore_dirt(MapLocation target) {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return (reach_ignore_dirt0 >> (dx + dy * 10 + 48) & 1) > 0;
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return (reach_ignore_dirt1 >> (dx + dy * 10 - 16) & 1) > 0;
            }
        }

        return false;
    }

    public static boolean move_ignore_dirt(MapLocation target) throws Exception {
        return move_ignore_dirt(target, false);
    }

    public static boolean move_ignore_dirt(MapLocation target, boolean greedy) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                return move_ignore_dirt(1L << (dx + dy * 10 + 48), 0, greedy);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                return move_ignore_dirt(0, 1L << (dx + dy * 10 - 16), greedy);
            }
        }

        return false;
    }

    public static boolean move_to_adj_ignore_dirt(MapLocation target) throws Exception {
        MapLocation loc = Unit.rc.getLocation();
        int dx = target.x - loc.x, dy = target.y - loc.y;

        if (dy <= 1) {
            if (dy >= -4 && dx >= -4 && dx <= 4) {
                long r0 = 1L << (dx + dy * 10 + 48), r1 = 0;
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach_ignore_dirt1;
                r0 = (r0 << 10 | r0) & reach_ignore_dirt0;

                return move_ignore_dirt(r0, r1, false);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                long r0 = 0, r1 = 1L << (dx + dy * 10 - 16);
                r0 |= r0 << 1 | r0 >> 1;
                r1 |= r1 << 1 | r1 >> 1;
                r0 |= (r0 >>> 10) | (r1 << 54);
                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach_ignore_dirt1;
                r0 = (r0 << 10 | r0) & reach_ignore_dirt0;

                return move_ignore_dirt(r0, r1, false);
            }
        }

        return false;
    }

    public static void move_adj_ignore_dirt(long r0, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return;

        RobotController rc = Unit.rc;
        Direction my_dir = rc.getDirection();
        MapLocation loc = rc.getLocation();
        StringBuilder[] pass = Unit.pass;

        long score = 0;
        Direction best = null;

        if (rc.canTurn()) { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                        case Direction.EAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHWEST:
                        case Direction.NORTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                        case Direction.SOUTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTH:
                        case Direction.EAST:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                        case Direction.SOUTH:
                            cur += 3L << 33;
                            break;
                        case Direction.NORTHEAST:
                        case Direction.SOUTHEAST:
                            cur += 2L << 33;
                            break;
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.EAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.EAST:
                        case Direction.SOUTH:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                        case Direction.WEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHEAST:
                        case Direction.SOUTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                        case Direction.NORTHWEST:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTH:
                        case Direction.WEST:
                            cur += 2L << 33;
                            break;
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHWEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                        case Direction.NORTH:
                            cur += 3L << 33;
                            break;
                        case Direction.SOUTHWEST:
                        case Direction.NORTHWEST:
                            cur += 2L << 33;
                            break;
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.WEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                        case Direction.NORTHEAST:
                            cur += 3L << 33;
                            break;
                        case Direction.WEST:
                        case Direction.NORTH:
                            cur += 2L << 33;
                            break;
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHWEST;
                            }
                        }
                    }
                }
            }
        } else { 
            if ((r0 & 288230376151711744L) > 0) {
                if (rc.canMove(Direction.NORTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 576460752303423488L) > 0) {
                if (rc.canMove(Direction.NORTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 562949953421312L) > 0) {
                if (rc.canMove(Direction.EAST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.EAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.EAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 549755813888L) > 0) {
                if (rc.canMove(Direction.SOUTHEAST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHEAST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    ++x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHEAST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 274877906944L) > 0) {
                if (rc.canMove(Direction.SOUTH)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTH:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTH;
                            }
                        }
                    }
                }
            }
            if ((r0 & 137438953472L) > 0) {
                if (rc.canMove(Direction.SOUTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.SOUTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; --y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.SOUTHWEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 140737488355328L) > 0) {
                if (rc.canMove(Direction.WEST)) {
                    long cur = 3L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.WEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 1L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.WEST;
                            }
                        }
                    }
                }
            }
            if ((r0 & 144115188075855872L) > 0) {
                if (rc.canMove(Direction.NORTHWEST)) {
                    long cur = 4L << 31 | Rng.mcg();
                    switch (my_dir) {
                        case Direction.NORTHWEST:
                            cur += 1L << 33;
                    }
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                } else {
                    int x = loc.x, y = loc.y;
                    --x; ++y; 
                    if (x >= 0 && y >= 0) {
                        if (pass[y].charAt(x) == '2') {
                            long cur = 2L << 31 | Rng.mcg();
                            if (cur >= score) {
                                score = cur;
                                best = Direction.NORTHWEST;
                            }
                        }
                    }
                }
            }
        }

        if (best != null) {
            Movement.move_ignore_dirt(best);
        }
    }

    public static boolean move(long r0, long r1, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return true;

        long reach0 = Bfs.reach0, reach1 = Bfs.reach1;
        r0 &= reach0;
        r1 &= reach1;
        if ((r0 | r1) == 0) return false;
        final long ADJ = 0b111000000011100000001110000000000000000000000000000000000000L;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        throw new Exception("No shortest path");
    }

    public static boolean move_ignore_dirt(long r0, long r1, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return true;

        long reach0 = Bfs.reach0, reach1 = Bfs.reach1, reach_ignore_dirt0 = Bfs.reach_ignore_dirt0, reach_ignore_dirt1 = Bfs.reach_ignore_dirt1;
        long rid0 = r0 & reach_ignore_dirt0, rid1 = r1 & reach_ignore_dirt1;
        if ((rid0 | rid1) == 0) return false;
        r0 &= reach0;
        r1 &= reach1;
        final long ADJ = 0b111000000011100000001110000000000000000000000000000000000000L;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        r0 |= r0 << 1 | r0 >> 1;
        r1 |= r1 << 1 | r1 >> 1;
        r0 |= (r0 >>> 10) | (r1 << 54);
        r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
        r0 = (r0 << 10 | r0) & reach0;

        if ((r0 & ADJ) > 0) {
            move_adj(r0, greedy);
            return true;
        }

        rid0 |= rid0 << 1 | rid0 >> 1;
        rid1 |= rid1 << 1 | rid1 >> 1;
        rid0 |= (rid0 >>> 10) | (rid1 << 54);
        rid1 = (rid1 >>> 10 | rid1 | rid1 << 10 | rid0 >>> 54) & reach_ignore_dirt1;
        rid0 = (rid0 << 10 | rid0) & reach_ignore_dirt0;

        if ((rid0 & ADJ) > 0) {
            r0 |= r0 << 1 | r0 >> 1;
            r1 |= r1 << 1 | r1 >> 1;
            r0 |= (r0 >>> 10) | (r1 << 54);
            r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
            r0 = (r0 << 10 | r0) & reach0;

            if ((r0 & ADJ) > 0) {
                move_adj(r0, greedy);
                return true;
            }

            move_adj_ignore_dirt(rid0, greedy);
            return true;
        }

        throw new Exception("No shortest path");
    }
}