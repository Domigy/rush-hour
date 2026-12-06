package rushhour.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Orientation;
import rushhour.model.PlayerScore;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;
import rushhour.persistence.GamePersistenceException;
import rushhour.persistence.GameStateFileService;
import rushhour.persistence.HighScoreDao;
import rushhour.persistence.LoadedGame;
import rushhour.service.BoardService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommandTest {

    @Mock
    private GameStateFileService fileService;

    @Mock
    private HighScoreDao highScoreDao;

    private GameState newDefaultState() {
        GameState state = new GameState();
        state.setPlayerName("Tesztelő");
        state.setBoardService(new BoardService(BoardService.createDefaultBoard()));
        state.setPhase(GamePhase.PLAYING);
        return state;
    }

    private String runCommand(Command cmd, GameState state, String input) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);
        var matcher = cmd.match(input);
        assertNotNull(matcher, "A bemenetnek illeszkednie kell: '" + input + "' -> " + cmd.getName());
        cmd.apply(state, matcher, out);
        return baos.toString(StandardCharsets.UTF_8);
    }

    @Test
    void testMoveMovesAndPrintShouldExecuteWhenValidInputGiven() {
        // Given
        GameState state = newDefaultState();
        MoveCommand moveCmd = new MoveCommand();
        MovesCommand movesCmd = new MovesCommand();
        PrintCommand printCmd = new PrintCommand();

        // When
        String movesOut = runCommand(movesCmd, state, "lepesek G");
        String moveOut = runCommand(moveCmd, state, "lep G balra 1");
        String invalidOut = runCommand(moveCmd, state, "A fel 1");
        String printOut = runCommand(printCmd, state, "mutat");

        // Then
        assertTrue(movesOut.contains("G BALRA 1"));
        assertTrue(moveOut.contains("Végrehajtott lépés: G BALRA 1"));
        assertEquals(PlayerType.AI, state.getBoardService().getBoard().getCurrentPlayer());
        assertTrue(invalidOut.contains("Érvénytelen lépés:"));
        assertTrue(printOut.contains("Következik: Gép (AI)"));
    }

    @Test
    void testMoveCommandShouldWinGameWhenHeroCarExits() {
        // Given
        Board board = new Board(
                3,
                5,
                List.of(new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(1, 2), VehicleRole.HERO_HUMAN)),
                new Exit(new Position(1, 4), Direction.RIGHT),
                null,
                PlayerType.HUMAN
        );
        GameState state = new GameState();
        state.setBoardService(new BoardService(board));
        MoveCommand moveCmd = new MoveCommand();

        // When
        String out = runCommand(moveCmd, state, "lep A ki");

        // Then
        assertTrue(out.contains("GYŐZTES: Játékos"));
        assertTrue(state.getBoardService().getBoard().isGameOver());
    }

    @Test
    void testSaveAndLoadCommandsShouldDelegateToFileServiceWhenValid() {
        // Given
        GameState state = newDefaultState();
        SaveCommand saveCmd = new SaveCommand(fileService);
        LoadCommand loadCmd = new LoadCommand(fileService);
        Board empty = BoardService.createEmptyBoard(4, 4);
        when(fileService.load(Path.of("game.json"))).thenReturn(new LoadedGame(empty, "BetöltöttJátékos"));

        // When
        String saveOut = runCommand(saveCmd, state, "mentes game.json");
        String loadOut = runCommand(loadCmd, state, "betoltes game.json");

        // Then
        assertTrue(saveOut.contains("Játékállás elmentve ide: game.json"));
        verify(fileService).save(Path.of("game.json"), BoardService.createDefaultBoard(), "Tesztelő");
        assertTrue(loadOut.contains("Játékállás betöltve innen: game.json"));
        assertEquals("BetöltöttJátékos", state.getPlayerName());
        assertEquals(empty, state.getBoardService().getBoard());
    }

    @Test
    void testSaveAndLoadCommandsShouldPrintErrorWhenPersistenceFails() {
        // Given
        GameState state = newDefaultState();
        SaveCommand saveCmd = new SaveCommand(fileService);
        LoadCommand loadCmd = new LoadCommand(fileService);
        doThrow(new GamePersistenceException("lemez megtelt"))
                .when(fileService).save(Path.of("fail.json"), BoardService.createDefaultBoard(), "Tesztelő");
        when(fileService.load(Path.of("missing.json"))).thenThrow(new GamePersistenceException("nem található"));

        // When
        String failSaveOut = runCommand(saveCmd, state, "mentes fail.json");
        String failLoadOut = runCommand(loadCmd, state, "betoltes missing.json");

        // Then
        assertTrue(failSaveOut.contains("Mentés sikertelen"));
        assertTrue(failLoadOut.contains("Betöltés sikertelen"));
    }

    @Test
    void testUtilityCommandsShouldUpdateStateAndDisplayOutputWhenInvoked() {
        // Given
        GameState state = newDefaultState();
        CommandRegistry registry = new CommandRegistry(fileService, highScoreDao);
        NewGameCommand newCmd = new NewGameCommand();
        HighScoreCommand scoresCmd = new HighScoreCommand(highScoreDao);
        HelpCommand helpCmd = new HelpCommand(registry.getAllCommands());
        ExitCommand exitCmd = new ExitCommand();
        when(highScoreDao.findAllScores()).thenReturn(List.of(new PlayerScore("Anna", 3)));

        // When
        String newEmpty = runCommand(newCmd, state, "uj ures 5 7");
        String newDefault = runCommand(newCmd, state, "uj");
        String scoresOut = runCommand(scoresCmd, state, "ranglista");
        String helpOut = runCommand(helpCmd, state, "sugo");
        runCommand(exitCmd, state, "kilepes");

        // Then
        assertFalse(registry.getAllCommands().isEmpty());
        assertTrue(newEmpty.contains("Új játék indult."));
        assertTrue(newDefault.contains("Új játék indult."));
        assertEquals(6, state.getBoardService().getBoard().getRows());
        assertTrue(scoresOut.contains("Anna"));
        assertTrue(scoresOut.contains("3"));
        assertTrue(helpOut.contains("Elérhető parancsok"));
        assertTrue(state.isExitRequested());
    }
}
