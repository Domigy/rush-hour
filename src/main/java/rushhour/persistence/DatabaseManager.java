package rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * H2 adatbazis kapcsolat es tabla letrehozas.
 */
public class DatabaseManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String DEFAULT_URL = "jdbc:h2:file:./data/rushhour;DB_CLOSE_DELAY=-1";

    private final String jdbcUrl;
    private final String username;
    private final String password;

    public DatabaseManager() {
        this(DEFAULT_URL, "sa", "");
    }

    public DatabaseManager(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    public void initializeSchema() {
        String sql = """
                CREATE TABLE IF NOT EXISTS PLAYER_SCORES (
                    ID INT AUTO_INCREMENT PRIMARY KEY,
                    PLAYER_NAME VARCHAR(100) NOT NULL UNIQUE,
                    WINS INT NOT NULL DEFAULT 0
                )
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            LOGGER.info("H2 adatbázis séma inicializálva: {}", jdbcUrl);
        } catch (SQLException e) {
            throw new GamePersistenceException("A H2 adatbázis séma inicializálása sikertelen.", e);
        }
    }
}
