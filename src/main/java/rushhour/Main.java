package rushhour;

import rushhour.engine.Game;
import rushhour.persistence.DatabaseManager;
import rushhour.persistence.GameStateFileService;
import rushhour.persistence.HighScoreDao;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class Main {

    private static final String DEFAULT_INPUT_FILE = "board.txt";

    private Main() {
    }

    public static void main(String[] args) {
        DatabaseManager databaseManager = new DatabaseManager();
        databaseManager.initializeSchema();

        HighScoreDao highScoreDao = new HighScoreDao(databaseManager);
        GameStateFileService fileService = new GameStateFileService();
        Path initialPath = (args != null && args.length > 0 && !args[0].isBlank())
                ? Path.of(args[0])
                : Path.of(DEFAULT_INPUT_FILE);

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        Game game = new Game(reader, System.out, fileService, highScoreDao, initialPath);
        game.start();
    }
}
