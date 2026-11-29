package rushhour.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.command.Command;
import rushhour.command.CommandRegistry;
import rushhour.command.HighScoreCommand;
import rushhour.model.Board;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Move;
import rushhour.model.PlayerType;
import rushhour.persistence.GamePersistenceException;
import rushhour.persistence.GameStateFileService;
import rushhour.persistence.HighScoreDao;
import rushhour.persistence.LoadedGame;
import rushhour.service.BoardRenderer;
import rushhour.service.BoardService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

/**
 * A jatek fo ciklusa (start metodus).
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final BufferedReader in;
    private final PrintStream out;
    private final GameStateFileService fileService;
    private final HighScoreDao highScoreDao;
    private final List<Command> commands;
    private final Path initialBoardPath;
    private final GameState state;

    public Game(BufferedReader in,
                PrintStream out,
                GameStateFileService fileService,
                HighScoreDao highScoreDao,
                Path initialBoardPath) {
        this.in = in;
        this.out = out;
        this.fileService = fileService;
        this.highScoreDao = highScoreDao;
        this.commands = new CommandRegistry(fileService, highScoreDao).getAllCommands();
        this.initialBoardPath = initialBoardPath;
        this.state = new GameState();
    }

    public void start() {
        out.println("===========================================");
        out.println("       RUSH HOUR NxM (Játékos vs AI)");
        out.println("===========================================");

        promptPlayerName();
        initializeBoard();

        out.println(BoardRenderer.render(state.getBoardService().getBoard()));
        out.println("Írd be a 'sugo' parancsot az elérhető parancsok listázásához.");

        while (!state.isExitRequested()) {
            evaluateEndOfGame();

            if (state.getPhase() == GamePhase.PLAYING
                    && state.getBoardService().getBoard().getCurrentPlayer() == PlayerType.AI) {
                performAiTurn();
                evaluateEndOfGame();
                continue;
            }

            out.print("> ");
            String line = readLineSafe();
            if (line == null) {
                state.setExitRequested(true);
                break;
            }
            if (line.isBlank()) {
                continue;
            }

            processCommand(line);
        }

        LOGGER.info("A játék befejeződött a következő játékosnál: '{}'.", state.getPlayerName());
    }

    private void promptPlayerName() {
        out.print("Add meg a neved: ");
        String name = readLineSafe();
        if (name != null && !name.isBlank()) {
            state.setPlayerName(name.trim());
        } else {
            state.setPlayerName("Játékos");
        }
        out.println("Üdvözöllek, " + state.getPlayerName() + "! Te irányítod az 'A' céljárművet.");
    }

    private void initializeBoard() {
        if (initialBoardPath != null && Files.exists(initialBoardPath)) {
            try {
                LoadedGame loaded = fileService.load(initialBoardPath);
                state.setBoardService(new BoardService(loaded.getBoard()));
                state.setPhase(loaded.getBoard().isGameOver() ? GamePhase.GAME_ENDED : GamePhase.PLAYING);
                out.println("Kezdőpálya betöltve innen: " + initialBoardPath);
                return;
            } catch (GamePersistenceException e) {
                LOGGER.warn("Nem sikerült betölteni a kezdőpályát ({}): {}", initialBoardPath, e.getMessage());
                out.println("Figyelmeztetés: A(z) '" + initialBoardPath
                        + "' fájl nem tölthető be (" + e.getMessage() + ").");
            }
        } else if (initialBoardPath != null) {
            out.println("A(z) '" + initialBoardPath
                    + "' bemeneti fájl nem található; az alapértelmezett 6x12-es pályán indul a játék.");
        }
        state.setBoardService(new BoardService(BoardService.createDefaultBoard()));
        state.setPhase(GamePhase.PLAYING);
    }

    private void processCommand(String input) {
        for (Command cmd : commands) {
            if (cmd.isApplicableInPhase(state.getPhase())) {
                Matcher matcher = cmd.match(input);
                if (matcher != null) {
                    cmd.apply(state, matcher, out);
                    return;
                }
            }
        }
        out.println("Ismeretlen vagy ebben a fázisban nem használható parancs. Írd be: 'sugo'.");
    }

    private void performAiTurn() {
        BoardService service = state.getBoardService();
        Optional<Move> aiMove = service.doRandomAiMove();
        if (aiMove.isEmpty()) {
            out.println("Nem maradt szabályos lépés a táblán! A játék döntetlennel ért véget.");
            state.setPhase(GamePhase.GAME_ENDED);
            return;
        }
        out.println("A gép (AI) lépett: " + aiMove.get());
        out.println(BoardRenderer.render(service.getBoard()));
    }

    private void evaluateEndOfGame() {
        if (state.getPhase() != GamePhase.PLAYING || state.getBoardService() == null) {
            return;
        }
        Board board = state.getBoardService().getBoard();
        if (!board.isGameOver()) {
            return;
        }

        state.setPhase(GamePhase.GAME_ENDED);
        if (board.getWinner() == PlayerType.HUMAN) {
            out.println("Gratulálok, " + state.getPlayerName()
                    + "! Sikeresen kivezetted az 'A' céljárművet és NYERTÉL!");
            if (!state.isScoreRecorded()) {
                try {
                    highScoreDao.recordWin(state.getPlayerName());
                    state.setScoreRecorded(true);
                } catch (GamePersistenceException e) {
                    LOGGER.error("Nem sikerült menteni a játékos győzelmét: {}", e.getMessage());
                    out.println("Figyelmeztetés: Nem sikerült menteni az eredményt az adatbázisba: "
                            + e.getMessage());
                }
            }
        } else {
            out.println("A gép (AI) kivezette a 'B' céljárművét és NYERT! Sok sikert legközelebb.");
        }

        try {
            HighScoreCommand.printHighScores(highScoreDao.findAllScores(), out);
        } catch (GamePersistenceException e) {
            LOGGER.error("Nem sikerült lekérdezni a ranglistát: {}", e.getMessage());
        }
        out.println("Írd be az 'uj' parancsot új játékhoz, a 'betoltes <fájl>' parancsot pálya betöltéséhez, "
                + "vagy a 'kilepes' parancsot a kilépéshez.");
    }

    private String readLineSafe() {
        try {
            return in.readLine();
        } catch (IOException e) {
            LOGGER.error("Hiba a bemenet olvasása közben: {}", e.getMessage());
            return null;
        }
    }

    GameState getState() {
        return state;
    }
}
