package org.self.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionSmokeTest {

    @Test
    void illegalMoveExceptionInstantiates() {
        assertNotNull(new IllegalMoveException());
    }

    @Test
    void positionOccupiedExceptionIsIllegalMove() {
        assertTrue(new PositionOccupiedException() instanceof IllegalMoveException);
    }
}
