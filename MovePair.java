import java.util.Objects;

public class MovePair {
    public Square from;
    public Square to;
    public MovePair(Square from, Square to) {
        this.from = from;
        this.to=to;
    }
    @Override
    public boolean equals(Object o) {
        MovePair m = (MovePair) o;
        return m.from == this.from && m.to == this.to;
    }
    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/main
