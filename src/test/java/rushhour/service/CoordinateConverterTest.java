package rushhour.service;

import org.junit.jupiter.api.Test;
import rushhour.model.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CoordinateConverterTest {

    @Test
    void testConvertShouldRoundTripBetweenNotationAndPositionWhenValid() {
        // Given
        Position p1 = new Position(0, 0);
        Position p2 = new Position(5, 11);
        Position p3 = new Position(9, 26);

        // When
        String n1 = CoordinateConverter.toNotation(p1);
        String n2 = CoordinateConverter.toNotation(p2);
        String n3 = CoordinateConverter.toNotation(p3);

        // Then
        assertEquals("a1", n1);
        assertEquals("l6", n2);
        assertEquals("aa10", n3);
        assertEquals(p1, CoordinateConverter.fromNotation("a1"));
        assertEquals(p2, CoordinateConverter.fromNotation("L6"));
        assertEquals(p3, CoordinateConverter.fromNotation("aa10"));
    }

    @Test
    void testConvertShouldThrowExceptionWhenNotationOrIndexIsInvalid() {
        // Given / When / Then
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.toNotation(null));
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.columnToLetters(-1));
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.fromNotation(null));
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.fromNotation("   "));
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.fromNotation("a"));
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.fromNotation("12"));
        assertThrows(IllegalArgumentException.class, () -> CoordinateConverter.fromNotation("a0"));
    }
}
