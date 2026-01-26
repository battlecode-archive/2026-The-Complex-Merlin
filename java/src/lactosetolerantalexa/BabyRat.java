package lactosetolerantalexa;

import battlecode.common.*;

public class BabyRat {
    public static boolean safe_journey;

    public static void run() throws Exception {
        Sensing.sense(false);
        Bfs.compute_pass();

        if (Unit.enemy_infos.length > 0 || Unit.cat_infos.length > 0) {
            safe_journey = false;
        }

        RobotController rc = Unit.rc;
        MapLocation my_loc = rc.getLocation();

        if(!rc.isCooperation() && Unit.can_place_traps_until_round == 2001) {
            if(rc.getBackstabbingTeam() == rc.getTeam()) Unit.can_place_traps_until_round = rc.getRoundNum();
            else Unit.can_place_traps_until_round = rc.getRoundNum() + 100;
        }

        Symmetry.update();
        Communications.read_array();
        SqueakManager.update();

        if(Unit.num_kings > 0) {
            Sensing.update_home();
        }

        MapLocation[] kings = Unit.kings;
        MapLocation closest_king = kings[0];
        for(int i = 1; i < 5; i++) {
            MapLocation cur = kings[i];
            if (cur != null) {
                if (closest_king == null || my_loc.distanceSquaredTo(kings[i]) < my_loc.distanceSquaredTo(closest_king)) {
                    closest_king = kings[i];
                }
            }
        }
        Unit.closest_king = closest_king;
        if(closest_king == null) return;
        if (my_loc.isWithinDistanceSquared(Unit.closest_king, 17)) {
            safe_journey = true;
        }


//        AttackCat.detect_cats();

        Communications.broadcast_queue();
//        EconHeuristic.update_heuristic();
        Symmetry.update_mines();

        ChunkManager.update_from_array();
        ChunkManager.update();
        ChunkManager.squeak_queue();

        if (Combat.update_is_carried()) {
            return;
        }

        MoreKings.build_king_if_good();
        if(rc.getType() == UnitType.RAT_KING) return;

        Bfs.compute_reach();

        Combat.update();

//        if (Unit.new_king_location == null) {
            CheeseTransfer.pick_or_give_cheese();
//        } else {
//            CheeseTransfer.give_cheese();
//        }

        Economy.process_cheese();
        int raw_cheese = rc.getRawCheese();

        StringBuilder cheeses = Unit.cheeses;

        int cheese_limit = 60;
        if (Unit.new_king_location == null) {
            if (safe_journey) {
                cheese_limit = rc.getRawCheese() + cheeses.length() * 15;
                if (cheese_limit < 40) {
                    cheese_limit = 40;
                }
                if (cheese_limit > 350) {
                    cheese_limit = 350;
                }
            } else {
                cheese_limit += Math.min(100, (rc.getGlobalCheese() - 2500) / 20);
                cheese_limit -= Math.max(0, (500 - rc.getGlobalCheese()) / 10);
                if (cheese_limit < 0) {
                    cheese_limit = 0;
                }
                cheese_limit += cheeses.length() * 7;
                if (!rc.isCooperation()) {
                    cheese_limit -= Math.max(0, (int) ((100 - rc.getHealth()) * 0.6));
                }
                if (cheese_limit < 20) {
                    cheese_limit = 20;
                }

                if (rc.getGlobalCheese() < 150 && cheese_limit > 40) {
                    cheese_limit = 40;
                }
                if (rc.getGlobalCheese() < 500 && cheese_limit > 100) {
                    cheese_limit = 100;
                }
                if (cheese_limit > 200) {
                    cheese_limit = 200;
                }

            }
        } else if (my_loc.isWithinDistanceSquared(Unit.new_king_location, 25)) {
            cheese_limit = 0x7FFFFFFF;
        } else {
            cheese_limit = 20;
        }
        if (!Unit.mines_queue.isEmpty()) {
            cheese_limit = 20;
            Unit.debug("Must go back to squeak queue");
        }
        Unit.go_home = raw_cheese >= cheese_limit;

        int turns_trying = (rc.getRoundNum() - Unit.make_king_start_time);
        float scale = (Unit.W * Unit.H) / (30 * 30);
        int new_king_radius = (int)(scale * (float)(64 + turns_trying * turns_trying));
        if(rc.getRoundNum() > 1900) new_king_radius = (int)(scale * (float)(64 + 4 * turns_trying * turns_trying));
        if(rc.getRoundNum() > 1950) new_king_radius = 10000;

        movement: {
            if (!Combat.combat()) {
                AttackCommunication.squeak_em_info();

                // We already moved/acted, so block other lower priorities
                Unit.explore_last_gain = rc.getRoundNum();
                break movement;
            }

//            boolean cat_stratted = AttackCat.cat_strat();
//            AttackCat.passive_attack();
//            if(rc.isCooperation()) AttackCat.place_trap_around_cat();
//            if (cat_stratted) {
//                Unit.explore_last_gain = rc.getRoundNum();
//                break movement;
//            }
            if (CatCombat.combat()) {
                Unit.explore_last_gain = rc.getRoundNum();
                break movement;
            }

            if (Unit.summon_location != null) {
                if (my_loc.distanceSquaredTo(Unit.summon_location) > 16) Movement.urgent = true;
                Unit.nav.move(Unit.summon_location);
                break movement;
            }

            var new_king_loc = Unit.new_king_location;
            if (new_king_loc != null && rc.getRawCheese() <= cheese_limit) {
                var my_dir = rc.getDirection();
                try_dig: {
                    var next = my_loc.add(my_dir);
                    if (next.isAdjacentTo(new_king_loc) && rc.canRemoveDirt(next)) {
                        rc.removeDirt(next);
                        break try_dig;
                    }

                    next = my_loc.add(my_dir.rotateLeft());
                    if (next.isAdjacentTo(new_king_loc) && rc.canRemoveDirt(next)) {
                        rc.removeDirt(next);
                        break try_dig;
                    }

                    next = my_loc.add(my_dir.rotateRight());
                    if (next.isAdjacentTo(new_king_loc) && rc.canRemoveDirt(next)) {
                        rc.removeDirt(next);
                    }
                }

                var directions = Unit.directions;
                if (my_loc.isAdjacentTo(new_king_loc)) {
                    if (!my_loc.equals(new_king_loc)) {
                        var dir_to_loc = my_loc.directionTo(new_king_loc);
                        if (rc.canMove(dir_to_loc)) {
                            rc.move(my_loc.directionTo(new_king_loc));
                            my_loc = rc.getLocation();
                        }

                        // Rotate counter-clockwise
                        dir_to_loc = dir_to_loc.rotateLeft();
                        var next = new_king_loc.subtract(dir_to_loc);
                        var dir = my_loc.directionTo(next);
                        if (rc.canMove(dir)) {
                            rc.move(dir);
                            my_loc = next;
                        }

                        dir_to_loc = dir_to_loc.rotateLeft();
                        next = new_king_loc.subtract(dir_to_loc);
                        dir = my_loc.directionTo(next);
                        if (rc.canMove(dir)) {
                            rc.move(dir);
                            my_loc = next;
                        }
                    }

                    if (rc.canTurn()) {
                        if (my_loc.equals(new_king_loc)) {
                            rc.turn(directions[(rc.getDirection().ordinal() + Rng.xss() % 7) % 8]);
                        } else {
                            var dir = rc.getDirection();
                            var opt = new_king_loc.directionTo(my_loc);
                            if (dir == opt) {
                                rc.turn(directions[(rc.getDirection().ordinal() + Rng.xss() % 7) % 8]);
                            } else {
                                rc.turn(opt);
                            }
                        }
                    }
                } else {
                    Unit.nav.move(new_king_loc);
                }

                try_dig: {
                    var next = my_loc.add(my_dir);
                    if (next.isAdjacentTo(new_king_loc) && rc.canRemoveDirt(next)) {
                        rc.removeDirt(next);
                        break try_dig;
                    }

                    next = my_loc.add(my_dir.rotateLeft());
                    if (next.isAdjacentTo(new_king_loc) && rc.canRemoveDirt(next)) {
                        rc.removeDirt(next);
                        break try_dig;
                    }

                    next = my_loc.add(my_dir.rotateRight());
                    if (next.isAdjacentTo(new_king_loc) && rc.canRemoveDirt(next)) {
                        rc.removeDirt(next);
                    }
                }

                break movement;
            }

            // Cheese transfer range: 17
            RobotInfo carrying = rc.getCarrying();
            if (carrying == null && my_loc.distanceSquaredTo(closest_king) > 17 && rc.getRawCheese() == 0) {
                int most = 0;
                MapLocation best = null;
                for (RobotInfo ally_info : Unit.ally_infos) {
                    MapLocation loc = ally_info.getLocation();
                    if (Bfs.can_reach_adj_ignore_dirt(loc)) {
                        int cheese = ally_info.getRawCheeseAmount();
                        if (cheese > most) {
                            best = ally_info.getLocation();
                            most = cheese;
                        }
                    }
                }

                if (most > 100) {
                    if (!rc.canSenseLocation(best) && rc.canTurn()) {
                        rc.turn(my_loc.directionTo(best));
                    }

                    Bfs.move_to_adj(best);
                    my_loc = rc.getLocation();

                    if (my_loc.isAdjacentTo(best)) {
                        if (rc.canSenseLocation(best)) {
                            if (rc.canCarryRat(best)) {
                                rc.carryRat(best);
                            }
                        } else if (rc.canTurn()) {
                            rc.turn(my_loc.directionTo(best));
                        }
                    }

                    break movement;
                }
            }

            boolean bring_ally_home = carrying != null && carrying.getTeam() == rc.getTeam();
            if (Unit.go_home || bring_ally_home) go_home: {
                Unit.debug("go home");

                EconHeuristic.increase_difficulty();

                if (bring_ally_home && my_loc.distanceSquaredTo(closest_king) <= 29) {
                    int closest = 17;
                    Direction best = null;
                    Direction[] directions = Unit.directions;
                    for (int i = 8; --i >= 0;) {
                        Direction dir = directions[i];
                        if (rc.canDropRat(dir)) {
                            MapLocation next = my_loc.add(dir);
                            int dist = next.distanceSquaredTo(closest_king);
                            if (dist < closest) {
                                best = dir;
                                closest = dist;
                            }
                        }
                    }

                    if (best != null) {
                        rc.dropRat(best);
                        break go_home;
                    }
                }

                if (my_loc.distanceSquaredTo(closest_king) > 17) {
                    Movement.urgent = true;
                    Unit.nav.move(closest_king);
                }

                if (bring_ally_home && my_loc.distanceSquaredTo(closest_king) <= 29) {
                    int closest = 17;
                    Direction best = null;
                    Direction[] directions = Unit.directions;
                    for (int i = 8; --i >= 0;) {
                        Direction dir = directions[i];
                        if (rc.canDropRat(dir)) {
                            MapLocation next = my_loc.add(dir);
                            int dist = next.distanceSquaredTo(closest_king);
                            if (dist < closest) {
                                best = dir;
                                closest = dist;
                            }
                        }
                    }

                    if (best != null) {
                        rc.dropRat(best);
                        break go_home;
                    }
                }

                my_loc = rc.getLocation();
                if (my_loc.distanceSquaredTo(closest_king) <= 29) {
                    Direction dir = my_loc.directionTo(closest_king);
                    if (rc.canTurn() && rc.getDirection() != dir) {
                        rc.turn(dir);
                    }
                }

                Unit.explore_last_gain = rc.getRoundNum();
                break movement;
            }
            if (rc.getRoundNum() == Unit.born_turn) {
                if (Unit.cost_when_born >= 30) {
                    Economy.dissatisfaction = 90;
                }
            }

            if (rc.getRoundNum() - Unit.start_time > 40) {
                Unit.cheese_target = null;
            }

            for (int i = cheeses.length(); ; ) {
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
                if (Unit.cheese_target.distanceSquaredTo(my_loc) > 50) {
                    Unit.cheese_target = null;
                    cheeses.deleteCharAt(i);
                } else {
                    Unit.start_time = rc.getRoundNum();
                }
            }

            if (rc.isMovementReady()) {
                Unit.debug("Go get cheese");
                long[] mask = Bfs.compute_adj_mask(cheeses);
                long m0 = mask[0], m1 = mask[1];

                if (Bfs.move_ignore_dirt(m0, m1, false)) {
                    Unit.nav.reset();
                } else if (Unit.cheese_target != null) {
                    rc.setIndicatorLine(my_loc, Unit.cheese_target, 255, 255, 0);
                    Unit.nav.move(Unit.cheese_target);
                } else {
                    Exploration.find_target();
                    Unit.nav.move(Unit.explore_target);
                    rc.setIndicatorLine(my_loc, Unit.explore_target, 255, 0, 0);
                    if (rc.getLocation().distanceSquaredTo(Unit.explore_target) < Unit.bestdist) {
                        Unit.bestdist = rc.getLocation().distanceSquaredTo(Unit.explore_target);
                        Unit.explore_last_gain = rc.getRoundNum();
                    } else if (rc.getRoundNum() - Unit.explore_last_gain > 80) {
                        Unit.explore_target = null;
                    }
                }
            }
        }

        MoreKings.build_king_if_good();
        if(rc.getType() == UnitType.RAT_KING) return;

        Terraform.clear_surroundings();

        my_loc = rc.getLocation();
        if (rc.canTurn() && Combat.allowed_turn) {
            if (Unit.danger != null) {
                Direction dir = my_loc.directionTo(Unit.danger);
                if (dir != Direction.CENTER) {
                    rc.turn(my_loc.directionTo(Unit.danger));
                }
            } else if(Unit.throw_target != null) {
//                rc.setIndicatorLine(loc, Unit.wall_target, 0, 0, 0);
                Unit.debug("Wall " + Unit.wall_target);
                Direction dir = my_loc.directionTo(Unit.wall_target);
                if(dir != Direction.CENTER) {
                    rc.turn(dir);
                }
            } else if (Unit.enemy_target != null) {
                Direction dir = my_loc.directionTo(Unit.enemy_target);
                if (dir != Direction.CENTER) {
                    rc.turn(my_loc.directionTo(Unit.enemy_target));
                }
            } else if (!Movement.urgent || rc.getTurningCooldownTurns() < (rc.getCarrying() == null ? 10 : 5)) {
//                if (Rng.xss() < 0x40000000) {
//                    rc.turn(rc.getDirection().rotateLeft().rotateLeft());
//                } else {
//                    rc.turn(rc.getDirection().rotateRight().rotateRight());
//                }
            }
        }

//        if (Unit.new_king_location == null) {
            CheeseTransfer.pick_or_give_cheese();
//        } else {
//            CheeseTransfer.give_cheese();
//        }
    }
}
