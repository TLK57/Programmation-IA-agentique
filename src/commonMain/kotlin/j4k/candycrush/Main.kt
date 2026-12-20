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

private const val START_FIELD = "[D,B,A,B,D]\n[B,E,C,A,B]\n[B,E,C,C,B]\n[C,C,E,C,D]\n[B,B,C,A,D]\n[A,C,B,E,E]\n[D,E,E,B,A]\n[E,D,A,E,C]\n[E,A,D,C,B]"
private const val START_RESERVE = "[E,C,B,A,D]\n[D,A,E,C,B]"
private val colors = listOf(Colors.PINK, Colors.ORANGE, Colors.LIGHTBLUE, Colors.YELLOW, Colors.LIGHTGREEN)

/** Démarre le jeu KorGE dans la fenêtre portrait imposée. */
suspend fun main() = Korge(width=540, height=960, virtualWidth=810, virtualHeight=1440, title="Candy Crush") {
    var session = GameSession(Level(START_FIELD, START_RESERVE))
    val boardX=45; val boardY=250; val size=144
    val grid=PositionGrid(boardX,boardY,5,9,size)
    var selected: Position?=null; var locked=false; var menu=false; var sound=true; var music=false
    solidRect(810,1440,Colors["#4a2464"])
    val header=text("SCORE 0", 36.0, Colors.WHITE).position(590,35)
    val status=text("", 30.0, Colors.WHITE).position(30,35)
    val board=container().position(boardX,boardY)
    val tiles=board.container()
    val overlay=container()
    fun repaint() {
        tiles.removeChildren()
        for(y in 0 until 9) for(x in 0 until 5) {
            val px=x*size; val py=y*size
            tiles.solidRect(size-4,size-4,Colors["#5a3877"]).position(px+2,py+2)
            val t=session.level.field[x,y]
            if(t.isTile()) {
                tiles.circle(size*0.36, colors[t.ordinal]).position(px+size*0.14,py+size*0.14)
                tiles.text(t.shortName(),30.0,Colors.WHITE).position(px+size*0.39,py+size*0.36)
            }
        }
        header.text="SCORE ${session.score}"
        val objectives=session.level.objectives.joinToString("   ") { objective ->
            "${objective.tile.shortName()} ${(objective.goal-(session.collected[objective.tile]?:0)).coerceAtLeast(0)}"
        }
        status.text="Moves ${session.movesLeft}   $objectives"
        overlay.removeChildren()
        if(session.status!=GameStatus.PLAYING) {
            overlay.solidRect(810,1440,Colors["#00000099"])
            overlay.solidRect(600,280,Colors["#633b82"]).position(105,560)
            overlay.text(if(session.status==GameStatus.WON) "Bravo !" else "Perdu !",64.0,Colors.WHITE).position(285,610)
            val replay=overlay.text("Rejouer",34.0,Colors.WHITE).position(190,720)
            val shuffle=overlay.text("Nouvelle grille",34.0,Colors.WHITE).position(370,720)
            replay.onClick { session=GameSession(Level(START_FIELD,START_RESERVE)); repaint() }
            shuffle.onClick { session=GameSession(Level(randomBoard(),START_RESERVE)); repaint() }
        }
    }
    repaint()
    val boardBg=board.solidRect(5*size,9*size,Colors["#00000000"]).position(0,0)
    boardBg.onDown { if(!locked && session.status==GameStatus.PLAYING) selected=grid.getField((it.currentPosLocal.x+boardX).toInt(),(it.currentPosLocal.y+boardY).toInt()) }
    boardBg.onUp { event ->
        val from=selected; selected=null
        if(from!=null && !locked && grid.isOnGrid(from)) {
            val to=grid.getField((event.currentPosLocal.x+boardX).toInt(),(event.currentPosLocal.y+boardY).toInt())
            if(grid.isOnGrid(to) && kotlin.math.abs(from.column-to.column)+kotlin.math.abs(from.row-to.row)==1) {
                val result=session.play(from,to)
                if(result!=null) { locked=true; repaint(); kotlinx.coroutines.delay(180); locked=false; repaint() }
            }
        }
    }
    val settings=text("⚙",54.0,Colors.WHITE).position(740,120)
    settings.onClick {
        menu=!menu
        overlay.removeChildren()
        if(menu) {
            fun option(label:String, y:Double, action:()->Unit) { val item=text(label,25.0,Colors.WHITE).position(570,y.toInt()); item.onClick { action(); menu=false; repaint() } }
            option("Sons ${if(sound) "ON" else "OFF"}",190.0) { sound=!sound }
            option("Musique ${if(music) "ON" else "OFF"}",245.0) { music=!music }
            option("Mélanger",300.0) { session=GameSession(Level(randomBoard(),START_RESERVE)) }
            option("Recommencer",355.0) { session=GameSession(Level(START_FIELD,START_RESERVE)) }
        }
    }
}

private fun randomBoard(): String {
    val field=GameField(5,9); val m=GameMechanics(field)
    for(y in 0 until 9) for(x in 0 until 5) {
        var tile:Tile
        do { tile=Tile.randomTile(); field[x,y]=tile } while(m.isInRowWithThree(Position(x,y)))
    }
    return field.toString()
}
