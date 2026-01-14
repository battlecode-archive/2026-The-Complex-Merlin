package lactosetolerantalexa;

import battlecode.common.MapLocation;

public interface Nav {
    void reset();

    void move(MapLocation target) throws Exception;

    void move_ignore_dirt(MapLocation target) throws Exception;
}
