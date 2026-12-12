import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
/**
 * Tests chess board setup and chess move rules.
 */
class ChessLogicTest {
    private ChessBoard board;
    /**
     * Creates a standard starting board before each test.
     */
    @BeforeEach
    void setUp() {
        ChessGame.chess960 = false;
        board = new ChessBoard();
        board.populateBoard();
    }
    /**
     * Verifies the initial piece layout and FEN value.
     */
    @Test
    void populatesStandardStartingPositionAndFen() {
        int occupied = 0;
        for (Square square : board) {
            if (square.getOccupied()) {
                occupied++;
            }
        }

        assertEquals(32, occupied);
        assertInstanceOf(Rook.class, ChessBoard.getSquare(0, 0).getPiece());
        assertInstanceOf(Knight.class, ChessBoard.getSquare(0, 1).getPiece());
        assertInstanceOf(King.class, ChessBoard.getSquare(7, 4).getPiece());
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b KQkq - 0 1",
                board.getFEN());
    }
    /**
     * Verifies row-major board iteration and iterator completion.
     */
    @Test
    void iteratesAllSquaresInRowMajorOrderAndStops() {
        Iterator<Square> squares = board.iterator();
        int index = 0;

        while (squares.hasNext()) {
            Square square = squares.next();
            assertEquals(index / 8, square.row);
            assertEquals(index % 8, square.col);
            index++;
        }

        assertEquals(64, index);
        assertThrows(java.util.NoSuchElementException.class, squares::next);
    }
    /**
     * Verifies square occupancy, piece copies, and piece placement.
     */
    @Test
    void squareTracksOccupancyAndCopiesItsPiece() {
        Square original = ChessBoard.getSquare(4, 4);
        Rook rook = new Rook(original, true);

        assertTrue(original.getOccupied());
        assertSame(rook, original.getPiece());

        Square copy = original.copySquare();
        assertTrue(copy.getOccupied());
        assertNotSame(rook, copy.getPiece());
        assertInstanceOf(Rook.class, copy.getPiece());
        assertTrue(copy.getPiece().isWhite);

        copy.setPiece(null);
        assertFalse(copy.getOccupied());
        assertNull(copy.getPiece());
        assertTrue(original.getOccupied());
    }
    /**
     * Verifies move-pair equality and hash behavior.
     */
    @Test
    void movePairEqualityUsesTheSameSquares() {
        Square from = ChessBoard.getSquare(6, 4);
        Square to = ChessBoard.getSquare(4, 4);
        MovePair first = new MovePair(from, to);
        MovePair sameMove = new MovePair(from, to);
        MovePair differentMove = new MovePair(from, ChessBoard.getSquare(5, 4));

        assertEquals(first, sameMove);
        assertEquals(first.hashCode(), sameMove.hashCode());
        assertNotEquals(first, differentMove);
    }
    /**
     * Verifies board square queries and invalid-coordinate handling.
     */
    @Test
    void squareQueriesAndCoordinateValidationReflectBoardContents() {
        Square whitePawn = ChessBoard.getSquare(6, 4);

        assertTrue(ChessBoard.getSquareOccupied(6, 4));
        assertTrue(ChessBoard.getSquareOccupied(whitePawn));
        assertSame(whitePawn, ChessBoard.getSquare(6, 4));
        assertTrue(ChessBoard.isValidSquareCoords(6, 4, true, true, false, ChessBoard.getBoard));
        assertFalse(ChessBoard.isValidSquareCoords(6, 4, true, true, true, ChessBoard.getBoard));
        assertTrue(ChessBoard.isValidSquareCoords(5, 4, false, true, true, ChessBoard.getBoard));
        assertFalse(ChessBoard.isValidSquareCoords(-1, 4, false, true, true, ChessBoard.getBoard));
    }
    /**
     * Verifies starting pawn moves and move-set contents.
     */
    @Test
    void moveSetContainsTheStartingPawnsOneAndTwoSquareMoves() {
        ChessBoard.updateMoveSet();

        Square from = ChessBoard.getSquare(6, 4);
        Square oneStep = ChessBoard.getSquare(5, 4);
        Square twoSteps = ChessBoard.getSquare(4, 4);

        ArrayList<MovePair> oneStepMove = ChessBoard.getMoves(new MovePair(from, oneStep));
        ArrayList<MovePair> twoStepMove = ChessBoard.getMoves(new MovePair(from, twoSteps));
        assertEquals(1, oneStepMove.size());
        assertEquals(from, oneStepMove.get(0).from);
        assertEquals(oneStep, oneStepMove.get(0).to);
        assertEquals(1, twoStepMove.size());
        assertTrue(ChessBoard.getMoves(new MovePair(from, ChessBoard.getSquare(3, 4))).isEmpty());
    }
    /**
     * Verifies piece movement against an empty board.
     */
    @Test
    void emptyBoardMoveGenerationMatchesPieceMovement() {
        clearBoard();
        Square center = ChessBoard.getSquare(3, 3);

        Piece knight = new Knight(center, true);
        center.setPiece(knight);
        assertEquals(8, knight.getValidMoves().size());

        clearBoard();
        Piece rook = new Rook(center, true);
        assertEquals(14, rook.getValidMoves().size());

        clearBoard();
        Piece bishop = new Bishop(center, true);
        assertEquals(13, bishop.getValidMoves().size());

        clearBoard();
        Piece queen = new Queen(center, true);
        assertEquals(27, queen.getValidMoves().size());
    }
    /**
     * Verifies movement and capture behavior for sliding pieces.
     */
    @Test
    void slidingPiecesStopAtBlockingPiecesAndMayCaptureOpponents() {
        clearBoard();
        Square origin = ChessBoard.getSquare(4, 1);
        Square enemySquare = ChessBoard.getSquare(4, 0);
        Rook rook = new Rook(origin, true);
        new Pawn(ChessBoard.getSquare(4, 3), true);
        new Knight(enemySquare, false);

        Map<MovePair, ArrayList<MovePair>> moves = rook.getValidMoves();
        Map<MovePair, ArrayList<MovePair>> captures = rook.getValidCaptures();

        assertFalse(moves.containsKey(new MovePair(origin, ChessBoard.getSquare(4, 3))));
        assertTrue(captures.containsKey(new MovePair(origin, enemySquare)));
    }
    /**
     * Verifies pawn forward movement and diagonal captures.
     */
    @Test
    void pawnMovesForwardAndCapturesOnlyAnOpponentDiagonally() {
        clearBoard();
        Square pawnSquare = ChessBoard.getSquare(3, 3);
        Pawn pawn = new Pawn(pawnSquare, true);
        pawnSquare.setPiece(pawn);
        Square forward = ChessBoard.getSquare(2, 3);
        Square enemy = ChessBoard.getSquare(2, 4);
        new Rook(enemy, false);
        new Knight(ChessBoard.getSquare(2, 2), true);

        assertTrue(pawn.getValidMoves().containsKey(new MovePair(pawnSquare, forward)));
        assertFalse(pawn.getValidMoves().containsKey(new MovePair(pawnSquare, enemy)));
        assertTrue(pawn.getValidCaptures().containsKey(new MovePair(pawnSquare, enemy)));
        assertFalse(pawn.getValidCaptures().containsKey(
                new MovePair(pawnSquare, ChessBoard.getSquare(2, 2))));
    }
    /**
     * Verifies attack detection for an unblocked rook.
     */
    @Test
    void attackDetectionFindsAnUnblockedRookAttack() {
        clearBoard();
        new Rook(ChessBoard.getSquare(4, 0), false);
        Square target = ChessBoard.getSquare(4, 5);
        new Pawn(target, true);

        assertTrue(ChessBoard.isAttacked(target, true));
        assertFalse(ChessBoard.isAttacked(target, false));
        assertTrue(ChessBoard.isAttacked(4, 5, true));
    }
    /**
     * Verifies fog-of-war visibility calculations.
     */
    @Test
    void visibilityIncludesFriendlyPiecesAndTheirAvailableMoves() {
        boolean[][] visible = ChessBoard.getVisibleSquares(true);

        assertTrue(visible[6][4]);
        assertTrue(visible[5][4]);
        assertTrue(visible[4][4]);
        assertFalse(visible[1][4]);
    }
    /**
     * Verifies move history initialization and safe undo/redo behavior.
     */
    @Test
    void moveHistoryStartsAtTheRootAndEmptyUndoRedoAreSafe() {
        assertEquals("Game start (current)", ChessBoard.getMoveHistoryTree().toString());
        assertFalse(ChessBoard.undoTurn());
        assertFalse(ChessBoard.redoTurn());
        assertFalse(ChessBoard.checkThreeMoveRule());
    }
    /**
     * Verifies that the starting position is neither check nor checkmate.
     */
    @Test
    void checkAndCheckmateAreFalseForTheStartingPosition() {
        assertFalse(ChessBoard.isCheck(true));
        assertFalse(ChessBoard.isCheck(false));
        assertFalse(ChessBoard.isCheckmate(true));
    }
    /**
     * Verifies pawn promotion on the selected square.
     */
    @Test
    void promotesThePieceOnTheSelectedSquare() {
        clearBoard();
        Square destination = ChessBoard.getSquare(0, 0);
        Pawn pawn = new Pawn(destination, true);
        destination.setPiece(pawn);
        Queen queen = new Queen(ChessBoard.getSquare(7, 7), true);

        ChessBoard.promotePawn(destination, queen);

        assertNull(pawn.currentlyOn);
        assertSame(queen, destination.getPiece());
        assertSame(destination, queen.currentlyOn);
    }
    /**
     * Verifies computer difficulty level storage.
     */
    @Test
    void boardLevelCanBeSetAndRead() {
        board.setLevel(3);

        assertEquals(3, board.getLevel());
    }
    /**
     * Removes every piece and move state from the test board.
     */
    private void clearBoard() {
        for (Square square : board) {
            square.setPiece(null);
        }
    }
}
