package naiverush;

import battlecode.common.*;

import java.util.Map;

public class BabyRat {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        Sensing.update_home();
        Communications.read_array();
        Communications.broadcast_queue();

        if (rc.isBeingCarried()) {
            return;
        }

        Bfs.compute_pass();
        long[] r = Bfs.compute_reach(Bfs.pass0, Bfs.pass1);
        Bfs.reach0 = r[0];
        Bfs.reach1 = r[1];

        int w = Unit.W;
        int h = Unit.H;
        int hx = Unit.home.x;
        int hy = Unit.home.y;
        MapLocation enemy_king = new MapLocation(w - hx, h - hy);
        if(hx >= Unit.W / 2) enemy_king = enemy_king.add(Direction.WEST).add(Direction.WEST);
        else enemy_king = enemy_king.add(Direction.WEST);
        if(hy >= Unit.H / 2) enemy_king = enemy_king.add(Direction.SOUTH);
        else enemy_king = enemy_king.add(Direction.SOUTH).add(Direction.SOUTH);

        RobotInfo[] enemy_infos = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        for(RobotInfo enemy_info : enemy_infos) {
            if(enemy_info.getType() == UnitType.RAT_KING) {
                enemy_king = enemy_info.getLocation();
            }
        }

        if(rc.canAttack(enemy_king.add(enemy_king.directionTo(loc)), 5) && rc.getAllCheese() >= 5) {
            rc.attack(enemy_king.add(enemy_king.directionTo(loc)), 5);
        }

        rc.setIndicatorDot(enemy_king, 0, 255, 0);

        MapLocation attack_position = enemy_king;
        if(enemy_king.x >= Unit.W / 2) attack_position = attack_position.add(Direction.WEST).add(Direction.WEST);
        else attack_position = attack_position.add(Direction.EAST).add(Direction.EAST);
        if(enemy_king.y >= Unit.H / 2) attack_position = attack_position.add(Direction.SOUTH).add(Direction.SOUTH);
        else attack_position = attack_position.add(Direction.NORTH).add(Direction.NORTH);
        thing: {
            if (loc.distanceSquaredTo(enemy_king) <= 8) {
                Direction one = (enemy_king.x >= Unit.W/2 ? Direction.WEST : Direction.EAST);
                Direction two = (enemy_king.y >= Unit.H/2 ? Direction.NORTH : Direction.SOUTH);

                MapLocation temp = loc.add(one);
                if (rc.canMove(one) && temp.distanceSquaredTo(enemy_king) <= 8) {
                    rc.move(one);
                    break thing;
                }
                temp = loc.add(two);
                if (rc.canMove(two) && temp.distanceSquaredTo(enemy_king) <= 8) {
                    rc.move(two);
                    break thing;
                }
            }
            else {
                Unit.nav.move(attack_position);
            }
        }

        if(rc.canTurn() && loc.directionTo(enemy_king) != Direction.CENTER) {
            rc.turn(loc.directionTo(enemy_king));
        }
        if (rc.getAllCheese() >= 2) {
            if (rc.canAttack(enemy_king.add(enemy_king.directionTo(loc)), 2)) {
                rc.attack(enemy_king.add(enemy_king.directionTo(loc)), 2);
            }
        }
        if (rc.canAttack(enemy_king.add(enemy_king.directionTo(loc)))) {
            rc.attack(enemy_king.add(enemy_king.directionTo(loc)));
        }
    }
}
