package org.self.chess;
import lombok.extern.log4j.Log4j2;

import java.io.*;

@Log4j2
public class BoardParser {
    public static StandardSizeBoard parseString(String boardString) {
        try (var r = new StringReader(boardString)) {
            try {
                return parse(r);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static StandardSizeBoard parse(Reader stringReader) throws IOException {
        int x=0, y=0;
        int c = -1;
        var board = StandardSizeBoard.buildEmptyBoard();
        while ((c = stringReader.read()) > 0) {
            if (c == '\n') {
                x=0;
                y = y+1;
            } else if (c == '.') {
                x = x+1;
            } else {
                var p = Piece.parse((char) c);
                if (p != null) {
                    log.trace("Adding " + p + " @ " + x + "," + y);
                    board.addPiece(p, Position.fromZeroIndexed(x, y));
                    log.trace("board=" + board);
                    x = x + 1;
                }
            }
        }
        return board;
    }

    public Board parseFile(String fileName) throws IOException {
        try (var fis = new FileInputStream(fileName);
             var reader = new InputStreamReader(fis)) {
            return parse(reader);
        }
    }
}
