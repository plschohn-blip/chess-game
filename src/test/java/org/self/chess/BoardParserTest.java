package org.self.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardParserTest {

    @Test
    void parseStringBuildsExpectedPieces() {
        String diagram = """
                ........
                ........
                ........
                ........
                ........
                ........
                ........
                n.......
                """;
        StandardSizeBoard board = BoardParser.parseString(diagram);
        Piece corner = board.getPiece(Position.fromZeroIndexed(0, 0));
        assertNull(corner);
        Piece knight = board.getPiece(Position.fromZeroIndexed(0, 7));
        assertNotNull(knight);
        assertEquals(PieceType.Knight, knight.type);
        assertEquals(Color.Low, knight.color);
    }

    @Test
    void parseStringEmptySquaresAndPieces() {
        String diagram = """
                r......r
                ........
                ........
                ........
                ........
                ........
                ........
                R......R
                """;
        StandardSizeBoard board = BoardParser.parseString(diagram);
        assertEquals(PieceType.Rook, board.getPiece(Position.fromZeroIndexed(0, 0)).type);
        assertEquals(Color.High, board.getPiece(Position.fromZeroIndexed(0, 0)).color);
        assertEquals(PieceType.Rook, board.getPiece(Position.fromZeroIndexed(7, 7)).type);
        assertEquals(Color.Low, board.getPiece(Position.fromZeroIndexed(7, 7)).color);
    }
}
