package org.self.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChessPieceTest {

    @Test
    void getTypeMapsLowercaseBlackSymbols() {
        assertEquals("♟", new ChessPiece('p').getType());
        assertEquals("♜", new ChessPiece('r').getType());
        assertEquals("♞", new ChessPiece('n').getType());
        assertEquals("♝", new ChessPiece('b').getType());
        assertEquals("♛", new ChessPiece('q').getType());
        assertEquals("♚", new ChessPiece('k').getType());
    }

    @Test
    void getTypeMapsUppercaseWhiteSymbols() {
        assertEquals("♙", new ChessPiece('P').getType());
        assertEquals("♖", new ChessPiece('R').getType());
        assertEquals("♘", new ChessPiece('N').getType());
        assertEquals("♗", new ChessPiece('B').getType());
        assertEquals("♕", new ChessPiece('Q').getType());
        assertEquals("♔", new ChessPiece('K').getType());
    }

    @Test
    void getTypeUnknownReturnsEmpty() {
        assertEquals("", new ChessPiece('z').getType());
    }
}
