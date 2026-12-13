import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Match
{
    private int id;
    private Team team1;
    private Team team2;
    private Result result;
    private Gym gym;
    private final LocalDateTime dateTime;
    private final Map<Player, Performance> performances = new HashMap<>();


    public Match(Team team1, Team team2, Gym gym, LocalDateTime dateTime)
    {
        this.team1 = team1;
        this.team2 = team2;
        this.result = null;
        this.gym = gym;
        this.dateTime = dateTime;
    }
    public int getId() {
        return id;
    }
    void setId(int id) {
        this.id = id;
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
    
    public boolean isPlayed() { return result != null; }

    // only the two teams' players can have a performance, and only once the match is played
        public boolean addPerformance(Performance p)
    {
        if (!isPlayed()) return false;
        Player player = p.getPlayer();
        boolean plays = team1.getPlayers().contains(player) || team2.getPlayers().contains(player);
        if (!plays) return false;                                  // the player is not in this match
        if (performances.containsKey(player)) return false;        // already recorded for this match
        performances.put(player, p);
        player.addStats(p);
        return true;
    }

    public Collection<Performance> getPerformances()
    {
        return Collections.unmodifiableCollection(performances.values());
    }

}
