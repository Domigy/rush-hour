package rushhour.command;

import rushhour.model.Board;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.service.BoardRenderer;
import rushhour.service.BoardService;

import java.io.PrintStream;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Új Rush Hour játékot indít az alapértelmezett 6x12-es pályán (vagy egy üres NxM-es táblán).
 */
public class NewGameCommand extends Command {

    public NewGameCommand() {
        super(
                "uj",
                "uj [ures <sor> <oszlop>]",
                "Új játék indítása alapértelmezett 6x12-es (vagy üres NxM) pályán",
                "^(?:UJ|NEW|RESTART)(?:\\s+(?:URES|EMPTY)\\s+(\\d+)\\s+(\\d+))?$",
                Set.of(GamePhase.PLAYING, GamePhase.GAME_ENDED)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher, PrintStream out) {
        Board board;
        if (matcher.group(1) != null && matcher.group(2) != null) {
            int rows = Integer.parseInt(matcher.group(1));
            int cols = Integer.parseInt(matcher.group(2));
            if (rows <= 0 || cols <= 0) {
                out.println("A tábla méreteinek pozitív egész számoknak kell lenniük.");
                return;
            }
            board = BoardService.createEmptyBoard(rows, cols);
        } else {
            board = BoardService.createDefaultBoard();
        }
        state.setBoardService(new BoardService(board));
        state.setPhase(GamePhase.PLAYING);
        state.setScoreRecorded(false);
        out.println("Új játék indult.");
        out.println(BoardRenderer.render(board));
    }
}
