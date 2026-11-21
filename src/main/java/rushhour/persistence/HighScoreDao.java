package rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.model.PlayerScore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Jatekos gyozelmek mentese es lekerdezese H2-bol.
 */
public class HighScoreDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreDao.class);

    private final DatabaseManager databaseManager;

    public HighScoreDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void recordWin(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres.");
        }
        String normalized = playerName.trim();
        String updateSql = "UPDATE PLAYER_SCORES SET WINS = WINS + 1 WHERE PLAYER_NAME = ?";
        String insertSql = "INSERT INTO PLAYER_SCORES (PLAYER_NAME, WINS) VALUES (?, 1)";

        try (Connection conn = databaseManager.getConnection()) {
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, normalized);
                int updated = updateStmt.executeUpdate();
                if (updated == 0) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, normalized);
                        insertStmt.executeUpdate();
                    }
                }
            }
            LOGGER.info("Győzelem rögzítve a következő játékoshoz: '{}'", normalized);
        } catch (SQLException e) {
            throw new GamePersistenceException("Nem sikerült rögzíteni a győzelmet: " + normalized, e);
        }
    }

    public List<PlayerScore> findAllScores() {
        String sql = "SELECT PLAYER_NAME, WINS FROM PLAYER_SCORES ORDER BY WINS DESC, PLAYER_NAME ASC";
        List<PlayerScore> scores = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                scores.add(new PlayerScore(rs.getString("PLAYER_NAME"), rs.getInt("WINS")));
            }
            return Collections.unmodifiableList(scores);
        } catch (SQLException e) {
            throw new GamePersistenceException("Nem sikerült lekérdezni a ranglistát.", e);
        }
    }
}
