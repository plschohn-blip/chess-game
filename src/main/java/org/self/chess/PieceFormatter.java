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
        return (char) (getPieceCharacter(p) + (char) (c==Color.High ? 6 : 0));
    }

    protected char getPieceCharacter(PieceType p) {
        switch (p) {
            case Pawn:
                return '♙';
            case Bishop:
                return '♗';
            case King:
                return '♔';
            case Knight:
                return '♘';
            case Queen:
                return '♕';
            case Rook:
                return '♖';
            default:
                throw new RuntimeException("Unkown piece type: "+ p);
        }
    }
}
