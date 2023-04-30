package org.self.chess;

import lombok.EqualsAndHashCode;

import java.util.Objects;

@EqualsAndHashCode
public class Position {
    public final int x;
    public final int y;


    private Position(int x,int y) {
        this.x = x;
        this.y = y;
    }

    public static Position fromZeroIndexed(int x,int y) {
        return new Position(x, y);
    }

    public static Position fromBoardCoordinate(char x,int y) {
        return new Position(x-'A', y-1);
    }

    public static Position fromBoardCoordinate(String s) {
        return fromBoardCoordinate(s.charAt(0), Integer.parseInt(""+s.charAt(1)));
    }

    @Override
    public String toString() {
        return ""+(char)('A'+x)+(char)('1'+y);
    }

}
