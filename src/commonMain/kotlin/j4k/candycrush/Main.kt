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


/** Démarre le jeu KorGE dans la fenêtre portrait imposée. */
suspend fun main() = Korge(width=540, height=960, virtualWidth=810, virtualHeight=1440, title="Candy Crush") {
    var session = GameSession(Level.default())
    val boardX=45; val boardY=250; val size=144
    val grid=PositionGrid(boardX,boardY,5,9,size)
    var selected: Position?=null; var locked=false; var menu=false; var sound=true; var music=false
    image(resourcesVfs["images/background.png"].readBitmap()).size(810,1440)
    val header=text("SCORE 0", 36.0, Colors.WHITE).position(590,35)
    val status=text("", 26.0, Colors.WHITE).position(90,35)
    image(resourcesVfs["images/text_arrows_move.png"].readBitmap()).size(48,48).position(30,35)
    val sheet=resourcesVfs["images/candy_donuts.png"].readBitmap()
    val candyBitmaps=mapOf(Tile.A to 13,Tile.B to 7,Tile.C to 4,Tile.D to 9,Tile.E to 15).mapValues { (_, cell) -> sheet.slice((cell%5)*212,(cell/5)*212,212,212).extract() }
    val objectivesView=container().position(30,95)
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
                tiles.image(candyBitmaps.getValue(t)).size(size*0.85,size*0.85).position(px+size*0.075,py+size*0.075)
            }
        }
        header.text="SCORE ${session.score}"
        val objectives=session.level.objectives.joinToString("   ") { objective ->
            "${objective.tile.shortName()} ${(objective.goal-(session.collected[objective.tile]?:0)).coerceAtLeast(0)}"
        }
        status.text="Moves ${session.movesLeft}   $objectives"
        objectivesView.removeChildren()
        session.level.objectives.forEachIndexed { index, objective ->
            objectivesView.image(candyBitmaps.getValue(objective.tile)).size(42,42).position(index*120.0,0.0)
            objectivesView.text("${(objective.goal-(session.collected[objective.tile]?:0)).coerceAtLeast(0)}",26.0,Colors.WHITE).position(index*120.0+48,5)
        }
        overlay.removeChildren()
        if(session.status!=GameStatus.PLAYING) {
            overlay.solidRect(810,1440,Colors["#00000099"])
            overlay.solidRect(600,280,Colors["#633b82"]).position(105,560)
            overlay.text(if(session.status==GameStatus.WON) "Bravo !" else "Perdu !",64.0,Colors.WHITE).position(285,610)
            val replay=overlay.text("Rejouer",34.0,Colors.WHITE).position(190,720)
            val shuffle=overlay.text("Nouvelle grille",34.0,Colors.WHITE).position(370,720)
            replay.onClick { session=GameSession(Level.default()); repaint() }
            shuffle.onClick { session=GameSession(Level(randomBoard(),Level.default().reserve.toString())); repaint() }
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
            option("Mélanger",300.0) { session=GameSession(Level(randomBoard(),Level.default().reserve.toString())) }
            option("Recommencer",355.0) { session=GameSession(Level.default()) }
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

