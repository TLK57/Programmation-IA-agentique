package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.*
import com.soywiz.korim.color.Colors
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.*

private val colors = listOf(Colors.PINK, Colors.ORANGE, Colors.LIGHTBLUE, Colors.YELLOW, Colors.LIGHTGREEN)

/** Démarre le jeu KorGE dans la fenêtre portrait imposée. */
suspend fun main() = Korge(width=540, height=960, virtualWidth=810, virtualHeight=1440, title="Candy Crush") {
    var levelIndex = 0
    fun freshLevel() = Levels.create(levelIndex)
    var session = GameSession(freshLevel())
    var boardX = 0; var boardY = 300; var size = 1
    var grid = PositionGrid(0, boardY, 5, 9, 1)
    var selected: Position?=null; var locked=false; var menu=false; var sound=true; var music=false
    solidRect(810,1440,Colors["#4a2464"])
    val header=text("SCORE 0", 36.0, Colors.WHITE).position(590,35)
    val status=text("", 30.0, Colors.WHITE).position(30,190)
    val board=container()
    val inputBoard=container()
    val overlay=container()

    fun repaint() {
        val field=session.level.field
        size=minOf(144, 720 / field.columnsSize, 1040 / field.rowSize)
        boardX=(810-field.columnsSize*size)/2; boardY=300
        grid=PositionGrid(boardX,boardY,field.columnsSize,field.rowSize,size)
        board.removeChildren(); inputBoard.removeChildren()
        for(y in 0 until field.rowSize) for(x in 0 until field.columnsSize) {
            val px=x*size; val py=y*size
            board.solidRect(size-4,size-4,Colors["#5a3877"]).position(px+2,py+2)
            val t=field[x,y]
            if(t.isTile()) {
                board.circle(size*0.36, colors[t.ordinal]).position(px+size*0.14,py+size*0.14)
                board.text(t.shortName(),(size*0.21).toDouble(),Colors.WHITE).position(px+size*0.39,py+size*0.36)
            }
        }
        header.text="SCORE ${session.score}"
        val objectives=session.level.objectives.joinToString("   ") { "${it.tile.shortName()} ${(it.goal-(session.collected[it.tile]?:0)).coerceAtLeast(0)}" }
        status.text="Niveau ${levelIndex+1}   Coups ${session.movesLeft}   $objectives"
        val hitArea=inputBoard.solidRect(field.columnsSize*size,field.rowSize*size,Colors["#00000000"]).position(boardX,boardY)
        hitArea.onDown { if(!locked && session.status==GameStatus.PLAYING) selected=grid.getField((it.currentPosLocal.x+boardX).toInt(),(it.currentPosLocal.y+boardY).toInt()) }
        hitArea.onUp { event ->
            val from=selected; selected=null
            if(from!=null && !locked && grid.isOnGrid(from)) {
                val to=grid.getField((event.currentPosLocal.x+boardX).toInt(),(event.currentPosLocal.y+boardY).toInt())
                if(grid.isOnGrid(to) && kotlin.math.abs(from.column-to.column)+kotlin.math.abs(from.row-to.row)==1) {
                    val result=session.play(from,to)
                    if(result!=null) { locked=true; repaint(); kotlinx.coroutines.delay(180); locked=false; repaint() }
                }
            }
        }
        overlay.removeChildren()
        if(session.status!=GameStatus.PLAYING) {
            overlay.solidRect(810,1440,Colors["#00000099"])
            overlay.solidRect(600,280,Colors["#633b82"]).position(105,560)
            overlay.text(if(session.status==GameStatus.WON) "Bravo !" else "Perdu !",64.0,Colors.WHITE).position(285,610)
            val replay=overlay.text("Rejouer",34.0,Colors.WHITE).position(145,720)
            val shuffle=overlay.text("Nouvelle grille",34.0,Colors.WHITE).position(310,720)
            replay.onClick { session=GameSession(freshLevel()); repaint() }
            shuffle.onClick { session=GameSession(randomizedLevel(session.level)); repaint() }
            if(session.status==GameStatus.WON && levelIndex==0) {
                val next=overlay.text("Suivant",34.0,Colors.WHITE).position(540,720)
                next.onClick { levelIndex=1; session=GameSession(freshLevel()); selected=null; repaint() }
            }
        }
    }
    repaint()
    val settings=text("⚙",54.0,Colors.WHITE).position(740,120)
    settings.onClick {
        menu=!menu; overlay.removeChildren()
        if(menu) {
            fun option(label:String, y:Double, action:()->Unit) { val item=text(label,25.0,Colors.WHITE).position(570,y.toInt()); item.onClick { action(); menu=false; repaint() } }
            option("Sons ${if(sound) "ON" else "OFF"}",190.0) { sound=!sound }
            option("Musique ${if(music) "ON" else "OFF"}",245.0) { music=!music }
            option("Mélanger",300.0) { session=GameSession(randomizedLevel(session.level)) }
            option("Recommencer",355.0) { session=GameSession(freshLevel()) }
        }
    }
}

private fun randomizedLevel(level: Level): Level = Level(
    randomBoard(level.field.columnsSize, level.field.rowSize),
    level.reserve?.toString(), level.moves, level.objectives
)

private fun randomBoard(columns: Int, rows: Int): String {
    val field=GameField(columns,rows); val m=GameMechanics(field)
    for(y in 0 until rows) for(x in 0 until columns) {
        var tile:Tile
        do { tile=Tile.randomTile(); field[x,y]=tile } while(m.isInRowWithThree(Position(x,y)))
    }
    return field.toString()
}
