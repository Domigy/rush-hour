package rushhour.persistence;

import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;

import java.util.List;

/**
 * Szerializálható DTO a Rush Hour játékállás JSON és XML formátumú mentéséhez és betöltéséhez.
 */
public class GameSaveDto {

    private String playerName;
    private int rows;
    private int cols;
    private PlayerType currentPlayer;
    private PlayerType winner;
    private ExitDto humanExit;
    private ExitDto aiExit;
    private List<VehicleDto> vehicles;

    public GameSaveDto() {
    }

    /**
     * Átalakítja a tartományi {@link Board} objektumot és a játékosnevet szerializálható DTO-vá.
     *
     * @param board      aktuális tábla
     * @param playerName humán játékos neve
     * @return feltöltött GameSaveDto
     */
    public static GameSaveDto fromBoard(Board board, String playerName) {
        GameSaveDto dto = new GameSaveDto();
        dto.playerName = playerName;
        dto.rows = board.getRows();
        dto.cols = board.getCols();
        dto.currentPlayer = board.getCurrentPlayer();
        dto.winner = board.getWinner();
        dto.humanExit = ExitDto.fromExit(board.getHumanExit());
        dto.aiExit = ExitDto.fromExit(board.getAiExit());
        dto.vehicles = board.getVehicles().stream().map(VehicleDto::fromVehicle).toList();
        return dto;
    }

    /**
     * Visszaállítja az immutábilis {@link Board} objektumot ebből a DTO-ból.
     *
     * @return tartományi Board példány
     */
    public Board toBoard() {
        List<Vehicle> domainVehicles = vehicles == null
                ? List.of()
                : vehicles.stream().map(VehicleDto::toVehicle).toList();
        Exit hExit = humanExit == null ? null : humanExit.toExit();
        Exit aExit = aiExit == null ? null : aiExit.toExit();
        PlayerType turn = currentPlayer == null ? PlayerType.HUMAN : currentPlayer;
        return new Board(rows, cols, domainVehicles, hExit, aExit, turn, winner);
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public int getCols() {
        return cols;
    }

    public void setCols(int cols) {
        this.cols = cols;
    }

    public PlayerType getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(PlayerType currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public PlayerType getWinner() {
        return winner;
    }

    public void setWinner(PlayerType winner) {
        this.winner = winner;
    }

    public ExitDto getHumanExit() {
        return humanExit;
    }

    public void setHumanExit(ExitDto humanExit) {
        this.humanExit = humanExit;
    }

    public ExitDto getAiExit() {
        return aiExit;
    }

    public void setAiExit(ExitDto aiExit) {
        this.aiExit = aiExit;
    }

    public List<VehicleDto> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<VehicleDto> vehicles) {
        this.vehicles = vehicles;
    }

    /**
     * Szerializálható kijárati koordináta és irány DTO.
     */
    public static class ExitDto {
        private int row;
        private int col;
        private Direction direction;

        public ExitDto() {
        }

        public static ExitDto fromExit(Exit exit) {
            if (exit == null) {
                return null;
            }
            ExitDto dto = new ExitDto();
            dto.row = exit.getPosition().getRow();
            dto.col = exit.getPosition().getCol();
            dto.direction = exit.getExitDirection();
            return dto;
        }

        public Exit toExit() {
            return new Exit(new Position(row, col), direction);
        }

        public int getRow() {
            return row;
        }

        public void setRow(int row) {
            this.row = row;
        }

        public int getCol() {
            return col;
        }

        public void setCol(int col) {
            this.col = col;
        }

        public Direction getDirection() {
            return direction;
        }

        public void setDirection(Direction direction) {
            this.direction = direction;
        }
    }

    /**
     * Szerializálható jármű-adatok DTO.
     */
    public static class VehicleDto {
        private String id;
        private Orientation orientation;
        private int length;
        private int row;
        private int col;
        private VehicleRole role;

        public VehicleDto() {
        }

        public static VehicleDto fromVehicle(Vehicle v) {
            VehicleDto dto = new VehicleDto();
            dto.id = v.getId();
            dto.orientation = v.getOrientation();
            dto.length = v.getLength();
            dto.row = v.getTopLeft().getRow();
            dto.col = v.getTopLeft().getCol();
            dto.role = v.getRole();
            return dto;
        }

        public Vehicle toVehicle() {
            return new Vehicle(id, orientation, length, new Position(row, col), role);
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Orientation getOrientation() {
            return orientation;
        }

        public void setOrientation(Orientation orientation) {
            this.orientation = orientation;
        }

        public int getLength() {
            return length;
        }

        public void setLength(int length) {
            this.length = length;
        }

        public int getRow() {
            return row;
        }

        public void setRow(int row) {
            this.row = row;
        }

        public int getCol() {
            return col;
        }

        public void setCol(int col) {
            this.col = col;
        }

        public VehicleRole getRole() {
            return role;
        }

        public void setRole(VehicleRole role) {
            this.role = role;
        }
    }
}
