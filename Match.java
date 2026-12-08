public class Match
{
    private Team team1;
    private Team team2;
    private Result result;
    private Gym gym;
    private String date;
    private String time;

    public Match(Team team1, Team team2, Result result, Gym gym, String date, String time)
    {
        this.team1 = team1;
        this.team2 = team2;
        this.result = result;
        this.gym = gym;
        this.date = date;
        this.time = time;
    }

    public Team getTeam1() {
        return team1;
    }
    public Team getTeam2() {
        return team2;
    }
    public Result getResult() {
        return result;
    }
    public Gym getGym() {
        return gym;
    }
    public String getDate() {
        return date;
    }
    public String getTime() {
        return time;
    }

}
