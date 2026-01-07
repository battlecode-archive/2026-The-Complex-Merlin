package octopi;

import battlecode.common.*;
import java.util.Random;

public class King {
    private RobotController rc;
    private static final int KING_COUNT_INDEX = 0;  // sharedArray 中第一个位置是 King 数量
    private Random rand = new Random();
    private boolean almostDied = false;
    public King(RobotController rc) {
        this.rc = rc;
    }

    public void run() throws GameActionException {
        while (true) {
            try {
                turn();
            } catch (Exception e) {
                e.printStackTrace();
            }
            Clock.yield();
        }
    }

    void turn() throws GameActionException {
        int kingCount = rc.readSharedArray(KING_COUNT_INDEX);
        int health = rc.getHealth();
        if (!almostDied && health <= 75){
            almostDied = true;
            rc.writeSharedArray(KING_COUNT_INDEX,kingCount - 1);
            kingCount--;
        }
        if (kingCount < 2) {
            scanAndSpawnRat();
        } else {
            spawnRandomRat();
        }
    }
    void scanAndSpawnRat() throws GameActionException {
        MapLocation currentLocation = rc.getLocation();
        int mapWidth = rc.getMapWidth();
        int mapHeight = rc.getMapHeight();
        int distToTop = mapHeight - 1 - currentLocation.y;
        int distToBottom = currentLocation.y;
        int distToLeft = currentLocation.x;
        int distToRight = mapWidth - 1 - currentLocation.x;
        Direction[] directions = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
        int[] distances = {distToTop, distToBottom, distToLeft, distToRight};
        int minDistance = Integer.MAX_VALUE;
        Direction selectedDirection = null;
        for (int i = 0; i < 4; i++) {
            if (distances[i] >= 4 && distances[i] < minDistance) {
                minDistance = distances[i];
                selectedDirection = directions[i];
            }
        }
        if (selectedDirection != null) {
            MapLocation targetLocation = currentLocation.add(selectedDirection).add(selectedDirection);
            int r = rand.nextInt(3);
            if (r == 0) targetLocation = targetLocation.add(selectedDirection.rotateRight().rotateRight());
            if (r == 1) targetLocation = targetLocation.add(selectedDirection.rotateLeft().rotateLeft());
            if (rc.canBuildRat(targetLocation)) {
                rc.buildRat(targetLocation);
            }
            else spawnRandomRat();
        } else {
            spawnRandomRat();
        }
    }
    void spawnRandomRat() throws GameActionException {
        MapLocation currentLocation = rc.getLocation();
        Direction selectedDirection = Direction.values()[(int)(Math.random() * 8)];
        MapLocation targetLocation = currentLocation.add(selectedDirection).add(selectedDirection);
        int r = rand.nextInt(3);
        if (r == 0) targetLocation = targetLocation.add(selectedDirection.rotateRight().rotateRight());
        if (r == 1) targetLocation = targetLocation.add(selectedDirection.rotateLeft().rotateLeft());
        if (rc.canBuildRat(targetLocation)) {
            rc.buildRat(targetLocation);
        }
    }
}
