package org.self.chess;

import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;


@Log4j2
class BoardTest {

    @org.junit.jupiter.api.Test
    void getPiece() {
        var board = StandardSizeBoard.buildStartingBoard();
        var p11 = board.getPiece(new Position(0, 0));
        Assertions.assertEquals(Color.Blue, p11.color);
        Assertions.assertEquals(PieceType.Rook, p11.type);
    }



    @org.junit.jupiter.api.Test
    void moveNullOntoRookFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        Assertions.assertThrows(PositionOccupiedException.class,
                () -> board.movePiece(new Position(2, 2), new Position(0, 0)));
    }
    //delete above test

    @org.junit.jupiter.api.Test
    void movePieceOntoOtherFullyReversesMove() {
        var board = StandardSizeBoard.buildStartingBoard();
        Piece p00Before = board.getPiece(new Position(0,0));
        Piece p01Before = board.getPiece(new Position(0,1));
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(new Position(0,0), new Position(0,1)));
        Piece p00After = board.getPiece(new Position(0,0));
        Piece p01After = board.getPiece(new Position(0,1));
        Assertions.assertEquals(p00Before, p00After);
        Assertions.assertEquals(p01Before, p01After);
        log.trace(p00After);
        log.trace(p01After);
    }

    @org.junit.jupiter.api.Test
    void testPositionsAreEqual() {
        Assertions.assertTrue(new Position(0,6).equals(new Position(0, 6)));
    }

    @org.junit.jupiter.api.Test
    void legalRookAttackWorks() {
        var board = StandardSizeBoard.buildStartingBoard();
        board.removePiece(new Position(0,1));
        log.trace(board);
        board.movePiece(new Position(0,0), new Position(0, 6));
        log.trace(board);
    }

    @org.junit.jupiter.api.Test
    void illegalRookAttackFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        log.trace(board);
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(new Position(0,0), new Position(0, 6)));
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
                () -> board.movePiece(new Position(0,0), new Position(2,2)));
    }

    @org.junit.jupiter.api.Test
    void illegalQueenAttackFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        Assertions.assertThrows(PositionOccupiedException.class,
            () -> board.movePiece(new Position(3,0), new Position(3,3)));
    }
}