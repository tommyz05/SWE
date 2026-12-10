import java.util.HashSet;

public class Tournament
{
    private String name;
    private int prize;
    private HashSet<Team> teams;
    private Calendar calendar;

    public Tournament(String name, int prize)
    {
        this.name = name;
        this.prize = prize;
        this.teams = new HashSet<>();
        this.calendar = new Calendar();
    }
    public void setCalendar(Calendar c) {
        this.calendar = c; }
    public Calendar getCalendar() {
        return calendar; }
    
    public HashSet<Team> getTeams() {
        return teams; }

    public boolean addTeam(Team t) {
        return teams.add(t); }
}
