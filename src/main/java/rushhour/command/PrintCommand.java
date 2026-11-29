package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.service.BoardRenderer;

import java.io.PrintStream;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Megjeleníti a jelenlegi táblát a parancssorban.
 */
public class PrintCommand extends Command {

    public PrintCommand() {
        super(
                "mutat",
                "mutat",
                "Aktuális játéktér megjelenítése",
                "^(?:MUTAT|RAJZOL|PRINT|SHOW)$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        if (state.getBoardService() == null) {
            out.println("Nincs betöltött játéktábla.");
            return;
        }
        out.println(BoardRenderer.render(state.getBoardService().getBoard()));
    }
}
