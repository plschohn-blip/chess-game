package org.self.chess;

import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Log4j2
class BoardTest {

    @org.junit.jupiter.api.Test
    void getPiece() {
        var board = StandardSizeBoard.buildStartingBoard();
        var p11 = board.getPiece(Position.fromZeroIndexed(0, 0));
        Assertions.assertEquals(Color.Blue, p11.color);
        Assertions.assertEquals(PieceType.Rook, p11.type);
    }


    @org.junit.jupiter.api.Test
    void moveNullOntoRookFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        Assertions.assertThrows(java.lang.NullPointerException.class,
                () -> board.movePiece(Position.fromZeroIndexed(2, 2), Position.fromZeroIndexed(0, 0)));
    }
    //delete above test

    @org.junit.jupiter.api.Test
    void movePieceOntoOtherFullyReversesMove() {
        var board = StandardSizeBoard.buildStartingBoard();
        Piece p00Before = board.getPiece(Position.fromZeroIndexed(0, 0));
        Piece p01Before = board.getPiece(Position.fromZeroIndexed(0, 1));
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(Position.fromZeroIndexed(0, 0), Position.fromZeroIndexed(0, 1)));
        Piece p00After = board.getPiece(Position.fromZeroIndexed(0, 0));
        Piece p01After = board.getPiece(Position.fromZeroIndexed(0, 1));
        Assertions.assertEquals(p00Before, p00After);
        Assertions.assertEquals(p01Before, p01After);
        log.trace(p00After);
        log.trace(p01After);
    }

    @org.junit.jupiter.api.Test
    void testPositionsAreEqual() {
        Assertions.assertTrue(Position.fromZeroIndexed(0, 6).equals(Position.fromZeroIndexed(0, 6)));
    }

    @org.junit.jupiter.api.Test
    void legalRookAttackWorks() {
        var board = StandardSizeBoard.buildStartingBoard();
        board.removePiece(Position.fromZeroIndexed(0, 1));
        log.trace(board);
        board.movePiece(Position.fromZeroIndexed(0, 0), Position.fromZeroIndexed(0, 6));
        log.trace(board);
    }

    @org.junit.jupiter.api.Test
    void illegalRookAttackFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        log.trace(board);
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(Position.fromZeroIndexed(0, 0), Position.fromZeroIndexed(0, 6)));
        log.trace(board);
    }

    @org.junit.jupiter.api.Test
    void moveRookPastPawnsFail() {
        log.trace("hi1");
        log.debug("hi2");
        log.info("hi3");
        log.warn("hi4");
        log.error("hi5");
        log.error("Don't forget to write a test for attacking!");
        var board = StandardSizeBoard.buildStartingBoard();
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(Position.fromZeroIndexed(0, 0), Position.fromZeroIndexed(2, 2)));
    }

    @org.junit.jupiter.api.Test
    void illegalQueenAttackFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(Position.fromZeroIndexed(3, 0), Position.fromZeroIndexed(2, 0)));
    }

    @org.junit.jupiter.api.Test
    void legalStraightQueenMoveWorks() {
        var board = StandardSizeBoard.buildEmptyBoard();
        board.setUpNonPawnRows();
        log.trace(board);
        board.movePiece(Position.fromZeroIndexed(3,0), Position.fromZeroIndexed(3, 3));
        log.trace(board);
    }
    @org.junit.jupiter.api.Test
    void legalDiagonalQueenMoveWorks() {
        var board = StandardSizeBoard.buildEmptyBoard();
        board.setUpNonPawnRows();
        log.trace(board);
        board.movePiece(Position.fromZeroIndexed(3,0), Position.fromZeroIndexed(2, 1));
        log.trace(board);
    }
    @org.junit.jupiter.api.Test
    void legalBishopMoveWorks() {
        var board = StandardSizeBoard.buildEmptyBoard();
        board.setUpNonPawnRows();
        log.trace(board);
        board.movePiece(Position.fromZeroIndexed(2,0), Position.fromZeroIndexed(3, 1));
        log.trace(board);
    }

    @org.junit.jupiter.api.Test
    void legalKingMoveWorks() {
        String boardString = """
                R N B Q K B N R
                P P P P P P P P
                . . . . . . . .
                . . . . . . . .
                p . . . . . . .
                . . . . . . . .
                . p p . p p p p
                r n b k q b n r""";

        // King is in c3
        StandardSizeBoard board = new StandardSizeBoard(boardString);
        var legalMoves =
                board.getLegalMoves(Position.fromBoardCoordinate('c', 1));
        Assertions.assertEquals(Set.of("c2"),
                legalMoves.stream().collect(Collectors.toSet()));
    }
}