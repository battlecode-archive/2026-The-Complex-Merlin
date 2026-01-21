package lactosetolerantalexa;

import battlecode.common.*;

public class Safety {
    public static final long[][] BLIND = { 
        { 
            0xa038000000L,
            0x802038000000L,
            0x1802018000000L,
            0x3802008000000L,
            0x380a000000000L,
            0x3808020000000L,
            0x3008030000000L,
            0x2008038000000L,
        },
        { 
            0x14070000000L,
            0x1004070000000L,
            0x3004030000000L,
            0x7004010000000L,
            0x7014000000000L,
            0x7010040000000L,
            0x6010060000000L,
            0x4010070000000L,
        },
        { 
            0x501c0000L,
            0x40101c0000L,
            0xc0100c0000L,
            0x1c010040000L,
            0x1c050000000L,
            0x1c040100000L,
            0x18040180000L,
            0x100401c0000L,
        },
        { 
            0x140700L,
            0x10040700L,
            0x30040300L,
            0x70040100L,
            0x70140000L,
            0x70100400L,
            0x60100600L,
            0x40100700L,
        },
        { 
            0xa0380L,
            0x8020380L,
            0x18020180L,
            0x38020080L,
            0x380a0000L,
            0x38080200L,
            0x30080300L,
            0x20080380L,
        },
        { 
            0x501c0L,
            0x40101c0L,
            0xc0100c0L,
            0x1c010040L,
            0x1c050000L,
            0x1c040100L,
            0x18040180L,
            0x100401c0L,
        },
        { 
            0x14070000L,
            0x1004070000L,
            0x3004030000L,
            0x7004010000L,
            0x7014000000L,
            0x7010040000L,
            0x6010060000L,
            0x4010070000L,
        },
        { 
            0x501c000000L,
            0x40101c000000L,
            0xc0100c000000L,
            0x1c01004000000L,
            0x1c05000000000L,
            0x1c04010000000L,
            0x1804018000000L,
            0x100401c000000L,
        },
        { 
            0x280e0000L,
            0x20080e0000L,
            0x6008060000L,
            0xe008020000L,
            0xe028000000L,
            0xe020080000L,
            0xc0200c0000L,
            0x80200e0000L,
        },
    };
    public static long pass, adj_one_lower, adj_two_lower, adj_one_higher, adj_two_higher;
    public static boolean[][] safe_pose;
    public static boolean[] safe_loc;

    public static void update(RobotController rc, int x, int y) {
        int health = rc.getHealth();
        var em_infos = Combat.em_infos;
        long adj_one_lower = 0, adj_two_lower = 0, adj_one_higher = 0, adj_two_higher = 0;
        for (int i = Combat.n_enemies; --i >= 0;) {
            var em_info = em_infos[i];
            var loc = em_info.loc;
            if (em_info.health > health) {
                switch (loc.x - x) { 
                    case -3:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0x40L; 
                                adj_one_higher |= 0x40L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0x10040L; 
                                adj_one_higher |= 0x10040L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0x4010040L; 
                                adj_one_higher |= 0x4010040L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0x1004010000L; 
                                adj_one_higher |= 0x1004010000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0x401004000000L; 
                                adj_one_higher |= 0x401004000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0x401000000000L; 
                                adj_one_higher |= 0x401000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0x400000000000L; 
                                adj_one_higher |= 0x400000000000L;
                                break;
                        }
                        break;
                    case -2:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0xc0L; 
                                adj_one_higher |= 0xc0L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0x300c0L; 
                                adj_one_higher |= 0x300c0L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0xc0300c0L; 
                                adj_one_higher |= 0xc0300c0L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0x300c030000L; 
                                adj_one_higher |= 0x300c030000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0xc0300c000000L; 
                                adj_one_higher |= 0xc0300c000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0xc03000000000L; 
                                adj_one_higher |= 0xc03000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0xc00000000000L; 
                                adj_one_higher |= 0xc00000000000L;
                                break;
                        }
                        break;
                    case -1:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0x1c0L; 
                                adj_one_higher |= 0x1c0L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0x701c0L; 
                                adj_one_higher |= 0x701c0L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0x1c0701c0L; 
                                adj_one_higher |= 0x1c0701c0L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0x701c070000L; 
                                adj_one_higher |= 0x701c070000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0x1c0701c000000L; 
                                adj_one_higher |= 0x1c0701c000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0x1c07000000000L; 
                                adj_one_higher |= 0x1c07000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0x1c00000000000L; 
                                adj_one_higher |= 0x1c00000000000L;
                                break;
                        }
                        break;
                    case 0:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0x380L; 
                                adj_one_higher |= 0x380L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0xe0380L; 
                                adj_one_higher |= 0xe0380L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0x380e0380L; 
                                adj_one_higher |= 0x380e0380L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0xe0380e0000L; 
                                adj_one_higher |= 0xe0380e0000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0x380e038000000L; 
                                adj_one_higher |= 0x380e038000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0x380e000000000L; 
                                adj_one_higher |= 0x380e000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0x3800000000000L; 
                                adj_one_higher |= 0x3800000000000L;
                                break;
                        }
                        break;
                    case 1:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0x700L; 
                                adj_one_higher |= 0x700L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0x1c0700L; 
                                adj_one_higher |= 0x1c0700L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0x701c0700L; 
                                adj_one_higher |= 0x701c0700L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0x1c0701c0000L; 
                                adj_one_higher |= 0x1c0701c0000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0x701c070000000L; 
                                adj_one_higher |= 0x701c070000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0x701c000000000L; 
                                adj_one_higher |= 0x701c000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0x7000000000000L; 
                                adj_one_higher |= 0x7000000000000L;
                                break;
                        }
                        break;
                    case 2:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0x600L; 
                                adj_one_higher |= 0x600L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0x180600L; 
                                adj_one_higher |= 0x180600L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0x60180600L; 
                                adj_one_higher |= 0x60180600L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0x18060180000L; 
                                adj_one_higher |= 0x18060180000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0x6018060000000L; 
                                adj_one_higher |= 0x6018060000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0x6018000000000L; 
                                adj_one_higher |= 0x6018000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0x6000000000000L; 
                                adj_one_higher |= 0x6000000000000L;
                                break;
                        }
                        break;
                    case 3:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_higher |= adj_one_higher & 0x400L; 
                                adj_one_higher |= 0x400L;
                                break;
                            case -2:
                                adj_two_higher |= adj_one_higher & 0x100400L; 
                                adj_one_higher |= 0x100400L;
                                break;
                            case -1:
                                adj_two_higher |= adj_one_higher & 0x40100400L; 
                                adj_one_higher |= 0x40100400L;
                                break;
                            case 0:
                                adj_two_higher |= adj_one_higher & 0x10040100000L; 
                                adj_one_higher |= 0x10040100000L;
                                break;
                            case 1:
                                adj_two_higher |= adj_one_higher & 0x4010040000000L; 
                                adj_one_higher |= 0x4010040000000L;
                                break;
                            case 2:
                                adj_two_higher |= adj_one_higher & 0x4010000000000L; 
                                adj_one_higher |= 0x4010000000000L;
                                break;
                            case 3:
                                adj_two_higher |= adj_one_higher & 0x4000000000000L; 
                                adj_one_higher |= 0x4000000000000L;
                                break;
                        }
                        break;
                }
            } else {
                switch (loc.x - x) { 
                    case -3:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0x40L;
                                adj_one_lower |= 0x40L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0x10040L;
                                adj_one_lower |= 0x10040L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0x4010040L;
                                adj_one_lower |= 0x4010040L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0x1004010000L;
                                adj_one_lower |= 0x1004010000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0x401004000000L;
                                adj_one_lower |= 0x401004000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0x401000000000L;
                                adj_one_lower |= 0x401000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0x400000000000L;
                                adj_one_lower |= 0x400000000000L;
                                break;
                        }
                        break;
                    case -2:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0xc0L;
                                adj_one_lower |= 0xc0L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0x300c0L;
                                adj_one_lower |= 0x300c0L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0xc0300c0L;
                                adj_one_lower |= 0xc0300c0L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0x300c030000L;
                                adj_one_lower |= 0x300c030000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0xc0300c000000L;
                                adj_one_lower |= 0xc0300c000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0xc03000000000L;
                                adj_one_lower |= 0xc03000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0xc00000000000L;
                                adj_one_lower |= 0xc00000000000L;
                                break;
                        }
                        break;
                    case -1:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0x1c0L;
                                adj_one_lower |= 0x1c0L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0x701c0L;
                                adj_one_lower |= 0x701c0L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0x1c0701c0L;
                                adj_one_lower |= 0x1c0701c0L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0x701c070000L;
                                adj_one_lower |= 0x701c070000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0x1c0701c000000L;
                                adj_one_lower |= 0x1c0701c000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0x1c07000000000L;
                                adj_one_lower |= 0x1c07000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0x1c00000000000L;
                                adj_one_lower |= 0x1c00000000000L;
                                break;
                        }
                        break;
                    case 0:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0x380L;
                                adj_one_lower |= 0x380L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0xe0380L;
                                adj_one_lower |= 0xe0380L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0x380e0380L;
                                adj_one_lower |= 0x380e0380L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0xe0380e0000L;
                                adj_one_lower |= 0xe0380e0000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0x380e038000000L;
                                adj_one_lower |= 0x380e038000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0x380e000000000L;
                                adj_one_lower |= 0x380e000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0x3800000000000L;
                                adj_one_lower |= 0x3800000000000L;
                                break;
                        }
                        break;
                    case 1:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0x700L;
                                adj_one_lower |= 0x700L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0x1c0700L;
                                adj_one_lower |= 0x1c0700L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0x701c0700L;
                                adj_one_lower |= 0x701c0700L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0x1c0701c0000L;
                                adj_one_lower |= 0x1c0701c0000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0x701c070000000L;
                                adj_one_lower |= 0x701c070000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0x701c000000000L;
                                adj_one_lower |= 0x701c000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0x7000000000000L;
                                adj_one_lower |= 0x7000000000000L;
                                break;
                        }
                        break;
                    case 2:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0x600L;
                                adj_one_lower |= 0x600L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0x180600L;
                                adj_one_lower |= 0x180600L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0x60180600L;
                                adj_one_lower |= 0x60180600L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0x18060180000L;
                                adj_one_lower |= 0x18060180000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0x6018060000000L;
                                adj_one_lower |= 0x6018060000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0x6018000000000L;
                                adj_one_lower |= 0x6018000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0x6000000000000L;
                                adj_one_lower |= 0x6000000000000L;
                                break;
                        }
                        break;
                    case 3:
                        switch (loc.y - y) { 
                            case -3:
                                adj_two_lower |= adj_one_lower & 0x400L;
                                adj_one_lower |= 0x400L;
                                break;
                            case -2:
                                adj_two_lower |= adj_one_lower & 0x100400L;
                                adj_one_lower |= 0x100400L;
                                break;
                            case -1:
                                adj_two_lower |= adj_one_lower & 0x40100400L;
                                adj_one_lower |= 0x40100400L;
                                break;
                            case 0:
                                adj_two_lower |= adj_one_lower & 0x10040100000L;
                                adj_one_lower |= 0x10040100000L;
                                break;
                            case 1:
                                adj_two_lower |= adj_one_lower & 0x4010040000000L;
                                adj_one_lower |= 0x4010040000000L;
                                break;
                            case 2:
                                adj_two_lower |= adj_one_lower & 0x4010000000000L;
                                adj_one_lower |= 0x4010000000000L;
                                break;
                            case 3:
                                adj_two_lower |= adj_one_lower & 0x4000000000000L;
                                adj_one_lower |= 0x4000000000000L;
                                break;
                        }
                        break;
                }
            }
        }
        long pass = Safety.pass;
        adj_one_lower &= pass;
        Safety.adj_one_lower = adj_one_lower;
        adj_two_lower &= pass;
        Safety.adj_two_lower = adj_two_lower;
        adj_one_higher &= pass;
        Safety.adj_one_higher = adj_one_higher;
        adj_two_higher &= pass;
        Safety.adj_two_higher = adj_two_higher;

        var safe_pose = new boolean[9][8];
        var safe_loc = new boolean[9];
        if (rc.canMove(Direction.NORTH) && (0x380e038000000L & adj_one_higher) == 0) {
            var row = safe_pose[0];
            int cnt = 0;
            if ((0xa038000000L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x802038000000L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0x1802018000000L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x3802008000000L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x380a000000000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x3808020000000L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x3008030000000L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x2008038000000L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[0] = cnt > 0;
        }
        if (rc.canMove(Direction.NORTHEAST) && (0x701c070000000L & adj_one_higher) == 0) {
            var row = safe_pose[1];
            int cnt = 0;
            if ((0x14070000000L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x1004070000000L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0x3004030000000L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x7004010000000L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x7014000000000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x7010040000000L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x6010060000000L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x4010070000000L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[1] = cnt > 0;
        }
        if (rc.canMove(Direction.EAST) && (0x1c0701c0000L & adj_one_higher) == 0) {
            var row = safe_pose[2];
            int cnt = 0;
            if ((0x501c0000L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x40101c0000L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0xc0100c0000L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x1c010040000L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x1c050000000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x1c040100000L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x18040180000L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x100401c0000L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[2] = cnt > 0;
        }
        if (rc.canMove(Direction.SOUTHEAST) && (0x701c0700L & adj_one_higher) == 0) {
            var row = safe_pose[3];
            int cnt = 0;
            if ((0x140700L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x10040700L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0x30040300L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x70040100L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x70140000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x70100400L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x60100600L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x40100700L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[3] = cnt > 0;
        }
        if (rc.canMove(Direction.SOUTH) && (0x380e0380L & adj_one_higher) == 0) {
            var row = safe_pose[4];
            int cnt = 0;
            if ((0xa0380L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x8020380L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0x18020180L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x38020080L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x380a0000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x38080200L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x30080300L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x20080380L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[4] = cnt > 0;
        }
        if (rc.canMove(Direction.SOUTHWEST) && (0x1c0701c0L & adj_one_higher) == 0) {
            var row = safe_pose[5];
            int cnt = 0;
            if ((0x501c0L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x40101c0L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0xc0100c0L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x1c010040L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x1c050000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x1c040100L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x18040180L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x100401c0L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[5] = cnt > 0;
        }
        if (rc.canMove(Direction.WEST) && (0x701c070000L & adj_one_higher) == 0) {
            var row = safe_pose[6];
            int cnt = 0;
            if ((0x14070000L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x1004070000L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0x3004030000L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x7004010000L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x7014000000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x7010040000L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x6010060000L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x4010070000L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[6] = cnt > 0;
        }
        if (rc.canMove(Direction.NORTHWEST) && (0x1c0701c000000L & adj_one_higher) == 0) {
            var row = safe_pose[7];
            int cnt = 0;
            if ((0x501c000000L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x40101c000000L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0xc0100c000000L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0x1c01004000000L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0x1c05000000000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0x1c04010000000L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0x1804018000000L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x100401c000000L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[7] = cnt > 0;
        }
        if ((0xe0380e0000L & adj_one_higher) == 0) {
            var row = safe_pose[8];
            int cnt = 0;
            if ((0x280e0000L & adj_one_lower) == 0) {
                row[0] = true;
                ++cnt;
            }
            if ((0x20080e0000L & adj_one_lower) == 0) {
                row[1] = true;
                ++cnt;
            }
            if ((0x6008060000L & adj_one_lower) == 0) {
                row[2] = true;
                ++cnt;
            }
            if ((0xe008020000L & adj_one_lower) == 0) {
                row[3] = true;
                ++cnt;
            }
            if ((0xe028000000L & adj_one_lower) == 0) {
                row[4] = true;
                ++cnt;
            }
            if ((0xe020080000L & adj_one_lower) == 0) {
                row[5] = true;
                ++cnt;
            }
            if ((0xc0200c0000L & adj_one_lower) == 0) {
                row[6] = true;
                ++cnt;
            }
            if ((0x80200e0000L & adj_one_lower) == 0) {
                row[7] = true;
                ++cnt;
            }
            safe_loc[8] = cnt > 0;
        }
        Safety.safe_pose = safe_pose;
        Safety.safe_loc = safe_loc;
    }

    public static long get_mask(int dx, int dy) {
        return switch (dx) { 
            case -3 -> switch (dy) { 
                case -3 -> ~0x40L;
                case -2 -> ~0x10040L;
                case -1 -> ~0x4010040L;
                case 0 -> ~0x1004010000L;
                case 1 -> ~0x401004000000L;
                case 2 -> ~0x401000000000L;
                case 3 -> ~0x400000000000L;
                default -> ~0L;
            };
            case -2 -> switch (dy) { 
                case -3 -> ~0xc0L;
                case -2 -> ~0x300c0L;
                case -1 -> ~0xc0300c0L;
                case 0 -> ~0x300c030000L;
                case 1 -> ~0xc0300c000000L;
                case 2 -> ~0xc03000000000L;
                case 3 -> ~0xc00000000000L;
                default -> ~0L;
            };
            case -1 -> switch (dy) { 
                case -3 -> ~0x1c0L;
                case -2 -> ~0x701c0L;
                case -1 -> ~0x1c0701c0L;
                case 0 -> ~0x701c070000L;
                case 1 -> ~0x1c0701c000000L;
                case 2 -> ~0x1c07000000000L;
                case 3 -> ~0x1c00000000000L;
                default -> ~0L;
            };
            case 0 -> switch (dy) { 
                case -3 -> ~0x380L;
                case -2 -> ~0xe0380L;
                case -1 -> ~0x380e0380L;
                case 0 -> ~0xe0380e0000L;
                case 1 -> ~0x380e038000000L;
                case 2 -> ~0x380e000000000L;
                case 3 -> ~0x3800000000000L;
                default -> ~0L;
            };
            case 1 -> switch (dy) { 
                case -3 -> ~0x700L;
                case -2 -> ~0x1c0700L;
                case -1 -> ~0x701c0700L;
                case 0 -> ~0x1c0701c0000L;
                case 1 -> ~0x701c070000000L;
                case 2 -> ~0x701c000000000L;
                case 3 -> ~0x7000000000000L;
                default -> ~0L;
            };
            case 2 -> switch (dy) { 
                case -3 -> ~0x600L;
                case -2 -> ~0x180600L;
                case -1 -> ~0x60180600L;
                case 0 -> ~0x18060180000L;
                case 1 -> ~0x6018060000000L;
                case 2 -> ~0x6018000000000L;
                case 3 -> ~0x6000000000000L;
                default -> ~0L;
            };
            case 3 -> switch (dy) { 
                case -3 -> ~0x400L;
                case -2 -> ~0x100400L;
                case -1 -> ~0x40100400L;
                case 0 -> ~0x10040100000L;
                case 1 -> ~0x4010040000000L;
                case 2 -> ~0x4010000000000L;
                case 3 -> ~0x4000000000000L;
                default -> ~0L;
            };
            default -> ~0L;
        };
    }

    public static boolean safe_excluding_higher(int i, int j, long mask) throws Exception {
        switch (i) { 
            case 0:
                switch (j) { 
                    case 0:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xa038000000L & adj_one_lower) == 0;
                    case 1:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x802038000000L & adj_one_lower) == 0;
                    case 2:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1802018000000L & adj_one_lower) == 0;
                    case 3:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x3802008000000L & adj_one_lower) == 0;
                    case 4:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x380a000000000L & adj_one_lower) == 0;
                    case 5:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x3808020000000L & adj_one_lower) == 0;
                    case 6:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x3008030000000L & adj_one_lower) == 0;
                    case 7:
                        return (0x380e038000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x2008038000000L & adj_one_lower) == 0;
                }
            case 1:
                switch (j) { 
                    case 0:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x14070000000L & adj_one_lower) == 0;
                    case 1:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1004070000000L & adj_one_lower) == 0;
                    case 2:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x3004030000000L & adj_one_lower) == 0;
                    case 3:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x7004010000000L & adj_one_lower) == 0;
                    case 4:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x7014000000000L & adj_one_lower) == 0;
                    case 5:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x7010040000000L & adj_one_lower) == 0;
                    case 6:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x6010060000000L & adj_one_lower) == 0;
                    case 7:
                        return (0x701c070000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x4010070000000L & adj_one_lower) == 0;
                }
            case 2:
                switch (j) { 
                    case 0:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x501c0000L & adj_one_lower) == 0;
                    case 1:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x40101c0000L & adj_one_lower) == 0;
                    case 2:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xc0100c0000L & adj_one_lower) == 0;
                    case 3:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c010040000L & adj_one_lower) == 0;
                    case 4:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c050000000L & adj_one_lower) == 0;
                    case 5:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c040100000L & adj_one_lower) == 0;
                    case 6:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x18040180000L & adj_one_lower) == 0;
                    case 7:
                        return (0x1c0701c0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x100401c0000L & adj_one_lower) == 0;
                }
            case 3:
                switch (j) { 
                    case 0:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x140700L & adj_one_lower) == 0;
                    case 1:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x10040700L & adj_one_lower) == 0;
                    case 2:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x30040300L & adj_one_lower) == 0;
                    case 3:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x70040100L & adj_one_lower) == 0;
                    case 4:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x70140000L & adj_one_lower) == 0;
                    case 5:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x70100400L & adj_one_lower) == 0;
                    case 6:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x60100600L & adj_one_lower) == 0;
                    case 7:
                        return (0x701c0700L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x40100700L & adj_one_lower) == 0;
                }
            case 4:
                switch (j) { 
                    case 0:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xa0380L & adj_one_lower) == 0;
                    case 1:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x8020380L & adj_one_lower) == 0;
                    case 2:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x18020180L & adj_one_lower) == 0;
                    case 3:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x38020080L & adj_one_lower) == 0;
                    case 4:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x380a0000L & adj_one_lower) == 0;
                    case 5:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x38080200L & adj_one_lower) == 0;
                    case 6:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x30080300L & adj_one_lower) == 0;
                    case 7:
                        return (0x380e0380L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x20080380L & adj_one_lower) == 0;
                }
            case 5:
                switch (j) { 
                    case 0:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x501c0L & adj_one_lower) == 0;
                    case 1:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x40101c0L & adj_one_lower) == 0;
                    case 2:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xc0100c0L & adj_one_lower) == 0;
                    case 3:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c010040L & adj_one_lower) == 0;
                    case 4:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c050000L & adj_one_lower) == 0;
                    case 5:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c040100L & adj_one_lower) == 0;
                    case 6:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x18040180L & adj_one_lower) == 0;
                    case 7:
                        return (0x1c0701c0L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x100401c0L & adj_one_lower) == 0;
                }
            case 6:
                switch (j) { 
                    case 0:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x14070000L & adj_one_lower) == 0;
                    case 1:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1004070000L & adj_one_lower) == 0;
                    case 2:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x3004030000L & adj_one_lower) == 0;
                    case 3:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x7004010000L & adj_one_lower) == 0;
                    case 4:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x7014000000L & adj_one_lower) == 0;
                    case 5:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x7010040000L & adj_one_lower) == 0;
                    case 6:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x6010060000L & adj_one_lower) == 0;
                    case 7:
                        return (0x701c070000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x4010070000L & adj_one_lower) == 0;
                }
            case 7:
                switch (j) { 
                    case 0:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x501c000000L & adj_one_lower) == 0;
                    case 1:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x40101c000000L & adj_one_lower) == 0;
                    case 2:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xc0100c000000L & adj_one_lower) == 0;
                    case 3:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c01004000000L & adj_one_lower) == 0;
                    case 4:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c05000000000L & adj_one_lower) == 0;
                    case 5:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1c04010000000L & adj_one_lower) == 0;
                    case 6:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x1804018000000L & adj_one_lower) == 0;
                    case 7:
                        return (0x1c0701c000000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x100401c000000L & adj_one_lower) == 0;
                }
            case 8:
                switch (j) { 
                    case 0:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x280e0000L & adj_one_lower) == 0;
                    case 1:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x20080e0000L & adj_one_lower) == 0;
                    case 2:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x6008060000L & adj_one_lower) == 0;
                    case 3:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xe008020000L & adj_one_lower) == 0;
                    case 4:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xe028000000L & adj_one_lower) == 0;
                    case 5:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xe020080000L & adj_one_lower) == 0;
                    case 6:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0xc0200c0000L & adj_one_lower) == 0;
                    case 7:
                        return (0xe0380e0000L & ((adj_one_higher & mask) | adj_two_higher)) == 0 && (0x80200e0000L & adj_one_lower) == 0;
                }
        }

        // TODO: if testing is successful remove
        throw new Exception("Impossible");
    }

    public static boolean safe_excluding_lower(int i, int j, long mask) throws Exception {
        switch (i) { 
            case 0:
                switch (j) { 
                    case 0:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0xa038000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x802038000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x1802018000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x3802008000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x380a000000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x3808020000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x3008030000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x380e038000000L & adj_one_higher) == 0 && (0x2008038000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 1:
                switch (j) { 
                    case 0:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x14070000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x1004070000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x3004030000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x7004010000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x7014000000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x7010040000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x6010060000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x701c070000000L & adj_one_higher) == 0 && (0x4010070000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 2:
                switch (j) { 
                    case 0:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x501c0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x40101c0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0xc0100c0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x1c010040000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x1c050000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x1c040100000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x18040180000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x1c0701c0000L & adj_one_higher) == 0 && (0x100401c0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 3:
                switch (j) { 
                    case 0:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x140700L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x10040700L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x30040300L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x70040100L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x70140000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x70100400L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x60100600L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x701c0700L & adj_one_higher) == 0 && (0x40100700L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 4:
                switch (j) { 
                    case 0:
                        return (0x380e0380L & adj_one_higher) == 0 && (0xa0380L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x8020380L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x18020180L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x38020080L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x380a0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x38080200L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x30080300L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x380e0380L & adj_one_higher) == 0 && (0x20080380L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 5:
                switch (j) { 
                    case 0:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x501c0L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x40101c0L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0xc0100c0L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x1c010040L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x1c050000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x1c040100L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x18040180L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x1c0701c0L & adj_one_higher) == 0 && (0x100401c0L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 6:
                switch (j) { 
                    case 0:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x14070000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x1004070000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x3004030000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x7004010000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x7014000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x7010040000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x6010060000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x701c070000L & adj_one_higher) == 0 && (0x4010070000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 7:
                switch (j) { 
                    case 0:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x501c000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x40101c000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0xc0100c000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x1c01004000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x1c05000000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x1c04010000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x1804018000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0x1c0701c000000L & adj_one_higher) == 0 && (0x100401c000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
            case 8:
                switch (j) { 
                    case 0:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0x280e0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 1:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0x20080e0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 2:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0x6008060000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 3:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0xe008020000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 4:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0xe028000000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 5:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0xe020080000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 6:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0xc0200c0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                    case 7:
                        return (0xe0380e0000L & adj_one_higher) == 0 && (0x80200e0000L & ((adj_one_lower & mask) | adj_two_lower)) == 0;
                }
        }
        // TODO: if testing is successful remove
        throw new Exception("Impossible");
    }
}