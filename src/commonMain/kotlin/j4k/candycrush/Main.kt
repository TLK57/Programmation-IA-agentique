package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.image
import com.soywiz.korim.color.Colors
import j4k.candycrush.model.Level
import j4k.candycrush.ui.BoardView
import j4k.candycrush.ui.GameAssets
import j4k.candycrush.ui.HudView
import j4k.candycrush.ui.ScreenLayout

/** Point d'entrée du jeu : ouvre la fenêtre en portrait et affiche le niveau (EF-33). */
suspend fun main() = Korge(
    width = ScreenLayout.WINDOW_WIDTH,
    height = ScreenLayout.WINDOW_HEIGHT,
    virtualWidth = ScreenLayout.VIRTUAL_WIDTH,
    virtualHeight = ScreenLayout.VIRTUAL_HEIGHT,
    title = "Candy Crush",
    bgcolor = Colors.BLACK,
) {
    val assets = GameAssets.load()
    val session = GameSession(Level.createDefault())

    image(assets.background).apply {
        scaledWidth = ScreenLayout.VIRTUAL_WIDTH.toDouble()
        scaledHeight = ScreenLayout.VIRTUAL_HEIGHT.toDouble()
    }
    val field = session.field
    BoardView(assets, ScreenLayout.positionGrid(field.columnsSize, field.rowSize)).addTo(this).showField(field)
    HudView(assets, session).addTo(this)
}
