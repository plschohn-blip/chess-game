package org.self.chess;

import lombok.ToString;

public class PieceFormatter implements IPieceFormatter {
    @Override
    public String toString(Piece p) {
        if (null == p) {
            return ".";
        } else {
            PieceType t = p.type;
            Color c = p.color;
            return getPlayerColorString(c) + getPieceCharacter(t,c) + "\u001b[0m";
        }
    }

    private String getPlayerColorString(Color c) {
        switch (c) {
            case Blue:
                return "\u001b[34m";
            case Red:
                return "\u001b[31m";
        }
        throw new RuntimeException("unknown color: "+c);
    }

    private static char getPieceCharacter(PieceType p, Color c) {
        return (char) (getPieceCharacter(p) + (char) (c==Color.Blue ? 6 : 0));
    }

    private static char getPieceCharacter(PieceType p) {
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
