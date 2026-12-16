package j4k.candycrush.compontens

import com.soywiz.korge.input.*
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.image
import com.soywiz.korge.view.ninePatch
import com.soywiz.korge.view.position
import com.soywiz.korim.bitmap.*
import com.soywiz.korinject.*
import com.soywiz.korma.geom.*
import j4k.candycrush.*
import j4k.candycrush.lib.*

class GameOverComponent(bus: EventBus, res: Ressources, resolution: Resolution) : Container() {

    // Titres distincts pour la victoire et la défaite (EF-30) ; les polices fournies n'ont pas d'accents
    private val wonTitle = Container()
    private val lostTitle = Container()

    init {
        bus.register<GameOverEvent> {
            wonTitle.visible = it.won
            lostTitle.visible = !it.won
            visible = true
        }
        visible = false
        val center = resolution.center()

        val messageBox = MessageBox(450, 400, center, res.messageBox)
        addChild(messageBox)
        val shadowCorrection = 10
        val textPos = Point(center.x - shadowCorrection, messageBox.pos.y)
        wonTitle.textCentered(text = "Bravo !", textSize = 64.0, font = res.fontCandy, center = textPos.top(80))
        lostTitle.textCentered(text = "Perdu !", textSize = 64.0, font = res.fontCandy, center = textPos.top(80))
        addChild(wonTitle)
        addChild(lostTitle)

        addChild(CandyButton("Rejouer", ResetGameEvent, bus, res, textPos.top(200), this::hide))
        // « Next » ne chargeait pas de niveau suivant : il mélange la grille (EF-32)
        addChild(CandyButton("Nouvelle grille", ShuffleGameEvent, bus, res, textPos.top(310), this::hide, textSize = 38.0))
    }

    companion object {
        suspend operator fun invoke(injector: AsyncInjector): GameOverComponent {
            injector.run {
                return GameOverComponent(get(), get(), get())
            }
        }
    }

    private fun hide() {
        visible = false
    }

    class MessageBox(width: Number, height: Number, center: Point, texture: NinePatchBitmap32) : Container() {
        init {
            val pos = Point(center.x - width.toDouble() / 2, center.y - height.toDouble() / 2)
            position(pos)
            ninePatch(ninePatch = texture, width = width.toDouble(), height = height.toDouble()) {}
        }
    }

    class CandyButton(
        text: String, event: Any, val bus: EventBus, res: Ressources, point: Point, run: () -> Unit,
        textSize: Double = 55.0
    ) :
        Container() {

        init {
            val texture = res.imageButton
            val point1 = texture.centered(point)
            position(point1)
            image(texture = texture) {
                val imageBounds = getLocalBounds(Rectangle())
                val center = Point(imageBounds.width / 2, imageBounds.height / 2)
                textCentered(text = text, textSize = textSize, font = res.fontSmall, center = center)
                onClick {
                    run.invoke()
                    bus.send(event)
                }
            }
        }
    }


}
