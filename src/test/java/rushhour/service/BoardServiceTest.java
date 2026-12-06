package rushhour.service;

import org.junit.jupiter.api.Test;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardServiceTest {

    @Test
    void testCreateBoardsShouldReturnValidInstancesWhenCalled() {
        // Given / When
        Board def = BoardService.createDefaultBoard();
        Board empty = BoardService.createEmptyBoard(5, 8);

        // Then
        assertEquals(6, def.getRows());
        assertEquals(12, def.getCols());
        assertEquals(PlayerType.HUMAN, def.getCurrentPlayer());
        assertFalse(def.isGameOver());
        assertEquals(5, empty.getRows());
        assertEquals(8, empty.getCols());
        assertTrue(empty.getVehicles().isEmpty());
    }

    @Test
    void testConstructorShouldThrowExceptionWhenBoardStateIsInvalid() {
        // Given
        Vehicle a = new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(0, 0), VehicleRole.HERO_HUMAN);
        Vehicle overlap = new Vehicle("B", Orientation.VERTICAL, 2, new Position(0, 1), VehicleRole.HERO_AI);
        Board overlapping = new Board(4, 4, List.of(a, overlap), null, null, PlayerType.HUMAN);

        Vehicle dup = new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(2, 0), VehicleRole.OBSTACLE);
        Board duplicateId = new Board(4, 4, List.of(a, dup), null, null, PlayerType.HUMAN);

        Vehicle oob = new Vehicle("C", Orientation.HORIZONTAL, 2, new Position(0, 3), VehicleRole.OBSTACLE);
        Board outOfBounds = new Board(4, 4, List.of(oob), null, null, PlayerType.HUMAN);

        Board badExit = new Board(4, 4, List.of(),
                new Exit(new Position(1, 1), Direction.RIGHT), null, PlayerType.HUMAN);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new BoardService(overlapping));
        assertThrows(IllegalArgumentException.class, () -> new BoardService(duplicateId));
        assertThrows(IllegalArgumentException.class, () -> new BoardService(outOfBounds));
        assertThrows(IllegalArgumentException.class, () -> new BoardService(badExit));
    }

    @Test
    void testDoMoveShouldAllowLongSlideAndRejectBlockedOrWrongAxisMove() {
        // Given
        Board board = new Board(
                4,
                6,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(1, 0), VehicleRole.HERO_HUMAN),
                        new Vehicle("C", Orientation.VERTICAL, 2, new Position(1, 4), VehicleRole.OBSTACLE)
                ),
                new Exit(new Position(1, 5), Direction.RIGHT),
                null,
                PlayerType.HUMAN
        );
        BoardService service = new BoardService(board);

        // When
        List<Move> movesA = service.determinePossibleMoves("A");
        Board afterSlide = service.doMove(service.resolveMove("A", Direction.RIGHT, 2));

        // Then
        assertEquals(2, movesA.size());
        assertTrue(movesA.contains(new Move("A", Direction.RIGHT, 1, false)));
        assertTrue(movesA.contains(new Move("A", Direction.RIGHT, 2, false)));
        assertEquals(new Position(1, 2), afterSlide.findVehicle("A").orElseThrow().getTopLeft());
        assertEquals(PlayerType.AI, afterSlide.getCurrentPlayer());
        assertThrows(IllegalMoveException.class, () -> service.resolveMove("A", Direction.RIGHT, 1));
        assertThrows(IllegalMoveException.class, () -> service.resolveMove("A", Direction.UP, 1));
        assertThrows(IllegalMoveException.class, () -> service.resolveExitMove("A"));
    }

    @Test
    void testDoMoveShouldEndGameWithWinnerWhenHeroCarExits() {
        // Given
        Board humanNearExit = new Board(
                4,
                6,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(1, 3), VehicleRole.HERO_HUMAN),
                        new Vehicle("B", Orientation.HORIZONTAL, 2, new Position(2, 2), VehicleRole.HERO_AI)
                ),
                new Exit(new Position(1, 5), Direction.RIGHT),
                new Exit(new Position(2, 0), Direction.LEFT),
                PlayerType.HUMAN
        );
        BoardService humanService = new BoardService(humanNearExit);

        Board aiNearExit = new Board(
                4,
                6,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(1, 0), VehicleRole.HERO_HUMAN),
                        new Vehicle("B", Orientation.HORIZONTAL, 2, new Position(2, 1), VehicleRole.HERO_AI)
                ),
                new Exit(new Position(1, 5), Direction.RIGHT),
                new Exit(new Position(2, 0), Direction.LEFT),
                PlayerType.AI
        );
        BoardService aiService = new BoardService(aiNearExit);

        // When
        Move exitMoveA = humanService.resolveMove("A", Direction.RIGHT, 2);
        Board wonByHuman = humanService.doMove(exitMoveA);
        Move exitMoveB = aiService.resolveExitMove("B");
        Board wonByAi = aiService.doMove(exitMoveB);

        // Then
        assertTrue(exitMoveA.isExitMove());
        assertTrue(wonByHuman.isGameOver());
        assertEquals(PlayerType.HUMAN, wonByHuman.getWinner());
        assertTrue(wonByHuman.findVehicle("A").isEmpty());
        assertTrue(humanService.determineAllPossibleMoves().isEmpty());
        assertEquals(2, exitMoveB.getSteps());
        assertEquals(PlayerType.AI, wonByAi.getWinner());
    }

    @Test
    void testDoRandomAiMoveShouldMoveVehicleWhenAvailableAndReturnEmptyOnStalemate() {
        // Given
        Board board = new Board(
                3,
                4,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(0, 0), VehicleRole.HERO_HUMAN),
                        new Vehicle("C", Orientation.VERTICAL, 2, new Position(0, 2), VehicleRole.OBSTACLE),
                        new Vehicle("B", Orientation.HORIZONTAL, 2, new Position(2, 1), VehicleRole.HERO_AI)
                ),
                new Exit(new Position(0, 3), Direction.RIGHT),
                new Exit(new Position(2, 0), Direction.LEFT),
                PlayerType.AI
        );
        BoardService service = new BoardService(board, new Random(42));

        Board locked = new Board(
                2,
                2,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(0, 0), VehicleRole.HERO_HUMAN),
                        new Vehicle("B", Orientation.HORIZONTAL, 2, new Position(1, 0), VehicleRole.HERO_AI)
                ),
                null,
                null,
                PlayerType.AI
        );
        BoardService lockedService = new BoardService(locked);

        // When
        Optional<Move> aiMove = service.doRandomAiMove();
        Optional<Move> stalemateMove = lockedService.doRandomAiMove();

        // Then
        assertTrue(aiMove.isPresent());
        assertEquals(PlayerType.HUMAN, service.getBoard().getCurrentPlayer());
        assertTrue(stalemateMove.isEmpty());
    }
}
