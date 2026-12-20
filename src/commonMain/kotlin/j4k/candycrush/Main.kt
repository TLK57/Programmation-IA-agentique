package j4k.candycrush

import com.soywiz.korge.Korge

/** Point d'entrée JVM du projet KorGE. */
suspend fun main() = Korge(width = 540, height = 960, virtualWidth = 810, virtualHeight = 1440, title = "Candy Crush") {
    // La scène jouable sera ajoutée avec les API KorGE compatibles du projet.
}
