package org.self.chess;

public class ChessPiece {
    private final char type;

    public ChessPiece(char type) {
        this.type = type;
    }

    public String getType() {
        return switch (type) {
            case 'p' -> "♟"; // Pawn
            case 'r' -> "♜"; // Rook
            case 'n' -> "♞"; // Knight
            case 'b' -> "♝"; // Bishop
            case 'q' -> "♛"; // Queen
            case 'k' -> "♚"; // King
            case 'P' -> "♙"; // Pawn (white)
            case 'R' -> "♖"; // Rook (white)
            case 'N' -> "♘"; // Knight (white)
            case 'B' -> "♗"; // Bishop (white)
            case 'Q' -> "♕"; // Queen (white)
            case 'K' -> "♔"; // King (white)
            default -> "";
        };
    }
}
