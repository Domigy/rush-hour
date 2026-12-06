package rushhour.service;

import org.junit.jupiter.api.Test;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardRendererTest {

    @Test
    void testRenderShouldDisplayGridVehiclesAndExitsWhenBoardIsValid() {
        // Given
        Board defaultBoard = BoardService.createDefaultBoard();
        Board verticalExitBoard = new Board(
                4,
                4,
                List.of(
                        new Vehicle("A", Orientation.VERTICAL, 2, new Position(0, 1), VehicleRole.HERO_HUMAN),
                        new Vehicle("B", Orientation.VERTICAL, 2, new Position(2, 2), VehicleRole.HERO_AI)
                ),
                new Exit(new Position(0, 1), Direction.UP),
                new Exit(new Position(3, 2), Direction.DOWN),
                PlayerType.AI,
                PlayerType.AI
        );

        // When
        String defaultOutput = BoardRenderer.render(defaultBoard);
        String verticalOutput = BoardRenderer.render(verticalExitBoard);

        // Then
        assertTrue(defaultOutput.contains("a b c d e f g h i j k l"));
        assertTrue(defaultOutput.contains("A A"));
        assertTrue(defaultOutput.contains("B B"));
        assertTrue(defaultOutput.contains(">"));
        assertTrue(defaultOutput.contains("<"));
        assertTrue(defaultOutput.contains("Következik: Játékos"));

        assertTrue(verticalOutput.contains("^"));
        assertTrue(verticalOutput.contains("v"));
        assertTrue(verticalOutput.contains("GYŐZTES: Gép (AI)"));
    }
}
