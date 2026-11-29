package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.io.PrintStream;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * A játékciklus szabályos leállítását kérő parancs.
 */
public class ExitCommand extends Command {

    public ExitCommand() {
        super(
                "kilepes",
                "kilepes",
                "Kilépés a játékból",
                "^(?:KILEPES|EXIT|QUIT)$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        state.setExitRequested(true);
        out.println("Kilépés a Rush Hour játékból. Viszlát!");
    }
}
