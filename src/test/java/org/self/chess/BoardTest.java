package org.self.chess;

import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

import java.util.stream.Collectors;
import java.util.stream.Stream;


@Log4j2
class BoardTest {

    @org.junit.jupiter.api.Test
    void getPiece() {
        var board = StandardSizeBoard.buildStartingBoard();
        var p11 = board.getPiece(Position.fromZeroIndexed(0, 0));
        Assertions.assertEquals(Color.Low, p11.color);
        Assertions.assertEquals(PieceType.Rook, p11.type);
    }


    @org.junit.jupiter.api.Test
    void moveNullOntoRookFails() {
        var board = StandardSizeBoard.buildStartingBoard();
        Assertions.assertThrows(java.lang.NullPointerException.class,
                () -> board.movePiece(Position.fromZeroIndexed(2, 2), Position.fromZeroIndexed(0, 0)));
    }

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
        String boardString = """
    r n b k q b n r
    . . p . p . . .
    . . . p . . . .
    . . . . . . . .
    . . . . . . . .
    . . . . . . . .
    . . . . . . . .
    R N B Q K B N R
    """;

        StandardSizeBoard board = BoardParser.parseString(boardString);
        log.debug(board);
        var queenPosition = Position.fromBoardCoordinate('D', 1);
        var legalMoves = board.getLegalMoves(queenPosition);

        Assertions.assertEquals(Stream.of("D2").map(s->Position.fromBoardCoordinate(s))
                        .collect(Collectors.toSet()),
                legalMoves.stream().collect(Collectors.toSet()));
    }



    @org.junit.jupiter.api.Test
    void legalDiagonalQueenMoveWorks() {
        var board = StandardSizeBoard.buildEmptyBoard();
        board.setUpNonPawnRows();
        log.trace(board);
        board.movePiece(Position.fromZeroIndexed(3, 0), Position.fromZeroIndexed(2, 1));
        log.trace(board);
    }

    @org.junit.jupiter.api.Test
    void legalBishopMoveWorks() {
        var board = StandardSizeBoard.buildEmptyBoard();
        board.setUpNonPawnRows();
        log.trace(board);
        board.movePiece(Position.fromZeroIndexed(2, 0), Position.fromZeroIndexed(3, 1));
        log.trace(board);
    }

    //call the function that we made,
// give it the input as the name of the
// text file we want to read
//@org.junit.jupiter.api.Test
//void spitOutString(){
//        boardParser("SampleBoard.txt");
//}
@org.junit.jupiter.api.Test
void legalKingMoveWorks() {
String boardString = """
                r n b k q b n r
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . P . P . . .
                R N B K Q B N R
                """;

        // King is in d8
        StandardSizeBoard board = BoardParser.parseString(boardString);
        var legalMoves = board.getLegalMoves(Position.fromBoardCoordinate('D', 8));
        Assertions.assertEquals(Stream.of("D7").map(s->Position.fromBoardCoordinate(s))
                .collect(Collectors.toSet()),
                legalMoves.stream().collect(Collectors.toSet()));
    }

    @org.junit.jupiter.api.Test
    void legalQueenMoveWorks() {
        String boardString = """
                r n b k q b n r
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . P P P P . .
                R N B K Q B N R
                """;

        // Queen is in E8
        StandardSizeBoard board = BoardParser.parseString(boardString);
        log.debug(board.toString());
        var legalMoves = board.getLegalMoves(Position.fromBoardCoordinate('E', 8));
        Assertions.assertEquals(0, legalMoves.size());
        //        Assertions.assertEquals(Stream.of("D7").map(s->Position.fromBoardCoordinate(s))
//                        .collect(Collectors.toSet()),
//                legalMoves.stream().collect(Collectors.toSet()));
    }

    @org.junit.jupiter.api.Test
    void legaPawnMoveWorks() {
        String boardString = """
                r n b k q b n r
                . . . . . . . .
                . . . . . . . .
                . . . . . . . .
                . . . . . p . .
                . . . p . p P P
                . P P P P P . .
                R N B K Q B N R
                """;

        StandardSizeBoard board = BoardParser.parseString(boardString);
        log.debug(board.toString());
        Assertions.assertEquals(2, board.getLegalMoves(Position.fromBoardCoordinate('B', 7)).size());
        Assertions.assertEquals(3, board.getLegalMoves(Position.fromBoardCoordinate('C', 7)).size());
        Assertions.assertEquals(0, board.getLegalMoves(Position.fromBoardCoordinate('D', 7)).size());
        Assertions.assertEquals(4, board.getLegalMoves(Position.fromBoardCoordinate('E', 7)).size());
        Assertions.assertEquals(0, board.getLegalMoves(Position.fromBoardCoordinate('F', 7)).size());
        Assertions.assertEquals(2, board.getLegalMoves(Position.fromBoardCoordinate('G', 6)).size());
        Assertions.assertEquals(1, board.getLegalMoves(Position.fromBoardCoordinate('H', 6)).size());

        //        Assertions.assertEquals(Stream.of("D7").map(s->Position.fromBoardCoordinate(s))
//                        .collect(Collectors.toSet()),
//                legalMoves.stream().collect(Collectors.toSet()));
    }

    @org.junit.jupiter.api.Test
    void parseString() {
        String boardString = """
                r n b k q b n r
                p p p p p p p p
                . . . . . . . .
                . . . . . . . .
                P . . . . . . .
                . . . . . . . .
                . P P . P P P P
                R N B K Q B N R
                """;

        // King is in c3
        StandardSizeBoard board = BoardParser.parseString(boardString);
        var formatter = new TerminalPieceFormatter() {
            @Override
            public String toString(Piece p) {
                if (p == null) {
                    return ".";
                }
                var c = p.toString();
                if (p.color == Color.Low) {
                    return c.toUpperCase();
                } else {
                    return c.toLowerCase();
                }
            }
        };
        String rendered = board.toString(formatter);
        Assertions.assertTrue(rendered.contains("P") && rendered.contains("p"));
    }
}