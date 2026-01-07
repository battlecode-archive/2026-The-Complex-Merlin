package oldlactosetolerantalexa;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public interface Nav {
    void move(MapLocation target) throws GameActionException;
}
