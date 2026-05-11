package org.self.chess;

import lombok.Data;
import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Log4j2
public class Board {
    public static final String COLUMN_SPACING = "  ";
    public static final int STARTING_LETTER = 'A';
    protected Piece grid[][];
    
    // Game state for special moves
    @Data
    public static class GameState {
        private boolean whiteKingMoved = false;
        private boolean blackKingMoved = false;
        private boolean whiteRookKMoved = false; // King-side rook
        private boolean whiteRookQMoved = false; // Queen-side rook
        private boolean blackRookKMoved = false;
        private boolean blackRookQMoved = false;
        private Position enPassantTarget = null; // Square where en passant is possible
        private Position lastMoveFrom = null;
        private Position lastMoveTo = null;
        
        public GameState copy() {
            GameState copy = new GameState();
            copy.whiteKingMoved = this.whiteKingMoved;
            copy.blackKingMoved = this.blackKingMoved;
            copy.whiteRookKMoved = this.whiteRookKMoved;
            copy.whiteRookQMoved = this.whiteRookQMoved;
            copy.blackRookKMoved = this.blackRookKMoved;
            copy.blackRookQMoved = this.blackRookQMoved;
            copy.enPassantTarget = this.enPassantTarget;
            copy.lastMoveFrom = this.lastMoveFrom;
            copy.lastMoveTo = this.lastMoveTo;
            return copy;
        }
    }
    
    protected GameState gameState = new GameState();
    
    public Board(int dimension) {
        assert(dimension>0 && dimension < 1024);
        grid =new Piece[dimension][dimension];
    }

    protected Board(Board b){this.grid = b.grid.clone();}

    public int dimension() {
        return grid.length;
    }

    public Piece getPiece(Position p) {
        return grid[p.x][p.y];
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        grid=grid.clone();
        return super.clone();
    }

  protected void addPiece(Piece piece,Position position) {
      if (grid[position.x][position.y] !=null)  {
          throw new PositionOccupiedException();
      }
      grid[position.x][position.y] = piece;
  }

    protected Piece removePiece(Position p) {
        var piece = grid[p.x][p.y];
        grid[p.x][p.y] = null;
        return piece;
    }

    public List<Position> getLegalMoves(Position pos) {
        return getLegalMoves(pos, false);
    }

    /**
     * @param includeKingCapture when true, squares occupied by the enemy king count as captures (for check / attack tests only).
     */
    private List<Position> getLegalMoves(Position pos, boolean includeKingCapture) {
        var piece = getPiece(pos);
        //if the piece is null, dont check type.
        switch(piece.type){
            case Pawn:
                return getLegalMoves4Pawn(pos, piece.color, includeKingCapture);
            case Rook:
                return getLegalMoves4Rook(pos, piece.color, includeKingCapture);
            case Bishop:
                return getLegalMoves4Bishop(pos,  piece.color, includeKingCapture);
            case Knight:
                return getLegalMoves4Knight(pos, piece.color, includeKingCapture);
            case Queen:
                return getLegalMoves4Queen(pos, piece.color, includeKingCapture);
            case King:
                return getLegalMoves4King(pos, piece.color, includeKingCapture);
            default:
                throw new RuntimeException("unknown piece type: "+piece.type);
        }
    }
    
    /**
     * Get legal moves without castling (used for attack detection)
     */
    private List<Position> getLegalMovesWithoutCastling(Position pos) {
        var piece = getPiece(pos);
        if (piece == null) return new ArrayList<>();
        
        if (piece.type == PieceType.King) {
            return getLegalMoves4KingWithoutCastling(pos, piece.color, true);
        }
        return getLegalMoves(pos, true);
    }
    
    /**
     * Get king's legal moves without castling
     */
    private List<Position> getLegalMoves4KingWithoutCastling(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for (int y = Math.max(0,startY-1); y<=Math.min(startY+1, this.dimension()-1); ++y) {
            for (int x = Math.max(0,startX-1); x<=Math.min(startX+1, this.dimension()-1); ++x) {
                if (x==startX && y==startY) {
                    continue;
                } else {
                    log.info("(" + x + "," + y+")");
                    Position nextPosition = Position.fromZeroIndexed(x, y);
                    addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture);
                }
            }
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Pawn(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var x = pos.x;
        final var y = pos.y;

        int forward = (color == Color.High) ? -1 : 1;

        final Position firstPosition = Position.fromZeroIndexed(x, y + forward);
        if (isWithinBounds(firstPosition) && getPiece(firstPosition) == null) {
            legalMoves.add(firstPosition);
        }

        if ((color == Color.High && y == 6) || (color == Color.Low && y == 1)) {
            final var secondPosition = Position.fromZeroIndexed(x, y + 2 * forward);
            if (isWithinBounds(secondPosition) &&
                    getPiece(firstPosition) == null &&
                    getPiece(secondPosition) == null) {
                legalMoves.add(secondPosition);
            }
        }

        int[] captureOffsets = {-1, 1};
        for (int offset : captureOffsets) {
            final var diagonalPosition = Position.fromZeroIndexed(x + offset, y + forward);
            if (isWithinBounds(diagonalPosition)) {
                Piece nextPiece = getPiece(diagonalPosition);
                if (nextPiece != null && !nextPiece.color.equals(color)) {
                    if (includeKingCapture || nextPiece.type != PieceType.King) {
                        legalMoves.add(diagonalPosition);
                    }
                } else if (nextPiece == null) {
                    // En passant capture
                    if (canEnPassant(pos, diagonalPosition)) {
                        legalMoves.add(diagonalPosition);
                    }
                }
            }
        }

        return legalMoves;
    }



    private boolean isWithinBounds(Position position) {
        return position.x >= 0 && position.x < dimension() && position.y >= 0 && position.y < dimension();
    }


    private List<Position> getLegalMoves4King(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for (int y = Math.max(0,startY-1); y<=Math.min(startY+1, this.dimension()-1); ++y) {
            for (int x = Math.max(0,startX-1); x<=Math.min(startX+1, this.dimension()-1); ++x) {
                if (x==startX && y==startY) {
                    continue;
                } else {
                    log.info("(" + x + "," + y+")");
                    Position nextPosition = Position.fromZeroIndexed(x, y);
                    addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture);
                }
            }
        }

        // Add castling moves
        addCastlingMoves(legalMoves, pos, color);

        return legalMoves;
    }

    private void addCastlingMoves(ArrayList<Position> legalMoves, Position pos, Color color) {
        // Can only castle from initial king position
        if (color == Color.Low && (pos.x != 4 || pos.y != 0)) return;
        if (color == Color.High && (pos.x != 4 || pos.y != 7)) return;
        
        // King-side castling (O-O)
        if (canCastle(color, true)) {
            int y = color == Color.Low ? 0 : 7;
            legalMoves.add(Position.fromZeroIndexed(6, y));
        }
        
        // Queen-side castling (O-O-O)
        if (canCastle(color, false)) {
            int y = color == Color.Low ? 0 : 7;
            legalMoves.add(Position.fromZeroIndexed(2, y));
        }
    }

    private List<Position> getLegalMoves4Queen(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for (int dy = -1; dy<=1; ++dy) {
            for (int dx =-1; dx<=1; ++dx) {
                if ((dx | dy)!=0) {
                    log.info("(" + dx + "," + dy+")");
                    checkQueenMovesForDirection(color, legalMoves, startX, startY, dx, dy, includeKingCapture);
                }
            }
        }

        return legalMoves;
    }

    private void checkQueenMovesForDirection(Color color, ArrayList<Position> legalMoves, final int startX, final int startY,
                                             final int dx, final int dy, boolean includeKingCapture) {
        for (int x=startX+dx, y=startY+dy;
             x>=0 && y>=0 && x<dimension() && y<dimension();
             x=x+dx, y=y+dy)
        {
            var nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)){
                break;
            }
        }
    }

    private List<Position> getLegalMoves4Bishop(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(int x = startX+1, y=startY+1; x<dimension() && y<dimension(); x++, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        for(int x = startX-1, y=startY-1; x>=0 && y>-1; x--,y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        for(int x = startX-1, y = startY+1; x>=0  && y<dimension(); x=x-1, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        for(int x = startX+1, y = startY-1; x<dimension() && y>=0; x++, y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Rook(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(var x = startX+1; x<dimension(); x++) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        for(var x = startX-1; x>=0; x--) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        for(var y = startY+1; y<dimension(); y++) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        for(var y = startY-1; y>=0; y--) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture)) break;
        }
        return legalMoves;
    }

    private List<Position> getLegalMoves4Knight(Position pos, Color color, boolean includeKingCapture) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (Math.abs(dx * dy) == 2) {
                    int x = startX + dx;
                    int y = startY + dy;
                    if (x >= 0 && y >= 0 && x < dimension() && y < dimension()) {
                        var nextPosition = Position.fromZeroIndexed(x, y);
                        addLegalMoveIfPossible(legalMoves, nextPosition, color, includeKingCapture);
                    }
                }
            }
        }

        return legalMoves;
    }


    // TODO - flop flip  the return values - we do the opposite of what it seems to be
    /**
     * @param includeKingCapture if false, never add a capture of the enemy king (real play); sliding still stops at the king.
     */
    private boolean addLegalMoveIfPossible(ArrayList<Position> legalMoves, Position nextPosition, Color color, boolean includeKingCapture) {
        var nextPiece = getPiece(nextPosition);
        if (nextPiece == null) {
            legalMoves.add(nextPosition);
        } else {
            if (nextPiece.color != color) {
                if (includeKingCapture || nextPiece.type != PieceType.King) {
                    legalMoves.add(nextPosition);
                }
            }
            return true;
        }
        return false;
    }

    /**
     *
     * @param from
     * @param to
     * @return the piece taken if any was taken, otherwise null
     */
    public Piece movePiece(Position from, Position to) {
        var legalMoves = getLegalMoves(from);
        if (!legalMoves.contains(to)) {
            throw new IllegalMoveException();
        }
        
        Piece transitPiece = getPiece(from);

        Piece targetBeforeMove = getPiece(to);
        if (targetBeforeMove != null && targetBeforeMove.type == PieceType.King
                && targetBeforeMove.color != transitPiece.color) {
            throw new IllegalMoveException();
        }

        // Handle castling
        if (transitPiece.type == PieceType.King && Math.abs(to.x - from.x) == 2) {
            return executeCastling(from, to, transitPiece.color);
        }
        
        // Handle en passant
        if (transitPiece.type == PieceType.Pawn && getPiece(to) == null && from.x != to.x) {
            return executeEnPassant(from, to);
        }
        
        var transitPiece2 = removePiece(from);
        try {
            addPiece(transitPiece2, to);
        } catch(PositionOccupiedException ex) {
            if (transitPiece2.color != getPiece(to).color) {
                Piece p = removePiece(to);
                addPiece(transitPiece2, to);
                return p;
            }
            addPiece(transitPiece2, from);
            throw new IllegalMoveException();
        }
        catch (NullPointerException e) {
            System.out.println("No piece occupies position"+from);
        }
        return null;
    }
    
    /**
     * Execute castling move
     */
    private Piece executeCastling(Position from, Position to, Color color) {
        boolean kingSide = to.x > from.x;
        int y = color == Color.Low ? 0 : 7;
        
        // Move the king
        Piece king = removePiece(from);
        addPiece(king, to);
        
        // Move the rook
        int rookFromX = kingSide ? 7 : 0;
        int rookToX = kingSide ? 5 : 3;
        Piece rook = removePiece(Position.fromZeroIndexed(rookFromX, y));
        addPiece(rook, Position.fromZeroIndexed(rookToX, y));
        
        return null;
    }

    public String toString(IPieceFormatter pf) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n   ");
        sb.append(IntStream.range(STARTING_LETTER, STARTING_LETTER+dimension())
                .mapToObj(i->Character.toString((char)i))
                .collect(Collectors.joining(COLUMN_SPACING)));
        for (int y=dimension()-1; y>=0; --y) {
            sb.append("\n");
            int rowName = 1+y;
            sb.append(rowName+"  ");
            for (int x=0; x<dimension(); ++x) {
                Piece p = grid[x][y];
                sb.append(pf.toString(p));
                sb.append(COLUMN_SPACING);
            }
        }
        return sb.toString();
    }
    public String toString() {
        return toString(new TerminalPieceFormatter());
    }
    
    // ========== Check and Checkmate Detection ==========
    
    /**
     * Find the king's position for a given color
     */
    public Position findKing(Color color) {
        for (int x = 0; x < dimension(); x++) {
            for (int y = 0; y < dimension(); y++) {
                Piece p = grid[x][y];
                if (p != null && p.type == PieceType.King && p.color == color) {
                    return Position.fromZeroIndexed(x, y);
                }
            }
        }
        return null;
    }
    
    /**
     * Check if the king of the given color is in check
     */
    public boolean isInCheck(Color color) {
        Position kingPos = findKing(color);
        if (kingPos == null) return false;
        
        Color enemyColor = (color == Color.Low) ? Color.High : Color.Low;
        
        // Check if any enemy piece can capture the king
        for (int x = 0; x < dimension(); x++) {
            for (int y = 0; y < dimension(); y++) {
                Piece p = grid[x][y];
                if (p != null && p.color == enemyColor) {
                    Position enemyPos = Position.fromZeroIndexed(x, y);
                    List<Position> attacks = getLegalMovesWithoutCastling(enemyPos);
                    if (attacks.contains(kingPos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Check if the current player has any legal moves (for checkmate/stalemate detection)
     */
    public boolean hasLegalMoves(Color color) {
        for (int x = 0; x < dimension(); x++) {
            for (int y = 0; y < dimension(); y++) {
                Piece p = grid[x][y];
                if (p != null && p.color == color) {
                    Position pos = Position.fromZeroIndexed(x, y);
                    List<Position> moves = getLegalMoves(pos);
                    // Filter moves that would leave king in check
                    for (Position move : moves) {
                        if (canMoveTo(pos, move, color)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Check if a move is valid (considering check)
     */
    public boolean canMoveTo(Position from, Position to, Color color) {
        // Simulate the move
        Board tempBoard = copy();
        tempBoard.movePieceNoCheck(from, to);
        
        // Check if king is in check after move
        return !tempBoard.isInCheck(color);
    }
    
    /**
     * Get all legal moves for a color, filtering moves that leave king in check
     */
    public List<Position> getValidLegalMoves(Position pos) {
        Piece piece = getPiece(pos);
        if (piece == null) return new ArrayList<>();
        
        List<Position> legalMoves = getLegalMoves(pos);
        List<Position> validMoves = new ArrayList<>();
        
        for (Position move : legalMoves) {
            if (canMoveTo(pos, move, piece.color)) {
                validMoves.add(move);
            }
        }
        
        return validMoves;
    }
    
    /**
     * Move piece without checking legality (for simulation)
     */
    private void movePieceNoCheck(Position from, Position to) {
        Piece piece = removePiece(from);
        Piece target = getPiece(to);
        if (target != null) {
            removePiece(to);
        }
        addPiece(piece, to);
    }
    
    /**
     * Create a deep copy of the board
     */
    public Board copy() {
        Board copy = new Board(this.dimension());
        for (int x = 0; x < dimension(); x++) {
            for (int y = 0; y < dimension(); y++) {
                if (grid[x][y] != null) {
                    copy.grid[x][y] = new Piece(grid[x][y].type, grid[x][y].color);
                }
            }
        }
        copy.gameState = this.gameState.copy();
        return copy;
    }
    
    /**
     * Check for checkmate
     */
    public boolean isCheckmate(Color color) {
        return isInCheck(color) && !hasLegalMoves(color);
    }
    
    /**
     * Check for stalemate
     */
    public boolean isStalemate(Color color) {
        return !isInCheck(color) && !hasLegalMoves(color);
    }
    
    // ========== Special Move Handling ==========
    
    /**
     * Get the game state
     */
    public GameState getGameState() {
        return gameState;
    }
    
    /**
     * Update game state after a move
     */
    public void updateGameState(Position from, Position to, Piece piece) {
        // Track king/rook moves for castling
        if (piece.type == PieceType.King) {
            if (piece.color == Color.Low) {
                gameState.setWhiteKingMoved(true);
            } else {
                gameState.setBlackKingMoved(true);
            }
        }
        if (piece.type == PieceType.Rook) {
            if (piece.color == Color.Low) {
                if (from.x == 0 && from.y == 0) gameState.setWhiteRookQMoved(true);
                if (from.x == 7 && from.y == 0) gameState.setWhiteRookKMoved(true);
            } else {
                if (from.x == 0 && from.y == 7) gameState.setBlackRookQMoved(true);
                if (from.x == 7 && from.y == 7) gameState.setBlackRookKMoved(true);
            }
        }
        
        // Track en passant
        if (piece.type == PieceType.Pawn && Math.abs(to.y - from.y) == 2) {
            int midY = (from.y + to.y) / 2;
            gameState.setEnPassantTarget(Position.fromZeroIndexed(from.x, midY));
        } else {
            gameState.setEnPassantTarget(null);
        }
        
        gameState.setLastMoveFrom(from);
        gameState.setLastMoveTo(to);
    }
    
    /**
     * Check if castling is possible
     */
    public boolean canCastle(Color color, boolean kingSide) {
        if (color == Color.Low) {
            if (gameState.isWhiteKingMoved()) return false;
            if (kingSide && gameState.isWhiteRookKMoved()) return false;
            if (!kingSide && gameState.isWhiteRookQMoved()) return false;
        } else {
            if (gameState.isBlackKingMoved()) return false;
            if (kingSide && gameState.isBlackRookKMoved()) return false;
            if (!kingSide && gameState.isBlackRookQMoved()) return false;
        }
        
        // Check if path is clear and not under attack
        int y = color == Color.Low ? 0 : 7;
        if (kingSide) {
            // Check squares between king and rook
            return getPiece(Position.fromZeroIndexed(5, y)) == null &&
                   getPiece(Position.fromZeroIndexed(6, y)) == null &&
                   !isSquareAttacked(Position.fromZeroIndexed(5, y), color) &&
                   !isSquareAttacked(Position.fromZeroIndexed(6, y), color);
        } else {
            return getPiece(Position.fromZeroIndexed(1, y)) == null &&
                   getPiece(Position.fromZeroIndexed(2, y)) == null &&
                   getPiece(Position.fromZeroIndexed(3, y)) == null &&
                   !isSquareAttacked(Position.fromZeroIndexed(2, y), color) &&
                   !isSquareAttacked(Position.fromZeroIndexed(3, y), color) &&
                   !isSquareAttacked(Position.fromZeroIndexed(4, y), color);
        }
    }
    
    /**
     * Check if a square is attacked by enemy pieces
     */
    public boolean isSquareAttacked(Position pos, Color color) {
        Color enemyColor = color == Color.Low ? Color.High : Color.Low;
        
        for (int x = 0; x < dimension(); x++) {
            for (int y = 0; y < dimension(); y++) {
                Piece p = grid[x][y];
                if (p != null && p.color == enemyColor) {
                    Position enemyPos = Position.fromZeroIndexed(x, y);
                    List<Position> attacks = getLegalMovesWithoutCastling(enemyPos);
                    if (attacks.contains(pos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Check if en passant capture is possible
     */
    public boolean canEnPassant(Position pawnPos, Position target) {
        if (gameState.getEnPassantTarget() == null) return false;
        if (!target.equals(gameState.getEnPassantTarget())) return false;
        
        Piece pawn = getPiece(pawnPos);
        if (pawn == null || pawn.type != PieceType.Pawn) return false;
        
        // Check if the pawn just moved was the one that could capture en passant
        Position lastTo = gameState.getLastMoveTo();
        Position lastFrom = gameState.getLastMoveFrom();
        if (lastTo == null || lastFrom == null) return false;
        
        Piece lastPiece = getPiece(lastTo);
        if (lastPiece == null || lastPiece.type != PieceType.Pawn || lastPiece.color == pawn.color) {
            return false;
        }
        
        // The pawn must be on the same file as the target and the target must be adjacent
        return pawnPos.x == lastTo.x && Math.abs(pawnPos.x - target.x) == 1;
    }
    
    /**
     * Execute en passant capture
     */
    public Piece executeEnPassant(Position pawnPos, Position target) {
        int captureY = pawnPos.y;
        Position capturePos = Position.fromZeroIndexed(target.x, captureY);
        return removePiece(capturePos);
    }
    
    /**
     * Check if pawn promotion is needed
     */
    public boolean needsPromotion(Position pos) {
        Piece p = getPiece(pos);
        if (p == null || p.type != PieceType.Pawn) return false;
        
        return (p.color == Color.Low && pos.y == 7) || (p.color == Color.High && pos.y == 0);
    }
    
    /**
     * Promote pawn
     */
    public void promotePawn(Position pos, PieceType newType) {
        Piece p = getPiece(pos);
        if (p != null && p.type == PieceType.Pawn) {
            grid[pos.x][pos.y] = new Piece(newType, p.color);
        }
    }
}
