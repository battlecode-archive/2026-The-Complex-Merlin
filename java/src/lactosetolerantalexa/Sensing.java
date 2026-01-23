package lactosetolerantalexa;

import battlecode.common.*;

public class Sensing {
    public static void sense(boolean basic) throws GameActionException {
        RobotController rc = Unit.rc;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        Unit.map_infos = map_infos;
        StringBuilder[] pass = Unit.pass;
        StringBuilder cheeses = Unit.cheeses;

        if (basic) { 
            switch (map_infos.length) { 
                case 22: process_basic(map_infos[21]);
                case 21: process_basic(map_infos[20]);
                case 20: process_basic(map_infos[19]);
                case 19: process_basic(map_infos[18]);
                case 18: process_basic(map_infos[17]);
                case 17: process_basic(map_infos[16]);
                case 16: process_basic(map_infos[15]);
                case 15: process_basic(map_infos[14]);
                case 14: process_basic(map_infos[13]);
                case 13: process_basic(map_infos[12]);
                case 12: process_basic(map_infos[11]);
                case 11: process_basic(map_infos[10]);
                case 10: process_basic(map_infos[9]);
                case 9: process_basic(map_infos[8]);
                case 8: process_basic(map_infos[7]);
                case 7: process_basic(map_infos[6]);
                case 6: process_basic(map_infos[5]);
                case 5: process_basic(map_infos[4]);
                case 4: process_basic(map_infos[3]);
                case 3: process_basic(map_infos[2]);
                case 2: process_basic(map_infos[1]);
                case 1: process_basic(map_infos[0]);
            }
        } else { 
            Combat.has_trap = false;
            for (int i = cheeses.length(); --i >= 0; ) {
                int hash = cheeses.charAt(i);
                int x = hash >>> 6, y = hash & 63;
                MapLocation cur = new MapLocation(x, y);
                if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                    cheeses.deleteCharAt(i);
                }
            }
            
            switch (map_infos.length) { 
                case 22: process(map_infos[21]);
                case 21: process(map_infos[20]);
                case 20: process(map_infos[19]);
                case 19: process(map_infos[18]);
                case 18: process(map_infos[17]);
                case 17: process(map_infos[16]);
                case 16: process(map_infos[15]);
                case 15: process(map_infos[14]);
                case 14: process(map_infos[13]);
                case 13: process(map_infos[12]);
                case 12: process(map_infos[11]);
                case 11: process(map_infos[10]);
                case 10: process(map_infos[9]);
                case 9: process(map_infos[8]);
                case 8: process(map_infos[7]);
                case 7: process(map_infos[6]);
                case 6: process(map_infos[5]);
                case 5: process(map_infos[4]);
                case 4: process(map_infos[3]);
                case 3: process(map_infos[2]);
                case 2: process(map_infos[1]);
                case 1: process(map_infos[0]);
            }
        }
        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        Unit.enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

        Exploration.update();
    }

    public static void process(MapInfo map_info) {
        var loc = map_info.getMapLocation();
        int x = loc.x, y = loc.y;
        long bit = 1L << x;
        boolean is_passable = map_info.isPassable();
        switch (y) { 
            case 0:
                TileManager._seen0 |= bit;
                if (is_passable) {
                    TileManager._dirt0 &= ~bit;
                    var passy = Unit.pass[0];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt0 |= bit;
                    var passy = Unit.pass[0];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall0 |= bit;
                    Unit.pass[0].setCharAt(x, '3');
                }
                break;
            case 1:
                TileManager._seen1 |= bit;
                if (is_passable) {
                    TileManager._dirt1 &= ~bit;
                    var passy = Unit.pass[1];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt1 |= bit;
                    var passy = Unit.pass[1];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall1 |= bit;
                    Unit.pass[1].setCharAt(x, '3');
                }
                break;
            case 2:
                TileManager._seen2 |= bit;
                if (is_passable) {
                    TileManager._dirt2 &= ~bit;
                    var passy = Unit.pass[2];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt2 |= bit;
                    var passy = Unit.pass[2];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall2 |= bit;
                    Unit.pass[2].setCharAt(x, '3');
                }
                break;
            case 3:
                TileManager._seen3 |= bit;
                if (is_passable) {
                    TileManager._dirt3 &= ~bit;
                    var passy = Unit.pass[3];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt3 |= bit;
                    var passy = Unit.pass[3];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall3 |= bit;
                    Unit.pass[3].setCharAt(x, '3');
                }
                break;
            case 4:
                TileManager._seen4 |= bit;
                if (is_passable) {
                    TileManager._dirt4 &= ~bit;
                    var passy = Unit.pass[4];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt4 |= bit;
                    var passy = Unit.pass[4];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall4 |= bit;
                    Unit.pass[4].setCharAt(x, '3');
                }
                break;
            case 5:
                TileManager._seen5 |= bit;
                if (is_passable) {
                    TileManager._dirt5 &= ~bit;
                    var passy = Unit.pass[5];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt5 |= bit;
                    var passy = Unit.pass[5];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall5 |= bit;
                    Unit.pass[5].setCharAt(x, '3');
                }
                break;
            case 6:
                TileManager._seen6 |= bit;
                if (is_passable) {
                    TileManager._dirt6 &= ~bit;
                    var passy = Unit.pass[6];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt6 |= bit;
                    var passy = Unit.pass[6];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall6 |= bit;
                    Unit.pass[6].setCharAt(x, '3');
                }
                break;
            case 7:
                TileManager._seen7 |= bit;
                if (is_passable) {
                    TileManager._dirt7 &= ~bit;
                    var passy = Unit.pass[7];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt7 |= bit;
                    var passy = Unit.pass[7];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall7 |= bit;
                    Unit.pass[7].setCharAt(x, '3');
                }
                break;
            case 8:
                TileManager._seen8 |= bit;
                if (is_passable) {
                    TileManager._dirt8 &= ~bit;
                    var passy = Unit.pass[8];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt8 |= bit;
                    var passy = Unit.pass[8];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall8 |= bit;
                    Unit.pass[8].setCharAt(x, '3');
                }
                break;
            case 9:
                TileManager._seen9 |= bit;
                if (is_passable) {
                    TileManager._dirt9 &= ~bit;
                    var passy = Unit.pass[9];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt9 |= bit;
                    var passy = Unit.pass[9];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall9 |= bit;
                    Unit.pass[9].setCharAt(x, '3');
                }
                break;
            case 10:
                TileManager._seen10 |= bit;
                if (is_passable) {
                    TileManager._dirt10 &= ~bit;
                    var passy = Unit.pass[10];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt10 |= bit;
                    var passy = Unit.pass[10];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall10 |= bit;
                    Unit.pass[10].setCharAt(x, '3');
                }
                break;
            case 11:
                TileManager._seen11 |= bit;
                if (is_passable) {
                    TileManager._dirt11 &= ~bit;
                    var passy = Unit.pass[11];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt11 |= bit;
                    var passy = Unit.pass[11];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall11 |= bit;
                    Unit.pass[11].setCharAt(x, '3');
                }
                break;
            case 12:
                TileManager._seen12 |= bit;
                if (is_passable) {
                    TileManager._dirt12 &= ~bit;
                    var passy = Unit.pass[12];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt12 |= bit;
                    var passy = Unit.pass[12];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall12 |= bit;
                    Unit.pass[12].setCharAt(x, '3');
                }
                break;
            case 13:
                TileManager._seen13 |= bit;
                if (is_passable) {
                    TileManager._dirt13 &= ~bit;
                    var passy = Unit.pass[13];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt13 |= bit;
                    var passy = Unit.pass[13];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall13 |= bit;
                    Unit.pass[13].setCharAt(x, '3');
                }
                break;
            case 14:
                TileManager._seen14 |= bit;
                if (is_passable) {
                    TileManager._dirt14 &= ~bit;
                    var passy = Unit.pass[14];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt14 |= bit;
                    var passy = Unit.pass[14];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall14 |= bit;
                    Unit.pass[14].setCharAt(x, '3');
                }
                break;
            case 15:
                TileManager._seen15 |= bit;
                if (is_passable) {
                    TileManager._dirt15 &= ~bit;
                    var passy = Unit.pass[15];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt15 |= bit;
                    var passy = Unit.pass[15];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall15 |= bit;
                    Unit.pass[15].setCharAt(x, '3');
                }
                break;
            case 16:
                TileManager._seen16 |= bit;
                if (is_passable) {
                    TileManager._dirt16 &= ~bit;
                    var passy = Unit.pass[16];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt16 |= bit;
                    var passy = Unit.pass[16];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall16 |= bit;
                    Unit.pass[16].setCharAt(x, '3');
                }
                break;
            case 17:
                TileManager._seen17 |= bit;
                if (is_passable) {
                    TileManager._dirt17 &= ~bit;
                    var passy = Unit.pass[17];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt17 |= bit;
                    var passy = Unit.pass[17];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall17 |= bit;
                    Unit.pass[17].setCharAt(x, '3');
                }
                break;
            case 18:
                TileManager._seen18 |= bit;
                if (is_passable) {
                    TileManager._dirt18 &= ~bit;
                    var passy = Unit.pass[18];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt18 |= bit;
                    var passy = Unit.pass[18];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall18 |= bit;
                    Unit.pass[18].setCharAt(x, '3');
                }
                break;
            case 19:
                TileManager._seen19 |= bit;
                if (is_passable) {
                    TileManager._dirt19 &= ~bit;
                    var passy = Unit.pass[19];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt19 |= bit;
                    var passy = Unit.pass[19];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall19 |= bit;
                    Unit.pass[19].setCharAt(x, '3');
                }
                break;
            case 20:
                TileManager._seen20 |= bit;
                if (is_passable) {
                    TileManager._dirt20 &= ~bit;
                    var passy = Unit.pass[20];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt20 |= bit;
                    var passy = Unit.pass[20];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall20 |= bit;
                    Unit.pass[20].setCharAt(x, '3');
                }
                break;
            case 21:
                TileManager._seen21 |= bit;
                if (is_passable) {
                    TileManager._dirt21 &= ~bit;
                    var passy = Unit.pass[21];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt21 |= bit;
                    var passy = Unit.pass[21];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall21 |= bit;
                    Unit.pass[21].setCharAt(x, '3');
                }
                break;
            case 22:
                TileManager._seen22 |= bit;
                if (is_passable) {
                    TileManager._dirt22 &= ~bit;
                    var passy = Unit.pass[22];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt22 |= bit;
                    var passy = Unit.pass[22];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall22 |= bit;
                    Unit.pass[22].setCharAt(x, '3');
                }
                break;
            case 23:
                TileManager._seen23 |= bit;
                if (is_passable) {
                    TileManager._dirt23 &= ~bit;
                    var passy = Unit.pass[23];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt23 |= bit;
                    var passy = Unit.pass[23];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall23 |= bit;
                    Unit.pass[23].setCharAt(x, '3');
                }
                break;
            case 24:
                TileManager._seen24 |= bit;
                if (is_passable) {
                    TileManager._dirt24 &= ~bit;
                    var passy = Unit.pass[24];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt24 |= bit;
                    var passy = Unit.pass[24];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall24 |= bit;
                    Unit.pass[24].setCharAt(x, '3');
                }
                break;
            case 25:
                TileManager._seen25 |= bit;
                if (is_passable) {
                    TileManager._dirt25 &= ~bit;
                    var passy = Unit.pass[25];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt25 |= bit;
                    var passy = Unit.pass[25];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall25 |= bit;
                    Unit.pass[25].setCharAt(x, '3');
                }
                break;
            case 26:
                TileManager._seen26 |= bit;
                if (is_passable) {
                    TileManager._dirt26 &= ~bit;
                    var passy = Unit.pass[26];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt26 |= bit;
                    var passy = Unit.pass[26];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall26 |= bit;
                    Unit.pass[26].setCharAt(x, '3');
                }
                break;
            case 27:
                TileManager._seen27 |= bit;
                if (is_passable) {
                    TileManager._dirt27 &= ~bit;
                    var passy = Unit.pass[27];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt27 |= bit;
                    var passy = Unit.pass[27];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall27 |= bit;
                    Unit.pass[27].setCharAt(x, '3');
                }
                break;
            case 28:
                TileManager._seen28 |= bit;
                if (is_passable) {
                    TileManager._dirt28 &= ~bit;
                    var passy = Unit.pass[28];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt28 |= bit;
                    var passy = Unit.pass[28];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall28 |= bit;
                    Unit.pass[28].setCharAt(x, '3');
                }
                break;
            case 29:
                TileManager._seen29 |= bit;
                if (is_passable) {
                    TileManager._dirt29 &= ~bit;
                    var passy = Unit.pass[29];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt29 |= bit;
                    var passy = Unit.pass[29];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall29 |= bit;
                    Unit.pass[29].setCharAt(x, '3');
                }
                break;
            case 30:
                TileManager._seen30 |= bit;
                if (is_passable) {
                    TileManager._dirt30 &= ~bit;
                    var passy = Unit.pass[30];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt30 |= bit;
                    var passy = Unit.pass[30];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall30 |= bit;
                    Unit.pass[30].setCharAt(x, '3');
                }
                break;
            case 31:
                TileManager._seen31 |= bit;
                if (is_passable) {
                    TileManager._dirt31 &= ~bit;
                    var passy = Unit.pass[31];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt31 |= bit;
                    var passy = Unit.pass[31];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall31 |= bit;
                    Unit.pass[31].setCharAt(x, '3');
                }
                break;
            case 32:
                TileManager._seen32 |= bit;
                if (is_passable) {
                    TileManager._dirt32 &= ~bit;
                    var passy = Unit.pass[32];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt32 |= bit;
                    var passy = Unit.pass[32];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall32 |= bit;
                    Unit.pass[32].setCharAt(x, '3');
                }
                break;
            case 33:
                TileManager._seen33 |= bit;
                if (is_passable) {
                    TileManager._dirt33 &= ~bit;
                    var passy = Unit.pass[33];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt33 |= bit;
                    var passy = Unit.pass[33];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall33 |= bit;
                    Unit.pass[33].setCharAt(x, '3');
                }
                break;
            case 34:
                TileManager._seen34 |= bit;
                if (is_passable) {
                    TileManager._dirt34 &= ~bit;
                    var passy = Unit.pass[34];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt34 |= bit;
                    var passy = Unit.pass[34];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall34 |= bit;
                    Unit.pass[34].setCharAt(x, '3');
                }
                break;
            case 35:
                TileManager._seen35 |= bit;
                if (is_passable) {
                    TileManager._dirt35 &= ~bit;
                    var passy = Unit.pass[35];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt35 |= bit;
                    var passy = Unit.pass[35];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall35 |= bit;
                    Unit.pass[35].setCharAt(x, '3');
                }
                break;
            case 36:
                TileManager._seen36 |= bit;
                if (is_passable) {
                    TileManager._dirt36 &= ~bit;
                    var passy = Unit.pass[36];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt36 |= bit;
                    var passy = Unit.pass[36];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall36 |= bit;
                    Unit.pass[36].setCharAt(x, '3');
                }
                break;
            case 37:
                TileManager._seen37 |= bit;
                if (is_passable) {
                    TileManager._dirt37 &= ~bit;
                    var passy = Unit.pass[37];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt37 |= bit;
                    var passy = Unit.pass[37];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall37 |= bit;
                    Unit.pass[37].setCharAt(x, '3');
                }
                break;
            case 38:
                TileManager._seen38 |= bit;
                if (is_passable) {
                    TileManager._dirt38 &= ~bit;
                    var passy = Unit.pass[38];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt38 |= bit;
                    var passy = Unit.pass[38];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall38 |= bit;
                    Unit.pass[38].setCharAt(x, '3');
                }
                break;
            case 39:
                TileManager._seen39 |= bit;
                if (is_passable) {
                    TileManager._dirt39 &= ~bit;
                    var passy = Unit.pass[39];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt39 |= bit;
                    var passy = Unit.pass[39];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall39 |= bit;
                    Unit.pass[39].setCharAt(x, '3');
                }
                break;
            case 40:
                TileManager._seen40 |= bit;
                if (is_passable) {
                    TileManager._dirt40 &= ~bit;
                    var passy = Unit.pass[40];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt40 |= bit;
                    var passy = Unit.pass[40];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall40 |= bit;
                    Unit.pass[40].setCharAt(x, '3');
                }
                break;
            case 41:
                TileManager._seen41 |= bit;
                if (is_passable) {
                    TileManager._dirt41 &= ~bit;
                    var passy = Unit.pass[41];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt41 |= bit;
                    var passy = Unit.pass[41];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall41 |= bit;
                    Unit.pass[41].setCharAt(x, '3');
                }
                break;
            case 42:
                TileManager._seen42 |= bit;
                if (is_passable) {
                    TileManager._dirt42 &= ~bit;
                    var passy = Unit.pass[42];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt42 |= bit;
                    var passy = Unit.pass[42];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall42 |= bit;
                    Unit.pass[42].setCharAt(x, '3');
                }
                break;
            case 43:
                TileManager._seen43 |= bit;
                if (is_passable) {
                    TileManager._dirt43 &= ~bit;
                    var passy = Unit.pass[43];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt43 |= bit;
                    var passy = Unit.pass[43];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall43 |= bit;
                    Unit.pass[43].setCharAt(x, '3');
                }
                break;
            case 44:
                TileManager._seen44 |= bit;
                if (is_passable) {
                    TileManager._dirt44 &= ~bit;
                    var passy = Unit.pass[44];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt44 |= bit;
                    var passy = Unit.pass[44];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall44 |= bit;
                    Unit.pass[44].setCharAt(x, '3');
                }
                break;
            case 45:
                TileManager._seen45 |= bit;
                if (is_passable) {
                    TileManager._dirt45 &= ~bit;
                    var passy = Unit.pass[45];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt45 |= bit;
                    var passy = Unit.pass[45];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall45 |= bit;
                    Unit.pass[45].setCharAt(x, '3');
                }
                break;
            case 46:
                TileManager._seen46 |= bit;
                if (is_passable) {
                    TileManager._dirt46 &= ~bit;
                    var passy = Unit.pass[46];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt46 |= bit;
                    var passy = Unit.pass[46];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall46 |= bit;
                    Unit.pass[46].setCharAt(x, '3');
                }
                break;
            case 47:
                TileManager._seen47 |= bit;
                if (is_passable) {
                    TileManager._dirt47 &= ~bit;
                    var passy = Unit.pass[47];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt47 |= bit;
                    var passy = Unit.pass[47];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall47 |= bit;
                    Unit.pass[47].setCharAt(x, '3');
                }
                break;
            case 48:
                TileManager._seen48 |= bit;
                if (is_passable) {
                    TileManager._dirt48 &= ~bit;
                    var passy = Unit.pass[48];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt48 |= bit;
                    var passy = Unit.pass[48];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall48 |= bit;
                    Unit.pass[48].setCharAt(x, '3');
                }
                break;
            case 49:
                TileManager._seen49 |= bit;
                if (is_passable) {
                    TileManager._dirt49 &= ~bit;
                    var passy = Unit.pass[49];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt49 |= bit;
                    var passy = Unit.pass[49];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall49 |= bit;
                    Unit.pass[49].setCharAt(x, '3');
                }
                break;
            case 50:
                TileManager._seen50 |= bit;
                if (is_passable) {
                    TileManager._dirt50 &= ~bit;
                    var passy = Unit.pass[50];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt50 |= bit;
                    var passy = Unit.pass[50];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall50 |= bit;
                    Unit.pass[50].setCharAt(x, '3');
                }
                break;
            case 51:
                TileManager._seen51 |= bit;
                if (is_passable) {
                    TileManager._dirt51 &= ~bit;
                    var passy = Unit.pass[51];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt51 |= bit;
                    var passy = Unit.pass[51];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall51 |= bit;
                    Unit.pass[51].setCharAt(x, '3');
                }
                break;
            case 52:
                TileManager._seen52 |= bit;
                if (is_passable) {
                    TileManager._dirt52 &= ~bit;
                    var passy = Unit.pass[52];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt52 |= bit;
                    var passy = Unit.pass[52];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall52 |= bit;
                    Unit.pass[52].setCharAt(x, '3');
                }
                break;
            case 53:
                TileManager._seen53 |= bit;
                if (is_passable) {
                    TileManager._dirt53 &= ~bit;
                    var passy = Unit.pass[53];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt53 |= bit;
                    var passy = Unit.pass[53];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall53 |= bit;
                    Unit.pass[53].setCharAt(x, '3');
                }
                break;
            case 54:
                TileManager._seen54 |= bit;
                if (is_passable) {
                    TileManager._dirt54 &= ~bit;
                    var passy = Unit.pass[54];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt54 |= bit;
                    var passy = Unit.pass[54];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall54 |= bit;
                    Unit.pass[54].setCharAt(x, '3');
                }
                break;
            case 55:
                TileManager._seen55 |= bit;
                if (is_passable) {
                    TileManager._dirt55 &= ~bit;
                    var passy = Unit.pass[55];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt55 |= bit;
                    var passy = Unit.pass[55];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall55 |= bit;
                    Unit.pass[55].setCharAt(x, '3');
                }
                break;
            case 56:
                TileManager._seen56 |= bit;
                if (is_passable) {
                    TileManager._dirt56 &= ~bit;
                    var passy = Unit.pass[56];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt56 |= bit;
                    var passy = Unit.pass[56];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall56 |= bit;
                    Unit.pass[56].setCharAt(x, '3');
                }
                break;
            case 57:
                TileManager._seen57 |= bit;
                if (is_passable) {
                    TileManager._dirt57 &= ~bit;
                    var passy = Unit.pass[57];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt57 |= bit;
                    var passy = Unit.pass[57];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall57 |= bit;
                    Unit.pass[57].setCharAt(x, '3');
                }
                break;
            case 58:
                TileManager._seen58 |= bit;
                if (is_passable) {
                    TileManager._dirt58 &= ~bit;
                    var passy = Unit.pass[58];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt58 |= bit;
                    var passy = Unit.pass[58];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall58 |= bit;
                    Unit.pass[58].setCharAt(x, '3');
                }
                break;
            default:
                TileManager._seen59 |= bit;
                if (is_passable) {
                    TileManager._dirt59 &= ~bit;
                    var passy = Unit.pass[59];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt59 |= bit;
                    var passy = Unit.pass[59];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall59 |= bit;
                    Unit.pass[59].setCharAt(x, '3');
                }
                break;
        }
        if (map_info.isPassable()) {
            if (map_info.hasCheeseMine()) process_mine(x, y);

            if (map_info.getCheeseAmount() > 0) {
                char c = (char) (x << 6 | y);
                if (Unit.cheeses.indexOf(String.valueOf(c)) == -1) {
                    Unit.cheeses.append(c);
                }
            }

            if (map_info.getTrap() == TrapType.RAT_TRAP) {
                Combat.has_trap = true;
            }
        }
    }

    public static void process_basic(MapInfo map_info) {
        var loc = map_info.getMapLocation();
        int x = loc.x, y = loc.y;
        long bit = 1L << x;
        boolean is_passable = map_info.isPassable();
        switch (y) { 
            case 0:
                TileManager._seen0 |= bit;
                if (is_passable) {
                    TileManager._dirt0 &= ~bit;
                    var passy = Unit.pass[0];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt0 |= bit;
                    var passy = Unit.pass[0];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall0 |= bit;
                    Unit.pass[0].setCharAt(x, '3');
                }
                break;
            case 1:
                TileManager._seen1 |= bit;
                if (is_passable) {
                    TileManager._dirt1 &= ~bit;
                    var passy = Unit.pass[1];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt1 |= bit;
                    var passy = Unit.pass[1];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall1 |= bit;
                    Unit.pass[1].setCharAt(x, '3');
                }
                break;
            case 2:
                TileManager._seen2 |= bit;
                if (is_passable) {
                    TileManager._dirt2 &= ~bit;
                    var passy = Unit.pass[2];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt2 |= bit;
                    var passy = Unit.pass[2];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall2 |= bit;
                    Unit.pass[2].setCharAt(x, '3');
                }
                break;
            case 3:
                TileManager._seen3 |= bit;
                if (is_passable) {
                    TileManager._dirt3 &= ~bit;
                    var passy = Unit.pass[3];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt3 |= bit;
                    var passy = Unit.pass[3];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall3 |= bit;
                    Unit.pass[3].setCharAt(x, '3');
                }
                break;
            case 4:
                TileManager._seen4 |= bit;
                if (is_passable) {
                    TileManager._dirt4 &= ~bit;
                    var passy = Unit.pass[4];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt4 |= bit;
                    var passy = Unit.pass[4];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall4 |= bit;
                    Unit.pass[4].setCharAt(x, '3');
                }
                break;
            case 5:
                TileManager._seen5 |= bit;
                if (is_passable) {
                    TileManager._dirt5 &= ~bit;
                    var passy = Unit.pass[5];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt5 |= bit;
                    var passy = Unit.pass[5];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall5 |= bit;
                    Unit.pass[5].setCharAt(x, '3');
                }
                break;
            case 6:
                TileManager._seen6 |= bit;
                if (is_passable) {
                    TileManager._dirt6 &= ~bit;
                    var passy = Unit.pass[6];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt6 |= bit;
                    var passy = Unit.pass[6];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall6 |= bit;
                    Unit.pass[6].setCharAt(x, '3');
                }
                break;
            case 7:
                TileManager._seen7 |= bit;
                if (is_passable) {
                    TileManager._dirt7 &= ~bit;
                    var passy = Unit.pass[7];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt7 |= bit;
                    var passy = Unit.pass[7];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall7 |= bit;
                    Unit.pass[7].setCharAt(x, '3');
                }
                break;
            case 8:
                TileManager._seen8 |= bit;
                if (is_passable) {
                    TileManager._dirt8 &= ~bit;
                    var passy = Unit.pass[8];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt8 |= bit;
                    var passy = Unit.pass[8];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall8 |= bit;
                    Unit.pass[8].setCharAt(x, '3');
                }
                break;
            case 9:
                TileManager._seen9 |= bit;
                if (is_passable) {
                    TileManager._dirt9 &= ~bit;
                    var passy = Unit.pass[9];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt9 |= bit;
                    var passy = Unit.pass[9];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall9 |= bit;
                    Unit.pass[9].setCharAt(x, '3');
                }
                break;
            case 10:
                TileManager._seen10 |= bit;
                if (is_passable) {
                    TileManager._dirt10 &= ~bit;
                    var passy = Unit.pass[10];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt10 |= bit;
                    var passy = Unit.pass[10];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall10 |= bit;
                    Unit.pass[10].setCharAt(x, '3');
                }
                break;
            case 11:
                TileManager._seen11 |= bit;
                if (is_passable) {
                    TileManager._dirt11 &= ~bit;
                    var passy = Unit.pass[11];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt11 |= bit;
                    var passy = Unit.pass[11];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall11 |= bit;
                    Unit.pass[11].setCharAt(x, '3');
                }
                break;
            case 12:
                TileManager._seen12 |= bit;
                if (is_passable) {
                    TileManager._dirt12 &= ~bit;
                    var passy = Unit.pass[12];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt12 |= bit;
                    var passy = Unit.pass[12];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall12 |= bit;
                    Unit.pass[12].setCharAt(x, '3');
                }
                break;
            case 13:
                TileManager._seen13 |= bit;
                if (is_passable) {
                    TileManager._dirt13 &= ~bit;
                    var passy = Unit.pass[13];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt13 |= bit;
                    var passy = Unit.pass[13];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall13 |= bit;
                    Unit.pass[13].setCharAt(x, '3');
                }
                break;
            case 14:
                TileManager._seen14 |= bit;
                if (is_passable) {
                    TileManager._dirt14 &= ~bit;
                    var passy = Unit.pass[14];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt14 |= bit;
                    var passy = Unit.pass[14];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall14 |= bit;
                    Unit.pass[14].setCharAt(x, '3');
                }
                break;
            case 15:
                TileManager._seen15 |= bit;
                if (is_passable) {
                    TileManager._dirt15 &= ~bit;
                    var passy = Unit.pass[15];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt15 |= bit;
                    var passy = Unit.pass[15];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall15 |= bit;
                    Unit.pass[15].setCharAt(x, '3');
                }
                break;
            case 16:
                TileManager._seen16 |= bit;
                if (is_passable) {
                    TileManager._dirt16 &= ~bit;
                    var passy = Unit.pass[16];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt16 |= bit;
                    var passy = Unit.pass[16];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall16 |= bit;
                    Unit.pass[16].setCharAt(x, '3');
                }
                break;
            case 17:
                TileManager._seen17 |= bit;
                if (is_passable) {
                    TileManager._dirt17 &= ~bit;
                    var passy = Unit.pass[17];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt17 |= bit;
                    var passy = Unit.pass[17];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall17 |= bit;
                    Unit.pass[17].setCharAt(x, '3');
                }
                break;
            case 18:
                TileManager._seen18 |= bit;
                if (is_passable) {
                    TileManager._dirt18 &= ~bit;
                    var passy = Unit.pass[18];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt18 |= bit;
                    var passy = Unit.pass[18];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall18 |= bit;
                    Unit.pass[18].setCharAt(x, '3');
                }
                break;
            case 19:
                TileManager._seen19 |= bit;
                if (is_passable) {
                    TileManager._dirt19 &= ~bit;
                    var passy = Unit.pass[19];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt19 |= bit;
                    var passy = Unit.pass[19];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall19 |= bit;
                    Unit.pass[19].setCharAt(x, '3');
                }
                break;
            case 20:
                TileManager._seen20 |= bit;
                if (is_passable) {
                    TileManager._dirt20 &= ~bit;
                    var passy = Unit.pass[20];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt20 |= bit;
                    var passy = Unit.pass[20];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall20 |= bit;
                    Unit.pass[20].setCharAt(x, '3');
                }
                break;
            case 21:
                TileManager._seen21 |= bit;
                if (is_passable) {
                    TileManager._dirt21 &= ~bit;
                    var passy = Unit.pass[21];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt21 |= bit;
                    var passy = Unit.pass[21];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall21 |= bit;
                    Unit.pass[21].setCharAt(x, '3');
                }
                break;
            case 22:
                TileManager._seen22 |= bit;
                if (is_passable) {
                    TileManager._dirt22 &= ~bit;
                    var passy = Unit.pass[22];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt22 |= bit;
                    var passy = Unit.pass[22];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall22 |= bit;
                    Unit.pass[22].setCharAt(x, '3');
                }
                break;
            case 23:
                TileManager._seen23 |= bit;
                if (is_passable) {
                    TileManager._dirt23 &= ~bit;
                    var passy = Unit.pass[23];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt23 |= bit;
                    var passy = Unit.pass[23];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall23 |= bit;
                    Unit.pass[23].setCharAt(x, '3');
                }
                break;
            case 24:
                TileManager._seen24 |= bit;
                if (is_passable) {
                    TileManager._dirt24 &= ~bit;
                    var passy = Unit.pass[24];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt24 |= bit;
                    var passy = Unit.pass[24];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall24 |= bit;
                    Unit.pass[24].setCharAt(x, '3');
                }
                break;
            case 25:
                TileManager._seen25 |= bit;
                if (is_passable) {
                    TileManager._dirt25 &= ~bit;
                    var passy = Unit.pass[25];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt25 |= bit;
                    var passy = Unit.pass[25];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall25 |= bit;
                    Unit.pass[25].setCharAt(x, '3');
                }
                break;
            case 26:
                TileManager._seen26 |= bit;
                if (is_passable) {
                    TileManager._dirt26 &= ~bit;
                    var passy = Unit.pass[26];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt26 |= bit;
                    var passy = Unit.pass[26];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall26 |= bit;
                    Unit.pass[26].setCharAt(x, '3');
                }
                break;
            case 27:
                TileManager._seen27 |= bit;
                if (is_passable) {
                    TileManager._dirt27 &= ~bit;
                    var passy = Unit.pass[27];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt27 |= bit;
                    var passy = Unit.pass[27];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall27 |= bit;
                    Unit.pass[27].setCharAt(x, '3');
                }
                break;
            case 28:
                TileManager._seen28 |= bit;
                if (is_passable) {
                    TileManager._dirt28 &= ~bit;
                    var passy = Unit.pass[28];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt28 |= bit;
                    var passy = Unit.pass[28];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall28 |= bit;
                    Unit.pass[28].setCharAt(x, '3');
                }
                break;
            case 29:
                TileManager._seen29 |= bit;
                if (is_passable) {
                    TileManager._dirt29 &= ~bit;
                    var passy = Unit.pass[29];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt29 |= bit;
                    var passy = Unit.pass[29];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall29 |= bit;
                    Unit.pass[29].setCharAt(x, '3');
                }
                break;
            case 30:
                TileManager._seen30 |= bit;
                if (is_passable) {
                    TileManager._dirt30 &= ~bit;
                    var passy = Unit.pass[30];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt30 |= bit;
                    var passy = Unit.pass[30];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall30 |= bit;
                    Unit.pass[30].setCharAt(x, '3');
                }
                break;
            case 31:
                TileManager._seen31 |= bit;
                if (is_passable) {
                    TileManager._dirt31 &= ~bit;
                    var passy = Unit.pass[31];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt31 |= bit;
                    var passy = Unit.pass[31];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall31 |= bit;
                    Unit.pass[31].setCharAt(x, '3');
                }
                break;
            case 32:
                TileManager._seen32 |= bit;
                if (is_passable) {
                    TileManager._dirt32 &= ~bit;
                    var passy = Unit.pass[32];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt32 |= bit;
                    var passy = Unit.pass[32];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall32 |= bit;
                    Unit.pass[32].setCharAt(x, '3');
                }
                break;
            case 33:
                TileManager._seen33 |= bit;
                if (is_passable) {
                    TileManager._dirt33 &= ~bit;
                    var passy = Unit.pass[33];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt33 |= bit;
                    var passy = Unit.pass[33];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall33 |= bit;
                    Unit.pass[33].setCharAt(x, '3');
                }
                break;
            case 34:
                TileManager._seen34 |= bit;
                if (is_passable) {
                    TileManager._dirt34 &= ~bit;
                    var passy = Unit.pass[34];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt34 |= bit;
                    var passy = Unit.pass[34];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall34 |= bit;
                    Unit.pass[34].setCharAt(x, '3');
                }
                break;
            case 35:
                TileManager._seen35 |= bit;
                if (is_passable) {
                    TileManager._dirt35 &= ~bit;
                    var passy = Unit.pass[35];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt35 |= bit;
                    var passy = Unit.pass[35];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall35 |= bit;
                    Unit.pass[35].setCharAt(x, '3');
                }
                break;
            case 36:
                TileManager._seen36 |= bit;
                if (is_passable) {
                    TileManager._dirt36 &= ~bit;
                    var passy = Unit.pass[36];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt36 |= bit;
                    var passy = Unit.pass[36];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall36 |= bit;
                    Unit.pass[36].setCharAt(x, '3');
                }
                break;
            case 37:
                TileManager._seen37 |= bit;
                if (is_passable) {
                    TileManager._dirt37 &= ~bit;
                    var passy = Unit.pass[37];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt37 |= bit;
                    var passy = Unit.pass[37];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall37 |= bit;
                    Unit.pass[37].setCharAt(x, '3');
                }
                break;
            case 38:
                TileManager._seen38 |= bit;
                if (is_passable) {
                    TileManager._dirt38 &= ~bit;
                    var passy = Unit.pass[38];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt38 |= bit;
                    var passy = Unit.pass[38];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall38 |= bit;
                    Unit.pass[38].setCharAt(x, '3');
                }
                break;
            case 39:
                TileManager._seen39 |= bit;
                if (is_passable) {
                    TileManager._dirt39 &= ~bit;
                    var passy = Unit.pass[39];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt39 |= bit;
                    var passy = Unit.pass[39];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall39 |= bit;
                    Unit.pass[39].setCharAt(x, '3');
                }
                break;
            case 40:
                TileManager._seen40 |= bit;
                if (is_passable) {
                    TileManager._dirt40 &= ~bit;
                    var passy = Unit.pass[40];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt40 |= bit;
                    var passy = Unit.pass[40];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall40 |= bit;
                    Unit.pass[40].setCharAt(x, '3');
                }
                break;
            case 41:
                TileManager._seen41 |= bit;
                if (is_passable) {
                    TileManager._dirt41 &= ~bit;
                    var passy = Unit.pass[41];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt41 |= bit;
                    var passy = Unit.pass[41];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall41 |= bit;
                    Unit.pass[41].setCharAt(x, '3');
                }
                break;
            case 42:
                TileManager._seen42 |= bit;
                if (is_passable) {
                    TileManager._dirt42 &= ~bit;
                    var passy = Unit.pass[42];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt42 |= bit;
                    var passy = Unit.pass[42];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall42 |= bit;
                    Unit.pass[42].setCharAt(x, '3');
                }
                break;
            case 43:
                TileManager._seen43 |= bit;
                if (is_passable) {
                    TileManager._dirt43 &= ~bit;
                    var passy = Unit.pass[43];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt43 |= bit;
                    var passy = Unit.pass[43];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall43 |= bit;
                    Unit.pass[43].setCharAt(x, '3');
                }
                break;
            case 44:
                TileManager._seen44 |= bit;
                if (is_passable) {
                    TileManager._dirt44 &= ~bit;
                    var passy = Unit.pass[44];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt44 |= bit;
                    var passy = Unit.pass[44];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall44 |= bit;
                    Unit.pass[44].setCharAt(x, '3');
                }
                break;
            case 45:
                TileManager._seen45 |= bit;
                if (is_passable) {
                    TileManager._dirt45 &= ~bit;
                    var passy = Unit.pass[45];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt45 |= bit;
                    var passy = Unit.pass[45];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall45 |= bit;
                    Unit.pass[45].setCharAt(x, '3');
                }
                break;
            case 46:
                TileManager._seen46 |= bit;
                if (is_passable) {
                    TileManager._dirt46 &= ~bit;
                    var passy = Unit.pass[46];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt46 |= bit;
                    var passy = Unit.pass[46];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall46 |= bit;
                    Unit.pass[46].setCharAt(x, '3');
                }
                break;
            case 47:
                TileManager._seen47 |= bit;
                if (is_passable) {
                    TileManager._dirt47 &= ~bit;
                    var passy = Unit.pass[47];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt47 |= bit;
                    var passy = Unit.pass[47];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall47 |= bit;
                    Unit.pass[47].setCharAt(x, '3');
                }
                break;
            case 48:
                TileManager._seen48 |= bit;
                if (is_passable) {
                    TileManager._dirt48 &= ~bit;
                    var passy = Unit.pass[48];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt48 |= bit;
                    var passy = Unit.pass[48];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall48 |= bit;
                    Unit.pass[48].setCharAt(x, '3');
                }
                break;
            case 49:
                TileManager._seen49 |= bit;
                if (is_passable) {
                    TileManager._dirt49 &= ~bit;
                    var passy = Unit.pass[49];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt49 |= bit;
                    var passy = Unit.pass[49];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall49 |= bit;
                    Unit.pass[49].setCharAt(x, '3');
                }
                break;
            case 50:
                TileManager._seen50 |= bit;
                if (is_passable) {
                    TileManager._dirt50 &= ~bit;
                    var passy = Unit.pass[50];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt50 |= bit;
                    var passy = Unit.pass[50];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall50 |= bit;
                    Unit.pass[50].setCharAt(x, '3');
                }
                break;
            case 51:
                TileManager._seen51 |= bit;
                if (is_passable) {
                    TileManager._dirt51 &= ~bit;
                    var passy = Unit.pass[51];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt51 |= bit;
                    var passy = Unit.pass[51];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall51 |= bit;
                    Unit.pass[51].setCharAt(x, '3');
                }
                break;
            case 52:
                TileManager._seen52 |= bit;
                if (is_passable) {
                    TileManager._dirt52 &= ~bit;
                    var passy = Unit.pass[52];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt52 |= bit;
                    var passy = Unit.pass[52];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall52 |= bit;
                    Unit.pass[52].setCharAt(x, '3');
                }
                break;
            case 53:
                TileManager._seen53 |= bit;
                if (is_passable) {
                    TileManager._dirt53 &= ~bit;
                    var passy = Unit.pass[53];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt53 |= bit;
                    var passy = Unit.pass[53];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall53 |= bit;
                    Unit.pass[53].setCharAt(x, '3');
                }
                break;
            case 54:
                TileManager._seen54 |= bit;
                if (is_passable) {
                    TileManager._dirt54 &= ~bit;
                    var passy = Unit.pass[54];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt54 |= bit;
                    var passy = Unit.pass[54];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall54 |= bit;
                    Unit.pass[54].setCharAt(x, '3');
                }
                break;
            case 55:
                TileManager._seen55 |= bit;
                if (is_passable) {
                    TileManager._dirt55 &= ~bit;
                    var passy = Unit.pass[55];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt55 |= bit;
                    var passy = Unit.pass[55];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall55 |= bit;
                    Unit.pass[55].setCharAt(x, '3');
                }
                break;
            case 56:
                TileManager._seen56 |= bit;
                if (is_passable) {
                    TileManager._dirt56 &= ~bit;
                    var passy = Unit.pass[56];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt56 |= bit;
                    var passy = Unit.pass[56];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall56 |= bit;
                    Unit.pass[56].setCharAt(x, '3');
                }
                break;
            case 57:
                TileManager._seen57 |= bit;
                if (is_passable) {
                    TileManager._dirt57 &= ~bit;
                    var passy = Unit.pass[57];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt57 |= bit;
                    var passy = Unit.pass[57];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall57 |= bit;
                    Unit.pass[57].setCharAt(x, '3');
                }
                break;
            case 58:
                TileManager._seen58 |= bit;
                if (is_passable) {
                    TileManager._dirt58 &= ~bit;
                    var passy = Unit.pass[58];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt58 |= bit;
                    var passy = Unit.pass[58];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall58 |= bit;
                    Unit.pass[58].setCharAt(x, '3');
                }
                break;
            default:
                TileManager._seen59 |= bit;
                if (is_passable) {
                    TileManager._dirt59 &= ~bit;
                    var passy = Unit.pass[59];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '2':
                            passy.setCharAt(x, '1');
                    }
                } else if (map_info.isDirt()) {
                    TileManager._dirt59 |= bit;
                    var passy = Unit.pass[59];
                    switch (passy.charAt(x)) {
                        case '0':
                        case '1':
                            passy.setCharAt(x, '2');
                    }
                } else {
                    TileManager._wall59 |= bit;
                    Unit.pass[59].setCharAt(x, '3');
                }
                break;
        }
    }

    public static void update_home() {
        RobotInfo[] ally_infos = Unit.ally_infos;
        MapLocation[] kings = Unit.kings;
        ally_loop: for (int i = ally_infos.length; --i >= 0;) {
            RobotInfo ally_info = ally_infos[i];
            if (ally_info.getType() == UnitType.RAT_KING) {
                MapLocation cur = ally_info.getLocation();
                for (int j = 5; --j >= 0;) {
                    if (kings[j] != null && kings[j].isAdjacentTo(cur)) {
                        kings[j] = cur;
                        continue ally_loop;
                    }
                }
            }
        }
    }

    public static void process_mine(int x, int y) {
        int half_x = x >>> 1, half_y = y >>> 1;
        char c = (char) (half_x << 5 | half_y);
        String s = String.valueOf(c);
        StringBuilder mines = Unit.mines, mines_queue = Unit.mines_queue, cheeses = Unit.cheeses;
        int[] mines_visit_time = Unit.mines_visit_time;

        var mines_seen = EconHeuristic.mines_seen;
        int idx2 = mines_seen.indexOf(s);
        if (idx2 == -1) {
            EconHeuristic.time[mines_seen.length()] = 0;
            mines_seen.append(s);
        }

        int idx = mines.indexOf(s);
        if (idx == -1) {
            idx = mines_queue.indexOf(s);
            if (idx == -1) {
                mines_queue.append(c);

                int oppx, oppy;
                switch (Symmetry.symmetry) {
                    case 0:
                    case 3:
                        // Rotational
                        oppx = Unit.W / 2 - 1 - half_x;
                        oppy = Unit.H / 2 - 1 - half_y;
                        c = (char) (oppx << 5 | oppy);
                        s = String.valueOf(c);
                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                            Exploration.queue.append(c);
                        }
                        break;
                    case 1:
                        // Vertical
                        oppy = Unit.H / 2 - 1 - half_y;
                        c = (char) (half_x << 5 | oppy);
                        s = String.valueOf(c);
                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                            Exploration.queue.append(c);
                        }
                        break;
                    case 2:
                        // Horizontal
                        oppx = Unit.W / 2 - 1 - half_x;
                        c = (char) (oppx << 5 | half_y);
                        s = String.valueOf(c);
                        if (mines.indexOf(s) == -1 && mines_queue.indexOf(s) == -1) {
                            Exploration.queue.append(c);
                        }
                }
            }
        } else {
            mines_visit_time[idx] = Unit.rc.getRoundNum();
        }
    }

    public static void king_sense() throws GameActionException {
        RobotController rc = Unit.rc;
        MapInfo[] map_infos = rc.senseNearbyMapInfos();
        Unit.map_infos = map_infos;
        StringBuilder[] pass = Unit.pass;
        StringBuilder cheeses = Unit.cheeses;

        for (int i = cheeses.length(); --i >= 0; ) {
            int hash = cheeses.charAt(i);
            int x = hash >>> 6, y = hash & 63;
            MapLocation cur = new MapLocation(x, y);
            if (rc.canSenseLocation(cur) && rc.senseMapInfo(cur).getCheeseAmount() <= 0) {
                cheeses.deleteCharAt(i);
            }
        }

        MapInfo map_info;
        MapLocation loc;
        int x, y;
        long bit;
        for (int i = map_infos.length; --i >= 0;) {
            map_info = map_infos[i];
            loc = map_info.getMapLocation();
            x = loc.x;
            y = loc.y;
            bit = 1L << x;
            boolean is_passable = map_info.isPassable();
            switch (y) { 
                case 0:
                    TileManager._seen0 |= bit;
                    if (is_passable) { TileManager._dirt0 &= ~bit; pass[0].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt0 |= bit; pass[0].setCharAt(x, '2'); }
                    else { TileManager._wall0 |= bit; pass[0].setCharAt(x, '3'); }
                    break;
                case 1:
                    TileManager._seen1 |= bit;
                    if (is_passable) { TileManager._dirt1 &= ~bit; pass[1].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt1 |= bit; pass[1].setCharAt(x, '2'); }
                    else { TileManager._wall1 |= bit; pass[1].setCharAt(x, '3'); }
                    break;
                case 2:
                    TileManager._seen2 |= bit;
                    if (is_passable) { TileManager._dirt2 &= ~bit; pass[2].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt2 |= bit; pass[2].setCharAt(x, '2'); }
                    else { TileManager._wall2 |= bit; pass[2].setCharAt(x, '3'); }
                    break;
                case 3:
                    TileManager._seen3 |= bit;
                    if (is_passable) { TileManager._dirt3 &= ~bit; pass[3].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt3 |= bit; pass[3].setCharAt(x, '2'); }
                    else { TileManager._wall3 |= bit; pass[3].setCharAt(x, '3'); }
                    break;
                case 4:
                    TileManager._seen4 |= bit;
                    if (is_passable) { TileManager._dirt4 &= ~bit; pass[4].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt4 |= bit; pass[4].setCharAt(x, '2'); }
                    else { TileManager._wall4 |= bit; pass[4].setCharAt(x, '3'); }
                    break;
                case 5:
                    TileManager._seen5 |= bit;
                    if (is_passable) { TileManager._dirt5 &= ~bit; pass[5].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt5 |= bit; pass[5].setCharAt(x, '2'); }
                    else { TileManager._wall5 |= bit; pass[5].setCharAt(x, '3'); }
                    break;
                case 6:
                    TileManager._seen6 |= bit;
                    if (is_passable) { TileManager._dirt6 &= ~bit; pass[6].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt6 |= bit; pass[6].setCharAt(x, '2'); }
                    else { TileManager._wall6 |= bit; pass[6].setCharAt(x, '3'); }
                    break;
                case 7:
                    TileManager._seen7 |= bit;
                    if (is_passable) { TileManager._dirt7 &= ~bit; pass[7].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt7 |= bit; pass[7].setCharAt(x, '2'); }
                    else { TileManager._wall7 |= bit; pass[7].setCharAt(x, '3'); }
                    break;
                case 8:
                    TileManager._seen8 |= bit;
                    if (is_passable) { TileManager._dirt8 &= ~bit; pass[8].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt8 |= bit; pass[8].setCharAt(x, '2'); }
                    else { TileManager._wall8 |= bit; pass[8].setCharAt(x, '3'); }
                    break;
                case 9:
                    TileManager._seen9 |= bit;
                    if (is_passable) { TileManager._dirt9 &= ~bit; pass[9].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt9 |= bit; pass[9].setCharAt(x, '2'); }
                    else { TileManager._wall9 |= bit; pass[9].setCharAt(x, '3'); }
                    break;
                case 10:
                    TileManager._seen10 |= bit;
                    if (is_passable) { TileManager._dirt10 &= ~bit; pass[10].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt10 |= bit; pass[10].setCharAt(x, '2'); }
                    else { TileManager._wall10 |= bit; pass[10].setCharAt(x, '3'); }
                    break;
                case 11:
                    TileManager._seen11 |= bit;
                    if (is_passable) { TileManager._dirt11 &= ~bit; pass[11].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt11 |= bit; pass[11].setCharAt(x, '2'); }
                    else { TileManager._wall11 |= bit; pass[11].setCharAt(x, '3'); }
                    break;
                case 12:
                    TileManager._seen12 |= bit;
                    if (is_passable) { TileManager._dirt12 &= ~bit; pass[12].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt12 |= bit; pass[12].setCharAt(x, '2'); }
                    else { TileManager._wall12 |= bit; pass[12].setCharAt(x, '3'); }
                    break;
                case 13:
                    TileManager._seen13 |= bit;
                    if (is_passable) { TileManager._dirt13 &= ~bit; pass[13].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt13 |= bit; pass[13].setCharAt(x, '2'); }
                    else { TileManager._wall13 |= bit; pass[13].setCharAt(x, '3'); }
                    break;
                case 14:
                    TileManager._seen14 |= bit;
                    if (is_passable) { TileManager._dirt14 &= ~bit; pass[14].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt14 |= bit; pass[14].setCharAt(x, '2'); }
                    else { TileManager._wall14 |= bit; pass[14].setCharAt(x, '3'); }
                    break;
                case 15:
                    TileManager._seen15 |= bit;
                    if (is_passable) { TileManager._dirt15 &= ~bit; pass[15].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt15 |= bit; pass[15].setCharAt(x, '2'); }
                    else { TileManager._wall15 |= bit; pass[15].setCharAt(x, '3'); }
                    break;
                case 16:
                    TileManager._seen16 |= bit;
                    if (is_passable) { TileManager._dirt16 &= ~bit; pass[16].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt16 |= bit; pass[16].setCharAt(x, '2'); }
                    else { TileManager._wall16 |= bit; pass[16].setCharAt(x, '3'); }
                    break;
                case 17:
                    TileManager._seen17 |= bit;
                    if (is_passable) { TileManager._dirt17 &= ~bit; pass[17].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt17 |= bit; pass[17].setCharAt(x, '2'); }
                    else { TileManager._wall17 |= bit; pass[17].setCharAt(x, '3'); }
                    break;
                case 18:
                    TileManager._seen18 |= bit;
                    if (is_passable) { TileManager._dirt18 &= ~bit; pass[18].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt18 |= bit; pass[18].setCharAt(x, '2'); }
                    else { TileManager._wall18 |= bit; pass[18].setCharAt(x, '3'); }
                    break;
                case 19:
                    TileManager._seen19 |= bit;
                    if (is_passable) { TileManager._dirt19 &= ~bit; pass[19].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt19 |= bit; pass[19].setCharAt(x, '2'); }
                    else { TileManager._wall19 |= bit; pass[19].setCharAt(x, '3'); }
                    break;
                case 20:
                    TileManager._seen20 |= bit;
                    if (is_passable) { TileManager._dirt20 &= ~bit; pass[20].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt20 |= bit; pass[20].setCharAt(x, '2'); }
                    else { TileManager._wall20 |= bit; pass[20].setCharAt(x, '3'); }
                    break;
                case 21:
                    TileManager._seen21 |= bit;
                    if (is_passable) { TileManager._dirt21 &= ~bit; pass[21].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt21 |= bit; pass[21].setCharAt(x, '2'); }
                    else { TileManager._wall21 |= bit; pass[21].setCharAt(x, '3'); }
                    break;
                case 22:
                    TileManager._seen22 |= bit;
                    if (is_passable) { TileManager._dirt22 &= ~bit; pass[22].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt22 |= bit; pass[22].setCharAt(x, '2'); }
                    else { TileManager._wall22 |= bit; pass[22].setCharAt(x, '3'); }
                    break;
                case 23:
                    TileManager._seen23 |= bit;
                    if (is_passable) { TileManager._dirt23 &= ~bit; pass[23].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt23 |= bit; pass[23].setCharAt(x, '2'); }
                    else { TileManager._wall23 |= bit; pass[23].setCharAt(x, '3'); }
                    break;
                case 24:
                    TileManager._seen24 |= bit;
                    if (is_passable) { TileManager._dirt24 &= ~bit; pass[24].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt24 |= bit; pass[24].setCharAt(x, '2'); }
                    else { TileManager._wall24 |= bit; pass[24].setCharAt(x, '3'); }
                    break;
                case 25:
                    TileManager._seen25 |= bit;
                    if (is_passable) { TileManager._dirt25 &= ~bit; pass[25].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt25 |= bit; pass[25].setCharAt(x, '2'); }
                    else { TileManager._wall25 |= bit; pass[25].setCharAt(x, '3'); }
                    break;
                case 26:
                    TileManager._seen26 |= bit;
                    if (is_passable) { TileManager._dirt26 &= ~bit; pass[26].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt26 |= bit; pass[26].setCharAt(x, '2'); }
                    else { TileManager._wall26 |= bit; pass[26].setCharAt(x, '3'); }
                    break;
                case 27:
                    TileManager._seen27 |= bit;
                    if (is_passable) { TileManager._dirt27 &= ~bit; pass[27].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt27 |= bit; pass[27].setCharAt(x, '2'); }
                    else { TileManager._wall27 |= bit; pass[27].setCharAt(x, '3'); }
                    break;
                case 28:
                    TileManager._seen28 |= bit;
                    if (is_passable) { TileManager._dirt28 &= ~bit; pass[28].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt28 |= bit; pass[28].setCharAt(x, '2'); }
                    else { TileManager._wall28 |= bit; pass[28].setCharAt(x, '3'); }
                    break;
                case 29:
                    TileManager._seen29 |= bit;
                    if (is_passable) { TileManager._dirt29 &= ~bit; pass[29].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt29 |= bit; pass[29].setCharAt(x, '2'); }
                    else { TileManager._wall29 |= bit; pass[29].setCharAt(x, '3'); }
                    break;
                case 30:
                    TileManager._seen30 |= bit;
                    if (is_passable) { TileManager._dirt30 &= ~bit; pass[30].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt30 |= bit; pass[30].setCharAt(x, '2'); }
                    else { TileManager._wall30 |= bit; pass[30].setCharAt(x, '3'); }
                    break;
                case 31:
                    TileManager._seen31 |= bit;
                    if (is_passable) { TileManager._dirt31 &= ~bit; pass[31].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt31 |= bit; pass[31].setCharAt(x, '2'); }
                    else { TileManager._wall31 |= bit; pass[31].setCharAt(x, '3'); }
                    break;
                case 32:
                    TileManager._seen32 |= bit;
                    if (is_passable) { TileManager._dirt32 &= ~bit; pass[32].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt32 |= bit; pass[32].setCharAt(x, '2'); }
                    else { TileManager._wall32 |= bit; pass[32].setCharAt(x, '3'); }
                    break;
                case 33:
                    TileManager._seen33 |= bit;
                    if (is_passable) { TileManager._dirt33 &= ~bit; pass[33].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt33 |= bit; pass[33].setCharAt(x, '2'); }
                    else { TileManager._wall33 |= bit; pass[33].setCharAt(x, '3'); }
                    break;
                case 34:
                    TileManager._seen34 |= bit;
                    if (is_passable) { TileManager._dirt34 &= ~bit; pass[34].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt34 |= bit; pass[34].setCharAt(x, '2'); }
                    else { TileManager._wall34 |= bit; pass[34].setCharAt(x, '3'); }
                    break;
                case 35:
                    TileManager._seen35 |= bit;
                    if (is_passable) { TileManager._dirt35 &= ~bit; pass[35].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt35 |= bit; pass[35].setCharAt(x, '2'); }
                    else { TileManager._wall35 |= bit; pass[35].setCharAt(x, '3'); }
                    break;
                case 36:
                    TileManager._seen36 |= bit;
                    if (is_passable) { TileManager._dirt36 &= ~bit; pass[36].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt36 |= bit; pass[36].setCharAt(x, '2'); }
                    else { TileManager._wall36 |= bit; pass[36].setCharAt(x, '3'); }
                    break;
                case 37:
                    TileManager._seen37 |= bit;
                    if (is_passable) { TileManager._dirt37 &= ~bit; pass[37].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt37 |= bit; pass[37].setCharAt(x, '2'); }
                    else { TileManager._wall37 |= bit; pass[37].setCharAt(x, '3'); }
                    break;
                case 38:
                    TileManager._seen38 |= bit;
                    if (is_passable) { TileManager._dirt38 &= ~bit; pass[38].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt38 |= bit; pass[38].setCharAt(x, '2'); }
                    else { TileManager._wall38 |= bit; pass[38].setCharAt(x, '3'); }
                    break;
                case 39:
                    TileManager._seen39 |= bit;
                    if (is_passable) { TileManager._dirt39 &= ~bit; pass[39].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt39 |= bit; pass[39].setCharAt(x, '2'); }
                    else { TileManager._wall39 |= bit; pass[39].setCharAt(x, '3'); }
                    break;
                case 40:
                    TileManager._seen40 |= bit;
                    if (is_passable) { TileManager._dirt40 &= ~bit; pass[40].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt40 |= bit; pass[40].setCharAt(x, '2'); }
                    else { TileManager._wall40 |= bit; pass[40].setCharAt(x, '3'); }
                    break;
                case 41:
                    TileManager._seen41 |= bit;
                    if (is_passable) { TileManager._dirt41 &= ~bit; pass[41].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt41 |= bit; pass[41].setCharAt(x, '2'); }
                    else { TileManager._wall41 |= bit; pass[41].setCharAt(x, '3'); }
                    break;
                case 42:
                    TileManager._seen42 |= bit;
                    if (is_passable) { TileManager._dirt42 &= ~bit; pass[42].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt42 |= bit; pass[42].setCharAt(x, '2'); }
                    else { TileManager._wall42 |= bit; pass[42].setCharAt(x, '3'); }
                    break;
                case 43:
                    TileManager._seen43 |= bit;
                    if (is_passable) { TileManager._dirt43 &= ~bit; pass[43].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt43 |= bit; pass[43].setCharAt(x, '2'); }
                    else { TileManager._wall43 |= bit; pass[43].setCharAt(x, '3'); }
                    break;
                case 44:
                    TileManager._seen44 |= bit;
                    if (is_passable) { TileManager._dirt44 &= ~bit; pass[44].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt44 |= bit; pass[44].setCharAt(x, '2'); }
                    else { TileManager._wall44 |= bit; pass[44].setCharAt(x, '3'); }
                    break;
                case 45:
                    TileManager._seen45 |= bit;
                    if (is_passable) { TileManager._dirt45 &= ~bit; pass[45].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt45 |= bit; pass[45].setCharAt(x, '2'); }
                    else { TileManager._wall45 |= bit; pass[45].setCharAt(x, '3'); }
                    break;
                case 46:
                    TileManager._seen46 |= bit;
                    if (is_passable) { TileManager._dirt46 &= ~bit; pass[46].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt46 |= bit; pass[46].setCharAt(x, '2'); }
                    else { TileManager._wall46 |= bit; pass[46].setCharAt(x, '3'); }
                    break;
                case 47:
                    TileManager._seen47 |= bit;
                    if (is_passable) { TileManager._dirt47 &= ~bit; pass[47].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt47 |= bit; pass[47].setCharAt(x, '2'); }
                    else { TileManager._wall47 |= bit; pass[47].setCharAt(x, '3'); }
                    break;
                case 48:
                    TileManager._seen48 |= bit;
                    if (is_passable) { TileManager._dirt48 &= ~bit; pass[48].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt48 |= bit; pass[48].setCharAt(x, '2'); }
                    else { TileManager._wall48 |= bit; pass[48].setCharAt(x, '3'); }
                    break;
                case 49:
                    TileManager._seen49 |= bit;
                    if (is_passable) { TileManager._dirt49 &= ~bit; pass[49].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt49 |= bit; pass[49].setCharAt(x, '2'); }
                    else { TileManager._wall49 |= bit; pass[49].setCharAt(x, '3'); }
                    break;
                case 50:
                    TileManager._seen50 |= bit;
                    if (is_passable) { TileManager._dirt50 &= ~bit; pass[50].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt50 |= bit; pass[50].setCharAt(x, '2'); }
                    else { TileManager._wall50 |= bit; pass[50].setCharAt(x, '3'); }
                    break;
                case 51:
                    TileManager._seen51 |= bit;
                    if (is_passable) { TileManager._dirt51 &= ~bit; pass[51].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt51 |= bit; pass[51].setCharAt(x, '2'); }
                    else { TileManager._wall51 |= bit; pass[51].setCharAt(x, '3'); }
                    break;
                case 52:
                    TileManager._seen52 |= bit;
                    if (is_passable) { TileManager._dirt52 &= ~bit; pass[52].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt52 |= bit; pass[52].setCharAt(x, '2'); }
                    else { TileManager._wall52 |= bit; pass[52].setCharAt(x, '3'); }
                    break;
                case 53:
                    TileManager._seen53 |= bit;
                    if (is_passable) { TileManager._dirt53 &= ~bit; pass[53].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt53 |= bit; pass[53].setCharAt(x, '2'); }
                    else { TileManager._wall53 |= bit; pass[53].setCharAt(x, '3'); }
                    break;
                case 54:
                    TileManager._seen54 |= bit;
                    if (is_passable) { TileManager._dirt54 &= ~bit; pass[54].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt54 |= bit; pass[54].setCharAt(x, '2'); }
                    else { TileManager._wall54 |= bit; pass[54].setCharAt(x, '3'); }
                    break;
                case 55:
                    TileManager._seen55 |= bit;
                    if (is_passable) { TileManager._dirt55 &= ~bit; pass[55].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt55 |= bit; pass[55].setCharAt(x, '2'); }
                    else { TileManager._wall55 |= bit; pass[55].setCharAt(x, '3'); }
                    break;
                case 56:
                    TileManager._seen56 |= bit;
                    if (is_passable) { TileManager._dirt56 &= ~bit; pass[56].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt56 |= bit; pass[56].setCharAt(x, '2'); }
                    else { TileManager._wall56 |= bit; pass[56].setCharAt(x, '3'); }
                    break;
                case 57:
                    TileManager._seen57 |= bit;
                    if (is_passable) { TileManager._dirt57 &= ~bit; pass[57].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt57 |= bit; pass[57].setCharAt(x, '2'); }
                    else { TileManager._wall57 |= bit; pass[57].setCharAt(x, '3'); }
                    break;
                case 58:
                    TileManager._seen58 |= bit;
                    if (is_passable) { TileManager._dirt58 &= ~bit; pass[58].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt58 |= bit; pass[58].setCharAt(x, '2'); }
                    else { TileManager._wall58 |= bit; pass[58].setCharAt(x, '3'); }
                    break;
                default:
                    TileManager._seen59 |= bit;
                    if (is_passable) { TileManager._dirt59 &= ~bit; pass[59].setCharAt(x, '1'); }
                    else if (map_info.isDirt()) { TileManager._dirt59 |= bit; pass[59].setCharAt(x, '2'); }
                    else { TileManager._wall59 |= bit; pass[59].setCharAt(x, '3'); }
                    break;
            }

            if (is_passable) {
                if (map_info.hasCheeseMine()) {
                    process_mine(x, y);
                }

                if (map_info.getCheeseAmount() > 0) {
                    char c = (char) (x << 6 | y);
                    if (cheeses.indexOf(String.valueOf(c)) == -1) {
                        cheeses.append(c);
                    }
                }
            }
        }

        Unit.ally_infos = rc.senseNearbyRobots(-1, rc.getTeam());
        Unit.enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

        Exploration.update();
    }
}