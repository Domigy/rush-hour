package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Move;
import rushhour.service.BoardService;

import java.io.PrintStream;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Kilistázza egy adott jármű vagy az összes jármű lehetséges szabályos lépéseit.
 */
public class MovesCommand extends Command {

    public MovesCommand() {
        super(
                "lepesek",
                "lepesek [id]",
                "Szabályos lépések listázása egy járműhöz (vagy az összeshez)",
                "^(?:LEPESEK|MOVES)(?:\\s+([A-Za-z0-9]+))?$",
                Set.of(GamePhase.PLAYING)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        BoardService service = state.getBoardService();
        String vehicleId = matcher.group(1);
        List<Move> moves = (vehicleId == null)
                ? service.determineAllPossibleMoves()
                : service.determinePossibleMoves(vehicleId);

        if (moves.isEmpty()) {
            String target = vehicleId != null ? " a(z) " + vehicleId.toUpperCase() + " járműhöz" : "";
            out.println("Nincs elérhető szabályos lépés" + target + ".");
            return;
        }
        out.println("Lehetséges lépések:");
        for (Move move : moves) {
            out.println(" - " + move);
        }
    }
}
