package j4k.candycrush

import j4k.candycrush.model.TileCell

/** État de la partie. */
enum class GameStatus {
    /** La partie continue. */
    Playing,

    /** Tous les objectifs sont atteints. */
    Won,

    /** Plus aucun coup et au moins un objectif non atteint. */
    Lost,
}

/** Issue d'une demande d'échange. */
enum class TurnOutcome {
    /** Geste ignoré, sans effet ni son : partie finie, case hors grille ou cases non voisines (EF-02). */
    Ignored,

    /** Échange refusé : aucun alignement formé ou trou (EF-04). La grille et les coups ne changent pas. */
    Rejected,

    /** Échange valide : un coup a été joué et les vagues ont été résolues (EF-05). */
    Played,
}

/**
 * Une vague « suppression → chute → remplissage ».
 *
 * @property removed bonbons supprimés (chacun une seule fois), triés de haut en bas puis de gauche à droite.
 * @property multiplier multiplicateur appliqué à la vague.
 * @property points points gagnés par la vague.
 * @property drops déplacements de la chute, dans l'ordre où ils ont été appliqués.
 * @property inserts nouveaux bonbons du remplissage, de la ligne la plus basse à la plus haute.
 */
data class Wave(
    val removed: List<TileCell>,
    val multiplier: Int,
    val points: Int,
    val drops: List<Move>,
    val inserts: List<InsertMove>,
)

/**
 * Résultat d'une demande d'échange.
 *
 * @property outcome issue de la demande.
 * @property waves vagues résolues, dans l'ordre (vide si le coup n'a pas été joué).
 */
data class TurnResult(val outcome: TurnOutcome, val waves: List<Wave> = emptyList())
