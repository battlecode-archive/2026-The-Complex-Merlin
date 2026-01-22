package lactosetolerantalexa;

public class TileManager {
    public static long[] seen = new long[60], dirt = new long[60], wall = new long[60];

    public static long[] get_vision() {
        var loc = Unit.rc.getLocation();
        int x = loc.x, y = loc.y;
        long[] seen = TileManager.seen, dirt = TileManager.dirt, wall = TileManager.wall;
        long seen0 = 0, seen1 = 0, dirt0 = 0, dirt1 = 0, wall0 = 0, wall1 = 0;
        long a9 = 0x1FF;
        if (x >= 4) {
            int shift = x - 4;
            switch (y) { 
                default:
                    seen0 |= (seen[y - 4] >>> shift & a9) << 4;
                    dirt0 |= (dirt[y - 4] >>> shift & a9) << 4;
                    wall0 |= (wall[y - 4] >>> shift & a9) << 4;
                case 3:
                    seen0 |= (seen[y - 3] >>> shift & a9) << 14;
                    dirt0 |= (dirt[y - 3] >>> shift & a9) << 14;
                    wall0 |= (wall[y - 3] >>> shift & a9) << 14;
                case 2:
                    seen0 |= (seen[y - 2] >>> shift & a9) << 24;
                    dirt0 |= (dirt[y - 2] >>> shift & a9) << 24;
                    wall0 |= (wall[y - 2] >>> shift & a9) << 24;
                case 1:
                    seen0 |= (seen[y - 1] >>> shift & a9) << 34;
                    dirt0 |= (dirt[y - 1] >>> shift & a9) << 34;
                    wall0 |= (wall[y - 1] >>> shift & a9) << 34;
                case 0:
                    seen0 |= (seen[y] >>> shift & a9) << 44;
                    dirt0 |= (dirt[y] >>> shift & a9) << 44;
                    wall0 |= (wall[y] >>> shift & a9) << 44;
            }
            switch (Unit.H - y) { 
                default:
                    seen1 |= (seen[y + 4] >>> shift & a9) << 20;
                    dirt1 |= (dirt[y + 4] >>> shift & a9) << 20;
                    wall1 |= (wall[y + 4] >>> shift & a9) << 20;
                case 4:
                    seen1 |= (seen[y + 3] >>> shift & a9) << 10;
                    dirt1 |= (dirt[y + 3] >>> shift & a9) << 10;
                    wall1 |= (wall[y + 3] >>> shift & a9) << 10;
                case 3:
                    seen1 |= (seen[y + 2] >>> shift & a9);
                    dirt1 |= (dirt[y + 2] >>> shift & a9);
                    wall1 |= (wall[y + 2] >>> shift & a9);
                case 2:
                    seen0 |= (seen[y + 1] >>> shift & a9) << 54;
                    dirt0 |= (dirt[y + 1] >>> shift & a9) << 54;
                    wall0 |= (wall[y + 1] >>> shift & a9) << 54;
                case 1:
            }
        } else {
            int shift = 4 - x;
            switch (y) { 
                default:
                    seen0 |= (seen[y - 4] << shift & a9) << 4;
                    dirt0 |= (dirt[y - 4] << shift & a9) << 4;
                    wall0 |= (wall[y - 4] << shift & a9) << 4;
                case 3:
                    seen0 |= (seen[y - 3] << shift & a9) << 14;
                    dirt0 |= (dirt[y - 3] << shift & a9) << 14;
                    wall0 |= (wall[y - 3] << shift & a9) << 14;
                case 2:
                    seen0 |= (seen[y - 2] << shift & a9) << 24;
                    dirt0 |= (dirt[y - 2] << shift & a9) << 24;
                    wall0 |= (wall[y - 2] << shift & a9) << 24;
                case 1:
                    seen0 |= (seen[y - 1] << shift & a9) << 34;
                    dirt0 |= (dirt[y - 1] << shift & a9) << 34;
                    wall0 |= (wall[y - 1] << shift & a9) << 34;
                case 0:
                    seen0 |= (seen[y] << shift & a9) << 44;
                    dirt0 |= (dirt[y] << shift & a9) << 44;
                    wall0 |= (wall[y] << shift & a9) << 44;
            }
            switch (Unit.H - y) { 
                default:
                    seen1 |= (seen[y + 4] << shift & a9) << 20;
                    dirt1 |= (dirt[y + 4] << shift & a9) << 20;
                    wall1 |= (wall[y + 4] << shift & a9) << 20;
                case 4:
                    seen1 |= (seen[y + 3] << shift & a9) << 10;
                    dirt1 |= (dirt[y + 3] << shift & a9) << 10;
                    wall1 |= (wall[y + 3] << shift & a9) << 10;
                case 3:
                    seen1 |= (seen[y + 2] << shift & a9);
                    dirt1 |= (dirt[y + 2] << shift & a9);
                    wall1 |= (wall[y + 2] << shift & a9);
                case 2:
                    seen0 |= (seen[y + 1] << shift & a9) << 54;
                    dirt0 |= (dirt[y + 1] << shift & a9) << 54;
                    wall0 |= (wall[y + 1] << shift & a9) << 54;
                case 1:
            }
        }

        return new long[]{seen0, seen1, dirt0, dirt1, wall0, wall1};
    }
}