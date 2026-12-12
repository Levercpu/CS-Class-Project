/**
 * Represents one square on the chessboard and the piece currently occupying it.
 */
public class Square {
    private Piece currentPiece;
    private boolean occupied;
    public int row;
    public int col;

    /**
     * Reports whether this square contains a piece.
     *
     * @return {@code true} if occupied; otherwise {@code false}
     */
    public boolean getOccupied() {
        return occupied;
    }

    /**
     * Creates an empty square at the given board position.
     *
     * @param row the square's row
     * @param col the square's column
     */
    public Square(int row, int col) {
        this.row = row;
        this.col = col;
        occupied = false;
    }

    /**
     * Creates a square with the specified occupancy and piece state.
     *
     * @param row the square's row
     * @param col the square's column
     * @param occupied whether the square is occupied
     * @param currentPiece the piece occupying the square, or {@code null}
     */
    public Square(int row, int col, boolean occupied, Piece currentPiece) {
        this.row = row;
        this.col = col;
        this.occupied = occupied;
        if (currentPiece != null) {
            this.currentPiece = currentPiece.copyPiece(this);
        }
        else {
            this.currentPiece = null;
        }
    }

    /**
     * Creates a copy of this square and its piece.
     *
     * @return a copied square
     */
    public Square copySquare() {
        return new Square(row, col, occupied, currentPiece);
    }

    /**
     * Gets the piece currently on this square.
     *
     * @return the current piece, or {@code null} if the square is empty
     */
    public Piece getPiece() {
        return currentPiece;
    }

    /**
     * Places or removes a piece on this square.
     *
     * @param newPiece the piece to place, or {@code null} to empty the square
     */
    public void setPiece(Piece newPiece) {
        currentPiece = newPiece;
        occupied = (newPiece == null) ? false : true;
    }
}
