package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.io.PrintStream;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Kilistázza az aktuális játékfázisban elérhető parancsokat.
 */
public class HelpCommand extends Command {

    private final List<Command> registry;

    public HelpCommand(List<Command> registry) {
        super(
                "sugo",
                "sugo",
                "Elérhető parancsok listázása",
                "^(?:SUGO|HELP)$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
        this.registry = registry;
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        out.println("Elérhető parancsok (fázis: " + state.getPhase().getDisplayName() + "):");
        for (Command cmd : registry) {
            if (cmd.isApplicableInPhase(state.getPhase())) {
                out.printf("  %-46s - %s%n", cmd.getUsage(), cmd.getDescription());
            }
        }
    }
}
