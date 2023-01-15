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

    protected void movePiece(Position from, Position to) {
        var transitPiece = removePiece(from);
        try {
            addPiece(transitPiece, to);
        } catch(PositionOccupiedException ex) {
            addPiece(transitPiece, from);
            throw new IllegalMoveException();
        }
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
