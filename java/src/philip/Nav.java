package philip;

import battlecode.common.*;

public interface Nav {
    void move(MapLocation target) throws GameActionException;
}
