package rushhour.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rushhour.model.PlayerScore;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HighScoreDaoTest {

    @Mock
    private DatabaseManager mockDbManager;

    @Test
    void testRecordWinAndFindAllScoresShouldPersistAndSortWhenUsingH2() {
        // Given
        String url = "jdbc:h2:mem:test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        DatabaseManager db = new DatabaseManager(url, "sa", "");
        db.initializeSchema();
        HighScoreDao dao = new HighScoreDao(db);

        // When
        dao.recordWin("Bob");
        dao.recordWin("Alice");
        dao.recordWin("Alice");
        dao.recordWin("Charlie");
        dao.recordWin("Bob");
        List<PlayerScore> scores = dao.findAllScores();

        // Then
        assertEquals(List.of(
                new PlayerScore("Alice", 2),
                new PlayerScore("Bob", 2),
                new PlayerScore("Charlie", 1)
        ), scores);
    }

    @Test
    void testDaoShouldThrowExceptionWhenSqlFailsOrPlayerNameIsBlank() throws SQLException {
        // Given
        HighScoreDao dao = new HighScoreDao(mockDbManager);
        when(mockDbManager.getConnection()).thenThrow(new SQLException("DB offline"));

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> dao.recordWin("  "));
        assertThrows(GamePersistenceException.class, () -> dao.recordWin("Alice"));
        assertThrows(GamePersistenceException.class, dao::findAllScores);
    }
}
