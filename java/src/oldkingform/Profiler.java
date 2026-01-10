package oldkingform;

import battlecode.common.Clock;
import lactosetolerantalexa.Unit;

public class Profiler {
    public static int start;

    public static void start() {
        start = Clock.getBytecodeNum();
    }

    public static int end() {
        int elapsed = Clock.getBytecodeNum() - start - 1;
        System.out.println(Unit.rc.getLocation() + " " + elapsed);
        return elapsed;
    }

    public static int end(int limit) throws Exception {
        int elapsed = Clock.getBytecodeNum() - start - 1;
        System.out.println(elapsed);
        if (elapsed > limit) {
            throw new Exception("Too much bytecode");
        }
        return elapsed;
    }
}
