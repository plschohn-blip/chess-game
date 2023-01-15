import java.util.function.BiConsumer;

public class StandardBoard extends Board {
    final static int DIMENSION = 8;
    public StandardBoard() {
        super(8);
        BiConsumer<Integer, Color> setPawnRow = (Integer y, Color c) -> {
            for (int i=0; i<DIMENSION; ++i) {
                addPiece(new Piece(PieceType.Pawn, c), new Position(i,y));
            }
        };
        BiConsumer<Integer, Color> setStandardRow = (Integer y, Color c) -> {
            addPiece(new Piece(PieceType.Rook, c), new Position(0, y));
            addPiece(new Piece(PieceType.Knight, c), new Position(1, y));
            addPiece(new Piece(PieceType.Bishop, c), new Position(2, y));
            addPiece(new Piece(PieceType.Queen, c), new Position(3, y));
            addPiece(new Piece(PieceType.Knight, c), new Position(4, y));
            addPiece(new Piece(PieceType.Bishop, c), new Position(5, y));
            addPiece(new Piece(PieceType.Knight, c), new Position(6, y));
            addPiece(new Piece(PieceType.Rook, c), new Position(7, y));
        };

        setStandardRow.accept(0, Color.Blue);
        setPawnRow.accept(1, Color.Blue);
        setPawnRow.accept(DIMENSION-2, Color.Red);
        setStandardRow.accept(DIMENSION-1, Color.Red);


    }
}
