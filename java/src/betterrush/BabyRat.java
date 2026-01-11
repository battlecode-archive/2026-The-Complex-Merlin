package betterrush;

import battlecode.common.*;

public class BabyRat {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        Communications.read_array();

        if(Unit.num_kings > 0) {
            Sensing.update_home();
        }

        MapLocation[] kings = Unit.kings;
        MapLocation closest_king = kings[0];
        for(int i = 1; i < 5; i++) {
            MapLocation cur = kings[i];
            if (cur != null) {
                if (closest_king == null || loc.distanceSquaredTo(kings[i]) < loc.distanceSquaredTo(closest_king)) {
                    closest_king = kings[i];
                }
            }
        }
        Unit.closest_king = closest_king;
        if(closest_king == null) return;

        Communications.broadcast_queue();
        Symmetry.update_mines();

        if (rc.isBeingCarried()) {
            return;
        }

        MoreKings.build_king_if_good();

        long[] r = Bfs.compute_reach(Bfs.pass0, Bfs.pass1);
        Bfs.reach0 = r[0];
        Bfs.reach1 = r[1];
        Movement.urgent = false;

        Throwing.compute_throw_locs();
        Combat.handle_throwing();

        int cat_urgency = AttackCat.cat_urgency();
        if (!rc.isCooperation() && cat_urgency >= 2 && loc.distanceSquaredTo(AttackCat.cat_loc) <= 10) {
            AttackCat.feed_cat();
            return;
        }

        boolean bully = true;
        if (!rc.isCooperation() || bully) {
            Combat.detect_enemies();
            MapLocation enemy_target = Unit.enemy_target;
            if(enemy_target != null) Combat.try_pick_up_enemy(enemy_target, false);
            if(Unit.throw_target != null && rc.getCarrying() == null) {
                MapLocation potential_throw = loc.add(loc.directionTo(Unit.wall_target));
                if(rc.canSenseLocation(potential_throw)) {
                    if (rc.senseRobotAtLocation(potential_throw) != null
                            && rc.senseRobotAtLocation(potential_throw).getTeam() == rc.getTeam().opponent()) {
                        Unit.enemy_target = potential_throw;
                        if (rc.canSenseLocation(Unit.enemy_target) && rc.senseRobotAtLocation(Unit.enemy_target) == null) throw new Exception("Bad");
                    }
                    Unit.throw_target = null;
                    Unit.wall_target = null;
                }
            }

            if(enemy_target != null && enemy_target.distanceSquaredTo(closest_king) <= 8
                && loc.distanceSquaredTo(enemy_target) <= 10) {
                Combat.attack_enemy();
                Combat.handle_throwing();
                return;
            }
        }

        RobotInfo carrying = rc.getCarrying();

        int turns_trying = (rc.getRoundNum() - Unit.make_king_start_time);
        float scale = (Unit.W * Unit.H) / (30 * 30);
        int new_king_radius = (int)(scale * (float)(16 + turns_trying * turns_trying));
        if(rc.getRoundNum() > 1900) new_king_radius = (int)(scale * (float)(64 + 4 * turns_trying * turns_trying));
        if(rc.getRoundNum() > 1950) new_king_radius = 10000;

        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        RobotInfo cat_info = null;
        if (Unit.cat_infos.length > 0) cat_info = Unit.cat_infos[0];

        if (Unit.enemy_target != null) {
            Combat.attack_enemy();
            Unit.explore_last_gain = rc.getRoundNum();
        } else {

                if (Unit.explore_target != null) {
                    if (loc.distanceSquaredTo(Unit.explore_target) <= 3) {
                        Unit.explore_target = null;
                    }
                }

                if (Unit.explore_target == null) {
                    Unit.explore_target = Exploration.random_target();
                    Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                    Unit.explore_last_gain = rc.getRoundNum();
                }

                Unit.nav.move(Unit.explore_target);
                rc.setIndicatorLine(loc, Unit.explore_target, 255, 0, 0);
                if (rc.getLocation().distanceSquaredTo(Unit.explore_target) < Unit.bestdist) {
                    Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                    Unit.explore_last_gain = rc.getRoundNum();
                } else if (rc.getRoundNum() - Unit.explore_last_gain > 800) {
                    Unit.explore_target = null;
                }
        }

        Terraform.clear_surroundings();

        loc = rc.getLocation();
        if (rc.canTurn()) {
            if(Unit.throw_target != null) {
//                rc.setIndicatorLine(loc, Unit.wall_target, 0, 0, 0);
                Unit.debug("Wall " + Unit.wall_target);
                Direction dir = loc.directionTo(Unit.wall_target);
                if(dir != Direction.CENTER) {
                    rc.turn(dir);
                }
            } else if (Unit.enemy_target != null) {
                Direction dir = loc.directionTo(Unit.enemy_target);
                if (dir != Direction.CENTER) {
                    rc.turn(loc.directionTo(Unit.enemy_target));
                }
            } else if (!Movement.urgent) {
                Unit.debug("Yeah not urgent");
                rc.turn(rc.getDirection().rotateLeft().rotateLeft());
            }
        }
    }
}
