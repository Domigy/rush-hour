package rushhour.persistence;

import rushhour.model.Board;

import java.util.Objects;

/**
 * Fájlból betöltött játékállás és opcionális játékosnév immutábilis tárolója.
 */
public final class LoadedGame {

    private final Board board;
    private final String playerName;

    public LoadedGame(Board board, String playerName) {
        this.board = Objects.requireNonNull(board, "A tábla nem lehet null.");
        this.playerName = playerName;
    }

    public Board getBoard() {
        return board;
    }

    public String getPlayerName() {
        return playerName;
    }
}
