import java.util.Objects;

/**
 * A Class made to represent a move from one square to another, allows for checking if two moves are equivalent by seeing if the coordinates
 * of the from square and the to square match. Also has a hashcode function that combines hashes from from and to to allow for the possible moves hashmap
 */
public class MovePair {
    public Square from;
    public Square to;

    /**
     * Creates a move between two squares.
     *
     * @param from the starting square
     * @param to the destination square
     */
    public MovePair(Square from, Square to) {
        this.from = from;
        this.to = to;
    }

    /**
     * Compares this move with another.
     *
     * @param o the object to compare
     * @return {@code true} if both moves use the same start and destination squares
     */
    @Override
    public boolean equals(Object o) {
        MovePair m = (MovePair) o;
        return m.from.row == this.from.row && m.from.col == this.from.col && m.to.col == this.to.col && m.to.row  == this.to.row;
    }

    /**
     * Returns a hash code based on both squares in the move.
     *
     * @return the hash code for this move
     */
    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }
}
