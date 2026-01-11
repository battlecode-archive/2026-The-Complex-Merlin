import subprocess
import re
import random


teamA = "lactosetolerantalexa"
teamB = "oldlactosetolerantalexa"
maps = "DefaultSmall,DefaultMedium,DefaultLarge,evileye,cheeseguardians"
seed = ""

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
    data = re.sub("teamA=.*", f"teamA={teamA}", data)
    data = re.sub("teamB=.*", f"teamB={teamB}", data)
    data = re.sub("maps=.*", f"maps={maps}", data)
    data = re.sub("replay=.*", f"replay=auto{seed}.bc26", data)
    file.write(data)
    file.truncate()

process = subprocess.Popen(
    f"./gradlew run -q --warning-mode=none -Dbc.server.robot-player-to-system-out=false -Dbc.game.team-a={teamA} -Dbc.game.team-b={teamB} -Dbc.game.maps={maps}",
    stdout=subprocess.PIPE,
    stderr=subprocess.STDOUT, # Merge errors into the same stream
    shell=True,
    text=True
)

score = {'A': 0, 'B': 0}

for line in iter(process.stdout.readline, ""):
    print(line, end="")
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