package org.self.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void newGameStartsWithWhiteToMoveAndStandardBoard() {
        Game game = new Game();
        assertFalse(game.isGameOver());
        assertNull(game.getResult());
        assertEquals(Color.Low, game.getCurrentTurn());
        assertNotNull(game.getBoard());
        Piece king = game.getBoard().getPiece(Position.fromBoardCoordinate('E', 1));
        assertNotNull(king);
        assertEquals(PieceType.King, king.type);
        assertEquals(Color.Low, king.color);
    }

    @Test
    void gameResultOngoing() {
        Game.GameResult r = Game.GameResult.ongoing();
        assertTrue(r.isOngoing());
        assertNull(r.getResult());
        assertNull(r.getMessage());
    }

    @Test
    void gameResultCheckmateNamesWinner() {
        Game.GameResult r = Game.GameResult.checkmate(Color.Low);
        assertFalse(r.isOngoing());
        assertEquals("checkmate", r.getResult());
        assertTrue(r.getMessage().contains("White"));
    }

    @Test
    void gameResultStalemate() {
        Game.GameResult r = Game.GameResult.stalemate();
        assertFalse(r.isOngoing());
        assertEquals("stalemate", r.getResult());
        assertTrue(r.getMessage().toLowerCase().contains("stalemate"));
    }

    @Test
    void gameResultResign() {
        Game.GameResult r = Game.GameResult.resign(Color.High);
        assertFalse(r.isOngoing());
        assertEquals("resign", r.getResult());
        assertTrue(r.getMessage().contains("Black"));
    }
}
