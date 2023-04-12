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
}