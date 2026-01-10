package oldkingform;

import battlecode.common.*;
import lactosetolerantalexa.*;
import lactosetolerantalexa.Bfs;
import lactosetolerantalexa.Combat;
import lactosetolerantalexa.Rng;
import lactosetolerantalexa.Stats;
import lactosetolerantalexa.Unit;

public class BabyRat {
    public static void run() throws Exception {
        RobotController rc = lactosetolerantalexa.Unit.rc;
        MapLocation loc = rc.getLocation();

        Communications.read_array();
        Sensing.update_home();
        Communications.broadcast_queue();

        if (rc.isBeingCarried()) {
            return;
        }

        long[] r = lactosetolerantalexa.Bfs.compute_reach(lactosetolerantalexa.Bfs.pass0, lactosetolerantalexa.Bfs.pass1);
        lactosetolerantalexa.Bfs.reach0 = r[0];
        lactosetolerantalexa.Bfs.reach1 = r[1];
        Movement.urgent = false;

        lactosetolerantalexa.Combat.handle_throwing();

        int cat_urgency = AttackCat.cat_urgency();
        if (!rc.isCooperation() && cat_urgency >= 2 && loc.distanceSquaredTo(AttackCat.cat_loc) <= 10) {
            AttackCat.feed_cat();
            return;
        }

        boolean bully = false;
        if (!rc.isCooperation() || bully) {
            lactosetolerantalexa.Combat.detect_enemies();
            MapLocation enemy_target = lactosetolerantalexa.Unit.enemy_target;
            if(enemy_target != null) lactosetolerantalexa.Combat.try_pick_up_enemy(enemy_target);
            if(lactosetolerantalexa.Unit.throw_target != null && rc.getCarrying() == null) {
                MapLocation potential_throw = loc.add(loc.directionTo(lactosetolerantalexa.Unit.wall_target));
                if(rc.canSenseLocation(potential_throw)) {
                    if (rc.senseRobotAtLocation(potential_throw) != null
                            && rc.senseRobotAtLocation(potential_throw).getTeam() == rc.getTeam().opponent()) {
                        lactosetolerantalexa.Unit.enemy_target = potential_throw;
                    }
                    lactosetolerantalexa.Unit.throw_target = null;
                    lactosetolerantalexa.Unit.wall_target = null;
                }
            }

            if(enemy_target != null && enemy_target.distanceSquaredTo(lactosetolerantalexa.Unit.home) <= 8
                && loc.distanceSquaredTo(enemy_target) <= 10) {
                lactosetolerantalexa.Combat.attack_enemy();
                lactosetolerantalexa.Combat.handle_throwing();
                return;
            }
        }

        if (!rc.isCooperation() && AttackCat.cat_urgency() >= 1) {
            AttackCat.feed_cat();
            return;
        }

        CheeseTransfer.pick_or_give_cheese();

        Economy.process_cheese();
        int raw_cheese = rc.getRawCheese();

        StringBuilder cheeses = lactosetolerantalexa.Unit.cheeses;

        int cheese_limit = 60;
        cheese_limit += Math.min(100, (rc.getGlobalCheese() - 2500) / 20);
        cheese_limit -= Math.max(0, (500 - rc.getGlobalCheese()) / 10);
        cheese_limit += cheeses.length() * 3;
        if(!rc.isCooperation()) {
            cheese_limit -= Math.max(0, (int) ((100 - rc.getHealth()) * 0.6));
        }
        if (cheese_limit < 20) {
            cheese_limit = 20;
        }
        if(cheese_limit > 160) {
            cheese_limit = 160;
        }
        RobotInfo carrying = rc.getCarrying();

        Endgame.update();

        lactosetolerantalexa.Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        RobotInfo cat_info = null;
        if (lactosetolerantalexa.Unit.cat_infos.length > 0) cat_info = lactosetolerantalexa.Unit.cat_infos[0];

        if (cat_info != null &&
            (rc.getGlobalCheese() >= 3000 - rc.getRoundNum() * 2 || AttackCat.urgent_attack(cat_info))) {
            AttackCat.attack_cat(cat_info);
        } else if (lactosetolerantalexa.Unit.danger != null) {
            lactosetolerantalexa.Combat.attack_danger();
            lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
        } else if (carrying != null && carrying.team != rc.getTeam()) {
            lactosetolerantalexa.Unit.debug("Throw target " + lactosetolerantalexa.Unit.throw_target);
            lactosetolerantalexa.Unit.debug("Wall target " + lactosetolerantalexa.Unit.wall_target);
            if (lactosetolerantalexa.Unit.throw_target != null) {
                lactosetolerantalexa.Unit.nav.move(lactosetolerantalexa.Unit.throw_target);
            }
            lactosetolerantalexa.Combat.handle_throwing();
            lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
        } else if (lactosetolerantalexa.Unit.enemy_target != null && rc.getGlobalCheese() >= 1000) {
            Combat.attack_enemy();
            lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
        } else if (Endgame.is_centre) {
            Communications.gather();
            if (rc.canBecomeRatKing()) {
                rc.becomeRatKing();
                lactosetolerantalexa.Unit.born_turn = rc.getRoundNum();
                rc.writeSharedArray(61, 0);
                lactosetolerantalexa.Unit.debug(rc.readSharedArray(61));
                return;
            }
        } else if (Endgame.new_king != null) {
            if (!lactosetolerantalexa.Bfs.move(Endgame.new_king)) {
                lactosetolerantalexa.Unit.nav.move(Endgame.new_king);
            }
        } else if (Endgame.good_loc()) {
            Communications.gather();
            lactosetolerantalexa.Unit.debug(rc.getLocation());
        } else if (Endgame.active()) {
            lactosetolerantalexa.Unit.nav.move(lactosetolerantalexa.Unit.home);
            Endgame.did_gather = false;
        } else if (raw_cheese >= cheese_limit || (lactosetolerantalexa.Unit.cheese_target == null && raw_cheese >= 40 * rc.getHealth() / 100)) {
            lactosetolerantalexa.Unit.debug("go home");
            if (loc.distanceSquaredTo(lactosetolerantalexa.Unit.home) > 8) {
                Movement.urgent = true;
                lactosetolerantalexa.Unit.nav.move(lactosetolerantalexa.Unit.home);
                lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
            }

            loc = rc.getLocation();
            if (loc.distanceSquaredTo(lactosetolerantalexa.Unit.home) <= 20) {
                Direction dir = loc.directionTo(lactosetolerantalexa.Unit.home);
                if (rc.canTurn() && rc.getDirection() != dir) {
                    rc.turn(dir);
                }
            }
        } else {
            if (rc.getRoundNum() == lactosetolerantalexa.Unit.born_turn) {
                if (lactosetolerantalexa.Unit.cost_when_born >= 30) {
                    Economy.dissatisfaction = 90;
                }
            }

            if (rc.getRoundNum() - lactosetolerantalexa.Unit.start_time > 40) {
                lactosetolerantalexa.Unit.cheese_target = null;
            }

            for (int i = cheeses.length();;) {
                if (lactosetolerantalexa.Unit.cheese_target != null) {
                    if (rc.canSenseLocation(lactosetolerantalexa.Unit.cheese_target)) {
                        if (rc.senseMapInfo(lactosetolerantalexa.Unit.cheese_target).getCheeseAmount() == 0) {
                            lactosetolerantalexa.Unit.cheese_target = null;
                        }
                    }

                    if (lactosetolerantalexa.Unit.cheese_target != null) break;
                }

                if (i == 0) break;
                --i;
                int hash = cheeses.charAt(i);

                lactosetolerantalexa.Unit.cheese_target = new MapLocation(hash >> 6, hash & 63);
                if (lactosetolerantalexa.Unit.cheese_target.distanceSquaredTo(loc) > 50) {
                    lactosetolerantalexa.Unit.cheese_target = null;
                    cheeses.deleteCharAt(i);
                } else {
                    lactosetolerantalexa.Unit.start_time = rc.getRoundNum();
                }
            }

            if (rc.isMovementReady()) {
                long[] mask = lactosetolerantalexa.Bfs.compute_adj_mask(cheeses);
                long m0 = mask[0], m1 = mask[1];

                if ((m0 & lactosetolerantalexa.Bfs.reach0) + (m1 & lactosetolerantalexa.Bfs.reach1) == 0) {
                    lactosetolerantalexa.Bfs.compute_dirtless();
                    r = lactosetolerantalexa.Bfs.compute_reach(lactosetolerantalexa.Bfs.dirtless0, lactosetolerantalexa.Bfs.dirtless1);
                    if ((m0 & r[0]) + (m1 & r[1]) > 0) {
//                        System.out.println("grr");
                        Stats.cortisol = 20;
                    }
                }

                if (Bfs.move(m0, m1, false)) {
                    lactosetolerantalexa.Unit.nav.reset();
                } else if (lactosetolerantalexa.Unit.cheese_target != null) {
                    rc.setIndicatorLine(loc, lactosetolerantalexa.Unit.cheese_target, 255, 255, 0);
                    lactosetolerantalexa.Unit.nav.move(lactosetolerantalexa.Unit.cheese_target);
                } else {
                    if (lactosetolerantalexa.Unit.explore_target != null) {
                        if (loc.distanceSquaredTo(lactosetolerantalexa.Unit.explore_target) <= 3) {
                            lactosetolerantalexa.Unit.explore_target = null;
                        }
                    }

                    if (lactosetolerantalexa.Unit.explore_target == null) {
                        if (Economy.dissatisfaction <= 30 &&
                            !(rc.getRoundNum() <= 150 && rc.getGlobalCheese() >= 1500)) {
                            int cnt = 0;
                            for (int i = 0; i < lactosetolerantalexa.Unit.mines.length(); i++) {
                                if (rc.getRoundNum() - lactosetolerantalexa.Unit.mines_visit_time[i] >= 30) {
                                    cnt++;
                                }
                            }
                            if (cnt > 0) {
                                int num = (Rng.xss() % cnt) + 1;
                                for (int i = 0; i < lactosetolerantalexa.Unit.mines.length(); i++) {
                                    if (rc.getRoundNum() - lactosetolerantalexa.Unit.mines_visit_time[i] >= 30) {
                                        num--;
                                    }
                                    if (num == 0) {
                                        int hash = lactosetolerantalexa.Unit.mines.charAt(i);
                                        int x = hash >>> 5 << 1;
                                        int y = (hash & 31) << 1;
                                        lactosetolerantalexa.Unit.explore_target = new MapLocation(x, y);
                                        lactosetolerantalexa.Unit.bestdist = rc.getLocation().distanceSquaredTo(lactosetolerantalexa.Unit.explore_target);
                                        lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
                                        break;
                                    }
                                }
                            }
                        } else {
                            Economy.dissatisfaction -= 30;
                            if (Economy.dissatisfaction < 0) Economy.dissatisfaction = 0;
                        }
                    }

                    if (lactosetolerantalexa.Unit.explore_target == null) {
                        lactosetolerantalexa.Unit.explore_target = Exploration.random_target();
                        lactosetolerantalexa.Unit.bestdist = rc.getLocation().distanceSquaredTo(lactosetolerantalexa.Unit.explore_target);
                        lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
                    }

                    lactosetolerantalexa.Unit.nav.move(lactosetolerantalexa.Unit.explore_target);
                    rc.setIndicatorLine(loc, lactosetolerantalexa.Unit.explore_target, 255, 0, 0);
                    if (rc.getLocation().distanceSquaredTo(lactosetolerantalexa.Unit.explore_target) < lactosetolerantalexa.Unit.bestdist) {
                        lactosetolerantalexa.Unit.bestdist = rc.getLocation().distanceSquaredTo(lactosetolerantalexa.Unit.explore_target);
                        lactosetolerantalexa.Unit.explore_last_gain = rc.getRoundNum();
                    } else if (rc.getRoundNum() - lactosetolerantalexa.Unit.explore_last_gain > 80) {
                        lactosetolerantalexa.Unit.explore_target = null;
                    }
                }
            }
        }

        Terraform.clear_surroundings();

        loc = rc.getLocation();
        if (rc.canTurn()) {
            if(cat_info != null) {
                if(loc.directionTo(cat_info.getLocation()) != Direction.CENTER) {
                    rc.turn(loc.directionTo(cat_info.getLocation()));
                }
            } else if (lactosetolerantalexa.Unit.danger != null) {
                rc.turn(loc.directionTo(lactosetolerantalexa.Unit.danger));
            } else if(lactosetolerantalexa.Unit.throw_target != null) {
//                rc.setIndicatorLine(loc, Unit.wall_target, 0, 0, 0);
                lactosetolerantalexa.Unit.debug("Wall " + lactosetolerantalexa.Unit.wall_target);
                Direction dir = loc.directionTo(lactosetolerantalexa.Unit.wall_target);
                if(dir != Direction.CENTER) {
                    rc.turn(dir);
                }
            } else if (lactosetolerantalexa.Unit.enemy_target != null) {
                Direction dir = loc.directionTo(lactosetolerantalexa.Unit.enemy_target);
                if (dir != Direction.CENTER) {
                    rc.turn(loc.directionTo(lactosetolerantalexa.Unit.enemy_target));
                }
            } else if (!Movement.urgent) {
                Unit.debug("Yeah not urgent");
                rc.turn(rc.getDirection().rotateLeft().rotateLeft());
            }
        }

        CheeseTransfer.pick_or_give_cheese();
    }
}
