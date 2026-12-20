package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameTests {
    @Test fun levelCatalogDefinesBothBoardsAndGoals() {
        val first=Levels.create(0)
        assertEquals(5,first.field.columnsSize); assertEquals(9,first.field.rowSize)
        val second=Levels.create(1)
        assertEquals(6,second.field.columnsSize); assertEquals(8,second.field.rowSize)
        assertEquals(30,second.moves)
        assertEquals(listOf(TileObjective(Tile.B,15),TileObjective(Tile.E,15)),second.objectives)
        assertEquals("[E, B, D, E, D, C]\n[D, E, D, C, C, B]",second.reserve.toString())
        assertEquals("[C, B, D, A, A, E]\n[A, C, E, A, E, B]\n[A, A, D, D, A, B]\n[E, D, A, E, A, E]\n[A, E, E, D, B, A]\n[E, B, C, D, B, E]\n[A, E, C, E, A, E]\n[E, B, A, E, A, A]",second.field.toString())
    }
    @Test fun notationAccessAndCopy() {
        val f=GameField.fromString("  [A,B]\n\n [C, H] ")
        assertEquals("[A, B]\n[C, H]",f.toString()); assertEquals(Tile.OutOfSpace,f[9,0]); assertEquals(Tile.OutOfSpace,f[8][0])
        assertEquals(listOf(Tile.A,Tile.C),f.getColumn(0)); val copy=f.clone(); copy[0,0]=Tile.E; assertEquals(Tile.A,f[0,0])
        f[1][1]="D"; assertEquals(Tile.D,f[1,1])
    }
    @Test fun swapsAndDetectsRunsCrossesAndHoles() {
        val f=GameField.fromString("[B,A,B,H]\n[A,A,A,H]\n[B,A,B,H]\n[H,H,H,H]")
        val m=GameMechanics(f)
        assertEquals(3,m.getHorizontalSurroundings(Position(1,1)).size)
        assertEquals(3,m.getVerticalSurroundings(Position(1,1)).size)
        assertEquals(6,m.getConnectedTiles(Position(1,1)).size)
        assertFalse(m.isInRowWithThree(Position(0,3))); assertEquals(1,m.getHorizontalSurroundings(Position(0,3)).size)
        val before=f.toString(); assertFalse(m.isSwapAllowed(Position(3,0),Position(3,1))); assertEquals(before,f.toString())
        m.swapTiles(Position(0,0),Position(0,1)); assertEquals(Tile.B,f[0,1])
    }
    @Test fun fallingAndInsertionOrder() {
        val f=GameField.fromString("[A,B]\n[H,C]\n[H,H]"); val m=GameMechanics(f)
        assertEquals(3,m.dropAllToGround().size); assertEquals(Tile.A,f[0,2]); assertEquals(Tile.B,f[1,1]); assertEquals(Tile.C,f[1,2])
        val inserted=m.getNewTileMoves { if(it==0) Tile.D else Tile.E }; assertEquals(3,inserted.size); assertTrue(inserted==inserted.sorted()); m.insert(inserted); assertTrue(m.listEmptyCells().isEmpty())
    }
    @Test fun reserveFeedsBottomFirst() {
        val l=Level("[A]","[B]\n[A]"); assertEquals(Tile.A,l.getNextTile(0)); assertEquals(Tile.B,l.getNextTile(0)); assertEquals("[H]\n[H]",l.reserve.toString())
    }
    @Test fun validTurnScoresAndCanWin() {
        val l=Level("[A,B,A]\n[B,A,B]\n[C,C,C]", "[E,E,E]", 1, listOf(TileObjective(Tile.C,3)))
        var index=0; val session=GameSession(l) { listOf(Tile.E,Tile.A,Tile.B)[(index++)%3] }
        val result=session.play(Position(0,2),Position(1,2))
        assertTrue(result != null); assertEquals(60,result!!.points); assertEquals(GameStatus.WON,result.status); assertEquals(0,session.movesLeft)
    }
    @Test fun defeatIsShownWhenLastMoveMissesGoal() {
        val l=Level("[A,A,A]\n[B,C,D]\n[C,D,E]",null,1,listOf(TileObjective(Tile.A,99)))
        var index=0; val s=GameSession(l) { listOf(Tile.E,Tile.A,Tile.B)[(index++)%3] }; val result=s.play(Position(0,0),Position(1,0))
        assertTrue(result != null); assertEquals(GameStatus.LOST,result!!.status)
    }
}
