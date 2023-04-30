package org.self.chess;

public class Piece {
    public final PieceType type;
    public final Color color;

    public Piece(PieceType type, Color color) {
        this.type = type;
        this.color = color;
    }

    public static PieceType parseType(char c) {
        switch (Character.toUpperCase(c)) {
            case 'P':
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
            default:
                return null;
        }
    }

    public static Piece parse(char c) {
        var pt = parseType(c);

        if (pt == null) {
            return null;
        } else if (Character.isUpperCase(c)) {
            return new Piece(pt, Color.Red);
        } else {
            return new Piece(pt, Color.Blue);
        }
    }

    public String toString() {
        return type+"("+color+")";
    }
}
