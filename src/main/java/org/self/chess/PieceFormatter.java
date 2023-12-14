package org.self.chess;

import lombok.NonNull;

public class PieceFormatter implements IPieceFormatter {
    public String toString(Piece p) {
        return null == p ? "." : getPlayingPiece(p);
    }

    protected String getPlayingPiece(@NonNull Piece p) {
        PieceType t = p.type;
        Color c = p.color;
        return String.valueOf(getPieceCharacter(t,c));

    }

    protected char getPieceCharacter(PieceType p, Color c) {
        return (char) (getPieceCharacter(p) + (char) (c==Color.Blue ? 6 : 0));
    }

    protected char getPieceCharacter(PieceType p) {
        switch (p) {
            case Pawn:
                return '\u2659';
            case Bishop:
                return '\u2657';
            case King:
                return '\u2654';
            case Knight:
                return '\u2658';
            case Queen:
                return '\u2655';
            case Rook:
                return '\u2656';
            default:
                throw new RuntimeException("Unkown piece type: "+ p);
        }
    }
}
