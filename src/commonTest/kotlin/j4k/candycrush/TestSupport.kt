package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Tile

/** Source de bonbons déterministe : renvoie [tiles] dans l'ordre, puis échoue s'il en manque. */
fun sequenceOf(vararg tiles: Tile): () -> Tile {
    val iterator = tiles.iterator()
    return { check(iterator.hasNext()) { "Plus de bonbons dans la source de test" }; iterator.next() }
}

/** Source de bonbons déterministe et infinie, qui répète [tiles] en boucle. */
fun cycleOf(vararg tiles: Tile): () -> Tile {
    var index = 0
    return { tiles[index++ % tiles.size] }
}

/** Raccourci pour créer une position `(column, row)`. */
fun pos(column: Int, row: Int): Position = Position(column, row)
