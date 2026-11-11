package rushhour.service;

/**
 * Szabálytalan lépés vagy érvénytelen táblaállapot esetén dobott kivétel.
 */
public class IllegalMoveException extends RuntimeException {

    public IllegalMoveException(String message) {
        super(message);
    }
}
