import subprocess
import re
import random

DIRT_TESTS = "cheesefarm,rift,ZeroDay,pipes,Nofreecheese,sittingducks"
DEFAULT = ["DefaultSmall", "DefaultMedium", "DefaultLarge", "evileye", "cheeseguardians"]
SPRINT_1 = ["cheesefarm", "rift", "ZeroDay", "pipes", "Nofreecheese", "wallsofparadis", "dirtpassageway", "trapped", "Meow", "arrows", "starvation", "keepout", "dirtfulcat", "popthecork", "sittingducks", "thunderdome"]
teamA = "lactosetolerantalexa"
teamB = "oldlactosetolerantalexa"
# maps = "8cats_big,bigface,breakthewall,Cage,cheesemining_big,cheeseorcat,dangerous,debug_cat_right,diagonalmap,dirt_around_mine,dirtroad"
# maps = "isolated_cat,isolated_cheese,killcat,killcatormine,maybedonothing,melbournetrain,minewithcat,mixedmaze,nowall_bigbattle_big,nowallnocat"
# maps = "oneexit_small,realiseuarecooked,roundabout,rush_big,rush_small,segtree,sixseven,small1v1,small_dirtmaze,tunnelbattle_big,tunnelbattle_big_dirtless,veryverysmall"
# maps = "CheeseMines,CheeseMinesMedium,colony,FootballField,Ruins,Snails,Towers"
# maps = "DefaultSmall,DefaultMedium,DefaultLarge,evileye,cheeseguardians"
# maps = DEFAULT + SPRINT_1
# maps = ["Cage,colony,FootballField,Islands,PickYourSpawn,Ruins,Sawtooth,Snails,TestTube,Towers,WheresYourShovel"]
maps = ["arrows"]
seeds = [""] * 20

# Write to gradle.properties (surely there's a better method)
with open("gradle.properties", "r+") as file:
    data = file.read()
    file.seek(0)
    data = re.sub("teamA=.*", f"teamA={teamA}", data)
    data = re.sub("teamB=.*", f"teamB={teamB}", data)
    data = re.sub("maps=.*", f"maps={','.join(maps)}", data)
    data = re.sub("outputVerbose=.*", "outputVerbose=false", data)
    file.write(data)
    file.truncate()

score = {'A': 0, 'B': 0}

for seed in seeds:
    # Assign seeds
    if not seed:
        seed = random.randint(0, 2 ** 31 - 1)
    print(f"Assigning seed {seed}...")
    for team in (teamA, teamB):
        with open(f"src/{team}/Rng.java", "r+") as file:
            data = file.read()
            file.seek(0)
            file.write(re.sub("int s0( = [0-9]+)?", f"int s0 = {seed}", data))
            file.truncate()

    # Write to gradle.properties (surely there's a better method)
    with open("gradle.properties", "r+") as file:
        data = file.read()
        file.seek(0)
        data = re.sub("replay=.*", f"replay=matches/auto{seed}.bc26", data)
        file.write(data)
        file.truncate()

    process = subprocess.Popen(
        f"./gradlew run -q --warning-mode=none -Dbc.server.robot-player-to-system-out=false",
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT, # Merge errors into the same stream
        shell=True,
        text=True
    )

    for line in iter(process.stdout.readline, ""):
        print(line, end="")
        if "Reason: Other team has resigned. Congrats on scaring them I guess..." in line:
            print(f"Resignation on seed {seed}!")
            break
        match = re.search(r"\((A|B)\) wins", line)
        if match is not None:
            score[match.group(1)] += 1

    process.stdout.close()

print(f"SCORE {score['A']}-{score['B']}")

# Clear seeds
for team in (teamA, teamB):
    with open(f"src/{team}/Rng.java", "r+") as file:
        data = file.read()
        file.seek(0)
        file.write(re.sub(f"int s0 = {seed}", f"int s0", data))
        file.truncate()
