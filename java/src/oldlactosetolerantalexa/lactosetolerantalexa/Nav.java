package oldlactosetolerantalexa.lactosetolerantalexa;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public interface Nav {
    void reset();

    void move(MapLocation target) throws GameActionException;
}
