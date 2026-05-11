package org.self.chess;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardRulesTest {

    @Test
    void startingPositionNotInCheckOrMateOrStalemate() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        assertFalse(board.isInCheck(Color.Low));
        assertFalse(board.isInCheck(Color.High));
        assertFalse(board.isCheckmate(Color.Low));
        assertFalse(board.isCheckmate(Color.High));
        assertFalse(board.isStalemate(Color.Low));
        assertFalse(board.isStalemate(Color.High));
    }

    @Test
    void findKingOnStartingBoard() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        assertEquals(Position.fromBoardCoordinate('E', 1), board.findKing(Color.Low));
        assertEquals(Position.fromBoardCoordinate('E', 8), board.findKing(Color.High));
    }

    @Test
    void blackKingMatedByQueenProtectedByWhiteKing() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.High), Position.fromBoardCoordinate('A', 8));
        board.addPiece(new Piece(PieceType.Queen, Color.Low), Position.fromBoardCoordinate('B', 7));
        board.addPiece(new Piece(PieceType.King, Color.Low), Position.fromBoardCoordinate('C', 6));

        assertTrue(board.isInCheck(Color.High));
        assertTrue(board.isCheckmate(Color.High));
        assertFalse(board.isStalemate(Color.High));
    }

    @Test
    void loneKingsHaveLegalMoves() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.Low), Position.fromBoardCoordinate('E', 1));
        board.addPiece(new Piece(PieceType.King, Color.High), Position.fromBoardCoordinate('E', 8));
        assertTrue(board.hasLegalMoves(Color.Low));
        assertTrue(board.hasLegalMoves(Color.High));
        assertFalse(board.isStalemate(Color.Low));
    }

    @Test
    void getValidLegalMovesReturnsEmptyForEmptySquare() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        assertTrue(board.getValidLegalMoves(Position.fromBoardCoordinate('E', 4)).isEmpty());
    }

    @Test
    void getLegalMovesOnNullSquareThrows() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        assertThrows(NullPointerException.class,
                () -> board.getLegalMoves(Position.fromBoardCoordinate('D', 4)));
    }

    @Test
    void addPieceOnOccupiedSquareThrows() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        assertThrows(PositionOccupiedException.class,
                () -> board.addPiece(new Piece(PieceType.Knight, Color.Low), Position.fromBoardCoordinate('E', 1)));
    }

    @Test
    void promotePawnReplacesPiece() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        Position corner = Position.fromBoardCoordinate('A', 8);
        board.addPiece(new Piece(PieceType.Pawn, Color.Low), corner);
        board.promotePawn(corner, PieceType.Queen);
        Piece p = board.getPiece(corner);
        assertEquals(PieceType.Queen, p.type);
        assertEquals(Color.Low, p.color);
    }

    @Test
    void needsPromotionOnlyForPawnOnBackRank() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.Pawn, Color.Low), Position.fromBoardCoordinate('A', 8));
        assertTrue(board.needsPromotion(Position.fromBoardCoordinate('A', 8)));
        board.addPiece(new Piece(PieceType.Pawn, Color.Low), Position.fromBoardCoordinate('B', 2));
        assertFalse(board.needsPromotion(Position.fromBoardCoordinate('B', 2)));
    }

    @Test
    void updateGameStateMarksKingMoved() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        Piece king = board.getPiece(Position.fromBoardCoordinate('E', 1));
        assertFalse(board.getGameState().isWhiteKingMoved());
        board.updateGameState(Position.fromBoardCoordinate('E', 1), Position.fromBoardCoordinate('E', 2), king);
        assertTrue(board.getGameState().isWhiteKingMoved());
    }

    @Test
    void gameStateCopyIsIndependent() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        Board.GameState original = board.getGameState();
        Board.GameState copy = original.copy();
        copy.setWhiteKingMoved(true);
        assertFalse(board.getGameState().isWhiteKingMoved());
    }

    @Test
    void boardCopyPreservesPiecesIndependently() {
        StandardSizeBoard board = StandardSizeBoard.buildStartingBoard();
        Board copy = board.copy();
        copy.movePiece(Position.fromBoardCoordinate('E', 2), Position.fromBoardCoordinate('E', 4));
        assertNotNull(board.getPiece(Position.fromBoardCoordinate('E', 2)));
        assertNull(board.getPiece(Position.fromBoardCoordinate('E', 4)));
    }

    @Test
    void isInCheckWhenRookAttacksKingAlongFile() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.High), Position.fromBoardCoordinate('H', 8));
        board.addPiece(new Piece(PieceType.Rook, Color.Low), Position.fromBoardCoordinate('H', 1));
        assertTrue(board.isInCheck(Color.High));
    }

    @Test
    void canMoveToRejectsSteppingIntoEnemyQueenLine() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.Low), Position.fromBoardCoordinate('E', 1));
        board.addPiece(new Piece(PieceType.Queen, Color.High), Position.fromBoardCoordinate('F', 3));
        Position kingPos = Position.fromBoardCoordinate('E', 1);
        Position intoLine = Position.fromBoardCoordinate('F', 2);
        assertFalse(board.canMoveTo(kingPos, intoLine, Color.Low));
    }

    @Test
    void legalMovesDoNotIncludeCapturingEnemyKing() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.High), Position.fromBoardCoordinate('A', 8));
        board.addPiece(new Piece(PieceType.Rook, Color.Low), Position.fromBoardCoordinate('A', 1));
        Position kingSq = Position.fromBoardCoordinate('A', 8);
        Position rookSq = Position.fromBoardCoordinate('A', 1);
        List<Position> rookMoves = board.getLegalMoves(rookSq);
        assertFalse(rookMoves.contains(kingSq));
        assertTrue(board.getValidLegalMoves(rookSq).stream().noneMatch(p -> p.equals(kingSq)));
    }

    @Test
    void isInCheckStillTrueWhenRookAttacksKingAlongFile() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.High), Position.fromBoardCoordinate('A', 8));
        board.addPiece(new Piece(PieceType.Rook, Color.Low), Position.fromBoardCoordinate('A', 1));
        assertTrue(board.isInCheck(Color.High));
    }

    @Test
    void movePieceRejectsKingCaptureEvenIfBypassed() {
        StandardSizeBoard board = StandardSizeBoard.buildEmptyBoard();
        board.addPiece(new Piece(PieceType.King, Color.High), Position.fromBoardCoordinate('A', 8));
        board.addPiece(new Piece(PieceType.Rook, Color.Low), Position.fromBoardCoordinate('A', 1));
        assertThrows(IllegalMoveException.class,
                () -> board.movePiece(Position.fromBoardCoordinate('A', 1), Position.fromBoardCoordinate('A', 8)));
    }

    @Test
    void illegalMoveExceptionInstantiates() {
        assertNotNull(new IllegalMoveException());
    }

    @Test
    void positionOccupiedExceptionIsIllegalMove() {
        assertTrue(new PositionOccupiedException() instanceof IllegalMoveException);
    }
}
