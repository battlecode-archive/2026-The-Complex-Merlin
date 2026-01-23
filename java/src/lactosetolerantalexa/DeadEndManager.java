package lactosetolerantalexa;

public class DeadEndManager {
    public static void update() {
        var pass = Unit.pass;
        var loc = Unit.rc.getLocation();
        int x = loc.x, y = loc.y;
        int wall = 0;
        ++y;
        if (pass[y].charAt(x) == '3') wall |= 0x1;
        ++x;
        if (pass[y].charAt(x) == '3') wall |= 0x2;
        --y;
        if (pass[y].charAt(x) == '3') wall |= 0x4;
        --y;
        if (y < 0 || pass[y].charAt(x) == '3') wall |= 0x8;
        --x;
        if (y < 0 || pass[y].charAt(x) == '3') wall |= 0x10;
        --x;
        if (x < 0 || y < 0 || pass[y].charAt(x) == '3') wall |= 0x20;
        ++y;
        if (x < 0 || pass[y].charAt(x) == '3') wall |= 0x40;
        ++y;
        if (x < 0 || pass[y].charAt(x) == '3') wall |= 0x80;

        switch (wall) { 
            case 0xf0:
            case 0xe1:
            case 0xc3:
            case 0x87:
            case 0xf:
            case 0x1e:
            case 0x3c:
            case 0x78:
            case 0xf8:
            case 0xf1:
            case 0xe3:
            case 0xc7:
            case 0x8f:
            case 0x1f:
            case 0x3e:
            case 0x7c:
            case 0xfc:
            case 0xf9:
            case 0xf3:
            case 0xe7:
            case 0xcf:
            case 0x9f:
            case 0x3f:
            case 0x7e:
            case 0xfe:
            case 0xfd:
            case 0xfb:
            case 0xf7:
            case 0xef:
            case 0xdf:
            case 0xbf:
            case 0x7f:
                ++x;
                --y;
                pass[y].setCharAt(x, '3');
                Unit.debug("Dead");
        }
    }
}