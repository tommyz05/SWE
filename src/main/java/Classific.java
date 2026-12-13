import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Classific
{
    // positions inside each team's array
    private static final int PLAYED = 0, WINS = 1, LOSSES = 2, POINTS = 3, SETS_WON = 4, SETS_LOST = 5;

    private final Map<Team, int[]> data = new HashMap<>();
    private final List<Team> order = new ArrayList<>();   // teams from first to last

    // rebuilds the whole table from the played matches
    void recalculate(Collection<Team> teams, List<Match> matches)
    {
        data.clear();
        for (Team t : teams)
            data.put(t, new int[6]);

        for (Match m : matches)
        {
            if (!m.isPlayed()) continue;
            Result r = m.getResult();
            update(m.getTeam1(), r.getSetsTeam1(), r.getSetsTeam2(), r.pointsTeam1());
            update(m.getTeam2(), r.getSetsTeam2(), r.getSetsTeam1(), r.pointsTeam2());
        }

        order.clear();
        order.addAll(teams);
        order.sort(rankingOrder());
    }

    private void update(Team t, int won, int lost, int matchPoints)
    {
        int[] d = data.get(t);
        d[PLAYED]++;
        if (won > lost) d[WINS]++; else d[LOSSES]++;
        d[SETS_WON] += won;
        d[SETS_LOST] += lost;
        d[POINTS] += matchPoints;
    }

    // points first, then set ratio (cross-multiplication avoids dividing by zero), then name
    private Comparator<Team> rankingOrder()
    {
        return (a, b) ->
        {
            int[] x = data.get(a), y = data.get(b);
            if (x[POINTS] != y[POINTS])
                return Integer.compare(y[POINTS], x[POINTS]);

            long mine = (long) x[SETS_WON] * y[SETS_LOST];
            long theirs = (long) y[SETS_WON] * x[SETS_LOST];
            if (mine != theirs)
                return Long.compare(theirs, mine);

            return a.getName().compareTo(b.getName());
        };
    }

    public List<Team> getOrder() { return Collections.unmodifiableList(order); }

    public int getPlayed(Team t)   { return data.get(t)[PLAYED]; }
    public int getWins(Team t)     { return data.get(t)[WINS]; }
    public int getLosses(Team t)   { return data.get(t)[LOSSES]; }
    public int getPoints(Team t)   { return data.get(t)[POINTS]; }
    public int getSetsWon(Team t)  { return data.get(t)[SETS_WON]; }
    public int getSetsLost(Team t) { return data.get(t)[SETS_LOST]; }

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        int pos = 1;
        for (Team t : order)
            sb.append(String.format("%d. %-15s P:%d W:%d L:%d Pts:%d Sets:%d-%d%n",
                    pos++, t.getName(), getPlayed(t), getWins(t), getLosses(t),
                    getPoints(t), getSetsWon(t), getSetsLost(t)));
        return sb.toString();
    }
}