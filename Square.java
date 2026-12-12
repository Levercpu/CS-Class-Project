/**
 * Acts as a chessboard square, storing information like piece on it (and its information), its row and column, and if its currently occupied.
 */
public class Square {
    private Piece currentPiece;
    private boolean occupied;
    public int row;
    public int col;
    public boolean getOccupied() {
        return occupied;
    }
    public Square(int row, int col) {
        this.row = row;
        this.col = col;
        occupied = false;
    }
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
    public Square copySquare() {
        return new Square(row, col, occupied, currentPiece);
    }
    public Piece getPiece() {
        return currentPiece;
    }
    public void setPiece(Piece newPiece) {
        currentPiece = newPiece;
        occupied = (newPiece == null) ? false : true;
    }
}
