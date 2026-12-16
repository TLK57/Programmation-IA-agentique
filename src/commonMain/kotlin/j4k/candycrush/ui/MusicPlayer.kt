package j4k.candycrush.ui

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.readMusic
import com.soywiz.korio.file.std.resourcesVfs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Musique de fond (EF-37) : quand elle est activée, les morceaux sont joués l'un après l'autre en boucle ;
 * quand elle est coupée, elle s'arrête. Les morceaux sont chargés en flux, au premier démarrage.
 */
class MusicPlayer(private val scope: CoroutineScope) {

    private var tracks: List<Sound>? = null
    private var job: Job? = null

    /** Active ou coupe la musique. */
    fun setEnabled(enabled: Boolean) {
        job?.cancel()
        job = if (enabled) scope.launch { playForever() } else null
    }

    private suspend fun playForever() {
        val playlist = tracks ?: TRACKS.map { resourcesVfs[it].readMusic() }.also { tracks = it }
        while (true) {
            for (track in playlist) {
                val channel = track.play()
                try {
                    delay(track.length.millisecondsLong.coerceAtLeast(MIN_TRACK_MS))
                } finally {
                    channel.stop()
                }
            }
        }
    }

    private companion object {
        /** Durée minimale d'un morceau, au cas où sa longueur serait inconnue (évite une boucle sans pause). */
        const val MIN_TRACK_MS = 1_000L

        val TRACKS = listOf("music/monkey_drama.mp3", "music/monkey_island_puzzler.mp3")
    }
}
