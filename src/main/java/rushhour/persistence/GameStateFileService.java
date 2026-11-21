package rushhour.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;
import rushhour.service.BoardService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Palya es jatekallas mentese/betoltese TXT, JSON es XML formatumban.
 */
public class GameStateFileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameStateFileService.class);

    private final ObjectMapper jsonMapper;
    private final XmlMapper xmlMapper;

    public GameStateFileService() {
        this.jsonMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void save(Path path, Board board, String playerName) {
        ensureParentExists(path);
        String ext = extensionOf(path);
        try {
            switch (ext) {
                case "json" -> jsonMapper.writeValue(path.toFile(), GameSaveDto.fromBoard(board, playerName));
                case "xml" -> xmlMapper.writeValue(path.toFile(), GameSaveDto.fromBoard(board, playerName));
                case "txt" -> Files.writeString(path, serializeTxt(board, playerName), StandardCharsets.UTF_8);
                default -> throw new GamePersistenceException(
                        "Nem támogatott fájlformátum: '." + ext + "'. Használj .txt, .json vagy .xml kiterjesztést.");
            }
            LOGGER.info("Játékállás elmentve ide: {}", path);
        } catch (IOException e) {
            throw new GamePersistenceException("Nem sikerült menteni a játékállást ide: " + path, e);
        }
    }

    public LoadedGame load(Path path) {
        if (path == null || !Files.exists(path)) {
            throw new GamePersistenceException("A fájl nem található: " + path);
        }
        String ext = extensionOf(path);
        try {
            LoadedGame loaded = switch (ext) {
                case "json" -> loadDto(jsonMapper.readValue(path.toFile(), GameSaveDto.class));
                case "xml" -> loadDto(xmlMapper.readValue(path.toFile(), GameSaveDto.class));
                case "txt" -> parseTxt(Files.readAllLines(path, StandardCharsets.UTF_8));
                default -> throw new GamePersistenceException(
                        "Nem támogatott fájlformátum: '." + ext + "'. Használj .txt, .json vagy .xml kiterjesztést.");
            };
            BoardService.validateBoard(loaded.getBoard());
            LOGGER.info("Játékállás betöltve innen: {}", path);
            return loaded;
        } catch (IOException | IllegalArgumentException e) {
            throw new GamePersistenceException(
                    "Nem sikerült betölteni a játékállást (" + path + "): " + e.getMessage(), e);
        }
    }

    private LoadedGame loadDto(GameSaveDto dto) {
        Board board = dto.toBoard();
        return new LoadedGame(board, dto.getPlayerName());
    }

    private String serializeTxt(Board board, String playerName) {
        StringBuilder sb = new StringBuilder();
        sb.append("ROWS=").append(board.getRows()).append('\n');
        sb.append("COLS=").append(board.getCols()).append('\n');
        sb.append("CURRENT_PLAYER=").append(board.getCurrentPlayer()).append('\n');
        if (playerName != null && !playerName.isBlank()) {
            sb.append("PLAYER_NAME=").append(playerName).append('\n');
        }
        if (board.getWinner() != null) {
            sb.append("WINNER=").append(board.getWinner()).append('\n');
        }
        if (board.getHumanExit() != null) {
            sb.append("EXIT_A=").append(formatExit(board.getHumanExit())).append('\n');
        }
        if (board.getAiExit() != null) {
            sb.append("EXIT_B=").append(formatExit(board.getAiExit())).append('\n');
        }

        char[][] grid = new char[board.getRows()][board.getCols()];
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle v : board.getVehicles()) {
            char symbol = v.getId().charAt(0);
            for (Position pos : v.occupiedPositions()) {
                grid[pos.getRow()][pos.getCol()] = symbol;
            }
        }
        for (int r = 0; r < board.getRows(); r++) {
            sb.append(grid[r]).append('\n');
        }
        return sb.toString();
    }

    private String formatExit(Exit exit) {
        return exit.getPosition().getRow() + "," + exit.getPosition().getCol() + "," + exit.getExitDirection();
    }

    private LoadedGame parseTxt(List<String> lines) {
        Integer declaredRows = null;
        Integer declaredCols = null;
        PlayerType currentPlayer = PlayerType.HUMAN;
        PlayerType winner = null;
        String playerName = null;
        Exit humanExit = null;
        Exit aiExit = null;
        List<String> gridLines = new ArrayList<>();

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.contains("=")) {
                String[] parts = line.split("=", 2);
                String key = parts[0].trim().toUpperCase(Locale.ROOT);
                String value = parts[1].trim();
                switch (key) {
                    case "ROWS" -> declaredRows = Integer.parseInt(value);
                    case "COLS" -> declaredCols = Integer.parseInt(value);
                    case "CURRENT_PLAYER" -> currentPlayer = PlayerType.valueOf(value.toUpperCase(Locale.ROOT));
                    case "WINNER" -> winner = PlayerType.valueOf(value.toUpperCase(Locale.ROOT));
                    case "PLAYER_NAME" -> playerName = value;
                    case "EXIT_A" -> humanExit = parseExit(value);
                    case "EXIT_B" -> aiExit = parseExit(value);
                    default -> throw new IllegalArgumentException("Ismeretlen kulcs a TXT fájlban: " + key);
                }
            } else {
                gridLines.add(line);
            }
        }

        if (gridLines.isEmpty()) {
            throw new IllegalArgumentException("Nem található pályarács a TXT fájlban.");
        }

        int rows = declaredRows != null ? declaredRows : gridLines.size();
        int cols = declaredCols != null ? declaredCols : gridLines.getFirst().length();
        if (gridLines.size() != rows) {
            throw new IllegalArgumentException("Elvárt sorok száma: " + rows + ", talált: " + gridLines.size());
        }
        for (String gl : gridLines) {
            if (gl.length() != cols) {
                throw new IllegalArgumentException("Hibás sorhossz a rácsban; elvárt hossz: " + cols);
            }
        }

        List<Vehicle> vehicles = extractVehiclesFromGrid(gridLines, rows, cols);
        if (humanExit == null) {
            humanExit = inferDefaultExit(vehicles, VehicleRole.HERO_HUMAN, rows, cols, Direction.RIGHT);
        }
        if (aiExit == null) {
            aiExit = inferDefaultExit(vehicles, VehicleRole.HERO_AI, rows, cols, Direction.LEFT);
        }

        Board board = new Board(rows, cols, vehicles, humanExit, aiExit, currentPlayer, winner);
        return new LoadedGame(board, playerName);
    }

    private Exit parseExit(String value) {
        String[] parts = value.split(",");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Érvénytelen kijárat-formátum (elvárt: sor,oszlop,IRÁNY): " + value);
        }
        int row = Integer.parseInt(parts[0].trim());
        int col = Integer.parseInt(parts[1].trim());
        Direction dir = Direction.valueOf(parts[2].trim().toUpperCase(Locale.ROOT));
        return new Exit(new Position(row, col), dir);
    }

    private List<Vehicle> extractVehiclesFromGrid(List<String> gridLines, int rows, int cols) {
        Map<Character, List<Position>> grouped = new LinkedHashMap<>();
        for (int r = 0; r < rows; r++) {
            String rowStr = gridLines.get(r);
            for (int c = 0; c < cols; c++) {
                char ch = rowStr.charAt(c);
                if (ch != '.') {
                    grouped.computeIfAbsent(Character.toUpperCase(ch), k -> new ArrayList<>())
                            .add(new Position(r, c));
                }
            }
        }

        List<Vehicle> vehicles = new ArrayList<>();
        for (Map.Entry<Character, List<Position>> entry : grouped.entrySet()) {
            String id = String.valueOf(entry.getKey());
            List<Position> cells = entry.getValue();
            VehicleRole role = switch (id) {
                case "A" -> VehicleRole.HERO_HUMAN;
                case "B" -> VehicleRole.HERO_AI;
                default -> VehicleRole.OBSTACLE;
            };
            vehicles.add(buildContiguousVehicle(id, cells, role));
        }
        return vehicles;
    }

    private Vehicle buildContiguousVehicle(String id, List<Position> cells, VehicleRole role) {
        if (cells.size() == 1) {
            return new Vehicle(id, Orientation.HORIZONTAL, 1, cells.getFirst(), role);
        }
        boolean sameRow = cells.stream().allMatch(p -> p.getRow() == cells.getFirst().getRow());
        boolean sameCol = cells.stream().allMatch(p -> p.getCol() == cells.getFirst().getCol());
        if (!sameRow && !sameCol) {
            throw new IllegalArgumentException("A(z) " + id + " jármű mezői nem egy tengelyre esnek.");
        }
        Orientation orientation = sameRow ? Orientation.HORIZONTAL : Orientation.VERTICAL;
        Position topLeft = cells.getFirst();
        for (int i = 0; i < cells.size(); i++) {
            Position expected = orientation == Orientation.HORIZONTAL
                    ? new Position(topLeft.getRow(), topLeft.getCol() + i)
                    : new Position(topLeft.getRow() + i, topLeft.getCol());
            if (!cells.contains(expected)) {
                throw new IllegalArgumentException("A(z) " + id + " jármű mezői nem összefüggőek.");
            }
        }
        return new Vehicle(id, orientation, cells.size(), topLeft, role);
    }

    private Exit inferDefaultExit(List<Vehicle> vehicles, VehicleRole role,
                                  int rows, int cols, Direction fallbackDir) {
        return vehicles.stream()
                .filter(v -> v.getRole() == role)
                .findFirst()
                .map(v -> {
                    if (v.getOrientation() == Orientation.HORIZONTAL) {
                        int col = fallbackDir == Direction.RIGHT ? cols - 1 : 0;
                        return new Exit(new Position(v.getTopLeft().getRow(), col), fallbackDir);
                    }
                    Direction verticalDir = role == VehicleRole.HERO_HUMAN ? Direction.DOWN : Direction.UP;
                    int row = verticalDir == Direction.DOWN ? rows - 1 : 0;
                    return new Exit(new Position(row, v.getTopLeft().getCol()), verticalDir);
                })
                .orElse(null);
    }

    private void ensureParentExists(Path path) {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new GamePersistenceException("Nem sikerült létrehozni a szülőkönyvtárat: " + path, e);
            }
        }
    }

    private String extensionOf(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
