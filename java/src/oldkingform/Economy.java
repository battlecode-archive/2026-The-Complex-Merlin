package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.Unit;

public class Economy {
    public static int dissatisfaction;

    public static void process_cheese() throws GameActionException {
        StringBuilder cheeses = Unit.cheeses;

        if (cheeses.length() > 20) {
            cheeses.delete(0, cheeses.length() - 20);
        }

        if (cheeses.length() >= 10) {
            dissatisfaction -= 5;
            if (dissatisfaction < 0) dissatisfaction = 0;
        } else {
            dissatisfaction++;
        }
    }
}
