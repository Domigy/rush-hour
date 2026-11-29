package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.persistence.GamePersistenceException;
import rushhour.persistence.GameStateFileService;
import rushhour.persistence.LoadedGame;
import rushhour.service.BoardRenderer;
import rushhour.service.BoardService;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Betölt egy pályát vagy mentett játékállást TXT, JSON vagy XML fájlból.
 */
public class LoadCommand extends Command {

    private final GameStateFileService fileService;

    public LoadCommand(GameStateFileService fileService) {
        super(
                "betoltes",
                "betoltes <fájlnév.(txt|json|xml)>",
                "Pálya vagy játékállás betöltése TXT, JSON vagy XML fájlból",
                "^(?:BETOLTES|LOAD)\\s+(.+)$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        String rawPath = matcher.group(1).trim();
        try {
            LoadedGame loaded = fileService.load(Path.of(rawPath));
            state.setBoardService(new BoardService(loaded.getBoard()));
            if (loaded.getPlayerName() != null && !loaded.getPlayerName().isBlank()) {
                state.setPlayerName(loaded.getPlayerName());
            }
            state.setScoreRecorded(false);
            state.setPhase(loaded.getBoard().isGameOver() ? GamePhase.GAME_ENDED : GamePhase.PLAYING);
            out.println("Játékállás betöltve innen: " + rawPath + " (Játékos: " + state.getPlayerName() + ")");
            out.println(BoardRenderer.render(loaded.getBoard()));
        } catch (GamePersistenceException e) {
            out.println("Betöltés sikertelen: " + e.getMessage());
        }
    }
}
