package j4k.candycrush.game

import j4k.candycrush.GameMechanics.InsertMove
import j4k.candycrush.GameMechanics.Move
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.TileCell

/** État de la partie. */
enum class GameStatus {
    /** La partie est en cours. */
    PLAYING,

    /** Tous les objectifs sont atteints. */
    WON,

    /** Plus aucun coup et au moins un objectif non atteint. */
    LOST,
}

/**
 * Une vague « suppression → chute → remplissage » : bonbons supprimés ([removed], chacun une seule fois),
 * déplacements de chute ([drops]), nouveaux bonbons ([inserts]), [multiplier] appliqué et [points] gagnés.
 * [isChainReaction] est faux pour la première vague du coup (produite par l'échange), vrai pour les suivantes.
 */
data class Wave(
    val multiplier: Int,
    val removed: List<TileCell>,
    val drops: List<Move>,
    val inserts: List<InsertMove>,
    val points: Int,
    val isChainReaction: Boolean,
) {
    /** Vrai si cette vague doit jouer un son de combo (EF-15) : seulement les vagues de réaction en chaîne. */
    val playsComboSound: Boolean get() = isChainReaction
}

/**
 * Résultat d'une tentative d'échange entre [from] et [to] : [accepted] indique si l'échange était valide ;
 * [waves] décrit la résolution complète (vide si refusé) ; [status] est l'état de la partie à la fin.
 */
data class TurnResult(
    val from: Position,
    val to: Position,
    val accepted: Boolean,
    val waves: List<Wave>,
    val status: GameStatus,
) {
    /** Total des points gagnés pendant ce coup. */
    val points: Int get() = waves.sumOf { it.points }
}
