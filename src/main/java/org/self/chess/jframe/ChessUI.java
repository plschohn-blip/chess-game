package org.self.chess.jframe;

import org.self.chess.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChessUI extends JFrame {
    private JButton[][] chessButtons;
    private final Board chessBoard;
    private final PieceFormatter pieceFormatter;

    public ChessUI() {
        setTitle("Chess Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 600);

        chessBoard = StandardSizeBoard.buildStartingBoard();
        pieceFormatter = new PieceFormatter();
        initializeChessButtons();

        setLayout(new GridLayout(8, 8));
        addChessButtons();

        // Example FEN string for initial ch

        setVisible(true);
    }

    private void initializeChessButtons() {
        chessButtons = new JButton[8][8];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                chessButtons[row][col] = new JButton();
                chessButtons[row][col].setFont(new Font("Arial", Font.PLAIN, 40));
                chessButtons[row][col].setFocusPainted(false);
                int finalRow = row;
                int finalCol = col;

                chessButtons[row][col].setText(pieceFormatter.toString(chessBoard.getPiece(Position.fromZeroIndexed(row, col))));

//                chessButtons[row][col].addActionListener(new ActionListener() {
//                    @Override
//                    public void actionPerformed(ActionEvent e) {
//                        handleChessButtonClick(finalRow, finalCol);
//                    }
//                });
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
        // Handle the logic when a chess button is clicked
        // This is where you'd implement your chess game logic
        // For simplicity, let's just display the piece at the clicked position

        var piece = chessBoard.getPiece(Position.fromZeroIndexed(row, col));
        if (piece != null) {
            JOptionPane.showMessageDialog(this, "Piece: " + pieceFormatter.toString(piece));
        } else {
            JOptionPane.showMessageDialog(this, "Empty Square");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessUI());
    }
}
