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

    public boolean addTeam(Team t)
    {
        if (!isOpen()) return false;       // calendar already assembled
        return teams.add(t);
    }
    
    public String getName() { return name; }
    public int getPrize() { return prize; }

    // open to new teams until the admin has put matches in the calendar
    public boolean isOpen()
    {
        return calendar.getMatches().isEmpty();
    }

    @Override
    public String toString()
    {
        return name + " (prize: " + prize + ", teams: " + teams.size() + ")"
                + (isOpen() ? "" : " [closed]");
    }
}
