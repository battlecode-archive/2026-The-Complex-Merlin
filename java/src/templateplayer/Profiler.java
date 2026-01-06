package templateplayer;

import battlecode.common.Clock;

public class Profiler {
    int start;

    void start() {
        start = Clock.getBytecodeNum();
    }

    void end() {
        int elapsed = Clock.getBytecodeNum() - start - 1;
        System.out.println(elapsed);
    }

    void end(int limit) throws Exception {
        int elapsed = Clock.getBytecodeNum() - start - 1;
        if (elapsed > limit) {
            throw new Exception("Too much bytecode");
        }
        System.out.println(elapsed);
    }
}
