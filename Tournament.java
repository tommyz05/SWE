import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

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
    
        // field
    private final Classific classific = new Classific();

    public String getName() { return name; }
    public int getPrize() { return prize; }

    public Classific getClassific() { return classific; }

    public void updateClassific()
    {
        classific.recalculate(teams, calendar.getMatches());
    }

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
