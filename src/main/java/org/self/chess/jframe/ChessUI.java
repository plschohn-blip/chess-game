package org.self.chess.jframe;

import lombok.NonNull;
import org.self.chess.*;

import javax.swing.*;
import java.awt.*;
import java.awt.Color;


public class ChessUI extends JFrame {
    private @NonNull JButton[][] chessButtons;

    private Position selectedPosition;
    private @NonNull final Board chessBoard;
    private @NonNull final PieceFormatter pieceFormatter;
    private Piece selectedPiece;

    private org.self.chess.Color turnColor;

    public ChessUI() {
        setTitle("Chess Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);

        turnColor = org.self.chess.Color.Low;
        chessBoard = StandardSizeBoard.buildStartingBoard();
        pieceFormatter = new PieceFormatter();
        initializeChessButtons();

        setLayout(new GridLayout(8, 8));
        addChessButtons();

        setVisible(true);
    }

    private void initializeChessButtons() {
        chessButtons = new JButton[8][8];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                var button = new JButton();
                chessButtons[row][col] = button;

                final int finalRow = row;
                final int finalCol = col;

                var piece = chessBoard.getPiece(Position.fromZeroIndexed(row, col));
                if (piece != null) {
                    button.setText(pieceFormatter.toString(new Piece(piece.type, org.self.chess.Color.High)));
                    button.setForeground(piece.color == org.self.chess.Color.High ? Color.BLACK : Color.WHITE);
                }
                button.setFont(new Font("Arial", Font.PLAIN, 80));
                button.setOpaque(true);
                button.setBorder(null);
                button.setFocusPainted(true);
                button.setContentAreaFilled(true);
                button.addActionListener(e -> handleSquareSelected(finalRow, finalCol));
            }
        }
        setDefaultBackground();
    }

    private void addChessButtons() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                add(chessButtons[row][col]);
            }
        }
    }

    private void handleSquareSelected(int row, int col) {
        if (selectedPosition == null) {
            selectPiece(row, col);
        } else {
            moveSelectedPiece(row, col);
        }
    }

    private void selectPiece(int row, int col) {
        var pos = Position.fromZeroIndexed(row, col);
        var piece = chessBoard.getPiece(pos);
        if (piece.color == turnColor) {
            selectedPosition = pos;
            selectedPiece = piece;
            highlightLegalMoves(selectedPosition);
        }
    }

    private void moveSelectedPiece(int row, int col) {
        Position destination = Position.fromZeroIndexed(row, col);
        try {
            if (selectedPiece != null) {
                Piece capturedPiece = chessBoard.movePiece(selectedPosition, destination);
                refreshChessButtons();
            }
            turnColor = (turnColor == org.self.chess.Color.High)
                    ? org.self.chess.Color.Low : org.self.chess.Color.High;
        } catch (IllegalMoveException ignored) {
        }

        // reset whether illegal or not
        setDefaultBackground();
        selectedPosition = null;
        selectedPiece = null;
    }


    private void refreshChessButtons() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                var button = chessButtons[row][col];
                var piece = chessBoard.getPiece(Position.fromZeroIndexed(row, col));

                if (piece != null) {
                    button.setText(pieceFormatter.toString(new Piece(piece.type, org.self.chess.Color.High)));
                    button.setForeground(piece.color == org.self.chess.Color.High ? Color.BLACK : Color.WHITE);
                } else {
                    button.setText("");
                    button.setForeground(null);
                }


            }
        }
    }



    private void highlightLegalMoves(Position position) {
        if (position == null) {
            return;
        }

        setDefaultBackground();

        for (var lm : chessBoard.getLegalMoves(position)) {
            if (lm != null && lm.x >= 0 && lm.x < 8 && lm.y >= 0 && lm.y < 8) {
                chessButtons[lm.x][lm.y].setBackground(Color.YELLOW);
            }
        }
    }



    private void setDefaultBackground() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                var button = chessButtons[row][col];

                button.setBackground(((((row % 2 == 0) ? 1 : 0) + col) % 2 == 0) ?
                        Color.decode("0xeb5002") : Color.decode("0x401204"));

                button.setBorder(null);
                button.setContentAreaFilled(false);
                button.setOpaque(true);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChessUI::new);
    }
}
