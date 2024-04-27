package org.self.chess;

import lombok.NonNull;

public class TerminalPieceFormatter extends PieceFormatter {

    @Override
    protected String getPlayingPiece(@NonNull Piece p) {
        PieceType t = p.type;
        Color c = p.color;
        return getPlayerColorString(c) + super.getPlayingPiece(p) + "\u001b[0m";
    }

    private String getPlayerColorString(Color c) {
        switch (c) {
            case High:
                return "\u001b[34m";
            case Low:
                return "\u001b[31m";
        }
        throw new RuntimeException("unknown color: "+c);
    }
}
