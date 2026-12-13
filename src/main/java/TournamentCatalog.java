import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TournamentCatalog
{
    private final List<Tournament> tournaments = new ArrayList<>();

    // false if a tournament with the same name already exists
    public boolean add(Tournament t)
    {
        if (findByName(t.getName()) != null) return false;
        return tournaments.add(t);
    }

    public List<Tournament> getAll()
    {
        return Collections.unmodifiableList(tournaments);
    }

    // only tournaments that still accept teams
    public List<Tournament> getOpen()
    {
        List<Tournament> open = new ArrayList<>();
        for (Tournament t : tournaments)
            if (t.isOpen()) open.add(t);
        return open;
    }

    public Tournament findByName(String name)
    {
        for (Tournament t : tournaments)
            if (t.getName().equalsIgnoreCase(name)) return t;
        return null;
    }
}