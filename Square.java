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
    public Piece getPiece() {
        return currentPiece;
    }
    public void setPiece(Piece newPiece) {
        currentPiece = newPiece;
        occupied = (newPiece == null) ? false : true;
    }
}
