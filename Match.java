import java.time.LocalDateTime;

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

}
