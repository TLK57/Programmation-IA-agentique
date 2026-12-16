package j4k.candycrush.game

/** Règles de calcul des points (EF-17, EF-18). */
object ScoreRules {
    /** Points rapportés par chaque bonbon supprimé, avant multiplicateur. */
    const val POINTS_PER_TILE: Int = 20

    /** Multiplicateur de la première vague d'un coup simple. */
    const val BASE_MULTIPLIER: Int = 1

    /** Multiplicateur de la première vague quand l'échange forme plusieurs alignements. */
    const val MULTI_ALIGNMENT_MULTIPLIER: Int = 2

    /** Points d'une vague : nombre de bonbons supprimés × [POINTS_PER_TILE] × [multiplier]. */
    fun wavePoints(removedCount: Int, multiplier: Int): Int = removedCount * POINTS_PER_TILE * multiplier

    /** Multiplicateur de la première vague selon le nombre d'alignements distincts formés par l'échange. */
    fun firstWaveMultiplier(alignmentCount: Int): Int =
        if (alignmentCount > 1) MULTI_ALIGNMENT_MULTIPLIER else BASE_MULTIPLIER
}
