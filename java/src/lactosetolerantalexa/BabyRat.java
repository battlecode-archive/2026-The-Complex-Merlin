package lactosetolerantalexa;

import battlecode.common.*;

public class BabyRat {
    public static void run() throws Exception {
        RobotController rc = Unit.rc;
        MapLocation loc = rc.getLocation();

        Communications.read_array();

        if(MoreKings.right_time() && Unit.new_king_location != null) {
            rc.setIndicatorLine(loc, Unit.new_king_location, 0, 0, 255);
            if(rc.canBecomeRatKing()) {
                rc.becomeRatKing();
                Unit.king_index = Unit.num_kings;
                Unit.num_kings++;
                Communications.write_loc();
                rc.writeSharedArray(60, 0);
                RatKing.run();
                return;
            }
        } else {
            Unit.new_king_location = null;
        }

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

        Communications.broadcast_queue();
        Symmetry.update_mines();

        if (rc.isBeingCarried()) {
            return;
        }

        long[] r = Bfs.compute_reach(Bfs.pass0, Bfs.pass1);
        Bfs.reach0 = r[0];
        Bfs.reach1 = r[1];
        Movement.urgent = false;

        Combat.handle_throwing();

        int cat_urgency = AttackCat.cat_urgency();
        if (!rc.isCooperation() && cat_urgency >= 2 && loc.distanceSquaredTo(AttackCat.cat_loc) <= 10) {
            AttackCat.feed_cat();
            return;
        }

        boolean bully = false;
        if (!rc.isCooperation() || bully) {
            Combat.detect_enemies();
            MapLocation enemy_target = Unit.enemy_target;
            if(enemy_target != null) Combat.try_pick_up_enemy(enemy_target);
            if(Unit.throw_target != null && rc.getCarrying() == null) {
                MapLocation potential_throw = loc.add(loc.directionTo(Unit.wall_target));
                if(rc.canSenseLocation(potential_throw)) {
                    if (rc.senseRobotAtLocation(potential_throw) != null
                            && rc.senseRobotAtLocation(potential_throw).getTeam() == rc.getTeam().opponent()) {
                        Unit.enemy_target = potential_throw;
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

        if (!rc.isCooperation() && AttackCat.cat_urgency() >= 1) {
            AttackCat.feed_cat();
            return;
        }

        CheeseTransfer.pick_or_give_cheese();

        Economy.process_cheese();
        int raw_cheese = rc.getRawCheese();

        StringBuilder cheeses = Unit.cheeses;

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

        int turns_trying = (rc.getRoundNum() - Unit.make_king_start_time);
        float scale = (Unit.W * Unit.H) / (30 * 30);
        int new_king_radius = (int)(scale * (float)(16 + turns_trying * turns_trying));

        Unit.cat_infos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        RobotInfo cat_info = null;
        if (Unit.cat_infos.length > 0) cat_info = Unit.cat_infos[0];

        if (cat_info != null &&
            (rc.getGlobalCheese() >= 3000 - rc.getRoundNum() * 2 || AttackCat.urgent_attack(cat_info))) {
            AttackCat.attack_cat(cat_info);
        } else if (Unit.danger != null) {
            Combat.attack_danger();
            Unit.explore_last_gain = rc.getRoundNum();
        } else if (carrying != null && carrying.team != rc.getTeam()) {
            Unit.debug("Throw target " + Unit.throw_target);
            Unit.debug("Wall target " + Unit.wall_target);
            if (Unit.throw_target != null) {
                Unit.nav.move(Unit.throw_target);
            }
            Combat.handle_throwing();
            Unit.explore_last_gain = rc.getRoundNum();
        } else if (Unit.enemy_target != null && rc.getGlobalCheese() >= 1000) {
            Combat.attack_enemy();
            Unit.explore_last_gain = rc.getRoundNum();
        }
        else if(Unit.new_king_location != null
                && loc.distanceSquaredTo(Unit.new_king_location) <= new_king_radius) {
            Unit.nav.move(Unit.new_king_location);
        }
        else if (raw_cheese >= cheese_limit || (Unit.cheese_target == null && raw_cheese >= 40)) {
            Unit.debug("go home");

            if (loc.distanceSquaredTo(closest_king) > 8) {
                Movement.urgent = true;
                Unit.nav.move(closest_king);
            }

            loc = rc.getLocation();
            if (loc.distanceSquaredTo(closest_king) <= 20) {
                Direction dir = loc.directionTo(closest_king);
                if (rc.canTurn() && rc.getDirection() != dir) {
                    rc.turn(dir);
                }
            }

            Unit.explore_last_gain = rc.getRoundNum();
        } else {
            if (rc.getRoundNum() == Unit.born_turn) {
                if (Unit.cost_when_born >= 30) {
                    Economy.dissatisfaction = 90;
                }
            }

            if (rc.getRoundNum() - Unit.start_time > 40) {
                Unit.cheese_target = null;
            }

            for (int i = cheeses.length();;) {
                if (Unit.cheese_target != null) {
                    if (rc.canSenseLocation(Unit.cheese_target)) {
                        if (rc.senseMapInfo(Unit.cheese_target).getCheeseAmount() == 0) {
                            Unit.cheese_target = null;
                        }
                    }

                    if (Unit.cheese_target != null) break;
                }

                if (i == 0) break;
                --i;
                int hash = cheeses.charAt(i);

                Unit.cheese_target = new MapLocation(hash >> 6, hash & 63);
                if (Unit.cheese_target.distanceSquaredTo(loc) > 50) {
                    Unit.cheese_target = null;
                    cheeses.deleteCharAt(i);
                } else {
                    Unit.start_time = rc.getRoundNum();
                }
            }

            if (rc.isMovementReady()) {
                long[] mask = Bfs.compute_adj_mask(cheeses);
                long m0 = mask[0], m1 = mask[1];

                if ((m0 & Bfs.reach0) + (m1 & Bfs.reach1) == 0) {
                    Bfs.compute_dirtless();
                    r = Bfs.compute_reach(Bfs.dirtless0, Bfs.dirtless1);
                    if ((m0 & r[0]) + (m1 & r[1]) > 0) {
//                        System.out.println("grr");
                        Stats.cortisol = 20;
                    }
                }

                if (Bfs.move(m0, m1, false)) {
                    Unit.nav.reset();
                } else if (Unit.cheese_target != null) {
                    rc.setIndicatorLine(loc, Unit.cheese_target, 255, 255, 0);
                    Unit.nav.move(Unit.cheese_target);
                } else {
                    if (Unit.explore_target != null) {
                        if (loc.distanceSquaredTo(Unit.explore_target) <= 3) {
                            Unit.explore_target = null;
                        }
                    }

                    if (Unit.explore_target == null) {
                        if (Economy.dissatisfaction <= 30 &&
                            !(rc.getRoundNum() <= 150 && rc.getGlobalCheese() >= 1500)) {
                            int cnt = 0;
                            for (int i = 0; i < Unit.mines.length(); i++) {
                                if (rc.getRoundNum() - Unit.mines_visit_time[i] >= 30) {
                                    cnt++;
                                }
                            }
                            if (cnt > 0) {
                                int num = (Rng.xss() % cnt) + 1;
                                for (int i = 0; i < Unit.mines.length(); i++) {
                                    if (rc.getRoundNum() - Unit.mines_visit_time[i] >= 30) {
                                        num--;
                                    }
                                    if (num == 0) {
                                        int hash = Unit.mines.charAt(i);
                                        int x = hash >>> 5 << 1;
                                        int y = (hash & 31) << 1;
                                        Unit.explore_target = new MapLocation(x, y);
                                        Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                                        Unit.explore_last_gain = rc.getRoundNum();
                                        break;
                                    }
                                }
                            }
                        } else {
                            Economy.dissatisfaction -= 30;
                            if (Economy.dissatisfaction < 0) Economy.dissatisfaction = 0;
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
                    } else if (rc.getRoundNum() - Unit.explore_last_gain > 80) {
                        Unit.explore_target = null;
                    }
                }
            }
        }

        if(MoreKings.right_time() && Unit.new_king_location != null) {
            rc.setIndicatorLine(loc, Unit.new_king_location, 0, 0, 255);
            if(rc.canBecomeRatKing()) {
                rc.becomeRatKing();
                Unit.king_index = Unit.num_kings;
                Unit.num_kings++;
                Communications.write_loc();
                rc.writeSharedArray(60, 0);
                RatKing.run();
                return;
            }
        } else {
            Unit.new_king_location = null;
        }

        Terraform.clear_surroundings();

        loc = rc.getLocation();
        if (rc.canTurn()) {
            if(cat_info != null) {
                if(loc.directionTo(cat_info.getLocation()) != Direction.CENTER) {
                    rc.turn(loc.directionTo(cat_info.getLocation()));
                }
            } else if (Unit.danger != null) {
                rc.turn(loc.directionTo(Unit.danger));
            } else if(Unit.throw_target != null) {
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

        CheeseTransfer.pick_or_give_cheese();
    }
}
