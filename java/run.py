import subprocess
import re
import concurrent.futures
import random
import time
import os

DIRT_TESTS = "cheesefarm,rift,ZeroDay,pipes,Nofreecheese,sittingducks"
DEFAULT = ["DefaultSmall", "DefaultMedium", "DefaultLarge", "evileye", "cheeseguardians"]
SPRINT_1 = ["cheesefarm", "rift", "ZeroDay", "pipes", "Nofreecheese", "wallsofparadis", "dirtpassageway", "trapped", "Meow", "arrows", "starvation", "keepout", "dirtfulcat", "popthecork", "sittingducks", "thunderdome"]
SPRINT_2 = ["5t4rv4t10n_1337", "EscapeTheNight", "TheHeist", "averyfineline", "averystrangespace", "canyoudig", "cheesebottles", "closeup", "corridorofdoomanddespair", "hatefullattice", "jail", "knifefight", "mercifullattice", "minimaze", "peaceinourtime", "safelycontained", "streetsofnewyork", "tiny", "toomuchcheese", "uneruesansfin", "whatsthecatdoin", "whereisthecheese"]
CAT_TESTS = DEFAULT + ["cheesefarm", "arrows"]
TEAM_A = "lactosetolerantalexa"
TEAM_B = "copy3"
# maps = "8cats_big,bigface,breakthewall,Cage,cheesemining_big,cheeseorcat,dangerous,debug_cat_right,diagonalmap,dirt_around_mine,dirtroad"
# maps = "isolated_cat,isolated_cheese,killcat,killcatormine,maybedonothing,melbournetrain,minewithcat,mixedmaze,nowall_bigbattle_big,nowallnocat"
# maps = "oneexit_small,realiseuarecooked,roundabout,rush_big,rush_small,segtree,sixseven,small1v1,small_dirtmaze,tunnelbattle_big,tunnelbattle_big_dirtless,veryverysmall"
# maps = "CheeseMines,CheeseMinesMedium,colony,FootballField,Ruins,Snails,Towers"
# maps = "DefaultSmall,DefaultMedium,DefaultLarge,evileye,cheeseguardians"
maps = DEFAULT + SPRINT_1 + SPRINT_2
# maps = ["Cage,colony,FootballField,Islands,PickYourSpawn,Ruins,Sawtooth,Snails,TestTube,Towers,WheresYourShovel"]
# maps = ["evileye", "wallsofparadis"]
seeds = [""] * 2

debug = len(maps) == 1 and len(seeds) == 1


def run_game(params):
    teamA, teamB, map, seed = params
    result = subprocess.run(
        f'export JAVA_HOME=$(/usr/libexec/java_home -v 21); ./gradlew runWithoutBuild -PteamA={teamA} -PteamB={teamB} -Pmaps={map} -Pseed={seed}',
        shell=True,
        capture_output=True,
        text=True
    ).stdout
    print(f"Run {teamA} vs {teamB} on {map} {seed}")
    winner = None
    if "(A) wins" in result:
        winner = teamA
    elif "(B) wins" in result:
        winner = teamB
    if winner:
        if "resign" in result:
            print(f"\033[0;31mResignation {teamA} vs {teamB} on {map} {seed}\033[0m")
        if winner == TEAM_A:
            print(f"\033[1;32m{winner[:3]}\033[0m{winner[3:]} wins on {map}")
        else:
            print(f"\033[1;31m{winner[:3]}\033[0m{winner[3:]} wins on {map}")
    else:
        print(f"Tie on {map}")
        print(result)
    return map, winner


if __name__ == "__main__":
    # Build first
    subprocess.run("export JAVA_HOME=$(/usr/libexec/java_home -v 21); ./gradlew build", shell=True)

    score = {TEAM_A: 0, TEAM_B: 0}
    map_score = {}
    debug = len(maps) == 1 and len(seeds) == 1

    # Change this number so it doesn't kill your computer
    NUM_WORKERS = 12
    params = []
    for i in range(len(seeds)):
        # Assign seeds
        if not seeds[i]:
            seeds[i] = random.randint(0, 10 ** 9)
    for map in maps:
        half = (len(seeds) + 1) // 2
        bag = [(TEAM_A, TEAM_B), (TEAM_B, TEAM_A)] * half
        random.shuffle(bag)
        for i in range(len(seeds)):
            params.append((*bag[i], map, seeds[i]))
    random.shuffle(params)

    start = time.time()
    with concurrent.futures.ProcessPoolExecutor(max_workers=NUM_WORKERS) as executor:
        results = list(executor.map(run_game, params))
    end = time.time()

    print(f"Ran {len(results)} matches in {end - start}s")

    for map, winner in results:
        if winner:
            score[winner] += 1
            if map not in map_score:
                map_score[map] = {TEAM_A: 0, TEAM_B: 0}
            map_score[map][winner] += 1

    for map, s in sorted(map_score.items(), key=lambda x: x[1][TEAM_B]):
        print(f"{map} {s[TEAM_A]} - {s[TEAM_B]}")
    total_A = score[TEAM_A]
    total_B = score[TEAM_B]
    print("TOTAL {} - {} ({:.2f}% - {:.2f}%)".format(total_A, total_B, total_A / (total_A + total_B) * 100, total_B / (total_A + total_B) * 100))