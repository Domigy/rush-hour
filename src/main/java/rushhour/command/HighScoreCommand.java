package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.PlayerScore;
import rushhour.persistence.GamePersistenceException;
import rushhour.persistence.HighScoreDao;

import java.io.PrintStream;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Megjeleníti a H2 adatbázisban tárolt játékos-ranglistát (high score táblázatot).
 */
public class HighScoreCommand extends Command {

    private final HighScoreDao highScoreDao;

    public HighScoreCommand(HighScoreDao highScoreDao) {
        super(
                "ranglista",
                "ranglista",
                "Játékosok győzelmi ranglistájának (high score) megjelenítése",
                "^(?:RANGLISTA|EREDMENYEK|SCORES|HIGHSCORES|HIGHSCORE)$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
        this.highScoreDao = highScoreDao;
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        try {
            printHighScores(highScoreDao.findAllScores(), out);
        } catch (GamePersistenceException e) {
            out.println("Nem sikerült betölteni a ranglistát: " + e.getMessage());
        }
    }

    /**
     * Formázza és kiírja a {@link PlayerScore} listát a kimeneti folyamra.
     *
     * @param scores rendezett játékos-eredmények
     * @param out    kimeneti folyam
     */
    public static void printHighScores(List<PlayerScore> scores, PrintStream out) {
        out.println("=== RANGLISTA (HIGH SCORES) ===");
        if (scores.isEmpty()) {
            out.println("Még nincs rögzített győzelem.");
            return;
        }
        out.printf("%-4s %-20s %s%n", "#", "Játékos", "Győzelmek");
        out.println("-----------------------------------");
        for (int i = 0; i < scores.size(); i++) {
            PlayerScore score = scores.get(i);
            out.printf("%-4d %-20s %d%n", i + 1, score.getPlayerName(), score.getWins());
        }
    }
}
