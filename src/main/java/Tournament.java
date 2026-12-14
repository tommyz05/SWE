import java.util.HashSet;

public class Tournament
{
    private String name;
    private int prize;
    private HashSet<Team> teams;
    private Calendar calendar;
    private final Classific classific;
    public static final int MAX_TEAMS = 10;

    public Tournament(String name, int prize)
    {
        this.name = name;
        this.prize = prize;
        this.teams = new HashSet<>();
        this.calendar = new Calendar();
        this.classific = new Classific();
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
        if (isFull()) return false;        // maximum number of teams reached
        return teams.add(t);
    }
    public String getName() { return name; }
    public int getPrize() { return prize; }

    public Classific getClassific() { return classific; }

    public void updateClassific()
    {
        classific.recalculate(teams, calendar.getMatches());
    }

    public boolean isFull() { return teams.size() >= MAX_TEAMS; }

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
