package org.self.chess;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
                break;
            case Rook:
                return getLegalMoves4Rook(pos, piece.color);
            case Bishop:
                return getLegalMoves4Bishop(pos,  piece.color);
            case Knight:
                break;
            case Queen:
                return getLegalMoves4Queen(pos, piece.color);
            case King:
                return getLegalMoves4King(pos, piece.color);
            default:
                throw new RuntimeException("unknown piece type: "+piece.type);
        }
        throw new RuntimeException("Not Implemented Yet");
    }

    private List<Position> getLegalMoves4King(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(int x = startX+1, y=startY+1; x<x+2 && y<y+2; x++, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y=startY-1; x>x-2 && y>y-2; x--,y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y = startY+1; x>x-2  && y<y+2; x=x-1, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX+1, y = startY-1; x<dimension() && y>=0; x++, y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var x = startX+1; x<dimension(); x++) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var x = startX-1; x>=0; x--) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY+1; y<dimension(); y++) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY-1; y>=0; y--) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Queen(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(int x = startX+1, y=startY+1; x<dimension() && y<dimension(); x++, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y=startY-1; x>=0 && y>-1; x--,y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y = startY+1; x>=0  && y<dimension(); x=x-1, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX+1, y = startY-1; x<dimension() && y>=0; x++, y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var x = startX+1; x<dimension(); x++) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var x = startX-1; x>=0; x--) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY+1; y<dimension(); y++) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY-1; y>=0; y--) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Bishop(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(int x = startX+1, y=startY+1; x<dimension() && y<dimension(); x++, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y=startY-1; x>=0 && y>-1; x--,y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX-1, y = startY+1; x>=0  && y<dimension(); x=x-1, y++) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(int x = startX+1, y = startY-1; x<dimension() && y>=0; x++, y--) {
            Position nextPosition = Position.fromZeroIndexed(x, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }

        return legalMoves;
    }

    private List<Position> getLegalMoves4Rook(Position pos, Color color) {
        var legalMoves = new ArrayList<Position>();
        final var startX = pos.x;
        final var startY = pos.y;

        for(var x = startX+1; x<dimension(); x++) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var x = startX-1; x>=0; x--) {
            Position nextPosition = Position.fromZeroIndexed(x, startY);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY+1; y<dimension(); y++) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        for(var y = startY-1; y>=0; y--) {
            Position nextPosition = Position.fromZeroIndexed(startX, y);
            if (shouldStopWalk(legalMoves, nextPosition, color)) break;
        }
        return legalMoves;
    }

    private boolean shouldStopWalk(ArrayList<Position> legalMoves, Position nextPosition, Color color) {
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
    protected Piece movePiece(Position from, Position to) {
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
        sb.append("   ");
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
        return toString(new PieceFormatter());
    }
}
