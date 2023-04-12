package org.self.chess;

public class Piece {
    public final PieceType type;
    public final Color color;

    public Piece(PieceType type, Color color) {
        this.type = type;
        this.color = color;
    }

    public static PieceType parse(char c) {
        switch (c) {
            case 'P':
            case '\u2659':
                return PieceType.Pawn;
            case 'R':
                return PieceType.Rook;
            case 'N':
                return PieceType.Knight;
            case 'B':
                return PieceType.Bishop;
            case 'Q':
                return PieceType.Queen;
            case 'K':
                return PieceType.King;
            case 'p':
                return PieceType.Pawn;
            case 'r':
                return PieceType.Rook;
            case 'n':
                return PieceType.Knight;
            case 'b':
                return PieceType.Bishop;
            case 'q':
                return PieceType.Queen;
            case 'k':
                return PieceType.King;
            default:
                throw new RuntimeException("Unexpected piece character: "+c);
        }
    }

    public String toString() {
        return type+"("+color+")";
    }
}
