package org.self.chess;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.function.BiConsumer;

public final class StandardSizeBoard extends Board {
    final static int DIMENSION = 8;
    private StandardSizeBoard() {
        super(8);
    }
    public static StandardSizeBoard buildStartingBoard() {
        var b = new StandardSizeBoard();
        b.setupPieces();
        return b;
    }
    
    public static StandardSizeBoard buildEmptyBoard() {
        return new StandardSizeBoard();
    }

    protected void setupPieces() {
        setUpPawnRows();
        setUpNonPawnRows();
    }

    public void setUpNonPawnRows() {
        BiConsumer<Integer, Color> setStandardRow = (Integer y, Color c) -> {
            addPiece(new Piece(PieceType.Rook, c), Position.fromZeroIndexed(0, y));
            addPiece(new Piece(PieceType.Knight, c), Position.fromZeroIndexed(1, y));
            addPiece(new Piece(PieceType.Bishop, c), Position.fromZeroIndexed(2, y));
            addPiece(new Piece(PieceType.Queen, c), Position.fromZeroIndexed(3, y));
            addPiece(new Piece(PieceType.King, c), Position.fromZeroIndexed(4, y));
            addPiece(new Piece(PieceType.Bishop, c), Position.fromZeroIndexed(5, y));
            addPiece(new Piece(PieceType.Knight, c), Position.fromZeroIndexed(6, y));
            addPiece(new Piece(PieceType.Rook, c), Position.fromZeroIndexed(7, y));
        };

        setStandardRow.accept(0, Color.Blue);
        setStandardRow.accept(DIMENSION-1, Color.Red);
    }

    private void setUpPawnRows() {
        BiConsumer<Integer, Color> setPawnRow = (Integer y, Color c) -> {
            for (int i = 0; i < DIMENSION; ++i) {
                addPiece(new Piece(PieceType.Pawn, c), Position.fromZeroIndexed(i, y));
            }
        };
        setPawnRow.accept(1, Color.Blue);
        setPawnRow.accept(DIMENSION - 2, Color.Red);
    }
}
