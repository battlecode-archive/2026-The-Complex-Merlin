package lactosetolerantalexa;

import battlecode.common.MapLocation;

public class EconHeuristic {
    public static StringBuilder mines_seen = new StringBuilder();
    public static int[] time = new int[45];

    public static double[] mines_difficulty = new double[45];
    public static int[] mines_visit_amount = new int[45];

    public static int far = 20;
    public static int extra_far = 45;

    public static StringBuilder difficult_locs = new StringBuilder(); // for king
    public static StringBuilder extra_difficult_locs = new StringBuilder(); // for king

    public static void increase_difficulty() {
        for(int i = mines_seen.length(); --i >= 0; ) {
            time[i]++;

            char c = mines_seen.charAt(i);
            int x = c >>> 5 << 1;
            int y = (c & 31) << 1;
            Unit.debug("queue: ", x, y, time[i]);
        }
    }

    public static void update_heuristic() {
        if(Unit.rc.getLocation().distanceSquaredTo(Unit.closest_king) > 17) return;

        for(int i = mines_seen.length(); --i >= 0; ) {
            char c = mines_seen.charAt(i);
            int idx = Unit.mines.indexOf(String.valueOf(c));
            if(idx != -1) {
                int num = Math.min(mines_visit_amount[idx], 2);
                mines_difficulty[idx] = (num * mines_difficulty[idx] + time[i]) / (num + 1);
                mines_visit_amount[idx]++;

                mines_seen.deleteCharAt(i);
            }
        }
    }
}
