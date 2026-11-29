package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.io.PrintStream;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parancssori parancsok absztrakt ősosztálya a Command tervezési minta alapján.
 */
public abstract class Command {

    private final String name;
    private final String usage;
    private final String description;
    private final Pattern pattern;
    private final Set<GamePhase> allowedPhases;

    protected Command(String name, String usage, String description,
                      String regex, Set<GamePhase> allowedPhases) {
        this.name = name;
        this.usage = usage;
        this.description = description;
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        this.allowedPhases = EnumSet.copyOf(allowedPhases);
    }

    public String getName() {
        return name;
    }

    public String getUsage() {
        return usage;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Ellenőrzi, hogy a felhasználói bemenet illeszkedik-e a parancs szintaxisára.
     *
     * @param input nyers felhasználói szöveg
     * @return Matcher illeszkedés esetén, különben null
     */
    public Matcher match(String input) {
        if (input == null) {
            return null;
        }
        Matcher matcher = pattern.matcher(input.trim());
        return matcher.matches() ? matcher : null;
    }

    /**
     * Ellenőrzi, hogy a parancs végrehajtható-e az adott játékfázisban.
     *
     * @param phase aktuális játékfázis
     * @return igaz, ha engedélyezett
     */
    public boolean isApplicableInPhase(GamePhase phase) {
        return allowedPhases.contains(phase);
    }

    /**
     * Végrehajtja a parancsot az aktuális {@link GameState} állapoton.
     *
     * @param state futásidejű játékállapot
     * @param matcher feldolgozott paramétereket tartalmazó Matcher
     * @param out kimeneti folyam a felhasználói visszajelzéshez
     */
    public abstract void apply(GameState state, Matcher matcher, PrintStream out);
}
