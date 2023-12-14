package org.self.chess;

/**
 * Board and StandardSizeBoard should be used instead.
 */
@Deprecated
public class ChessBoard {
    private ChessPiece[][] board;

    public ChessBoard() {
        initializeBoard();
    }

    private void initializeBoard() {
        board = new ChessPiece[8][8];
    }

    public ChessPiece getPiece(int row, int col) {
        return board[row][col];
    }

    public void setPiece(int row, int col, ChessPiece piece) {
        board[row][col] = piece;
    }
}


