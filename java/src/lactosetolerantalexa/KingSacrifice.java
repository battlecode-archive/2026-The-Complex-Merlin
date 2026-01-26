package lactosetolerantalexa;

public class KingSacrifice {
    public static boolean do_sacrifice;

    public static void update() {
        var rc = Unit.rc;
        do_sacrifice = false;
        if (rc.getRoundNum() < 1850) {
            if (rc.getGlobalCheese() < 250 && Unit.num_kings > 1) preserve_cheese: {
                for(int i = Unit.king_index; --i >= 0;) {
                    if (Unit.kings[i] != null) {
                        break preserve_cheese;
                    }
                }

//                rc.disintegrate();
            }

//            if (rc.getHealth() < 75 && rc.getCurrentRatCost() >= 30 && rc.getGlobalCheese() > 200) {
//                if (Unit.num_kings > 1) {
//                    rc.disintegrate();
//                }
//
//                do_sacrifice = true;
//            }
        }
    }
}
