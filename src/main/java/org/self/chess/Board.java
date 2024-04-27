package org.self.chess;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Log4j2
public class Board {
    public static final String COLUMN_SPACING = "  ";
    public static final int STARTING_LETTER = 'A';
    protected Piece grid[][];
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
        var piece = getPiece(pos);
        //if the piece is null, dont check type.
        switch(piece.type){
            case Pawn:
                return getLegalMoves4Pawn(pos, piece.color);
            case Rook:
                return getLegalMoves4Rook(pos, piece.color);
            case Bishop:
                return getLegalMoves4Bishop(pos,  piece.color);
            case Knight:
                return getLegalMoves4Knight(pos, piece.color);
            case Queen:
                return getLegalMoves4Queen(pos, piece.color);
            case King:
                return getLegalMoves4King(pos, piece.color);
            default:
                throw new RuntimeException("unknown piece type: "+piece.type);
        }
    }

    private List<Position> getLegalMoves4Pawn(Position pos, Color color) {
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
                    legalMoves.add(diagonalPosition);
                }
            }
        }

        return legalMoves;
    }



    private boolean isWithinBounds(Position position) {
        return position.x >= 0 && position.x < dimension() && position.y >= 0 && position.y < dimension();
    }


    private List<Position> getLegalMoves4King(Position pos, Color color) {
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
                    addLegalMoveIfPossible(legalMoves, nextPosition, color);
                }
            }
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Queen(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for (int dy = -1; dy<=1; ++dy) {
            for (int dx =-1; dx<=1; ++dx) {
                if ((dx | dy)!=0) {
                    log.info("(" + dx + "," + dy+")");
                    checkQueenMovesForDirection(color, legalMoves, startX, startY, dx, dy);
                }
            }
        }

        return legalMoves;
    }

    private void checkQueenMovesForDirection(Color color, ArrayList<Position> legalMoves, final int startX, final int startY,
                                             final int dx, final int dy) {
        for (int x=startX+dx, y=startY+dy;
             x>=0 && y>=0 && x<dimension() && y<dimension();
             x=x+dx, y=y+dy)
        {
            var nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)){
                break;
            }
        }
    }

    private List<Position> getLegalMoves4Bishop(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(int x = startX+1, y=startY+1; x<dimension() && y<dimension(); x++, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y=startY-1; x>=0 && y>-1; x--,y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y = startY+1; x>=0  && y<dimension(); x=x-1, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX+1, y = startY-1; x<dimension() && y>=0; x++, y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Rook(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(var x = startX+1; x<dimension(); x++) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        for(var x = startX-1; x>=0; x--) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY+1; y<dimension(); y++) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY-1; y>=0; y--) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (addLegalMoveIfPossible(legalMoves, nextPosition, color)) break;
        }
        return legalMoves;
    }

    private List<Position> getLegalMoves4Knight(Position pos, Color color) {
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
                        addLegalMoveIfPossible(legalMoves, nextPosition, color);
                    }
                }
            }
        }

        return legalMoves;
    }


    // TODO - flop flip  the return values - we do the opposite of what it seems to be
    private boolean addLegalMoveIfPossible(ArrayList<Position> legalMoves, Position nextPosition, Color color) {
        var nextPiece = getPiece(nextPosition);
        if (nextPiece == null) {
            legalMoves.add(nextPosition);
        } else {
            if (nextPiece.color != color) {
                legalMoves.add(nextPosition);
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
        var transitPiece = removePiece(from);
        try {
            addPiece(transitPiece, to);
        } catch(PositionOccupiedException ex) {
            if (transitPiece.color != getPiece(to).color) {
                Piece p = removePiece(to);
                addPiece(transitPiece, to);
                return p;
            }
            addPiece(transitPiece, from);
            throw new IllegalMoveException();
        }
        catch (NullPointerException e) {
            System.out.println("No piece occupies position"+from);
        }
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
}
