package j4k.candycrush.ui

import com.soywiz.klock.TimeSpan
import com.soywiz.klock.seconds

/** Durées des animations. */
object Timings {
    /** Échange de deux bonbons (aller simple). */
    val SWAP: TimeSpan = 0.2.seconds

    /** Disparition d'un bonbon supprimé (EF-08). */
    val REMOVE: TimeSpan = 0.2.seconds

    /** Durée de chute par ligne parcourue (EF-11). */
    const val FALL_SECONDS_PER_ROW = 0.25

    /** Montée et effacement des points d'une vague (EF-20). */
    val POINTS_POPUP: TimeSpan = 1.0.seconds

    /** Effacement du multiplicateur (EF-21). */
    val MULTIPLIER_POPUP: TimeSpan = 1.5.seconds
}
