package j4k.candycrush.audio

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korau.sound.readMusic
import com.soywiz.korau.sound.readSound
import com.soywiz.korio.file.std.resourcesVfs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Vrai tant que le canal joue encore son son. */
private val SoundChannel.playing: Boolean get() = state.playing

/** Plus haut niveau de multiplicateur qui a son propre son de combo (au-delà, on rejoue celui-ci). */
private const val MAX_COMBO_SOUND = 6

/** Plus petit multiplicateur qui déclenche un son de combo. */
private const val MIN_COMBO_SOUND = 2

/** Intervalle de vérification de la fin d'un morceau de musique, en millisecondes. */
private const val MUSIC_POLL_MS = 250L

/** Morceaux de musique joués l'un après l'autre, en boucle. */
private val MUSIC_TRACKS = listOf("music/monkey_drama.mp3", "music/monkey_island_puzzler.mp3")

/**
 * Effets sonores et musique. Les sons sont activés au démarrage, la musique est coupée.
 * La musique est chargée en flux à la demande pour ne pas figer le jeu.
 */
class AudioManager private constructor(
    private val scope: CoroutineScope,
    private val clear: Sound,
    private val wrongMove: Sound,
    private val dropGround: Sound,
    private val combos: Map<Int, Sound>,
) {
    /** Vrai si les effets sonores sont activés. */
    var soundEnabled: Boolean = true
        private set

    /** Vrai si la musique est activée. */
    var musicEnabled: Boolean = false
        private set

    private val activeChannels = mutableListOf<SoundChannel>()
    private val loadedMusic = mutableMapOf<String, Sound>()
    private var musicJob: Job? = null
    private var musicChannel: SoundChannel? = null

    /** Joue le son de suppression. */
    fun playClear() = playEffect(clear)

    /** Joue le son d'échange refusé. */
    fun playWrongMove() = playEffect(wrongMove)

    /** Joue le son de bonbons qui touchent le sol. */
    fun playDrop() = playEffect(dropGround)

    /** Joue le son de combo correspondant au [multiplier] (rien en dessous de ×2). */
    fun playCombo(multiplier: Int) {
        if (multiplier < MIN_COMBO_SOUND) return
        combos[multiplier.coerceAtMost(MAX_COMBO_SOUND)]?.let { playEffect(it) }
    }

    /** Active ou coupe les effets sonores ; les couper rend muets immédiatement ceux en cours. */
    fun toggleSound(): Boolean {
        soundEnabled = !soundEnabled
        if (!soundEnabled) {
            activeChannels.forEach { it.stop() }
            activeChannels.clear()
        }
        return soundEnabled
    }

    /** Active ou coupe la musique. */
    fun toggleMusic(): Boolean {
        musicEnabled = !musicEnabled
        if (musicEnabled) startMusic() else stopMusic()
        return musicEnabled
    }

    private fun playEffect(sound: Sound) {
        if (!soundEnabled) return
        scope.launch {
            activeChannels.removeAll { !it.playing }
            activeChannels += sound.play()
        }
    }

    private fun startMusic() {
        stopMusic()
        musicJob = scope.launch {
            while (true) {
                for (track in MUSIC_TRACKS) playTrack(track)
            }
        }
    }

    private suspend fun playTrack(path: String) {
        val music = loadedMusic.getOrPut(path) { resourcesVfs[path].readMusic() }
        val channel = music.play()
        musicChannel = channel
        while (channel.playing) delay(MUSIC_POLL_MS)
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        musicChannel?.stop()
        musicChannel = null
    }

    companion object {
        /** Charge les effets sonores ; [scope] sert à lancer la lecture sans bloquer le jeu. */
        suspend fun load(scope: CoroutineScope): AudioManager = AudioManager(
            scope = scope,
            clear = sound("clear"),
            wrongMove = sound("wrong_move"),
            dropGround = sound("drop_ground"),
            combos = (MIN_COMBO_SOUND..MAX_COMBO_SOUND).associateWith { sound("multi_$it") },
        )

        private suspend fun sound(name: String): Sound = resourcesVfs["sounds/$name.mp3"].readSound()
    }
}
