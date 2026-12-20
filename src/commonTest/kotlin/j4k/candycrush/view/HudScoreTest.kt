package j4k.candycrush.view

import com.soywiz.korge.tests.ViewsForTesting
import com.soywiz.korge.view.Container
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korio.file.std.resourcesVfs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests de positionnement du score et du multiplicateur dans le HUD afin de garantir
 * qu'ils restent entièrement lisibles et ne passent jamais sous le bouton de réglages.
 */
class HudScoreTest : ViewsForTesting() {

    @Test
    fun testScoreNeverOverlapsSettingsButtonEvenWithManyDigits() = viewsTest {
        val largeFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
        val scoreText = CandyScene.createHudText(
            parent = views.stage,
            initialText = "0",
            textSize = CandyScene.SCORE_TEXT_SIZE,
            font = largeFont
        )

        val scoresToVerify = listOf("0", "120", "1960", "19600", "196000", "1960000", "19600000")
        for (value in scoresToVerify) {
            scoreText.text = value
            CandyScene.positionScoreText(scoreText)

            val glyphContainer = scoreText.firstChild as Container
            val bounds = glyphContainer.globalBounds

            assertTrue(
                bounds.left >= CandyScene.SCORE_MIN_LEFT - 0.5,
                "Score '$value' trop à gauche (${bounds.left} < ${CandyScene.SCORE_MIN_LEFT})"
            )
            assertTrue(
                bounds.right <= SettingsMenuView.MENU_X - CandyScene.SCORE_RIGHT_MARGIN + 0.5,
                "Score '$value' recouvert par la roue dentée (${bounds.right} > ${SettingsMenuView.MENU_X - CandyScene.SCORE_RIGHT_MARGIN})"
            )
            assertTrue(
                bounds.right < SettingsMenuView.MENU_X,
                "Score '$value' empiète sur le bouton de réglages (${bounds.right} >= ${SettingsMenuView.MENU_X})"
            )
        }

        // Retour à 0 après réinitialisation : l'échelle revient à 1.0 et le score reste centré
        scoreText.text = "0"
        CandyScene.positionScoreText(scoreText)
        assertEquals(1.0, scoreText.scale, 0.001)
        val zeroBounds = (scoreText.firstChild as Container).globalBounds
        assertEquals(CandyScene.SCORE_X, (zeroBounds.left + zeroBounds.right) / 2.0, 1.0)
    }

    @Test
    fun testMultiplierTextStaysLeftOfSettingsMenu() = viewsTest {
        val largeFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
        val multiplierText = CandyScene.createHudText(
            parent = views.stage,
            initialText = "",
            textSize = CandyScene.MULTIPLIER_TEXT_SIZE,
            font = largeFont
        )

        for (multiplier in listOf("x2", "x3", "x6", "x12")) {
            multiplierText.text = multiplier
            CandyScene.positionMultiplierText(multiplierText)

            val bounds = (multiplierText.firstChild as Container).globalBounds
            assertTrue(
                bounds.left >= CandyScene.SCORE_MIN_LEFT - 0.5,
                "Multiplicateur '$multiplier' trop à gauche (${bounds.left})"
            )
            assertTrue(
                bounds.right < SettingsMenuView.MENU_X,
                "Multiplicateur '$multiplier' empiète sur le menu réglages (${bounds.right})"
            )
        }
    }
}
