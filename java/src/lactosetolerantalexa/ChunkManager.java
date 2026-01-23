package lactosetolerantalexa;

public class ChunkManager {
    public static boolean[][] seen = new boolean[10][10];
    public static StringBuilder queue = new StringBuilder(), rem;
    public static long first = 0, second = 0;

    public static void update_from_array() throws Exception {
        var rc = Unit.rc;

        long first = 0, second = 0;
        first |= rc.readSharedArray(49);
        first <<= 10;
        first |= rc.readSharedArray(48);
        first <<= 10;
        first |= rc.readSharedArray(47);
        first <<= 10;
        first |= rc.readSharedArray(46);
        first <<= 10;
        first |= rc.readSharedArray(45);
        second |= rc.readSharedArray(54);
        second <<= 10;
        second |= rc.readSharedArray(53);
        second <<= 10;
        second |= rc.readSharedArray(52);
        second <<= 10;
        second |= rc.readSharedArray(51);
        second <<= 10;
        second |= rc.readSharedArray(50);

        ChunkManager.first = first;
        ChunkManager.second = second;
    }

    public static void update() throws Exception {
        var rc = Unit.rc;
        var my_loc = rc.getLocation();
        int chunk_x = my_loc.x / 6, chunk_y = my_loc.y / 6;
        int x = chunk_x * 6, y = chunk_y * 6;
        if (x + 4 < Unit.W && y + 4 < Unit.H) {
            if (switch (chunk_y) { 
                case 0 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x1L) == 0;
                    case 1 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x2L) == 0;
                    case 2 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x4L) == 0;
                    case 3 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x8L) == 0;
                    case 4 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x10L) == 0;
                    case 5 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x20L) == 0;
                    case 6 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x40L) == 0;
                    case 7 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x80L) == 0;
                    case 8 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x100L) == 0;
                    default -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (first & 0x200L) == 0;
                };
                case 1 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x400L) == 0;
                    case 1 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x800L) == 0;
                    case 2 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x1000L) == 0;
                    case 3 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x2000L) == 0;
                    case 4 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x4000L) == 0;
                    case 5 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x8000L) == 0;
                    case 6 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x10000L) == 0;
                    case 7 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x20000L) == 0;
                    case 8 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x40000L) == 0;
                    default -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (first & 0x80000L) == 0;
                };
                case 2 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x100000L) == 0;
                    case 1 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x200000L) == 0;
                    case 2 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x400000L) == 0;
                    case 3 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x800000L) == 0;
                    case 4 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x1000000L) == 0;
                    case 5 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x2000000L) == 0;
                    case 6 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x4000000L) == 0;
                    case 7 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x8000000L) == 0;
                    case 8 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x10000000L) == 0;
                    default -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (first & 0x20000000L) == 0;
                };
                case 3 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x40000000L) == 0;
                    case 1 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x80000000L) == 0;
                    case 2 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x100000000L) == 0;
                    case 3 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x200000000L) == 0;
                    case 4 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x400000000L) == 0;
                    case 5 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x800000000L) == 0;
                    case 6 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x1000000000L) == 0;
                    case 7 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x2000000000L) == 0;
                    case 8 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x4000000000L) == 0;
                    default -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (first & 0x8000000000L) == 0;
                };
                case 4 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x10000000000L) == 0;
                    case 1 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x20000000000L) == 0;
                    case 2 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x40000000000L) == 0;
                    case 3 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x80000000000L) == 0;
                    case 4 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x100000000000L) == 0;
                    case 5 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x200000000000L) == 0;
                    case 6 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x400000000000L) == 0;
                    case 7 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x800000000000L) == 0;
                    case 8 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x1000000000000L) == 0;
                    default -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (first & 0x2000000000000L) == 0;
                };
                case 5 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x1L) == 0;
                    case 1 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x2L) == 0;
                    case 2 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x4L) == 0;
                    case 3 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x8L) == 0;
                    case 4 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x10L) == 0;
                    case 5 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x20L) == 0;
                    case 6 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x40L) == 0;
                    case 7 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x80L) == 0;
                    case 8 -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x100L) == 0;
                    default -> (((TileManager._seen4 >>> x & TileManager._seen0 >>> (x + 4)) & 1) > 0 || ((TileManager._seen0 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0) && (second & 0x200L) == 0;
                };
                case 6 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x400L) == 0;
                    case 1 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x800L) == 0;
                    case 2 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x1000L) == 0;
                    case 3 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x2000L) == 0;
                    case 4 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x4000L) == 0;
                    case 5 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x8000L) == 0;
                    case 6 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x10000L) == 0;
                    case 7 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x20000L) == 0;
                    case 8 -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x40000L) == 0;
                    default -> (((TileManager._seen5 >>> x & TileManager._seen1 >>> (x + 4)) & 1) > 0 || ((TileManager._seen1 >>> x & TileManager._seen5 >>> (x + 4)) & 1) > 0) && (second & 0x80000L) == 0;
                };
                case 7 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x100000L) == 0;
                    case 1 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x200000L) == 0;
                    case 2 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x400000L) == 0;
                    case 3 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x800000L) == 0;
                    case 4 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x1000000L) == 0;
                    case 5 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x2000000L) == 0;
                    case 6 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x4000000L) == 0;
                    case 7 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x8000000L) == 0;
                    case 8 -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x10000000L) == 0;
                    default -> (((TileManager._seen6 >>> x & TileManager._seen2 >>> (x + 4)) & 1) > 0 || ((TileManager._seen2 >>> x & TileManager._seen6 >>> (x + 4)) & 1) > 0) && (second & 0x20000000L) == 0;
                };
                case 8 -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x40000000L) == 0;
                    case 1 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x80000000L) == 0;
                    case 2 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x100000000L) == 0;
                    case 3 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x200000000L) == 0;
                    case 4 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x400000000L) == 0;
                    case 5 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x800000000L) == 0;
                    case 6 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x1000000000L) == 0;
                    case 7 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x2000000000L) == 0;
                    case 8 -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x4000000000L) == 0;
                    default -> (((TileManager._seen7 >>> x & TileManager._seen3 >>> (x + 4)) & 1) > 0 || ((TileManager._seen3 >>> x & TileManager._seen7 >>> (x + 4)) & 1) > 0) && (second & 0x8000000000L) == 0;
                };
                default -> switch (chunk_x) { 
                    case 0 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x10000000000L) == 0;
                    case 1 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x20000000000L) == 0;
                    case 2 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x40000000000L) == 0;
                    case 3 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x80000000000L) == 0;
                    case 4 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x100000000000L) == 0;
                    case 5 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x200000000000L) == 0;
                    case 6 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x400000000000L) == 0;
                    case 7 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x800000000000L) == 0;
                    case 8 -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x1000000000000L) == 0;
                    default -> (((TileManager._seen8 >>> x & TileManager._seen4 >>> (x + 4)) & 1) > 0 || ((TileManager._seen4 >>> x & TileManager._seen8 >>> (x + 4)) & 1) > 0) && (second & 0x2000000000000L) == 0;
                };
            }) {
                char hash = (char) (chunk_y * 10 + chunk_x);
                if (queue.indexOf(String.valueOf(hash)) == -1) {
                    queue.append(hash);
                }
            }
        }
    }

    public static void squeak_queue() throws Exception {
        if (SqueakManager.can_squeak && Unit.rc.getLocation().isWithinDistanceSquared(Unit.closest_king, 16)) {
            var queue = ChunkManager.queue;
            int msg = 0, cnt = 0;
            loop: while (!queue.isEmpty()) {
                int hash = queue.charAt(0);
                queue.deleteCharAt(0);
                switch (hash) { 
                    case 0:
                        if ((first & 0x1L) > 0) break loop;
                        break;
                    case 1:
                        if ((first & 0x2L) > 0) break loop;
                        break;
                    case 2:
                        if ((first & 0x4L) > 0) break loop;
                        break;
                    case 3:
                        if ((first & 0x8L) > 0) break loop;
                        break;
                    case 4:
                        if ((first & 0x10L) > 0) break loop;
                        break;
                    case 5:
                        if ((first & 0x20L) > 0) break loop;
                        break;
                    case 6:
                        if ((first & 0x40L) > 0) break loop;
                        break;
                    case 7:
                        if ((first & 0x80L) > 0) break loop;
                        break;
                    case 8:
                        if ((first & 0x100L) > 0) break loop;
                        break;
                    case 9:
                        if ((first & 0x200L) > 0) break loop;
                        break;
                    case 10:
                        if ((first & 0x400L) > 0) break loop;
                        break;
                    case 11:
                        if ((first & 0x800L) > 0) break loop;
                        break;
                    case 12:
                        if ((first & 0x1000L) > 0) break loop;
                        break;
                    case 13:
                        if ((first & 0x2000L) > 0) break loop;
                        break;
                    case 14:
                        if ((first & 0x4000L) > 0) break loop;
                        break;
                    case 15:
                        if ((first & 0x8000L) > 0) break loop;
                        break;
                    case 16:
                        if ((first & 0x10000L) > 0) break loop;
                        break;
                    case 17:
                        if ((first & 0x20000L) > 0) break loop;
                        break;
                    case 18:
                        if ((first & 0x40000L) > 0) break loop;
                        break;
                    case 19:
                        if ((first & 0x80000L) > 0) break loop;
                        break;
                    case 20:
                        if ((first & 0x100000L) > 0) break loop;
                        break;
                    case 21:
                        if ((first & 0x200000L) > 0) break loop;
                        break;
                    case 22:
                        if ((first & 0x400000L) > 0) break loop;
                        break;
                    case 23:
                        if ((first & 0x800000L) > 0) break loop;
                        break;
                    case 24:
                        if ((first & 0x1000000L) > 0) break loop;
                        break;
                    case 25:
                        if ((first & 0x2000000L) > 0) break loop;
                        break;
                    case 26:
                        if ((first & 0x4000000L) > 0) break loop;
                        break;
                    case 27:
                        if ((first & 0x8000000L) > 0) break loop;
                        break;
                    case 28:
                        if ((first & 0x10000000L) > 0) break loop;
                        break;
                    case 29:
                        if ((first & 0x20000000L) > 0) break loop;
                        break;
                    case 30:
                        if ((first & 0x40000000L) > 0) break loop;
                        break;
                    case 31:
                        if ((first & 0x80000000L) > 0) break loop;
                        break;
                    case 32:
                        if ((first & 0x100000000L) > 0) break loop;
                        break;
                    case 33:
                        if ((first & 0x200000000L) > 0) break loop;
                        break;
                    case 34:
                        if ((first & 0x400000000L) > 0) break loop;
                        break;
                    case 35:
                        if ((first & 0x800000000L) > 0) break loop;
                        break;
                    case 36:
                        if ((first & 0x1000000000L) > 0) break loop;
                        break;
                    case 37:
                        if ((first & 0x2000000000L) > 0) break loop;
                        break;
                    case 38:
                        if ((first & 0x4000000000L) > 0) break loop;
                        break;
                    case 39:
                        if ((first & 0x8000000000L) > 0) break loop;
                        break;
                    case 40:
                        if ((first & 0x10000000000L) > 0) break loop;
                        break;
                    case 41:
                        if ((first & 0x20000000000L) > 0) break loop;
                        break;
                    case 42:
                        if ((first & 0x40000000000L) > 0) break loop;
                        break;
                    case 43:
                        if ((first & 0x80000000000L) > 0) break loop;
                        break;
                    case 44:
                        if ((first & 0x100000000000L) > 0) break loop;
                        break;
                    case 45:
                        if ((first & 0x200000000000L) > 0) break loop;
                        break;
                    case 46:
                        if ((first & 0x400000000000L) > 0) break loop;
                        break;
                    case 47:
                        if ((first & 0x800000000000L) > 0) break loop;
                        break;
                    case 48:
                        if ((first & 0x1000000000000L) > 0) break loop;
                        break;
                    case 49:
                        if ((first & 0x2000000000000L) > 0) break loop;
                        break;
                    case 50:
                        if ((second & 0x1L) > 0) break loop;
                        break;
                    case 51:
                        if ((second & 0x2L) > 0) break loop;
                        break;
                    case 52:
                        if ((second & 0x4L) > 0) break loop;
                        break;
                    case 53:
                        if ((second & 0x8L) > 0) break loop;
                        break;
                    case 54:
                        if ((second & 0x10L) > 0) break loop;
                        break;
                    case 55:
                        if ((second & 0x20L) > 0) break loop;
                        break;
                    case 56:
                        if ((second & 0x40L) > 0) break loop;
                        break;
                    case 57:
                        if ((second & 0x80L) > 0) break loop;
                        break;
                    case 58:
                        if ((second & 0x100L) > 0) break loop;
                        break;
                    case 59:
                        if ((second & 0x200L) > 0) break loop;
                        break;
                    case 60:
                        if ((second & 0x400L) > 0) break loop;
                        break;
                    case 61:
                        if ((second & 0x800L) > 0) break loop;
                        break;
                    case 62:
                        if ((second & 0x1000L) > 0) break loop;
                        break;
                    case 63:
                        if ((second & 0x2000L) > 0) break loop;
                        break;
                    case 64:
                        if ((second & 0x4000L) > 0) break loop;
                        break;
                    case 65:
                        if ((second & 0x8000L) > 0) break loop;
                        break;
                    case 66:
                        if ((second & 0x10000L) > 0) break loop;
                        break;
                    case 67:
                        if ((second & 0x20000L) > 0) break loop;
                        break;
                    case 68:
                        if ((second & 0x40000L) > 0) break loop;
                        break;
                    case 69:
                        if ((second & 0x80000L) > 0) break loop;
                        break;
                    case 70:
                        if ((second & 0x100000L) > 0) break loop;
                        break;
                    case 71:
                        if ((second & 0x200000L) > 0) break loop;
                        break;
                    case 72:
                        if ((second & 0x400000L) > 0) break loop;
                        break;
                    case 73:
                        if ((second & 0x800000L) > 0) break loop;
                        break;
                    case 74:
                        if ((second & 0x1000000L) > 0) break loop;
                        break;
                    case 75:
                        if ((second & 0x2000000L) > 0) break loop;
                        break;
                    case 76:
                        if ((second & 0x4000000L) > 0) break loop;
                        break;
                    case 77:
                        if ((second & 0x8000000L) > 0) break loop;
                        break;
                    case 78:
                        if ((second & 0x10000000L) > 0) break loop;
                        break;
                    case 79:
                        if ((second & 0x20000000L) > 0) break loop;
                        break;
                    case 80:
                        if ((second & 0x40000000L) > 0) break loop;
                        break;
                    case 81:
                        if ((second & 0x80000000L) > 0) break loop;
                        break;
                    case 82:
                        if ((second & 0x100000000L) > 0) break loop;
                        break;
                    case 83:
                        if ((second & 0x200000000L) > 0) break loop;
                        break;
                    case 84:
                        if ((second & 0x400000000L) > 0) break loop;
                        break;
                    case 85:
                        if ((second & 0x800000000L) > 0) break loop;
                        break;
                    case 86:
                        if ((second & 0x1000000000L) > 0) break loop;
                        break;
                    case 87:
                        if ((second & 0x2000000000L) > 0) break loop;
                        break;
                    case 88:
                        if ((second & 0x4000000000L) > 0) break loop;
                        break;
                    case 89:
                        if ((second & 0x8000000000L) > 0) break loop;
                        break;
                    case 90:
                        if ((second & 0x10000000000L) > 0) break loop;
                        break;
                    case 91:
                        if ((second & 0x20000000000L) > 0) break loop;
                        break;
                    case 92:
                        if ((second & 0x40000000000L) > 0) break loop;
                        break;
                    case 93:
                        if ((second & 0x80000000000L) > 0) break loop;
                        break;
                    case 94:
                        if ((second & 0x100000000000L) > 0) break loop;
                        break;
                    case 95:
                        if ((second & 0x200000000000L) > 0) break loop;
                        break;
                    case 96:
                        if ((second & 0x400000000000L) > 0) break loop;
                        break;
                    case 97:
                        if ((second & 0x800000000000L) > 0) break loop;
                        break;
                    case 98:
                        if ((second & 0x1000000000000L) > 0) break loop;
                        break;
                    default:
                        if ((second & 0x2000000000000L) > 0) break loop;
                        break;
                }
                ++hash;
                msg = msg << 7 | hash;
                ++cnt;
                if (cnt == 4) {
                    break;
                }
            }

            if (cnt > 0) {
                // Last two bits are 10 to signify it's a message about chunks
                SqueakManager.squeak(msg << 2 | 2);
            }
        }
    }
}