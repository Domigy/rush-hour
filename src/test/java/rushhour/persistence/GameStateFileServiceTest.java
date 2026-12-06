package rushhour.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.Board;
import rushhour.model.PlayerType;
import rushhour.service.BoardService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameStateFileServiceTest {

    private final GameStateFileService fileService = new GameStateFileService();

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadShouldRoundTripBoardWhenFormatIsJsonXmlOrTxt() {
        // Given
        Board board = BoardService.createDefaultBoard();
        Path jsonFile = tempDir.resolve("state.json");
        Path xmlFile = tempDir.resolve("state.xml");
        Path txtFile = tempDir.resolve("state.txt");

        // When
        fileService.save(jsonFile, board, "Alice");
        LoadedGame fromJson = fileService.load(jsonFile);
        fileService.save(xmlFile, board, "Bob");
        LoadedGame fromXml = fileService.load(xmlFile);
        fileService.save(txtFile, board, "Carol");
        LoadedGame fromTxt = fileService.load(txtFile);

        // Then
        assertEquals(board, fromJson.getBoard());
        assertEquals("Alice", fromJson.getPlayerName());
        assertEquals(board, fromXml.getBoard());
        assertEquals("Bob", fromXml.getPlayerName());
        assertEquals(board, fromTxt.getBoard());
        assertEquals("Carol", fromTxt.getPlayerName());
    }

    @Test
    void testLoadShouldInferVehiclesAndExitsWhenTxtHasPlainGridOnly() throws IOException {
        // Given
        Path plainTxt = tempDir.resolve("plain.txt");
        Files.writeString(plainTxt, """
                .AA.C.
                ....C.
                ..BB..
                """);

        // When
        LoadedGame loaded = fileService.load(plainTxt);
        Board board = loaded.getBoard();

        // Then
        assertEquals(3, board.getRows());
        assertEquals(6, board.getCols());
        assertEquals(PlayerType.HUMAN, board.getCurrentPlayer());
        assertNotNull(board.getHumanExit());
        assertNotNull(board.getAiExit());
        assertEquals(3, board.getVehicles().size());
    }

    @Test
    void testSaveAndLoadShouldThrowExceptionWhenFileIsUnsupportedMissingOrCorrupt() throws IOException {
        // Given
        Board board = BoardService.createDefaultBoard();
        Path corruptTxt = tempDir.resolve("corrupt.txt");
        Files.writeString(corruptTxt, "A.\n.A\n");

        // When / Then
        assertThrows(GamePersistenceException.class,
                () -> fileService.save(tempDir.resolve("bad.csv"), board, "Alice"));
        assertThrows(GamePersistenceException.class,
                () -> fileService.load(tempDir.resolve("nonexistent.json")));
        assertThrows(GamePersistenceException.class, () -> fileService.load(corruptTxt));
    }
}
