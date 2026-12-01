package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.scene.Module
import com.soywiz.korim.color.Colors
import com.soywiz.korinject.AsyncInjector
import com.soywiz.korma.geom.SizeInt
import j4k.candycrush.view.CandyCrushScene

/**
 * Point d'entrée de l'application KorGE 3.4.0 : fenêtre 540x960 projetant une scène virtuelle 810x1440.
 */
suspend fun main() = Korge(Korge.Config(module = CandyCrushModule))

object CandyCrushModule : Module() {
    override val title: String = "Candy Crush"
    override val windowSize: SizeInt = SizeInt(540, 960)
    override val size: SizeInt = SizeInt(810, 1440)
    override val bgcolor = Colors["#5b4a7a"]
    override val mainScene = CandyCrushScene::class

    override suspend fun AsyncInjector.configure() {
        mapPrototype { CandyCrushScene() }
    }
}
