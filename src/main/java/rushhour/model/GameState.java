package rushhour.model;

import rushhour.service.BoardService;

/**
 * Futasideju jatekallapot, amit a parancsok es a Game osztaly hasznal.
 */
public class GameState {

    private String playerName = "Játékos";
    private GamePhase phase = GamePhase.PLAYING;
    private BoardService boardService;
    private boolean exitRequested;
    private boolean scoreRecorded;

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public BoardService getBoardService() {
        return boardService;
    }

    public void setBoardService(BoardService boardService) {
        this.boardService = boardService;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void setExitRequested(boolean exitRequested) {
        this.exitRequested = exitRequested;
    }

    public boolean isScoreRecorded() {
        return scoreRecorded;
    }

    public void setScoreRecorded(boolean scoreRecorded) {
        this.scoreRecorded = scoreRecorded;
    }
}
