package org.self.chess;

import lombok.Data;
import org.self.chess.jframe.ChessUI;

public class Game {
    @Data
    public static class GameResult {
        private final boolean ongoing;
        private final String result;
        private final String message;
        
        public static GameResult ongoing() {
            return new GameResult(true, null, null);
        }
        
        public static GameResult checkmate(Color winner) {
            String winnerName = winner == Color.Low ? "White" : "Black";
            return new GameResult(false, "checkmate", winnerName + " wins by checkmate!");
        }
        
        public static GameResult stalemate() {
            return new GameResult(false, "stalemate", "Draw by stalemate!");
        }
        
        public static GameResult resign(Color winner) {
            String winnerName = winner == Color.Low ? "White" : "Black";
            return new GameResult(false, "resign", winnerName + " wins by resignation!");
        }
    }
    
    private final Board board;
    private Color currentTurn;
    private int moveCount;
    private boolean gameOver;
    private GameResult result;
    
    public Game() {
        this.board = StandardSizeBoard.buildStartingBoard();
        this.currentTurn = Color.Low; // White moves first
        this.moveCount = 1;
        this.gameOver = false;
    }

    /** Application entry: opens the Swing board (see {@link ChessUI}). */
    public static void main(String[] args) {
        ChessUI.main(args);
    }

    // Getters for UI
    public Board getBoard() {
        return board;
    }
    
    public Color getCurrentTurn() {
        return currentTurn;
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public GameResult getResult() {
        return result;
    }
}
