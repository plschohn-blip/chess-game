package org.self.chess.jframe;

import org.self.chess.*;

import javax.swing.*;
import java.awt.*;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChessUI extends JFrame {
    private JButton[][] chessButtons;
    private final Board chessBoard;
    private final PieceFormatter pieceFormatter;

    public ChessUI() {
        setTitle("Chess Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000
        );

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
                    button.setText(pieceFormatter.toString(new Piece(piece.type, org.self.chess.Color.Blue)));
                    button.setForeground(piece.color == org.self.chess.Color.Blue ? Color.BLACK : Color.WHITE);
                }
                button.setFont(new Font("Arial", Font.PLAIN, 80));
                button.setOpaque(true);
                button.setBorder(null);
                button.setFocusPainted(true);
                button.setContentAreaFilled(true);
                button.setBackground(((((row % 2 == 0) ? 1 : 0) + col) % 2 == 0) ?
                        Color.decode("0xeb5002") : Color.decode("0x401204"));
                button.addActionListener(e -> handleChessButtonClick(finalRow, finalCol));
            }
        }
    }

    private void addChessButtons() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                add(chessButtons[row][col]);
            }
        }
    }

    private void handleChessButtonClick(int row, int col) {
        var piece = chessBoard.getPiece(Position.fromZeroIndexed(row, col));
        var legalMoves = chessBoard.getLegalMoves(Position.fromZeroIndexed(row, col));
        for (var lm : legalMoves) {
            chessButtons[lm.x][lm.y].setBackground(Color.YELLOW);
        }
//        if (piece != null) {
//            JOptionPane.showMessageDialog(this, "Piece: " + pieceFormatter.toString(piece));
//        } else {
//            JOptionPane.showMessageDialog(this, "Empty Square");
//        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessUI());
    }
}
