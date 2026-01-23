package copy3;

import battlecode.common.GameActionException;
import battlecode.common.Message;

public class SqueakManager {
    public static StringBuilder seen = new StringBuilder();
    public static Message[] msgs = new Message[100];
    public static boolean can_squeak;

    public static void update() throws GameActionException {
        var rc = Unit.rc;
        int round = rc.getRoundNum();
        StringBuilder seen = SqueakManager.seen, cur_seen = new StringBuilder();
        var msgs = SqueakManager.msgs;
        for (Message msg : rc.readSqueaks(round - 1)) {
            char id = (char) msg.getSenderID();
            if (seen.indexOf(String.valueOf(id)) == -1) {
                msgs[cur_seen.length()] = msg;
                cur_seen.append(id);
            }
        }
        for (Message msg : rc.readSqueaks(round)) {
            msgs[cur_seen.length()] = msg;
            cur_seen.append((char) msg.getSenderID());
        }
        SqueakManager.seen = cur_seen;

        can_squeak = true;
    }

    public static void squeak(int msg) {
        Unit.rc.squeak(msg);
        can_squeak = false;
    }
}
