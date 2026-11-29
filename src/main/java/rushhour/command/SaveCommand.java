package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.persistence.GamePersistenceException;
import rushhour.persistence.GameStateFileService;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Elmenti az aktuális játékállást TXT, JSON vagy XML fájlba.
 */
public class SaveCommand extends Command {

    private final GameStateFileService fileService;

    public SaveCommand(GameStateFileService fileService) {
        super(
                "mentes",
                "mentes <fájlnév.(txt|json|xml)>",
                "Játékállás mentése TXT, JSON vagy XML fájlba",
                "^(?:MENTES|SAVE)\\s+(.+)$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
        this.fileService = fileService;
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        String rawPath = matcher.group(1).trim();
        try {
            fileService.save(Path.of(rawPath), state.getBoardService().getBoard(), state.getPlayerName());
            out.println("Játékállás elmentve ide: " + rawPath);
        } catch (GamePersistenceException e) {
            out.println("Mentés sikertelen: " + e.getMessage());
        }
    }
}
