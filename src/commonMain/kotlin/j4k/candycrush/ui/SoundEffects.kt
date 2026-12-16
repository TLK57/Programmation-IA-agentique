package j4k.candycrush.ui

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.readSound
import com.soywiz.korio.file.std.resourcesVfs

/** Effets sonores du jeu (EF-08, EF-15, EF-36). Quand [enabled] est faux, aucun son n'est joué. */
class SoundEffects(
    private val clear: Sound,
    private val wrongMove: Sound,
    private val combos: List<Sound>,
) {
    /** Sons activés (vrai au démarrage). */
    var enabled: Boolean = true

    /** Son de suppression de bonbons. */
    suspend fun playClear() = play(clear)

    /** Son d'erreur pour un échange refusé. */
    suspend fun playWrongMove() = play(wrongMove)

    /** Son de combo selon le multiplicateur : ×2 à ×5, puis le même son pour ×6 et au-delà. */
    suspend fun playCombo(multiplier: Int) {
        if (multiplier < FIRST_COMBO) return
        play(combos[multiplier.coerceAtMost(LAST_COMBO) - FIRST_COMBO])
    }

    private suspend fun play(sound: Sound) {
        if (enabled) sound.play()
    }

    companion object {
        private const val FIRST_COMBO = 2
        private const val LAST_COMBO = 6

        /** Charge les sons depuis les ressources. */
        suspend fun load(): SoundEffects = SoundEffects(
            clear = resourcesVfs["sounds/clear.mp3"].readSound(),
            wrongMove = resourcesVfs["sounds/wrong_move.mp3"].readSound(),
            combos = (FIRST_COMBO..LAST_COMBO).map { resourcesVfs["sounds/multi_$it.mp3"].readSound() },
        )
    }
}
