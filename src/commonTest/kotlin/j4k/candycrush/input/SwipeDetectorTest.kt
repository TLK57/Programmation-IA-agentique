package j4k.candycrush.input

import j4k.candycrush.math.PositionGrid
import j4k.candycrush.pos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SwipeDetectorTest {

    private val detector = SwipeDetector(PositionGrid(x = 100, y = 200, columns = 5, rows = 9, tileSize = 100))

    @Test
    fun dragOfOneTileSizeTriggersSwapTowardsArrivalCell() {
        detector.press(150.0, 250.0)
        assertNull(detector.drag(200.0, 250.0))
        assertEquals(Swipe(pos(0, 0), pos(1, 0)), detector.drag(255.0, 250.0))
        assertFalse(detector.isTracking)
    }

    @Test
    fun releaseOnNeighbourCellTriggersSwap() {
        detector.press(250.0, 350.0)
        assertEquals(Swipe(pos(1, 1), pos(1, 0)), detector.release(250.0, 290.0))
    }

    @Test
    fun diagonalGestureIsIgnored() {
        detector.press(150.0, 250.0)
        assertNull(detector.drag(260.0, 360.0))
    }

    @Test
    fun gestureEndingTwoCellsAwayIsIgnored() {
        detector.press(150.0, 250.0)
        assertNull(detector.release(360.0, 250.0))
    }

    @Test
    fun gestureStartingOutsideTheGridIsIgnored() {
        detector.press(50.0, 250.0)
        assertFalse(detector.isTracking)
        assertNull(detector.release(150.0, 250.0))
    }

    @Test
    fun gestureEndingOutsideTheGridIsIgnored() {
        detector.press(150.0, 250.0)
        assertNull(detector.release(150.0, 150.0))
    }

    @Test
    fun releaseOnStartCellIsIgnored() {
        detector.press(150.0, 250.0)
        assertNull(detector.release(160.0, 260.0))
    }

    @Test
    fun cancelStopsTracking() {
        detector.press(150.0, 250.0)
        detector.cancel()
        assertNull(detector.release(250.0, 250.0))
    }
}
