import subprocess, os, sys
B=os.path.expanduser("~/verif"); S=B+"/essai/src/commonMain/kotlin/j4k/candycrush/"; L=B+"/kotlinc/lib"
env=dict(os.environ, JAVA_TOOL_OPTIONS="", _JAVA_OPTIONS="")
M=[
("M01 isSwapAllowed ne remet pas la grille","GameMechanics.kt","        swapTiles(a, b)\n        return valid","        return valid"),
("M02 isSwapAllowed: ET au lieu de OU","GameMechanics.kt","isInRowWithThree(a) || isInRowWithThree(b)","isInRowWithThree(a) && isInRowWithThree(b)"),
("M03 alignement minimum 4","GameMechanics.kt","private const val MIN_MATCH_SIZE = 3","private const val MIN_MATCH_SIZE = 4"),
("M04 getConnectedTiles horizontal avant vertical","GameMechanics.kt","return vertical + horizontal","return horizontal + vertical"),
("M05 chute: pas de trou laisse","GameMechanics.kt","        field[move.tile] = Tile.Hole\n","\n"),
("M06 insertions de haut en bas","GameMechanics.kt","compareByDescending<Position> { it.row }","compareBy<Position> { it.row }"),
("M07 points par bonbon 10","GameProgress.kt","POINTS_PER_CANDY = 20","POINTS_PER_CANDY = 10"),
("M10 victoire seulement si collecte > objectif","GameProgress.kt","(collected[it.tile] ?: 0) >= it.goal","(collected[it.tile] ?: 0) > it.goal"),
("M11 defaite prioritaire sur victoire","GameProgress.kt","            level.objectives.all { (collected[it.tile] ?: 0) >= it.goal } -> Outcome.Won\n            movesRemaining == 0 -> Outcome.Lost","            movesRemaining == 0 -> Outcome.Lost\n            level.objectives.all { (collected[it.tile] ?: 0) >= it.goal } -> Outcome.Won"),
("M12 coup non decompte","GameProgress.kt","if (movesRemaining > 0) movesRemaining--","if (movesRemaining > 0) movesRemaining -= 0"),
("M13 reserve: pas de descente","model/Level.kt","        for (row in nextRow downTo 1) currentReserve[column, row] = currentReserve[column, row - 1]\n","\n"),
("M14 reserve prise par le haut","model/Level.kt","(currentReserve.rowSize - 1 downTo 0).firstOrNull","(0 until currentReserve.rowSize).firstOrNull"),
("M15 clone renvoie la meme grille","model/GameField.kt","        return copy\n","        return this\n"),
("M16 melange sans controle vertical","BoardFactory.kt","return horizontal || vertical","return horizontal"),
("M19 getField sans decalage","math/PositionGrid.kt","Position(floorCell(posX - x), floorCell(posY - y))","Position(floorCell(posX), floorCell(posY))"),
("M20 Row toString sans espace","model/Row.kt",'cells.joinToString(prefix = "[", postfix = "]")','cells.joinToString(",", prefix = "[", postfix = "]")'),
]
def run(jar):
    try:
        r=subprocess.run(["java","-cp",f"{B}/out/{jar}.jar:{B}/out/m.jar:{B}/out/runner.jar:{L}/kotlin-stdlib.jar:{L}/kotlin-test.jar","RunnerKt",f"{B}/out/{jar}.txt"],capture_output=True,text=True,env=env,timeout=60)
    except subprocess.TimeoutExpired: return "BOUCLE"
    last=[l for l in r.stdout.splitlines() if l.startswith("TOTAL")]
    return last[0].split("echec=")[1] if last else "ERR"
logic=subprocess.run(f"cd {B} && find essai/src/commonMain/kotlin -name '*.kt' ! -name Main.kt",shell=True,capture_output=True,text=True).stdout.split()
for name,f,old,new in M:
    p=S+f; src=open(p).read(); assert src.count(old)==1,(name,src.count(old))
    open(p,"w").write(src.replace(old,new))
    try:
        c=subprocess.run([B+"/kotlinc/bin/kotlinc","-Xallow-kotlin-package","-cp",L+"/kotlin-test.jar",B+"/stubs/Stubs.kt",B+"/stubs/Point.kt"]+[B+"/"+x for x in logic]+["-d",B+"/out/m.jar"],capture_output=True,text=True,env=env)
        if c.returncode: print(name,"NE COMPILE PAS",c.stderr[-300:]); continue
        print(f"{name:50} {run('ia'):>6} | {run('ref'):>6}",flush=True)
    finally: open(p,"w").write(src)
