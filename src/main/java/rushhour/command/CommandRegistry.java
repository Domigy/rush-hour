package rushhour.command;

import rushhour.persistence.GameStateFileService;
import rushhour.persistence.HighScoreDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Az alkalmazásban elérhető összes CLI parancsot összegyűjtő nyilvántartás.
 */
public class CommandRegistry {

    private final List<Command> commands;

    public CommandRegistry(GameStateFileService fileService, HighScoreDao highScoreDao) {
        List<Command> list = new ArrayList<>();
        list.add(new HelpCommand(list));
        list.add(new PrintCommand());
        list.add(new MovesCommand());
        list.add(new SaveCommand(fileService));
        list.add(new LoadCommand(fileService));
        list.add(new NewGameCommand());
        list.add(new HighScoreCommand(highScoreDao));
        list.add(new ExitCommand());
        // A MoveCommand a kulcsszavas parancsok után kerül, hogy a rövidített alakja ne fedje el őket
        list.add(new MoveCommand());
        this.commands = Collections.unmodifiableList(list);
    }

    public List<Command> getAllCommands() {
        return commands;
    }
}
