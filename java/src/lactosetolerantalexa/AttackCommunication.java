package lactosetolerantalexa;

import battlecode.common.*;

import java.util.Objects;

public class AttackCommunication {
    public static int index = 0;

    public static void squeak_em_info() throws Exception {
        if (!SqueakManager.can_squeak) return;

        var rc = Unit.rc;

        Combat.compute_em_infos(true);
        int n_enemies = Combat.n_enemies;
        if (n_enemies > 0) {
            ++index;
            if (index >= n_enemies) {
                index = 0;
            }

            var em_infos = Combat.em_infos;
            EnemyMicroInfo em_info;
            MapLocation e_loc;
            for (int i = index;;) {
                em_info = em_infos[i];
                e_loc = em_info.loc;
                if (rc.canSenseLocation(e_loc)) {
//                    Unit.debug(rc.getDirection(), rc.getLocation(), e_loc);
                    index = i;
                    break;
                }
                ++i;
                if (i >= n_enemies) {
                    i = 0;
                }
                if (i == index) {
                    // No enemies in our vision
                    return;
                }
            }

            // Bits 0 and 1 are both set to 1 to mark this as a squeak about enemy
            int msg = 3;
            // Next 3 bits store direction
            int ord = rc.getDirection().ordinal();
            msg |= ord << 2;
            var loc = rc.getLocation();

            int e_loc_index = switch (ord) {
                case 0 -> switch (e_loc.x - loc.x) { 
                    case -3 -> switch (e_loc.y - loc.y) { 
                        case 3 -> 0;
                        default -> -1;
                    };
                    case -2 -> switch (e_loc.y - loc.y) { 
                        case 2 -> 1;
                        case 3 -> 2;
                        case 4 -> 3;
                        default -> -1;
                    };
                    case -1 -> switch (e_loc.y - loc.y) { 
                        case 1 -> 4;
                        case 2 -> 5;
                        case 3 -> 6;
                        case 4 -> 7;
                        default -> -1;
                    };
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 8;
                        case 1 -> 9;
                        case 2 -> 10;
                        case 3 -> 11;
                        case 4 -> 12;
                        default -> -1;
                    };
                    case 1 -> switch (e_loc.y - loc.y) { 
                        case 1 -> 13;
                        case 2 -> 14;
                        case 3 -> 15;
                        case 4 -> 16;
                        default -> -1;
                    };
                    case 2 -> switch (e_loc.y - loc.y) { 
                        case 2 -> 17;
                        case 3 -> 18;
                        case 4 -> 19;
                        default -> -1;
                    };
                    case 3 -> switch (e_loc.y - loc.y) { 
                        case 3 -> 20;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 1 -> switch (e_loc.x - loc.x) { 
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 0;
                        case 1 -> 1;
                        case 2 -> 2;
                        case 3 -> 3;
                        case 4 -> 4;
                        default -> -1;
                    };
                    case 1 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 5;
                        case 1 -> 6;
                        case 2 -> 7;
                        case 3 -> 8;
                        case 4 -> 9;
                        default -> -1;
                    };
                    case 2 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 10;
                        case 1 -> 11;
                        case 2 -> 12;
                        case 3 -> 13;
                        case 4 -> 14;
                        default -> -1;
                    };
                    case 3 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 15;
                        case 1 -> 16;
                        case 2 -> 17;
                        case 3 -> 18;
                        default -> -1;
                    };
                    case 4 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 19;
                        case 1 -> 20;
                        case 2 -> 21;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 2 -> switch (e_loc.x - loc.x) { 
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 0;
                        default -> -1;
                    };
                    case 1 -> switch (e_loc.y - loc.y) { 
                        case -1 -> 1;
                        case 0 -> 2;
                        case 1 -> 3;
                        default -> -1;
                    };
                    case 2 -> switch (e_loc.y - loc.y) { 
                        case -2 -> 4;
                        case -1 -> 5;
                        case 0 -> 6;
                        case 1 -> 7;
                        case 2 -> 8;
                        default -> -1;
                    };
                    case 3 -> switch (e_loc.y - loc.y) { 
                        case -3 -> 9;
                        case -2 -> 10;
                        case -1 -> 11;
                        case 0 -> 12;
                        case 1 -> 13;
                        case 2 -> 14;
                        case 3 -> 15;
                        default -> -1;
                    };
                    case 4 -> switch (e_loc.y - loc.y) { 
                        case -2 -> 16;
                        case -1 -> 17;
                        case 0 -> 18;
                        case 1 -> 19;
                        case 2 -> 20;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 3 -> switch (e_loc.x - loc.x) { 
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 0;
                        case -3 -> 1;
                        case -2 -> 2;
                        case -1 -> 3;
                        case 0 -> 4;
                        default -> -1;
                    };
                    case 1 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 5;
                        case -3 -> 6;
                        case -2 -> 7;
                        case -1 -> 8;
                        case 0 -> 9;
                        default -> -1;
                    };
                    case 2 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 10;
                        case -3 -> 11;
                        case -2 -> 12;
                        case -1 -> 13;
                        case 0 -> 14;
                        default -> -1;
                    };
                    case 3 -> switch (e_loc.y - loc.y) { 
                        case -3 -> 15;
                        case -2 -> 16;
                        case -1 -> 17;
                        case 0 -> 18;
                        default -> -1;
                    };
                    case 4 -> switch (e_loc.y - loc.y) { 
                        case -2 -> 19;
                        case -1 -> 20;
                        case 0 -> 21;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 4 -> switch (e_loc.x - loc.x) { 
                    case -3 -> switch (e_loc.y - loc.y) { 
                        case -3 -> 0;
                        default -> -1;
                    };
                    case -2 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 1;
                        case -3 -> 2;
                        case -2 -> 3;
                        default -> -1;
                    };
                    case -1 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 4;
                        case -3 -> 5;
                        case -2 -> 6;
                        case -1 -> 7;
                        default -> -1;
                    };
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 8;
                        case -3 -> 9;
                        case -2 -> 10;
                        case -1 -> 11;
                        case 0 -> 12;
                        default -> -1;
                    };
                    case 1 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 13;
                        case -3 -> 14;
                        case -2 -> 15;
                        case -1 -> 16;
                        default -> -1;
                    };
                    case 2 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 17;
                        case -3 -> 18;
                        case -2 -> 19;
                        default -> -1;
                    };
                    case 3 -> switch (e_loc.y - loc.y) { 
                        case -3 -> 20;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 5 -> switch (e_loc.x - loc.x) { 
                    case -4 -> switch (e_loc.y - loc.y) { 
                        case -2 -> 0;
                        case -1 -> 1;
                        case 0 -> 2;
                        default -> -1;
                    };
                    case -3 -> switch (e_loc.y - loc.y) { 
                        case -3 -> 3;
                        case -2 -> 4;
                        case -1 -> 5;
                        case 0 -> 6;
                        default -> -1;
                    };
                    case -2 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 7;
                        case -3 -> 8;
                        case -2 -> 9;
                        case -1 -> 10;
                        case 0 -> 11;
                        default -> -1;
                    };
                    case -1 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 12;
                        case -3 -> 13;
                        case -2 -> 14;
                        case -1 -> 15;
                        case 0 -> 16;
                        default -> -1;
                    };
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case -4 -> 17;
                        case -3 -> 18;
                        case -2 -> 19;
                        case -1 -> 20;
                        case 0 -> 21;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 6 -> switch (e_loc.x - loc.x) { 
                    case -4 -> switch (e_loc.y - loc.y) { 
                        case -2 -> 0;
                        case -1 -> 1;
                        case 0 -> 2;
                        case 1 -> 3;
                        case 2 -> 4;
                        default -> -1;
                    };
                    case -3 -> switch (e_loc.y - loc.y) { 
                        case -3 -> 5;
                        case -2 -> 6;
                        case -1 -> 7;
                        case 0 -> 8;
                        case 1 -> 9;
                        case 2 -> 10;
                        case 3 -> 11;
                        default -> -1;
                    };
                    case -2 -> switch (e_loc.y - loc.y) { 
                        case -2 -> 12;
                        case -1 -> 13;
                        case 0 -> 14;
                        case 1 -> 15;
                        case 2 -> 16;
                        default -> -1;
                    };
                    case -1 -> switch (e_loc.y - loc.y) { 
                        case -1 -> 17;
                        case 0 -> 18;
                        case 1 -> 19;
                        default -> -1;
                    };
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 20;
                        default -> -1;
                    };
                    default -> -1;
                };
                case 7 -> switch (e_loc.x - loc.x) { 
                    case -4 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 0;
                        case 1 -> 1;
                        case 2 -> 2;
                        default -> -1;
                    };
                    case -3 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 3;
                        case 1 -> 4;
                        case 2 -> 5;
                        case 3 -> 6;
                        default -> -1;
                    };
                    case -2 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 7;
                        case 1 -> 8;
                        case 2 -> 9;
                        case 3 -> 10;
                        case 4 -> 11;
                        default -> -1;
                    };
                    case -1 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 12;
                        case 1 -> 13;
                        case 2 -> 14;
                        case 3 -> 15;
                        case 4 -> 16;
                        default -> -1;
                    };
                    case 0 -> switch (e_loc.y - loc.y) { 
                        case 0 -> 17;
                        case 1 -> 18;
                        case 2 -> 19;
                        case 3 -> 20;
                        case 4 -> 21;
                        default -> -1;
                    };
                    default -> -1;
                };
                default -> -1;
            };

            // TODO: inline after testing

            if (e_loc_index == -1) {
                throw new Exception("Impossible");
            }
            // Next 5 bits store location
            msg |= e_loc_index << 5;
            // Next 12 bits store ID :(
            msg |= Combat.ids.charAt(index) << 10;
            // Next 7 bits store health
            msg |= em_info.health << 22;
            // Next 3 bits store direction
            msg |= em_info.dir.ordinal() << 29;

            rc.squeak(msg);
        }
    }

    public static void read_squeaks() throws Exception {
        var msgs = SqueakManager.msgs;
        var ids = Combat.ids;
        var em_infos = Combat.em_infos;
        int n_enemies = Combat.n_enemies;
        for (int i = SqueakManager.seen.length(); --i >= 0;) {
            var msg = msgs[i];
            int content = msg.getBytes();
            if ((content & 3) == 3) {
                var loc = msg.getSource();
                int ord = content >> 2 & 7;
                int index = content >> 5 & 31;
                loc = switch (ord) { 
                    case 0 -> switch (index) { 
                        case 20 -> loc.translate(3, 3);
                        case 19 -> loc.translate(2, 4);
                        case 18 -> loc.translate(2, 3);
                        case 17 -> loc.translate(2, 2);
                        case 16 -> loc.translate(1, 4);
                        case 15 -> loc.translate(1, 3);
                        case 14 -> loc.translate(1, 2);
                        case 13 -> loc.translate(1, 1);
                        case 12 -> loc.translate(0, 4);
                        case 11 -> loc.translate(0, 3);
                        case 10 -> loc.translate(0, 2);
                        case 9 -> loc.translate(0, 1);
                        case 8 -> loc.translate(0, 0);
                        case 7 -> loc.translate(-1, 4);
                        case 6 -> loc.translate(-1, 3);
                        case 5 -> loc.translate(-1, 2);
                        case 4 -> loc.translate(-1, 1);
                        case 3 -> loc.translate(-2, 4);
                        case 2 -> loc.translate(-2, 3);
                        case 1 -> loc.translate(-2, 2);
                        default -> loc.translate(-3, 3);
                    };
                    case 1 -> switch (index) { 
                        case 21 -> loc.translate(4, 2);
                        case 20 -> loc.translate(4, 1);
                        case 19 -> loc.translate(4, 0);
                        case 18 -> loc.translate(3, 3);
                        case 17 -> loc.translate(3, 2);
                        case 16 -> loc.translate(3, 1);
                        case 15 -> loc.translate(3, 0);
                        case 14 -> loc.translate(2, 4);
                        case 13 -> loc.translate(2, 3);
                        case 12 -> loc.translate(2, 2);
                        case 11 -> loc.translate(2, 1);
                        case 10 -> loc.translate(2, 0);
                        case 9 -> loc.translate(1, 4);
                        case 8 -> loc.translate(1, 3);
                        case 7 -> loc.translate(1, 2);
                        case 6 -> loc.translate(1, 1);
                        case 5 -> loc.translate(1, 0);
                        case 4 -> loc.translate(0, 4);
                        case 3 -> loc.translate(0, 3);
                        case 2 -> loc.translate(0, 2);
                        case 1 -> loc.translate(0, 1);
                        default -> loc.translate(0, 0);
                    };
                    case 2 -> switch (index) { 
                        case 20 -> loc.translate(4, 2);
                        case 19 -> loc.translate(4, 1);
                        case 18 -> loc.translate(4, 0);
                        case 17 -> loc.translate(4, -1);
                        case 16 -> loc.translate(4, -2);
                        case 15 -> loc.translate(3, 3);
                        case 14 -> loc.translate(3, 2);
                        case 13 -> loc.translate(3, 1);
                        case 12 -> loc.translate(3, 0);
                        case 11 -> loc.translate(3, -1);
                        case 10 -> loc.translate(3, -2);
                        case 9 -> loc.translate(3, -3);
                        case 8 -> loc.translate(2, 2);
                        case 7 -> loc.translate(2, 1);
                        case 6 -> loc.translate(2, 0);
                        case 5 -> loc.translate(2, -1);
                        case 4 -> loc.translate(2, -2);
                        case 3 -> loc.translate(1, 1);
                        case 2 -> loc.translate(1, 0);
                        case 1 -> loc.translate(1, -1);
                        default -> loc.translate(0, 0);
                    };
                    case 3 -> switch (index) { 
                        case 21 -> loc.translate(4, 0);
                        case 20 -> loc.translate(4, -1);
                        case 19 -> loc.translate(4, -2);
                        case 18 -> loc.translate(3, 0);
                        case 17 -> loc.translate(3, -1);
                        case 16 -> loc.translate(3, -2);
                        case 15 -> loc.translate(3, -3);
                        case 14 -> loc.translate(2, 0);
                        case 13 -> loc.translate(2, -1);
                        case 12 -> loc.translate(2, -2);
                        case 11 -> loc.translate(2, -3);
                        case 10 -> loc.translate(2, -4);
                        case 9 -> loc.translate(1, 0);
                        case 8 -> loc.translate(1, -1);
                        case 7 -> loc.translate(1, -2);
                        case 6 -> loc.translate(1, -3);
                        case 5 -> loc.translate(1, -4);
                        case 4 -> loc.translate(0, 0);
                        case 3 -> loc.translate(0, -1);
                        case 2 -> loc.translate(0, -2);
                        case 1 -> loc.translate(0, -3);
                        default -> loc.translate(0, -4);
                    };
                    case 4 -> switch (index) { 
                        case 20 -> loc.translate(3, -3);
                        case 19 -> loc.translate(2, -2);
                        case 18 -> loc.translate(2, -3);
                        case 17 -> loc.translate(2, -4);
                        case 16 -> loc.translate(1, -1);
                        case 15 -> loc.translate(1, -2);
                        case 14 -> loc.translate(1, -3);
                        case 13 -> loc.translate(1, -4);
                        case 12 -> loc.translate(0, 0);
                        case 11 -> loc.translate(0, -1);
                        case 10 -> loc.translate(0, -2);
                        case 9 -> loc.translate(0, -3);
                        case 8 -> loc.translate(0, -4);
                        case 7 -> loc.translate(-1, -1);
                        case 6 -> loc.translate(-1, -2);
                        case 5 -> loc.translate(-1, -3);
                        case 4 -> loc.translate(-1, -4);
                        case 3 -> loc.translate(-2, -2);
                        case 2 -> loc.translate(-2, -3);
                        case 1 -> loc.translate(-2, -4);
                        default -> loc.translate(-3, -3);
                    };
                    case 5 -> switch (index) { 
                        case 21 -> loc.translate(0, 0);
                        case 20 -> loc.translate(0, -1);
                        case 19 -> loc.translate(0, -2);
                        case 18 -> loc.translate(0, -3);
                        case 17 -> loc.translate(0, -4);
                        case 16 -> loc.translate(-1, 0);
                        case 15 -> loc.translate(-1, -1);
                        case 14 -> loc.translate(-1, -2);
                        case 13 -> loc.translate(-1, -3);
                        case 12 -> loc.translate(-1, -4);
                        case 11 -> loc.translate(-2, 0);
                        case 10 -> loc.translate(-2, -1);
                        case 9 -> loc.translate(-2, -2);
                        case 8 -> loc.translate(-2, -3);
                        case 7 -> loc.translate(-2, -4);
                        case 6 -> loc.translate(-3, 0);
                        case 5 -> loc.translate(-3, -1);
                        case 4 -> loc.translate(-3, -2);
                        case 3 -> loc.translate(-3, -3);
                        case 2 -> loc.translate(-4, 0);
                        case 1 -> loc.translate(-4, -1);
                        default -> loc.translate(-4, -2);
                    };
                    case 6 -> switch (index) { 
                        case 20 -> loc.translate(0, 0);
                        case 19 -> loc.translate(-1, 1);
                        case 18 -> loc.translate(-1, 0);
                        case 17 -> loc.translate(-1, -1);
                        case 16 -> loc.translate(-2, 2);
                        case 15 -> loc.translate(-2, 1);
                        case 14 -> loc.translate(-2, 0);
                        case 13 -> loc.translate(-2, -1);
                        case 12 -> loc.translate(-2, -2);
                        case 11 -> loc.translate(-3, 3);
                        case 10 -> loc.translate(-3, 2);
                        case 9 -> loc.translate(-3, 1);
                        case 8 -> loc.translate(-3, 0);
                        case 7 -> loc.translate(-3, -1);
                        case 6 -> loc.translate(-3, -2);
                        case 5 -> loc.translate(-3, -3);
                        case 4 -> loc.translate(-4, 2);
                        case 3 -> loc.translate(-4, 1);
                        case 2 -> loc.translate(-4, 0);
                        case 1 -> loc.translate(-4, -1);
                        default -> loc.translate(-4, -2);
                    };
                    default -> switch (index) { 
                        case 21 -> loc.translate(0, 4);
                        case 20 -> loc.translate(0, 3);
                        case 19 -> loc.translate(0, 2);
                        case 18 -> loc.translate(0, 1);
                        case 17 -> loc.translate(0, 0);
                        case 16 -> loc.translate(-1, 4);
                        case 15 -> loc.translate(-1, 3);
                        case 14 -> loc.translate(-1, 2);
                        case 13 -> loc.translate(-1, 1);
                        case 12 -> loc.translate(-1, 0);
                        case 11 -> loc.translate(-2, 4);
                        case 10 -> loc.translate(-2, 3);
                        case 9 -> loc.translate(-2, 2);
                        case 8 -> loc.translate(-2, 1);
                        case 7 -> loc.translate(-2, 0);
                        case 6 -> loc.translate(-3, 3);
                        case 5 -> loc.translate(-3, 2);
                        case 4 -> loc.translate(-3, 1);
                        case 3 -> loc.translate(-3, 0);
                        case 2 -> loc.translate(-4, 2);
                        case 1 -> loc.translate(-4, 1);
                        default -> loc.translate(-4, 0);
                    };
                };
                char id = (char) (content >> 10 & 4095);
                int health = content >> 22 & 127;
                var dir = switch (content >> 29 & 7) { 
                    case 0 -> Direction.NORTH;
                    case 1 -> Direction.NORTHEAST;
                    case 2 -> Direction.EAST;
                    case 3 -> Direction.SOUTHEAST;
                    case 4 -> Direction.SOUTH;
                    case 5 -> Direction.SOUTHWEST;
                    case 6 -> Direction.WEST;
                    default -> Direction.NORTHWEST;
                };

                int idx = ids.indexOf(String.valueOf(id));
//                var rc = Unit.rc;
//                rc.setIndicatorLine(rc.getLocation(), loc, 0, 255, 255);
                switch (idx) {
                    default:
                        em_infos[idx] = new EnemyMicroInfo(loc, dir, health);
                        break;
                    case -1:
                        em_infos[n_enemies++] = new EnemyMicroInfo(loc, dir, health);
                        ids.append(id);
                }
            }
        }

        Combat.n_enemies = n_enemies;
    }
}