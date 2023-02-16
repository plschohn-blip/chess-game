
import org.junit.jupiter.api.Assertions;


class BoardTest {

    private static void log(Object s) {
        System.out.println(s);
    }

    @org.junit.jupiter.api.Test
    void getPiece() {
        var board = new StandardBoard();
        var p11 = board.getPiece(new Position(0, 0));
        Assertions.assertEquals(Color.Blue, p11.color);
        Assertions.assertEquals(PieceType.Rook, p11.type);
    }



    @org.junit.jupiter.api.Test
    void moveNullOntoRookFails() {
        var board = new StandardBoard();
        Assertions.assertThrows(PositionOccupiedException.class,
                () -> board.movePiece(new Position(2, 2), new Position(0, 0)));
    }

    @org.junit.jupiter.api.Test
    void movePieceOntoOtherFullyReversesMove() {
        var board = new StandardBoard();
        Piece p00Before = board.getPiece(new Position(0,0));
        Piece p01Before = board.getPiece(new Position(0,1));
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(new Position(0,0), new Position(0,1)));
        Piece p00After = board.getPiece(new Position(0,0));
        Piece p01After = board.getPiece(new Position(0,1));
        Assertions.assertEquals(p00Before, p00After);
        Assertions.assertEquals(p01Before, p01After);
        System.out.println(p00After);
        System.out.println(p01After);
        log("hi");
    }

    @org.junit.jupiter.api.Test
    void testPositionsAreEqual() {
        Assertions.assertTrue(new Position(0,6).equals(new Position(0, 6)));
    }

    @org.junit.jupiter.api.Test
    void legalRookAttackWorks() {
        var board = new TestBoard();
        board.removePiece(new Position(0,1));
        log(board);
        board.movePiece(new Position(0,0), new Position(0, 6));
        log(board);
    }

    @org.junit.jupiter.api.Test
    void illegalRookAttackFails() {
        var board = new StandardBoard();
        log(board);
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(new Position(0,0), new Position(0, 6)));
        log(board);
    }

    @org.junit.jupiter.api.Test
    void moveRookPastPawnsFail() {
        log("Don't forget to write a test for attacking!");
        var board = new StandardBoard();
        Assertions.assertThrows(IllegalMoveException.class,
                () -> board.movePiece(new Position(0,0), new Position(2,2)));
    }

    @org.junit.jupiter.api.Test
    void illegalQueenAttackFails() {
        var board = new StandardBoard();
        Assertions.assertThrows(PositionOccupiedException.class,
            () -> board.movePiece(new Position(4,0), new Position(4,3)));
    }
}