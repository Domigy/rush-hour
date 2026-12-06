package rushhour.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.GamePhase;
import rushhour.model.Orientation;
import rushhour.model.PlayerScore;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;
import rushhour.persistence.GameStateFileService;
import rushhour.persistence.HighScoreDao;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private HighScoreDao highScoreDao;

    @TempDir
    Path tempDir;

    @Test
    void testStartShouldRecordWinWhenHumanGuidesHeroCarOut() {
        // Given
        GameStateFileService fileService = new GameStateFileService();
        Board quickWinBoard = new Board(
                3,
                5,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(1, 2), VehicleRole.HERO_HUMAN),
                        new Vehicle("B", Orientation.HORIZONTAL, 2, new Position(2, 2), VehicleRole.HERO_AI)
                ),
                new Exit(new Position(1, 4), Direction.RIGHT),
                new Exit(new Position(2, 0), Direction.LEFT),
                PlayerType.HUMAN
        );
        Path boardPath = tempDir.resolve("quick.json");
        fileService.save(boardPath, quickWinBoard, "Kezdő");
        when(highScoreDao.findAllScores()).thenReturn(List.of(new PlayerScore("Zoltán", 1)));

        String script = String.join("\n",
                "Zoltán",
                "ismeretlenparancs",
                "lep A ki",
                "kilepes"
        ) + "\n";

        BufferedReader reader = new BufferedReader(new StringReader(script));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);
        Game game = new Game(reader, out, fileService, highScoreDao, boardPath);

        // When
        game.start();
        String console = baos.toString(StandardCharsets.UTF_8);

        // Then
        assertTrue(console.contains("Üdvözöllek, Zoltán!"));
        assertTrue(console.contains("Ismeretlen vagy ebben a fázisban nem használható parancs"));
        assertTrue(console.contains("Gratulálok, Zoltán!"));
        assertTrue(console.contains("RANGLISTA (HIGH SCORES)"));
        assertEquals(GamePhase.GAME_ENDED, game.getState().getPhase());
        verify(highScoreDao).recordWin("Zoltán");
    }

    @Test
    void testStartShouldUseDefaultBoardAndRunAiTurnWhenInputFileMissing() {
        // Given
        GameStateFileService fileService = new GameStateFileService();
        Path missingPath = tempDir.resolve("nem-letezik.txt");
        String script = String.join("\n",
                "",
                "G balra 1",
                "ranglista",
                "kilepes"
        ) + "\n";

        BufferedReader reader = new BufferedReader(new StringReader(script));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos, true, StandardCharsets.UTF_8);
        Game game = new Game(reader, out, fileService, highScoreDao, missingPath);

        // When
        game.start();
        String console = baos.toString(StandardCharsets.UTF_8);

        // Then
        assertTrue(console.contains("Üdvözöllek, Játékos!"));
        assertTrue(console.contains("alapértelmezett 6x12-es pályán indul a játék"));
        assertTrue(console.contains("A gép (AI) lépett:"));
        assertEquals(PlayerType.HUMAN, game.getState().getBoardService().getBoard().getCurrentPlayer());
    }
}
