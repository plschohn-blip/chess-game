package org.self.chess;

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
            addPiece(new Piece(PieceType.Rook, c), new Position(0, y));
            addPiece(new Piece(PieceType.Knight, c), new Position(1, y));
            addPiece(new Piece(PieceType.Bishop, c), new Position(2, y));
            addPiece(new Piece(PieceType.Queen, c), new Position(3, y));
            addPiece(new Piece(PieceType.Knight, c), new Position(4, y));
            addPiece(new Piece(PieceType.Bishop, c), new Position(5, y));
            addPiece(new Piece(PieceType.Knight, c), new Position(6, y));
            addPiece(new Piece(PieceType.Rook, c), new Position(7, y));
        };

        setStandardRow.accept(0, Color.Blue);
        setStandardRow.accept(DIMENSION-1, Color.Red);
    }

    private void setUpPawnRows() {
        BiConsumer<Integer, Color> setPawnRow = (Integer y, Color c) -> {
            for (int i = 0; i < DIMENSION; ++i) {
                addPiece(new Piece(PieceType.Pawn, c), new Position(i, y));
            }
        };
        setPawnRow.accept(1, Color.Blue);
        setPawnRow.accept(DIMENSION - 2, Color.Red);
    }
}
