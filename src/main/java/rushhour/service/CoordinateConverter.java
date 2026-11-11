package rushhour.service;

import rushhour.model.Position;

/**
 * Atvalto a belso (0-alapu) koordinatak es az a1 jeloles kozott.
 */
public final class CoordinateConverter {

    private CoordinateConverter() {
    }

    public static String toNotation(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("A pozíció nem lehet null.");
        }
        return columnToLetters(position.getCol()) + (position.getRow() + 1);
    }

    public static String columnToLetters(int col) {
        if (col < 0) {
            throw new IllegalArgumentException("Az oszlopindex nem lehet negatív: " + col);
        }
        StringBuilder sb = new StringBuilder();
        int current = col;
        do {
            int rem = current % 26;
            sb.insert(0, (char) ('a' + rem));
            current = (current / 26) - 1;
        } while (current >= 0);
        return sb.toString();
    }

    public static Position fromNotation(String notation) {
        if (notation == null || notation.isBlank()) {
            throw new IllegalArgumentException("A koordináta nem lehet üres.");
        }
        String trimmed = notation.trim().toLowerCase();
        int split = 0;
        while (split < trimmed.length() && Character.isLetter(trimmed.charAt(split))) {
            split++;
        }
        if (split == 0 || split == trimmed.length()) {
            throw new IllegalArgumentException("Érvénytelen koordináta-formátum: " + notation);
        }
        String colPart = trimmed.substring(0, split);
        String rowPart = trimmed.substring(split);

        int col = lettersToColumn(colPart);
        int row;
        try {
            row = Integer.parseInt(rowPart) - 1;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Érvénytelen sorszám a koordinátában: " + notation, e);
        }
        if (row < 0) {
            throw new IllegalArgumentException("A sorszámnak legalább 1-nek kell lennie: " + notation);
        }
        return new Position(row, col);
    }

    private static int lettersToColumn(String letters) {
        int col = 0;
        for (int i = 0; i < letters.length(); i++) {
            char ch = letters.charAt(i);
            if (ch < 'a' || ch > 'z') {
                throw new IllegalArgumentException("Érvénytelen oszlopbetű: " + letters);
            }
            col = col * 26 + (ch - 'a' + 1);
        }
        return col - 1;
    }
}
