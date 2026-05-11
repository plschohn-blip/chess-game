package org.self.chess;


import org.junit.jupiter.api.Assertions;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {
    @org.junit.jupiter.api.Test
    void testPosition() {
        var p1 = Position.fromBoardCoordinate('A', 1);
        Assertions.assertEquals("A1", p1.toString());

        var p2 = Position.fromZeroIndexed(0, 0);
        Assertions.assertEquals("A1", p2.toString());
    }

    @org.junit.jupiter.api.Test
    void fromBoardCoordinateStringForm() {
        Assertions.assertEquals(Position.fromBoardCoordinate('E', 4), Position.fromBoardCoordinate("E4"));
        Assertions.assertEquals("H8", Position.fromBoardCoordinate("H8").toString());
    }

    @org.junit.jupiter.api.Test
    void equalsAndHashCode() {
        var a = Position.fromZeroIndexed(2, 3);
        var b = Position.fromBoardCoordinate('C', 4);
        Assertions.assertEquals(a, b);
        Assertions.assertEquals(a.hashCode(), b.hashCode());
    }
}