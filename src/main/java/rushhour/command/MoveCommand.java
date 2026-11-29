package rushhour.command;

import rushhour.model.Direction;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Move;
import rushhour.service.BoardRenderer;
import rushhour.service.BoardService;
import rushhour.service.IllegalMoveException;

import java.io.PrintStream;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Jármű elcsúsztatása a tengelye mentén, vagy a céljármű kivezetése a saját kijáratán.
 */
public class MoveCommand extends Command {

    private static final String REGEX =
            "^(?:(?:LEP|MOZGAS|MOVE)\\s+)?([A-Za-z0-9]+)\\s+(?:(KI|OUT|EXIT)|([A-Za-z]+)\\s+(\\d+))$";

    public MoveCommand() {
        super(
                "lep",
                "lep <id> <fel|le|balra|jobbra> <lépés> | lep <id> ki",
                "Jármű csúsztatása a tengelye mentén (vagy kivezetés: 'ki')",
                REGEX,
                Set.of(GamePhase.PLAYING)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        BoardService service = state.getBoardService();
        if (service == null) {
            out.println("Nincs aktív játéktábla.");
            return;
        }
        String vehicleId = matcher.group(1).toUpperCase();
        String outToken = matcher.group(2);
        try {
            Move move;
            if (outToken != null) {
                move = service.resolveExitMove(vehicleId);
            } else {
                Direction dir = Direction.fromToken(matcher.group(3));
                int steps = Integer.parseInt(matcher.group(4));
                move = service.resolveMove(vehicleId, dir, steps);
            }
            service.doMove(move);
            out.println("Végrehajtott lépés: " + move);
            out.println(BoardRenderer.render(service.getBoard()));
        } catch (IllegalMoveException | IllegalArgumentException e) {
            out.println("Érvénytelen lépés: " + e.getMessage());
        }
    }
}
