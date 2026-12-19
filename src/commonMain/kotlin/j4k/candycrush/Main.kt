package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.scene.Module
import com.soywiz.korim.color.Colors
import com.soywiz.korinject.AsyncInjector
import com.soywiz.korma.geom.SizeInt
import j4k.candycrush.view.CandyScene
import kotlin.reflect.KClass

/**
 * Point d'entrée principal de l'application KorGE pour le jeu Candy Crush.
 */
suspend fun main() = Korge(Korge.Config(module = CandyCrushModule))

/**
 * Module KorGE configurant la fenêtre (540x960), la résolution virtuelle (810x1440),
 * le titre et la scène principale du jeu.
 */
object CandyCrushModule : Module() {
    override val title: String = "Candy Crush"
    override val windowSize: SizeInt = SizeInt(540, 960)
    override val size: SizeInt = SizeInt(810, 1440)
    override val bgcolor = Colors.BLACK
    override val mainScene: KClass<out CandyScene> = CandyScene::class

    override suspend fun AsyncInjector.configure() {
        mapPrototype { CandyScene() }
    }
}
