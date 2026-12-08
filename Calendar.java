import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Calendar {
    private final List<Match> matches;

    public Calendar() {
        this.matches = new ArrayList<>();
    }

    public void addMatch(Match match) {
        matches.add(match);
    }

    public void sort() {
        matches.sort(Comparator.comparing(Match::getDateTime));
    }

    public List<Match> getMatches() {
        return Collections.unmodifiableList(matches);
    }
}