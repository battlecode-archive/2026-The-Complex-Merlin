package templateplayer;

import battlecode.common.Clock;

public class Profiler {
    public static int start;

    public static void start() {
        start = Clock.getBytecodeNum();
    }

    public static void end() {
        int elapsed = Clock.getBytecodeNum() - start - 1;
        System.out.println(elapsed);
    }

    public static void end(int limit) throws Exception {
        int elapsed = Clock.getBytecodeNum() - start - 1;
        if (elapsed > limit) {
            throw new Exception("Too much bytecode");
        }
        System.out.println(elapsed);
    }
}
