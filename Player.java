import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Player {
    private String cf;
    private String name;
    private String surname;
    private int number;
    private String role;
    private Team team;
    private int totalPoints;
    private int totalAces;
    private int totalBlocks;

    public Player(String cf, String name, String surname, int number, String role, int totalPoints, int totalAces, int totalBlocks) {
        this.cf = cf;
        this.name = name;
        this.surname = surname;
        this.number = number;
        this.role = role;
        this.totalPoints = totalPoints;
        this.totalAces = totalAces;
        this.totalBlocks = totalBlocks;
        this.team = null;
    }
    
    public int getTotalPoints() { return totalPoints; }
    public int getTotalAces() { return totalAces; }
    public int getTotalBlocks() { return totalBlocks; }

    public String viewMyStats()
    {
        return this + ": " + totalPoints + " pts, " + totalAces + " aces, " + totalBlocks + " blocks";
    }

    // package-private: only Match changes them
    void addStats(Performance p)
    {
        totalPoints += p.getPoints();
        totalAces += p.getAces();
        totalBlocks += p.getBlocks();
    }

    public String getCf() { return cf; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public int getNumber() { return number; }
    public String getRole() { return role; }
    public Team getTeam() { return team; }

    public boolean hasTeam() { return team != null; }

    // package-private: only Team/Captain (same package) should call this,
    // so the link player <-> team stays consistent
    void setTeam(Team team) { this.team = team; }
    
    public String viewCalendar()
    {
        if (team == null || !team.isRegistered()) return "Your team is not registered to a tournament";
        return viewCalendarOf(team.getTournament());
    }

    public String viewCalendarOf(Tournament t)
    {
        StringBuilder sb = new StringBuilder();
        for (Match m : t.getCalendar().getMatches())
        {
            sb.append(m.getDateTime()).append("  ").append(m.getTeam1()).append(" vs ").append(m.getTeam2())
            .append(" at ").append(m.getGym().getAddress());
            if (m.isPlayed()) sb.append("  ->  ").append(m.getResult());
            sb.append("\n");
        }
        return sb.toString();
    }


    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Player)) return false;
        return cf.equals(((Player) o).cf);
    }

    @Override
    public int hashCode() { return Objects.hash(cf); }

    @Override
    public String toString() { return name + " " + surname; }

        // the tournament table, or null if the player's team is not registered yet
    public Classific getClassific()
    {
        if (team == null || !team.isRegistered()) return null;
        return team.getTournament().getClassific();
    }

    // stats of the players in his own team (each Player has getTotalPoints/Aces/Blocks)
    public List<Player> getTeamPlayers()
    {
        if (team == null) return new ArrayList<>();
        return team.getPlayers();
    }

    // stats of the players of every team in his tournament
    public List<Player> getTournamentPlayers()
    {
        List<Player> all = new ArrayList<>();
        if (team == null || !team.isRegistered()) return all;

        for (Team t : team.getTournament().getTeams())
            all.addAll(t.getPlayers());
        return all;
    }

    // ready-to-print versions
    public String viewClassific()
    {
        Classific c = getClassific();
        return c == null ? "Your team is not registered to a tournament" : c.toString();
    }

    public String viewTeamStats()
    {
        StringBuilder sb = new StringBuilder();
        for (Player p : getTeamPlayers())
            sb.append(p).append(" (n. ").append(p.getNumber()).append(", ")
            .append(p.getRole()).append("): ")
            .append(p.getTotalPoints()).append(" pts, ")
            .append(p.getTotalAces()).append(" aces, ")
            .append(p.getTotalBlocks()).append(" blocks\n");
        return sb.toString();
    }
}
