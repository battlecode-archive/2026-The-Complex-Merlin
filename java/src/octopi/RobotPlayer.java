package octopi;

import battlecode.common.*;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        switch (rc.getType()){
            case RAT_KING:
                new King(rc).run();
                break;
            case BABY_RAT:
                new Baby(rc).run();
                break;
            default:
                System.out.println("???");
                while (true){Clock.yield();}
        }
    }
}