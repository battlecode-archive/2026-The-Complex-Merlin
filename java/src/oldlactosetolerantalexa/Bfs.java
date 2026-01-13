package oldlactosetolerantalexa;

import battlecode.common.*;

public class Bfs {
    public static long pass0, pass1, ally0, ally1, enemy0, enemy1, cat0, cat1, reach0, reach1,
            dirtless0, dirtless1, king_pass0, king_pass1;
    public static boolean clear;
    public static long[] direction = {
            0b10000000000000000000000000000000000000000000000000000000000L,
            0b100000000000000000000000000000000000000000000000000000000000L,
            0b10000000000000000000000000000000000000000000000000L,
            0b1000000000000000000000000000000000000000L,
            0b100000000000000000000000000000000000000L,
            0b10000000000000000000000000000000000000L,
            0b100000000000000000000000000000000000000000000000L,
            0b1000000000000000000000000000000000000000000000000000000000L
    };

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
    
    public static void compute_dirtless() {
        RobotController rc = Unit.rc;
        StringBuilder[] pass = Unit.pass;
        MapLocation loc = rc.getLocation();
        int x = loc.x, y = loc.y;
        long dirtless0 = Bfs.dirtless0, dirtless1 = Bfs.dirtless1;
        int a9 = 0b111111111, shift = x + 59 - Unit.W;
        if (shift >= 0) {
            switch (y) {
                default:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 4].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9) << 4;
                case 3:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 3].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9) << 14;
                case 2:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 2].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9) << 24;
                case 1:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 1].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9) << 34;
                case 0:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9) << 44;
            }
            switch (Unit.H - y) {
                default:
                    dirtless1 |= (Long.reverse(Long.parseLong(pass[y + 4].toString().replace('2', '1').replace('3', '0'), 2)) >> shift & a9) << 20;
                case 4:
                    dirtless1 |= (Long.reverse(Long.parseLong(pass[y + 3].toString().replace('2', '1').replace('3', '0'), 2)) >> shift & a9) << 10;
                case 3:
                    dirtless1 |= Long.reverse(Long.parseLong(pass[y + 2].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9;
                case 2:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y + 1].toString().replace('2', '1').replace('3', '0'), 2)) >>> shift & a9) << 54;
                case 1:
            }
        } else {
            shift *= -1;
            switch (y) {
                default:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 4].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9) << 4;
                case 3:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 3].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9) << 14;
                case 2:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 2].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9) << 24;
                case 1:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y - 1].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9) << 34;
                case 0:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9) << 44;
            }
            switch (Unit.H - y) {
                default:
                    dirtless1 |= (Long.reverse(Long.parseLong(pass[y + 4].toString().replace('2', '1').replace('3', '0'), 2)) >> shift & a9) << 20;
                case 4:
                    dirtless1 |= (Long.reverse(Long.parseLong(pass[y + 3].toString().replace('2', '1').replace('3', '0'), 2)) >> shift & a9) << 10;
                case 3:
                    dirtless1 |= Long.reverse(Long.parseLong(pass[y + 2].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9;
                case 2:
                    dirtless0 |= (Long.reverse(Long.parseLong(pass[y + 1].toString().replace('2', '1').replace('3', '0'), 2)) << shift & a9) << 54;
                case 1:
            }
        }
        Bfs.dirtless0 = dirtless0 & ~ally0 & ~enemy0 & ~cat0;
        Bfs.dirtless1 = dirtless1 & ~ally1 & ~enemy1 & ~cat1;
    }

    /**
     * ~800 bytecode
     */
    public static void compute_pass() {
        RobotController rc = Unit.rc;
        StringBuilder[] pass = Unit.pass;
        MapLocation loc = rc.getLocation();
        int x = loc.x, y = loc.y;
        long pass0 = 0, pass1 = 0;
        int a9 = 0b111111111, shift = x + 59 - Unit.W;
        if (shift >= 0) {
            switch (y) {
                default:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 4].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9) << 4;
                case 3:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 3].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9) << 14;
                case 2:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 2].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9) << 24;
                case 1:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 1].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9) << 34;
                case 0:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9) << 44;
            }
            switch (Unit.H - y) {
                default:
                    pass1 |= (Long.reverse(Long.parseLong(pass[y + 4].toString().replace('2', '0').replace('3', '0'), 2)) >> shift & a9) << 20;
                case 4:
                    pass1 |= (Long.reverse(Long.parseLong(pass[y + 3].toString().replace('2', '0').replace('3', '0'), 2)) >> shift & a9) << 10;
                case 3:
                    pass1 |= Long.reverse(Long.parseLong(pass[y + 2].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9;
                case 2:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y + 1].toString().replace('2', '0').replace('3', '0'), 2)) >>> shift & a9) << 54;
                case 1:
            }
        } else {
            shift *= -1;
            switch (y) {
                default:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 4].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9) << 4;
                case 3:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 3].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9) << 14;
                case 2:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 2].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9) << 24;
                case 1:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y - 1].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9) << 34;
                case 0:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9) << 44;
            }
            switch (Unit.H - y) {
                default:
                    pass1 |= (Long.reverse(Long.parseLong(pass[y + 4].toString().replace('2', '0').replace('3', '0'), 2)) >> shift & a9) << 20;
                case 4:
                    pass1 |= (Long.reverse(Long.parseLong(pass[y + 3].toString().replace('2', '0').replace('3', '0'), 2)) >> shift & a9) << 10;
                case 3:
                    pass1 |= Long.reverse(Long.parseLong(pass[y + 2].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9;
                case 2:
                    pass0 |= (Long.reverse(Long.parseLong(pass[y + 1].toString().replace('2', '0').replace('3', '0'), 2)) << shift & a9) << 54;
                case 1:
            }
        }
        Bfs.dirtless0 = pass0;
        Bfs.dirtless1 = pass1;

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
            Direction[] directions = Unit.directions;
            for (int i = 8; --i >= 0;) {
                if (!rc.canMove(directions[i])) {
                    pass0 &= ~Bfs.direction[i];
                }
            }
        }

        Bfs.pass0 = pass0 & ~ally0 & ~enemy0 & ~cat0;
        Bfs.pass1 = pass1 & ~ally1 & ~enemy1 & ~cat1;

    }

    /**
     * ~800 bytecode
     */
    public static long[] compute_reach(long pass0, long pass1) {
        long reach0 = 1L << 48, reach1 = 0;

        reach0 |= reach0 << 1 | reach0 >>> 1;
        reach1 |= reach1 << 1 | reach1 >>> 1;
        long temp = reach0;
        reach0 = (reach0 << 10 | reach0 | reach0 >>> 10 | reach1 << 54) & pass0;
        reach1 = (reach1 << 10 | temp >>> 54 | reach1 | reach1 >>> 10) & pass1;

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

        return new long[]{reach0, reach1};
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
//                r0 |= r0 << 1 | r0 >> 1;
//                r1 |= r1 << 1 | r1 >> 1;
//                r0 |= (r0 >>> 10) | (r1 << 54);
//                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
//                r0 = (r0 << 10 | r0) & reach0;

                return move(r0, r1, false);
            }
        } else {
            if (dy <= 4 && dx >= -4 && dx <= 4) {
                long r0 = 0, r1 = 1L << (dx + dy * 10 - 16);
//                r0 |= r0 << 1 | r0 >> 1;
//                r1 |= r1 << 1 | r1 >> 1;
//                r0 |= (r0 >>> 10) | (r1 << 54);
//                r1 = (r1 >>> 10 | r1 | r1 << 10 | r0 >>> 54) & reach1;
//                r0 = (r0 << 10 | r0) & reach0;

                return move(r0, r1, false);
            }
        }

        return false;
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

    public static void move_adj(long r0, boolean greedy) throws Exception {
        if ((r0 & 0b1000000000000000000000000000000000000000000000000L) > 0) return;

        RobotController rc = Unit.rc;
        Direction face = rc.getDirection();
        if (rc.canMove(face) && (r0 & direction[face.ordinal()]) > 0) {
            rc.move(face);
            return;
        }

        int score = 0;
        Direction best = null;

        if ((r0 & 0b10000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.SOUTHWEST)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.SOUTHWEST;
                }
            }
        }

        if ((r0 & 0b1000000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.SOUTHEAST)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.SOUTHEAST;
                }
            }
        }

        if ((r0 & 0b100000000000000000000000000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.NORTHEAST)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.NORTHEAST;
                }
            }
        }

        if ((r0 & 0b1000000000000000000000000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.NORTHWEST)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.NORTHWEST;
                }
            }
        }

        if (best != null) {
            Movement.move(best);
            return;
        }

        if ((r0 & 0b100000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.SOUTH)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.SOUTH;
                }
            }
        }

        if ((r0 & 0b100000000000000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.WEST)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.WEST;
                }
            }
        }

        if ((r0 & 0b10000000000000000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.EAST)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.EAST;
                }
            }
        }

        if ((r0 & 0b10000000000000000000000000000000000000000000000000000000000L) > 0) {
            if (rc.canMove(Direction.NORTH)) {
                int cur = Rng.mcg();
                if (cur >= score) {
                    score = cur;
                    best = Direction.NORTH;
                }
            }
        }

        if (best == null) {
//            System.out.println("Can't move to adjacent :(");
            if (greedy && rc.canTurn()) {
                score = 0;

                if ((r0 & 0b10000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHWEST;
                    }
                }

                if ((r0 & 0b1000000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTHEAST;
                    }
                }

                if ((r0 & 0b100000000000000000000000000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHEAST;
                    }
                }

                if ((r0 & 0b1000000000000000000000000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTHWEST;
                    }
                }

                if (best != null) {
                    rc.turn(best);
                    return;
                }

                if ((r0 & 0b100000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.SOUTH;
                    }
                }

                if ((r0 & 0b100000000000000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.WEST;
                    }
                }

                if ((r0 & 0b10000000000000000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.EAST;
                    }
                }

                if ((r0 & 0b10000000000000000000000000000000000000000000000000000000000L) > 0) {
                    int cur = Rng.mcg();
                    if (cur >= score) {
                        score = cur;
                        best = Direction.NORTH;
                    }
                }

                if (best != null) {
                    rc.turn(best);
                }
            }
        } else {
            if (greedy && rc.canTurn() && !rc.getDirection().equals(best)) {
                rc.turn(best);
            }
            Movement.move(best);
        }
    }
}