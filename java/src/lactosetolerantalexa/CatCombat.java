package lactosetolerantalexa;

import battlecode.common.*;

public class CatCombat {
    public static CatMicroInfo[] cm_infos = new CatMicroInfo[6];
    public static int n_cats;

    public static Direction directionToCat(MapLocation my_loc, MapLocation c_loc) {
        return my_loc.translate(my_loc.x, my_loc.y).directionTo(c_loc.translate(c_loc.x, c_loc.y).add(Direction.NORTHEAST));
    }

    public static boolean combat() throws Exception {
        var cat_infos = Unit.cat_infos;
        var cm_infos = CatCombat.cm_infos;
        n_cats = cat_infos.length;

        var rc = Unit.rc;
        var my_loc = rc.getLocation();
        var my_dir = rc.getDirection();

        if (n_cats == 0) {
            var next = my_loc.add(my_dir);
            if (rc.canRemoveCatTrap(next)) {
                rc.removeCatTrap(next);
                return false;
            }

            next = my_loc.add(my_dir.rotateLeft());
            if (rc.canRemoveCatTrap(next)) {
                rc.removeCatTrap(next);
                return false;
            }

            next = my_loc.add(my_dir.rotateRight());
            if (rc.canRemoveCatTrap(next)) {
                rc.removeCatTrap(next);
            }

            return false;
        }

        for (int i = n_cats; --i >= 0;) {
            var cat_info = cat_infos[i];
            cm_infos[i] = new CatMicroInfo(cat_info.getLocation(), cat_info.getDirection());
        }

        int x = my_loc.x, y = my_loc.y;
        long has_cat = 0, good_mask = 0, bad_mask = 0;
        if (rc.isCooperation()) {
            for (int i = n_cats; --i >= 0;) {
                var cm_info = cm_infos[i];
                var c_loc = cm_info.loc;
                switch (c_loc.x - x) { 
                    case -4:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x30080L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0xc020080L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x80L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4010040L;
                                        good_mask |= 0x3008020000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4010040L;
                                        good_mask |= 0x20080L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x80L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1004010000L;
                                        good_mask |= 0xc02008000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1004010040L;
                                        good_mask |= 0x8020000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4010040L;
                                        good_mask |= 0x20080L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x401004000000L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x401004010000L;
                                        good_mask |= 0x2008000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x1004010000L;
                                        good_mask |= 0x80200c0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x401004000000L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x401004000000L;
                                        good_mask |= 0x2008030000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x1004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x80200c000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x803000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case -3:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x70100L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x40L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x30080L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x30080L;
                                        good_mask |= 0x1c040100L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080L;
                                        good_mask |= 0x100L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x30080L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x80L;
                                        break;
                                    default:
                                        bad_mask |= 0x10000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x10040L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xc020000L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xc020080L;
                                        good_mask |= 0x7010040000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc020080L;
                                        good_mask |= 0x40100L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x20080L;
                                        good_mask |= 0x100L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x80L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc020000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x20080L;
                                        break;
                                    default:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x80L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x4010000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3008000000L;
                                        good_mask |= 0x400000000040L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x3008020000L;
                                        good_mask |= 0x1c04010000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080200c0L;
                                        good_mask |= 0x10040000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200c0L;
                                        good_mask |= 0x40100L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x200c0L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x3008000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x8020000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1000000000L;
                                        good_mask |= 0x200c0L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x1004000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xc02000000000L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xc02008000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc02008030000L;
                                        good_mask |= 0x4010000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x2008030000L;
                                        good_mask |= 0x100401c0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x8030000L;
                                        good_mask |= 0x400000000040L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10000L;
                                        good_mask |= 0xc02000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2008000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x8030000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x401000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x800000000000L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x802000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x80200c000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200c000000L;
                                        good_mask |= 0x4010070000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x200c000000L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x200c000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x400000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x803000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x803000000000L;
                                        good_mask |= 0x100401c000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x803000000000L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x803000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x1007000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case -2:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c0L;
                                        good_mask |= 0x30000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c0L;
                                        good_mask |= 0xe0200L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x180L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x10000L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0xc0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x70100L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x70100L;
                                        good_mask |= 0x38080200L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x60100L;
                                        good_mask |= 0x200L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x30000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x60100L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x10000L;
                                        good_mask |= 0x100L;
                                        break;
                                    default:
                                        bad_mask |= 0x30000L;
                                        good_mask |= 0x4000000L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x300c0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c040000L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c040100L;
                                        good_mask |= 0xe020080000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x18040100L;
                                        good_mask |= 0x80200L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40100L;
                                        good_mask |= 0x4000200L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x18040000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x40100L;
                                        break;
                                    default:
                                        bad_mask |= 0xc000000L;
                                        good_mask |= 0x1000000100L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0xc030000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x7010000000L;
                                        good_mask |= 0xc000000000c0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x7010040000L;
                                        good_mask |= 0x3808020000040L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x6010040180L;
                                        good_mask |= 0x20080000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100401c0L;
                                        good_mask |= 0x1000080200L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x401c0L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x6010000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1000000040L;
                                        good_mask |= 0x10040000L;
                                        break;
                                    default:
                                        bad_mask |= 0x3000000000L;
                                        good_mask |= 0x400000040180L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x300c000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c04000000000L;
                                        good_mask |= 0x30000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c04010000000L;
                                        good_mask |= 0x2008000010000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1804010060000L;
                                        good_mask |= 0x8020000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4010070000L;
                                        good_mask |= 0x400020080380L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x10070000L;
                                        good_mask |= 0xc000000000c0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x30000L;
                                        good_mask |= 0x1804000000040L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x400000010000L;
                                        good_mask |= 0x4010000000L;
                                        break;
                                    default:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x10060000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0xc03000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1004000000000L;
                                        good_mask |= 0x2000004000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1004018000000L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100401c000000L;
                                        good_mask |= 0x80200e0000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x401c000000L;
                                        good_mask |= 0x30000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0xc000000L;
                                        good_mask |= 0x1000000010000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4018000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0xc00000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1006000000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x1007000000000L;
                                        good_mask |= 0x2008038000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x1007000000000L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x3000000000L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1006000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x1c00000000000L;
                                        good_mask |= 0x200e000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x1c00000000000L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case -1:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3c0L;
                                        good_mask |= 0x60000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x380L;
                                        good_mask |= 0x1c0400L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x300L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c0L;
                                        good_mask |= 0x30000L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x180L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xf0240L;
                                        good_mask |= 0x18000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xe0200L;
                                        good_mask |= 0x70100400L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc0200L;
                                        good_mask |= 0x440L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x200L;
                                        good_mask |= 0x30040L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x60000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0xc0200L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040L;
                                        good_mask |= 0x200L;
                                        break;
                                    default:
                                        bad_mask |= 0x70040L;
                                        good_mask |= 0xc000000L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x60180L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3c090000L;
                                        good_mask |= 0x6000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x38080200L;
                                        good_mask |= 0x1c040100040L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080200L;
                                        good_mask |= 0x110440L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200L;
                                        good_mask |= 0xc010400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x240L;
                                        good_mask |= 0x18000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x30080000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc010040L;
                                        good_mask |= 0x80200L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c010040L;
                                        good_mask |= 0x3000000200L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x18060000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xf024000000L;
                                        good_mask |= 0x1800000000180L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xe020080000L;
                                        good_mask |= 0x70100400100c0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc020080300L;
                                        good_mask |= 0x44110000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x20080380L;
                                        good_mask |= 0x3004100400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x903c0L;
                                        good_mask |= 0x6000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40101c0L;
                                        good_mask |= 0xc020000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040100c0L;
                                        good_mask |= 0x20080000L;
                                        break;
                                    default:
                                        bad_mask |= 0x7004010000L;
                                        good_mask |= 0xc00000080300L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x6018000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3c09000000000L;
                                        good_mask |= 0x60000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x3808020000000L;
                                        good_mask |= 0x4010004030000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080200c0000L;
                                        good_mask |= 0x11044000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200e0000L;
                                        good_mask |= 0xc01040100700L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x240f0000L;
                                        good_mask |= 0x1800000000180L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1004070000L;
                                        good_mask |= 0x30080000000c0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc01004030000L;
                                        good_mask |= 0x8020000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c01004000000L;
                                        good_mask |= 0x200c0000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x1806000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x2400000000000L;
                                        good_mask |= 0x18000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x2008000000000L;
                                        good_mask |= 0x400100c000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x2008030000000L;
                                        good_mask |= 0x4411000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x2008038000000L;
                                        good_mask |= 0x4100401c0000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x903c000000L;
                                        good_mask |= 0x60000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40101c000000L;
                                        good_mask |= 0x2000000030000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x40100c000000L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x8030000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x1800000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x2000000000000L;
                                        good_mask |= 0x403000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x200c000000000L;
                                        good_mask |= 0x4400000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x200e000000000L;
                                        good_mask |= 0x4010070000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x240f000000000L;
                                        good_mask |= 0x18000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x407000000000L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x403000000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x200c000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x3000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x3800000000000L;
                                        good_mask |= 0x401c000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x3c00000000000L;
                                        good_mask |= 0x6000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1c00000000000L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 0:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x780L;
                                        good_mask |= 0xc0000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x700L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x180L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x380L;
                                        good_mask |= 0x70040L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x300L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1e0480L;
                                        good_mask |= 0x30000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c0400L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x180400L;
                                        good_mask |= 0x80L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x60080L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x80L;
                                        good_mask |= 0x180400L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x60080L;
                                        good_mask |= 0x440L;
                                        break;
                                    default:
                                        bad_mask |= 0xe0080L;
                                        good_mask |= 0x1c010040L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0xc0300L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x78120000L;
                                        good_mask |= 0xc000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x70100400L;
                                        good_mask |= 0x18000000080L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x60100400L;
                                        good_mask |= 0x20080L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x18020000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x480L;
                                        good_mask |= 0x30000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x20080L;
                                        good_mask |= 0x60100040L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x18020080L;
                                        good_mask |= 0x110440L;
                                        break;
                                    default:
                                        bad_mask |= 0x38020080L;
                                        good_mask |= 0x7004010400L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x300c0000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1e048000000L;
                                        good_mask |= 0x3000000000300L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c040100000L;
                                        good_mask |= 0x6000000020180L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x18040100600L;
                                        good_mask |= 0x8020000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40100700L;
                                        good_mask |= 0x6008000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x120780L;
                                        good_mask |= 0xc000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x8020380L;
                                        good_mask |= 0x18040010040L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x6008020180L;
                                        good_mask |= 0x44110000L;
                                        break;
                                    default:
                                        bad_mask |= 0xe008020000L;
                                        good_mask |= 0x1c01004100600L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0xc030000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x7812000000000L;
                                        good_mask |= 0xc0000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x7010040000000L;
                                        good_mask |= 0x8060000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x6010040180000L;
                                        good_mask |= 0x2008000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100401c0000L;
                                        good_mask |= 0x1802000000600L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x481e0000L;
                                        good_mask |= 0x3000000000300L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x20080e0000L;
                                        good_mask |= 0x60100040101c0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1802008060000L;
                                        good_mask |= 0x11044000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x3802008000000L;
                                        good_mask |= 0x401040180000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x300c000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4800000000000L;
                                        good_mask |= 0x30000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x2018000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4010060000000L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4010070000000L;
                                        good_mask |= 0x800000180000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x12078000000L;
                                        good_mask |= 0xc0000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x802038000000L;
                                        good_mask |= 0x4001004070000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x802018000000L;
                                        good_mask |= 0x4411000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x802000000000L;
                                        good_mask |= 0x410060000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x3000000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x806000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4018000000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x401c000000000L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x481e000000000L;
                                        good_mask |= 0x30000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x80e000000000L;
                                        good_mask |= 0x40101c000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x806000000000L;
                                        good_mask |= 0x4400000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x800000000000L;
                                        good_mask |= 0x4018000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x7000000000000L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x7800000000000L;
                                        good_mask |= 0xc000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x3800000000000L;
                                        good_mask |= 0x407000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 1:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x700L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x300L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x700L;
                                        good_mask |= 0xe0080L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x600L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c0100L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x180000L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x100000L;
                                        good_mask |= 0x100L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0100L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc0100L;
                                        good_mask |= 0x80L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c0100L;
                                        good_mask |= 0x38020080L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x180600L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x70040000L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x60000000L;
                                        good_mask |= 0x10000000100L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x40100L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x30040000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40100L;
                                        good_mask |= 0x40000080L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040100L;
                                        good_mask |= 0x20080L;
                                        break;
                                    default:
                                        bad_mask |= 0x70040100L;
                                        good_mask |= 0xe008020000L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x60180000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c010000000L;
                                        good_mask |= 0x6000000000600L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x18000000000L;
                                        good_mask |= 0x4000000040300L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x10000000400L;
                                        good_mask |= 0x10040000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0xc010000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x40700L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10040700L;
                                        good_mask |= 0x10000020080L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc010040300L;
                                        good_mask |= 0x8020000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c010040000L;
                                        good_mask |= 0x3802008000400L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x18060000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x7004000000000L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x100c0000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4000000100000L;
                                        good_mask |= 0x4010000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x180000L;
                                        good_mask |= 0x3004000000400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x101c0000L;
                                        good_mask |= 0x6000000000600L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40101c0000L;
                                        good_mask |= 0x4000008020380L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040100c0000L;
                                        good_mask |= 0x2008000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x7004010000000L;
                                        good_mask |= 0x802000100000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x6018000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4030000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x60000000L;
                                        good_mask |= 0x1000000100000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4070000000L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1004070000000L;
                                        good_mask |= 0x20080e0000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1004030000000L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1004000000000L;
                                        good_mask |= 0x800040000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x6000000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100c000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x10000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x18000000000L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x101c000000000L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x101c000000000L;
                                        good_mask |= 0x802038000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x100c000000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x7000000000000L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x7000000000000L;
                                        good_mask |= 0x80e000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x3000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 2:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x1c0100L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x400L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x180200L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x200L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180200L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x200L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x180200L;
                                        good_mask |= 0x100L;
                                        break;
                                    default:
                                        bad_mask |= 0x180200L;
                                        good_mask |= 0x70040100L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x100400L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x60080000L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x200L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x80200L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x60080000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x200L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x80200L;
                                        good_mask |= 0x100L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x60080200L;
                                        good_mask |= 0x40100L;
                                        break;
                                    default:
                                        bad_mask |= 0x60080200L;
                                        good_mask |= 0x1c010040000L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x40100000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x18020000000L;
                                        good_mask |= 0x4000000000400L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x10000000000L;
                                        good_mask |= 0x80600L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x20080000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x18020000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x80600L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x20080600L;
                                        good_mask |= 0x40100L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x18020080600L;
                                        good_mask |= 0x10040000L;
                                        break;
                                    default:
                                        bad_mask |= 0x18020080000L;
                                        good_mask |= 0x7004010000000L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x10040000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x6008000000000L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x20180000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x8020000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100000L;
                                        good_mask |= 0x6008000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x20180000L;
                                        good_mask |= 0x4000000000400L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x8020180000L;
                                        good_mask |= 0x10040700L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x6008020180000L;
                                        good_mask |= 0x4010000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x6008020000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x4010000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x2000000000000L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x8060000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x8060000000L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x2008060000000L;
                                        good_mask |= 0x40101c0000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x2008060000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x2008000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x4000000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2018000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x10000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x2018000000000L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x2018000000000L;
                                        good_mask |= 0x1004070000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x2018000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x2000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x101c000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 3:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x180200L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x200L;
                                        break;
                                    default:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x60080200L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x40100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100400L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x200L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x40100400L;
                                        good_mask |= 0x80200L;
                                        break;
                                    default:
                                        bad_mask |= 0x40100400L;
                                        good_mask |= 0x18020080000L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x10040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100400L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40100400L;
                                        good_mask |= 0x80200L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x10040100400L;
                                        good_mask |= 0x20080000L;
                                        break;
                                    default:
                                        bad_mask |= 0x10040100000L;
                                        good_mask |= 0x6008020000000L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x40100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10040100000L;
                                        good_mask |= 0x20080600L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4010040100000L;
                                        good_mask |= 0x8020000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x4010040000000L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x10040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4010040000000L;
                                        good_mask |= 0x8020180000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4010040000000L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x2008060000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x2018000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                        }
                        break;
                }
            }
        } else {
            for (int i = n_cats; --i >= 0;) {
                var cm_info = cm_infos[i];
                var c_loc = cm_info.loc;
                switch (c_loc.x - x) { 
                    case -4:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4010040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4010040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1004010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1004010040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4010040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x401004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x401004010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x1004010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4010000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x401004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x401004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x1004000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case -3:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x40L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x30080L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x30080L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x30080L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x80L;
                                        break;
                                    default:
                                        bad_mask |= 0x10000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x10040L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xc020000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xc020080L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc020080L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x20080L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x80L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc020000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x20080L;
                                        break;
                                    default:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x80L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x4010000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3008000000L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x3008020000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080200c0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200c0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x200c0L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x3008000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x8020000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1000000000L;
                                        good_mask |= 0x200c0L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x1004000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xc02000000000L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xc02008000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc02008030000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x2008030000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x8030000L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10000L;
                                        good_mask |= 0xc02000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2008000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x8030000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x401000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x800000000000L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x802000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x80200c000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200c000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x200c000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x200c000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x400000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x803000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x803000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x803000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x803000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case -2:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x180L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0xc0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x70100L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x70100L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x60100L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x30000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x60100L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x10000L;
                                        good_mask |= 0x100L;
                                        break;
                                    default:
                                        bad_mask |= 0x30000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x300c0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c040000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c040100L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x18040100L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40100L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x18040000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x40100L;
                                        break;
                                    default:
                                        bad_mask |= 0xc000000L;
                                        good_mask |= 0x100L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0xc030000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x7010000000L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x7010040000L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x6010040180L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100401c0L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x401c0L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x6010000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1000000040L;
                                        good_mask |= 0x10040000L;
                                        break;
                                    default:
                                        bad_mask |= 0x3000000000L;
                                        good_mask |= 0x40180L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x300c000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c04000000000L;
                                        good_mask |= 0x30000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c04010000000L;
                                        good_mask |= 0x10000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1804010060000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4010070000L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x10070000L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x30000L;
                                        good_mask |= 0x1804000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x400000010000L;
                                        good_mask |= 0x4010000000L;
                                        break;
                                    default:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x10060000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0xc03000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0xc000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1004000000000L;
                                        good_mask |= 0x4000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1004018000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100401c000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x401c000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0xc000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4018000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0xc00000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0x1000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1006000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x1007000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x1007000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x3000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1006000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x1800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x1c00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x1c00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case -1:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3c0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x380L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x300L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc0L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x180L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xf0240L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xe0200L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc0200L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x200L;
                                        good_mask |= 0x30040L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x60000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40L;
                                        good_mask |= 0xc0200L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040L;
                                        good_mask |= 0x200L;
                                        break;
                                    default:
                                        bad_mask |= 0x70040L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x60180L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3c090000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x38080200L;
                                        good_mask |= 0x40L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080200L;
                                        good_mask |= 0x10040L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200L;
                                        good_mask |= 0xc010000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x240L;
                                        good_mask |= 0x18000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10040L;
                                        good_mask |= 0x30080000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc010040L;
                                        good_mask |= 0x80200L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c010040L;
                                        good_mask |= 0x200L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x18060000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0xf024000000L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0xe020080000L;
                                        good_mask |= 0x100c0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0xc020080300L;
                                        good_mask |= 0x4010000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x20080380L;
                                        good_mask |= 0x3004000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x903c0L;
                                        good_mask |= 0x6000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40101c0L;
                                        good_mask |= 0xc020000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040100c0L;
                                        good_mask |= 0x20080000L;
                                        break;
                                    default:
                                        bad_mask |= 0x7004010000L;
                                        good_mask |= 0x80300L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x6018000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x3c09000000000L;
                                        good_mask |= 0x60000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x3808020000000L;
                                        good_mask |= 0x4030000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x30080200c0000L;
                                        good_mask |= 0x1004000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x80200e0000L;
                                        good_mask |= 0xc01000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x240f0000L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1004070000L;
                                        good_mask |= 0x3008000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc01004030000L;
                                        good_mask |= 0x8020000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c01004000000L;
                                        good_mask |= 0x200c0000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x1806000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x2400000000000L;
                                        good_mask |= 0x18000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x2008000000000L;
                                        good_mask |= 0x100c000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x2008030000000L;
                                        good_mask |= 0x401000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x2008038000000L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x903c000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40101c000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x40100c000000L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x401000000000L;
                                        good_mask |= 0x8030000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x1800000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x2000000000000L;
                                        good_mask |= 0x403000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x200c000000000L;
                                        good_mask |= 0x400000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x200e000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x240f000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x407000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x403000000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x400000000000L;
                                        good_mask |= 0x200c000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc00000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x3000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x3800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x3c00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1c00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc00000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 0:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x780L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x700L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x180L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x380L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x300L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1e0480L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c0400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x180400L;
                                        good_mask |= 0x80L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x60080L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x80L;
                                        good_mask |= 0x180400L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x60080L;
                                        good_mask |= 0x400L;
                                        break;
                                    default:
                                        bad_mask |= 0xe0080L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0xc0300L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x78120000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x70100400L;
                                        good_mask |= 0x80L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x60100400L;
                                        good_mask |= 0x20080L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x18020000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x480L;
                                        good_mask |= 0x30000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x20080L;
                                        good_mask |= 0x60100000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x18020080L;
                                        good_mask |= 0x100400L;
                                        break;
                                    default:
                                        bad_mask |= 0x38020080L;
                                        good_mask |= 0x400L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x300c0000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1e048000000L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x1c040100000L;
                                        good_mask |= 0x20180L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x18040100600L;
                                        good_mask |= 0x8020000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40100700L;
                                        good_mask |= 0x6008000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x120780L;
                                        good_mask |= 0xc000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x8020380L;
                                        good_mask |= 0x18040000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x6008020180L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    default:
                                        bad_mask |= 0xe008020000L;
                                        good_mask |= 0x100600L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0xc030000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x7812000000000L;
                                        good_mask |= 0xc0000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x7010040000000L;
                                        good_mask |= 0x8060000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x6010040180000L;
                                        good_mask |= 0x2008000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100401c0000L;
                                        good_mask |= 0x1802000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x481e0000L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x20080e0000L;
                                        good_mask |= 0x6010000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1802008060000L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x3802008000000L;
                                        good_mask |= 0x40180000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x300c000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4800000000000L;
                                        good_mask |= 0x30000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x2018000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4010060000000L;
                                        good_mask |= 0x802000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4010070000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x12078000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x802038000000L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x802018000000L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x802000000000L;
                                        good_mask |= 0x10060000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x3000000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x806000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4018000000000L;
                                        good_mask |= 0x800000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x401c000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x481e000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x80e000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x806000000000L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    default:
                                        bad_mask |= 0x800000000000L;
                                        good_mask |= 0x4018000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x1800000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x7000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x7800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x3800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1800000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 1:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x700L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x300L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x300L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x700L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x600L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c0100L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x180000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x100000L;
                                        good_mask |= 0x100L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0xc0100L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc0100L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c0100L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x180600L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x70040000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x60000000L;
                                        good_mask |= 0x100L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x40100L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x30040000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x100L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40100L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040100L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x70040100L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x60180000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1c010000000L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x18000000000L;
                                        good_mask |= 0x40300L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x10000000400L;
                                        good_mask |= 0x10040000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0xc010000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x40700L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10040700L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0xc010040300L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x1c010040000L;
                                        good_mask |= 0x400L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x18060000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x7004000000000L;
                                        good_mask |= 0x180000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x100c0000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4000000100000L;
                                        good_mask |= 0x4010000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x180000L;
                                        good_mask |= 0x3004000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x101c0000L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40101c0000L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x30040100c0000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x7004010000000L;
                                        good_mask |= 0x100000L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x6018000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0x60000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4030000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x1004000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x60000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4070000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x1004070000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x1004030000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x1004000000000L;
                                        good_mask |= 0x40000000L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x6000000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x18000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100c000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x10000000000L;
                                        good_mask |= 0x1000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x18000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x101c000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x101c000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x100c000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x1000000000000L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x3000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x7000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x7000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x3000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 2:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x600L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x600L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x400L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x180200L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x200L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x180200L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x200L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x180200L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x180200L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x100400L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x60080000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x200L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x80200L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x60080000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x200L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x80200L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x60080200L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x60080200L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x40100000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x18020000000L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x10000000000L;
                                        good_mask |= 0x80600L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x20080000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x18020000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x80600L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x20080600L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x18020080600L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x18020080000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x10040000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x6008000000000L;
                                        good_mask |= 0x100000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x20180000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x8020000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x100000L;
                                        good_mask |= 0x6008000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x20180000L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x8020180000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x6008020180000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x6008020000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x4010000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x2000000000000L;
                                        good_mask |= 0x40000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x8060000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2008000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x40000000L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x8060000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x2008060000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x2008060000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x2008000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x4000000000000L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2018000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x2000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x10000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x2018000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x2018000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x2018000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x2000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x6000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x6000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                        }
                        break;
                    case 3:
                        switch (c_loc.y - y) { 
                            case -4:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100400L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x40100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x400L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100400L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x40100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x40100400L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case -1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x10040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x100400L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x40100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x10040100400L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x10040100000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 0:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x40100000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x40100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x10040100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4010040100000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x4010040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 1:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x10040000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x10040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4010040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4010040000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 2:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4010000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4010000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                            case 3:
                                has_cat |= 0x0L;
                                switch (cm_info.dir) { 
                                    case Direction.NORTH:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.NORTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x4000000000000L;
                                        break;
                                    case Direction.EAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHEAST:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTH:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.SOUTHWEST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    case Direction.WEST:
                                        bad_mask |= 0x4000000000000L;
                                        good_mask |= 0x0L;
                                        break;
                                    default:
                                        bad_mask |= 0x0L;
                                        good_mask |= 0x0L;
                                        break;
                                }
                                break;
                        }
                        break;
                }
            }
        }
        
        var next0 = my_loc.add(Direction.NORTH);
        boolean safe0, good0;
        if (rc.canMove(Direction.NORTH) && (bad_mask & 0x4000000000L) == 0) {
            safe0 = true;
            good0 = (good_mask & 0x4000000000L) > 0;
        } else {
            safe0 = false;
            good0 = false;
        }
        var next1 = my_loc.add(Direction.NORTHEAST);
        boolean safe1, good1;
        if (rc.canMove(Direction.NORTHEAST) && (bad_mask & 0x8000000000L) == 0) {
            safe1 = true;
            good1 = (good_mask & 0x8000000000L) > 0;
        } else {
            safe1 = false;
            good1 = false;
        }
        var next2 = my_loc.add(Direction.EAST);
        boolean safe2, good2;
        if (rc.canMove(Direction.EAST) && (bad_mask & 0x20000000L) == 0) {
            safe2 = true;
            good2 = (good_mask & 0x20000000L) > 0;
        } else {
            safe2 = false;
            good2 = false;
        }
        var next3 = my_loc.add(Direction.SOUTHEAST);
        boolean safe3, good3;
        if (rc.canMove(Direction.SOUTHEAST) && (bad_mask & 0x80000L) == 0) {
            safe3 = true;
            good3 = (good_mask & 0x80000L) > 0;
        } else {
            safe3 = false;
            good3 = false;
        }
        var next4 = my_loc.add(Direction.SOUTH);
        boolean safe4, good4;
        if (rc.canMove(Direction.SOUTH) && (bad_mask & 0x40000L) == 0) {
            safe4 = true;
            good4 = (good_mask & 0x40000L) > 0;
        } else {
            safe4 = false;
            good4 = false;
        }
        var next5 = my_loc.add(Direction.SOUTHWEST);
        boolean safe5, good5;
        if (rc.canMove(Direction.SOUTHWEST) && (bad_mask & 0x20000L) == 0) {
            safe5 = true;
            good5 = (good_mask & 0x20000L) > 0;
        } else {
            safe5 = false;
            good5 = false;
        }
        var next6 = my_loc.add(Direction.WEST);
        boolean safe6, good6;
        if (rc.canMove(Direction.WEST) && (bad_mask & 0x8000000L) == 0) {
            safe6 = true;
            good6 = (good_mask & 0x8000000L) > 0;
        } else {
            safe6 = false;
            good6 = false;
        }
        var next7 = my_loc.add(Direction.NORTHWEST);
        boolean safe7, good7;
        if (rc.canMove(Direction.NORTHWEST) && (bad_mask & 0x2000000000L) == 0) {
            safe7 = true;
            good7 = (good_mask & 0x2000000000L) > 0;
        } else {
            safe7 = false;
            good7 = false;
        };
        boolean safe8, good8;
        if ((bad_mask & 0x10000000L) == 0) {
            safe8 = true;
            good8 = (good_mask & 0x10000000L) > 0;
        } else {
            safe8 = false;
            good8 = false;
        }

        if (rc.isActionReady() && rc.isCooperation()) try_trap: {
            MapLocation next;
            next = my_loc.add(Direction.NORTH);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.NORTHEAST);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.EAST);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.SOUTHEAST);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.SOUTH);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.SOUTHWEST);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.WEST);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }
            next = my_loc.add(Direction.NORTHWEST);
            if (rc.canPlaceCatTrap(next)) {
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    // Bruh
                    if (c_loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        rc.placeCatTrap(next);

                        if (good8) {
                            var opt = directionToCat(my_loc, c_loc);
                            if (opt != my_dir && rc.canTurn()) {
                                rc.turn(opt);
                            }
                        }
                        break try_trap;
                    }
                }
            }

            if (rc.isMovementReady()) {
                if (!good8) move_then_trap: {
                    if (rc.isTurningReady()) { 
                        if (good0) {
                            next = my_loc.add(Direction.NORTH);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal()) {
                                        default:
                                            Movement.raw_move(Direction.NORTH);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.NORTH) {
                                                rc.turn(Direction.NORTH);
                                            }
                                            Movement.raw_move(Direction.NORTH);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good1) {
                            next = my_loc.add(Direction.NORTHEAST);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 1) {
                                        default:
                                            Movement.raw_move(Direction.NORTHEAST);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.NORTHEAST) {
                                                rc.turn(Direction.NORTHEAST);
                                            }
                                            Movement.raw_move(Direction.NORTHEAST);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good2) {
                            next = my_loc.add(Direction.EAST);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 2) {
                                        default:
                                            Movement.raw_move(Direction.EAST);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.EAST) {
                                                rc.turn(Direction.EAST);
                                            }
                                            Movement.raw_move(Direction.EAST);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good3) {
                            next = my_loc.add(Direction.SOUTHEAST);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 3) {
                                        default:
                                            Movement.raw_move(Direction.SOUTHEAST);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.SOUTHEAST) {
                                                rc.turn(Direction.SOUTHEAST);
                                            }
                                            Movement.raw_move(Direction.SOUTHEAST);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good4) {
                            next = my_loc.add(Direction.SOUTH);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 4) {
                                        default:
                                            Movement.raw_move(Direction.SOUTH);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.SOUTH) {
                                                rc.turn(Direction.SOUTH);
                                            }
                                            Movement.raw_move(Direction.SOUTH);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good5) {
                            next = my_loc.add(Direction.SOUTHWEST);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 5) {
                                        default:
                                            Movement.raw_move(Direction.SOUTHWEST);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.SOUTHWEST) {
                                                rc.turn(Direction.SOUTHWEST);
                                            }
                                            Movement.raw_move(Direction.SOUTHWEST);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good6) {
                            next = my_loc.add(Direction.WEST);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 6) {
                                        default:
                                            Movement.raw_move(Direction.WEST);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.WEST) {
                                                rc.turn(Direction.WEST);
                                            }
                                            Movement.raw_move(Direction.WEST);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                        if (good7) {
                            next = my_loc.add(Direction.NORTHWEST);
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                var c_loc = cm_info.loc;
                                var dir = directionToCat(next, c_loc);
                                var t_loc = next.add(dir);
                                if (c_loc.isWithinDistanceSquared(t_loc, 5, cm_info.dir, 89, true)) {
                                    switch (dir.ordinal() - 7) {
                                        default:
                                            Movement.raw_move(Direction.NORTHWEST);
                                            if (my_dir != dir) {
                                                rc.turn(dir);
                                            }
                                            break;
                                        case -1:
                                        case 7:
                                        case 0:
                                        case 1:
                                        case -7:
                                            if (my_dir != Direction.NORTHWEST) {
                                                rc.turn(Direction.NORTHWEST);
                                            }
                                            Movement.raw_move(Direction.NORTHWEST);
                                    }

                                    my_loc = next;
                                    if (rc.canPlaceCatTrap(t_loc)) {
                                        rc.placeCatTrap(t_loc);
                                    }
                                    break move_then_trap;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (rc.isActionReady()) try_attack: {
            // If we can bite, do so
            var next = my_loc.add(my_dir);
            if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                rc.attack(next);
                break try_attack;
            }

            next = my_loc.add(my_dir.rotateLeft());
            if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                rc.attack(next);
                break try_attack;
            }

            next = my_loc.add(my_dir.rotateRight());
            if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                rc.attack(next);
                break try_attack;
            }

            CatMicroInfo best = null;
            float closest = 10000;
            for (int i = n_cats; --i >= 0;) {
                var cm_info = cm_infos[i];
                var c_loc = cm_info.loc;
                float dist = c_loc.bottomLeftDistanceSquaredTo(my_loc);
                if (dist < closest) {
                    best = cm_info;
                    closest = dist;
                }
            }

            if (closest > 4.5 && rc.isCooperation()) {
                if (rc.isMovementReady()) move_towards: {
                    if (rc.isTurningReady()) {
                        // Try moving behind a cat
                        if (safe0) {
                            if ((has_cat & 0x3800000000000L) > 0) {
                                if (my_dir != Direction.NORTH) {
                                    my_dir = Direction.NORTH;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.NORTH);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe1) {
                            if ((has_cat & 0x6010000000000L) > 0) {
                                if (my_dir != Direction.NORTHEAST) {
                                    my_dir = Direction.NORTHEAST;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.NORTHEAST);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe2) {
                            if ((has_cat & 0x10040100000L) > 0) {
                                if (my_dir != Direction.EAST) {
                                    my_dir = Direction.EAST;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.EAST);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe3) {
                            if ((has_cat & 0x100600L) > 0) {
                                if (my_dir != Direction.SOUTHEAST) {
                                    my_dir = Direction.SOUTHEAST;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.SOUTHEAST);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe4) {
                            if ((has_cat & 0x380L) > 0) {
                                if (my_dir != Direction.SOUTH) {
                                    my_dir = Direction.SOUTH;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.SOUTH);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe5) {
                            if ((has_cat & 0x100c0L) > 0) {
                                if (my_dir != Direction.SOUTHWEST) {
                                    my_dir = Direction.SOUTHWEST;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.SOUTHWEST);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe6) {
                            if ((has_cat & 0x1004010000L) > 0) {
                                if (my_dir != Direction.WEST) {
                                    my_dir = Direction.WEST;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.WEST);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe7) {
                            if ((has_cat & 0xc01000000000L) > 0) {
                                if (my_dir != Direction.NORTHWEST) {
                                    my_dir = Direction.NORTHWEST;
                                    rc.turn(my_dir);
                                }

                                Movement.raw_move(Direction.NORTHWEST);
                                my_loc = my_loc.add(my_dir);

                                next = my_loc.add(my_dir);
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                next = my_loc.add(my_dir.rotateLeft());
                                if (rc.canAttack(next) && rc.senseRobotAtLocation(next).getType() == UnitType.CAT) {
                                    rc.attack(next);
                                    return true;
                                }

                                rc.attack(my_loc.add(my_dir.rotateRight()));
                                return true;
                            }
                        }
                        if (safe0) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next0, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.NORTH);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe1) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next1, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.NORTHEAST);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe2) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next2, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.EAST);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe3) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next3, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.SOUTHEAST);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe4) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next4, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.SOUTH);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe5) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next5, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.SOUTHWEST);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe6) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next6, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.WEST);
                                    break move_towards;
                                }
                            }
                        }
                        if (safe7) {
                            for (int j = n_cats; --j >= 0;) {
                                var cm_info = cm_infos[j];
                                if (cm_info.loc.isWithinDistanceSquared(next7, 5, cm_info.dir.opposite(), 90, true)) {
                                    Movement.raw_move(Direction.NORTHWEST);
                                    break move_towards;
                                }
                            }
                        }
                    } else {
                        // TODO
                    }
                }

                best = null;
                closest = 10000;
                for (int i = n_cats; --i >= 0;) {
                    var cm_info = cm_infos[i];
                    var c_loc = cm_info.loc;
                    float dist = c_loc.bottomLeftDistanceSquaredTo(my_loc);
                    if (dist < closest) {
                        best = cm_info;
                        closest = dist;
                    }
                }
            }

            if (closest <= 4.5 && rc.isTurningReady()) {
                // Turn towards closest cat?
                my_dir = directionToCat(my_loc, best.loc);
                rc.turn(my_dir);
                rc.attack(my_loc.add(my_dir));
                if (!rc.isMovementReady() || safe8) {
                    return true;
                }
            }
        }

        if (safe8) {
            if (rc.isCooperation()) {
                // If this is a good spot, stay here
                if (!good8 && rc.isMovementReady()) move_better: {
                    switch (my_dir.ordinal()) { 
                        case 0:
                            if (good0) {
                                Movement.raw_move(Direction.NORTH);
                                good8 = true;
                            }
                            break move_better;
                        case 1:
                            if (good1) {
                                Movement.raw_move(Direction.NORTHEAST);
                                good8 = true;
                            }
                            break move_better;
                        case 2:
                            if (good2) {
                                Movement.raw_move(Direction.EAST);
                                good8 = true;
                            }
                            break move_better;
                        case 3:
                            if (good3) {
                                Movement.raw_move(Direction.SOUTHEAST);
                                good8 = true;
                            }
                            break move_better;
                        case 4:
                            if (good4) {
                                Movement.raw_move(Direction.SOUTH);
                                good8 = true;
                            }
                            break move_better;
                        case 5:
                            if (good5) {
                                Movement.raw_move(Direction.SOUTHWEST);
                                good8 = true;
                            }
                            break move_better;
                        case 6:
                            if (good6) {
                                Movement.raw_move(Direction.WEST);
                                good8 = true;
                            }
                            break move_better;
                        case 7:
                            if (good7) {
                                Movement.raw_move(Direction.NORTHWEST);
                                good8 = true;
                            }
                            break move_better;
                    }
                    if (good0) {
                        Movement.raw_move(Direction.NORTH);
                        good8 = true;
                    } else if (good1) {
                        Movement.raw_move(Direction.NORTHEAST);
                        good8 = true;
                    } else if (good2) {
                        Movement.raw_move(Direction.EAST);
                        good8 = true;
                    } else if (good3) {
                        Movement.raw_move(Direction.SOUTHEAST);
                        good8 = true;
                    } else if (good4) {
                        Movement.raw_move(Direction.SOUTH);
                        good8 = true;
                    } else if (good5) {
                        Movement.raw_move(Direction.SOUTHWEST);
                        good8 = true;
                    } else if (good6) {
                        Movement.raw_move(Direction.WEST);
                        good8 = true;
                    } else if (good7) {
                        Movement.raw_move(Direction.NORTHWEST);
                        good8 = true;
                    }
                }

                if (rc.canTurn()) {
                    // Turn to closest
                    MapLocation best = null;
                    float closest = 10000;
                    for (int i = n_cats; --i >= 0;) {
                        var cm_info = cm_infos[i];
                        var c_loc = cm_info.loc;
                        float dist = c_loc.bottomLeftDistanceSquaredTo(my_loc);
                        if (dist < closest) {
                            best = c_loc;
                            closest = dist;
                        }
                    }

                    rc.turn(directionToCat(my_loc, best));
                }

                if (good8) {
                    return true;
                }
            }

            // Block if any direction is unsafe
            if (rc.canMove(Direction.NORTH) && !safe0) return true;
            if (rc.canMove(Direction.NORTHEAST) && !safe1) return true;
            if (rc.canMove(Direction.EAST) && !safe2) return true;
            if (rc.canMove(Direction.SOUTHEAST) && !safe3) return true;
            if (rc.canMove(Direction.SOUTH) && !safe4) return true;
            if (rc.canMove(Direction.SOUTHWEST) && !safe5) return true;
            if (rc.canMove(Direction.WEST) && !safe6) return true;
            if (rc.canMove(Direction.NORTHWEST) && !safe7) return true;

            return false;
        } else if (rc.isMovementReady()) { 
            if (safe0) {
                Movement.raw_move(Direction.NORTH);
                return true;
            }
            if (safe1) {
                Movement.raw_move(Direction.NORTHEAST);
                return true;
            }
            if (safe2) {
                Movement.raw_move(Direction.EAST);
                return true;
            }
            if (safe3) {
                Movement.raw_move(Direction.SOUTHEAST);
                return true;
            }
            if (safe4) {
                Movement.raw_move(Direction.SOUTH);
                return true;
            }
            if (safe5) {
                Movement.raw_move(Direction.SOUTHWEST);
                return true;
            }
            if (safe6) {
                Movement.raw_move(Direction.WEST);
                return true;
            }
            if (safe7) {
                Movement.raw_move(Direction.NORTHWEST);
                return true;
            }
            if (rc.canMove(Direction.NORTH)) maybe_safe: {
                var next = my_loc.add(Direction.NORTH);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.NORTH);
            }
            if (rc.canMove(Direction.NORTHEAST)) maybe_safe: {
                var next = my_loc.add(Direction.NORTHEAST);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.NORTHEAST);
            }
            if (rc.canMove(Direction.EAST)) maybe_safe: {
                var next = my_loc.add(Direction.EAST);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.EAST);
            }
            if (rc.canMove(Direction.SOUTHEAST)) maybe_safe: {
                var next = my_loc.add(Direction.SOUTHEAST);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.SOUTHEAST);
            }
            if (rc.canMove(Direction.SOUTH)) maybe_safe: {
                var next = my_loc.add(Direction.SOUTH);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.SOUTH);
            }
            if (rc.canMove(Direction.SOUTHWEST)) maybe_safe: {
                var next = my_loc.add(Direction.SOUTHWEST);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.SOUTHWEST);
            }
            if (rc.canMove(Direction.WEST)) maybe_safe: {
                var next = my_loc.add(Direction.WEST);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.WEST);
            }
            if (rc.canMove(Direction.NORTHWEST)) maybe_safe: {
                var next = my_loc.add(Direction.NORTHWEST);
                for (int j = n_cats; --j >= 0;) {
                    var cm_info = cm_infos[j];
                    if (cm_info.loc.isWithinDistanceSquared(next, 5, cm_info.dir, 89, true)) {
                        break maybe_safe;
                    }
                }
                Movement.raw_move(Direction.NORTHWEST);
            }
        }

        return true;
    }
}