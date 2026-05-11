package org.self.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {

    @Test
    void parseTypeRecognizesAllPieces() {
        assertEquals(PieceType.Pawn, Piece.parseType('p'));
        assertEquals(PieceType.Pawn, Piece.parseType('P'));
        assertEquals(PieceType.Rook, Piece.parseType('r'));
        assertEquals(PieceType.Knight, Piece.parseType('n'));
        assertEquals(PieceType.Bishop, Piece.parseType('b'));
        assertEquals(PieceType.Queen, Piece.parseType('q'));
        assertEquals(PieceType.King, Piece.parseType('k'));
    }

    @Test
    void parseTypeUnknownReturnsNull() {
        assertNull(Piece.parseType('x'));
        assertNull(Piece.parseType('1'));
    }

    @Test
    void parseUppercaseIsHighColor() {
        Piece q = Piece.parse('Q');
        assertNotNull(q);
        assertEquals(PieceType.Queen, q.type);
        assertEquals(Color.High, q.color);
    }

    @Test
    void parseLowercaseIsLowColor() {
        Piece q = Piece.parse('q');
        assertNotNull(q);
        assertEquals(PieceType.Queen, q.type);
        assertEquals(Color.Low, q.color);
    }

    @Test
    void parseInvalidCharReturnsNull() {
        assertNull(Piece.parse('.'));
        assertNull(Piece.parse(' '));
    }

    @Test
    void toStringContainsTypeAndColor() {
        Piece p = new Piece(PieceType.Knight, Color.Low);
        assertTrue(p.toString().contains("Knight"));
        assertTrue(p.toString().contains("Low"));
    }
}
