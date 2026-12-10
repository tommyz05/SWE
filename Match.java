import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Match
{
    private Team team1;
    private Team team2;
    private Result result;
    private Gym gym;
    private final LocalDateTime dateTime;

    public Match(Team team1, Team team2, Gym gym, LocalDateTime dateTime)
    {
        this.team1 = team1;
        this.team2 = team2;
        this.result = null;
        this.gym = gym;
        this.dateTime = dateTime;
    }

    public Team getTeam1() {
        return team1;
    }
    public Team getTeam2() {
        return team2;
    }
    public void setResult(Result result) {
        this.result = result;
    }
    public Result getResult() {
        return result;
    }
    public Gym getGym() {
        return gym;
    }
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    private final Map<Player, Performance> performances = new HashMap<>();

    public boolean isPlayed() { return result != null; }

    public boolean hasTeam(Team t) { return team1.equals(t) || team2.equals(t); }

    // null if not played yet
    public Team getWinner()
    {
        if (result == null) return null;
        return result.team1Won() ? team1 : team2;
    }

    // only the two teams' players can have a performance, and only once the match is played
    public boolean addPerformance(Performance p)
    {
        if (!isPlayed()) return false;
        Team t = p.getPlayer().getTeam();
        if (t == null || !hasTeam(t)) return false;
        performances.put(p.getPlayer(), p);     // replaces the old one if the admin corrects it
        return true;
    }

    public Collection<Performance> getPerformances()
    {
        return Collections.unmodifiableCollection(performances.values());
    }

}
