package org.self.chess.jframe;

import lombok.NonNull;
import org.self.chess.*;

import javax.swing.*;
import java.awt.*;
import java.awt.Color;
import java.util.List;


public class ChessUI extends JFrame {
    private @NonNull JButton[][] chessButtons;

    private Position selectedPosition;
    private @NonNull Board chessBoard;
    private @NonNull final PieceFormatter pieceFormatter;
    private Piece selectedPiece;

    private org.self.chess.Color turnColor;
    private JLabel statusLabel;
    private JLabel moveLabel;
    private boolean gameOver;
    private String gameResult;

    public ChessUI() {
        setTitle("Chess Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);

        turnColor = org.self.chess.Color.Low;
        chessBoard = StandardSizeBoard.buildStartingBoard();
        pieceFormatter = new PieceFormatter();
        gameOver = false;
        
        // Create status panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("White's turn");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        moveLabel = new JLabel("Move 1");
        moveLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(moveLabel, BorderLayout.EAST);
        
        // Add menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        newGameItem.addActionListener(e -> newGame());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(newGameItem);
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
        
        initializeChessButtons();

        setLayout(new BorderLayout());
        add(statusPanel, BorderLayout.NORTH);
        
        JPanel boardPanel = new JPanel(new GridLayout(8, 8));
        addChessButtons(boardPanel);
        add(boardPanel, BorderLayout.CENTER);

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
                    button.setForeground(piece.color == org.self.chess.Color.High ? java.awt.Color.BLACK : java.awt.Color.WHITE);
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

    private void addChessButtons(JPanel boardPanel) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                boardPanel.add(chessButtons[row][col]);
            }
        }
    }
    
    private void newGame() {
        chessBoard = StandardSizeBoard.buildStartingBoard();
        turnColor = org.self.chess.Color.Low;
        gameOver = false;
        gameResult = null;
        selectedPosition = null;
        selectedPiece = null;
        statusLabel.setText("White's turn");
        moveLabel.setText("Move 1");
        refreshChessButtons();
    }

    private void handleSquareSelected(int row, int col) {
        if (gameOver) return;
        
        if (selectedPosition == null) {
            selectPiece(row, col);
        } else {
            moveSelectedPiece(row, col);
        }
    }

    private void selectPiece(int row, int col) {
        var pos = Position.fromZeroIndexed(row, col);
        var piece = chessBoard.getPiece(pos);
        if (piece != null && piece.color == turnColor) {
            selectedPosition = pos;
            selectedPiece = piece;
            highlightLegalMoves(selectedPosition);
        }
    }

    private void moveSelectedPiece(int row, int col) {
        Position destination = Position.fromZeroIndexed(row, col);
        
        // Check if this is a valid move
        List<Position> validMoves = chessBoard.getValidLegalMoves(selectedPosition);
        
        try {
            if (selectedPiece != null && validMoves.contains(destination)) {
                // Check for pawn promotion
                PieceType promotionPiece = null;
                if (selectedPiece.type == PieceType.Pawn && 
                    ((turnColor == org.self.chess.Color.Low && destination.y == 7) || 
                     (turnColor == org.self.chess.Color.High && destination.y == 0))) {
                    promotionPiece = showPromotionDialog();
                    if (promotionPiece == null) return; // Cancelled
                }
                
                Piece capturedPiece = chessBoard.movePiece(selectedPosition, destination);
                
                // Handle pawn promotion
                if (promotionPiece != null) {
                    chessBoard.promotePawn(destination, promotionPiece);
                }
                
                chessBoard.updateGameState(selectedPosition, destination, selectedPiece);
                
                refreshChessButtons();
                
                // Check game state
                checkGameState();
            }
            // If invalid move, just deselect
        } catch (IllegalMoveException ignored) {
        }

        // reset whether illegal or not
        setDefaultBackground();
        selectedPosition = null;
        selectedPiece = null;
    }
    
    private void checkGameState() {
        org.self.chess.Color opponent = turnColor == org.self.chess.Color.Low ? org.self.chess.Color.High : org.self.chess.Color.Low;
        
        if (chessBoard.isCheckmate(opponent)) {
            gameOver = true;
            String winner = turnColor == org.self.chess.Color.Low ? "White" : "Black";
            gameResult = "Checkmate! " + winner + " wins!";
            statusLabel.setText(gameResult);
            JOptionPane.showMessageDialog(this, gameResult, "Game Over", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (chessBoard.isStalemate(opponent)) {
            gameOver = true;
            gameResult = "Draw by stalemate!";
            statusLabel.setText(gameResult);
            JOptionPane.showMessageDialog(this, gameResult, "Game Over", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (chessBoard.isInCheck(opponent)) {
            statusLabel.setText((opponent == org.self.chess.Color.Low ? "White" : "Black") + " is in CHECK!");
        } else {
            // Switch turns
            turnColor = (turnColor == org.self.chess.Color.High)
                    ? org.self.chess.Color.Low : org.self.chess.Color.High;
            statusLabel.setText((turnColor == org.self.chess.Color.Low ? "White" : "Black") + "'s turn");
        }
    }
    
    private PieceType showPromotionDialog() {
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Choose piece for promotion:", 
            "Pawn Promotion",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            "Queen");
        
        switch (choice) {
            case 1: return PieceType.Rook;
            case 2: return PieceType.Bishop;
            case 3: return PieceType.Knight;
            default: return PieceType.Queen;
        }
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
        if (position == null || gameOver) {
            return;
        }

        setDefaultBackground();

        // Get VALID moves (filtering those that leave king in check)
        List<Position> validMoves = chessBoard.getValidLegalMoves(position);
        
        for (var lm : validMoves) {
            if (lm != null && lm.x >= 0 && lm.x < 8 && lm.y >= 0 && lm.y < 8) {
                chessButtons[lm.x][lm.y].setBackground(java.awt.Color.YELLOW);
            }
        }
        
        // Highlight selected piece
        chessButtons[position.x][position.y].setBackground(java.awt.Color.CYAN);
    }



    private void setDefaultBackground() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                var button = chessButtons[row][col];

                button.setBackground(((((row % 2 == 0) ? 1 : 0) + col) % 2 == 0) ?
                        java.awt.Color.decode("0xeb5002") : java.awt.Color.decode("0x401204"));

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
