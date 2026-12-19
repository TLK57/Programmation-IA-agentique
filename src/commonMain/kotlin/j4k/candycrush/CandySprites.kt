package j4k.candycrush

import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BitmapSlice
import com.soywiz.korim.bitmap.sliceWithSize
import j4k.candycrush.model.Tile

/** Découpe les cinq bonbons du jeu depuis la planche d'images fournie. */
internal fun loadCandyImages(sheet: Bitmap): Map<Tile, BitmapSlice<Bitmap>> = mapOf(
    Tile.A to candySprite(sheet, A_SPRITE_COLUMN, A_SPRITE_ROW),
    Tile.B to candySprite(sheet, B_SPRITE_COLUMN, B_SPRITE_ROW),
    Tile.C to candySprite(sheet, C_SPRITE_COLUMN, C_SPRITE_ROW),
    Tile.D to candySprite(sheet, D_SPRITE_COLUMN, D_SPRITE_ROW),
    Tile.E to candySprite(sheet, E_SPRITE_COLUMN, E_SPRITE_ROW)
)

private fun candySprite(sheet: Bitmap, column: Int, row: Int): BitmapSlice<Bitmap> =
    sheet.sliceWithSize(
        column * SPRITE_SIZE,
        row * SPRITE_SIZE,
        SPRITE_SIZE,
        SPRITE_SIZE
    )

private const val SPRITE_SIZE = 212
private const val A_SPRITE_COLUMN = 3
private const val A_SPRITE_ROW = 2
private const val B_SPRITE_COLUMN = 2
private const val B_SPRITE_ROW = 1
private const val C_SPRITE_COLUMN = 4
private const val C_SPRITE_ROW = 0
private const val D_SPRITE_COLUMN = 4
private const val D_SPRITE_ROW = 1
private const val E_SPRITE_COLUMN = 0
private const val E_SPRITE_ROW = 3
