package rushhour.persistence;

/**
 * Játékállás-fájlok vagy adatbázis-műveletek hibája esetén dobott kivétel.
 */
public class GamePersistenceException extends RuntimeException {

    public GamePersistenceException(String message) {
        super(message);
    }

    public GamePersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
