import java.util.ArrayList;
import java.util.List;

public class Captain extends Player
{
    public Captain(String cf, String name, String surname, int number, String role, int totalPoints, int totalAces, int totalBlocks)
    {
        super(cf, name, surname, number, role, totalPoints, totalAces, totalBlocks);
    }

    public Team createTeam(String teamName)
    {
        if (hasTeam()) return null;          // a player belongs to just one team
        return new Team(teamName, this);     // the Team constructor links captain and team
    }

    public boolean addPlayer(Player p)
    {
        if (!hasTeam()) return false;        // create the team first
        if (getTeam().isRegistered()) return false;   // optional: roster locked after sign-up
        return getTeam().addPlayer(p);
    }

    public List<Tournament> openTournaments(List<Tournament> all)
    {
        List<Tournament> open = new ArrayList<>();
        Team team = getTeam();
        if (team == null || team.isRegistered()) return open;

        for (Tournament t : all)
            if (t.isOpen() && !t.isFull()) open.add(t);
        return open;
    }

    public boolean registerToTournament(Tournament t)
    {
        Team team = getTeam();
        if (team == null || team.isRegistered()) return false;  // no team, or already in a tournament
        if (!team.hasEnoughPlayers()) return false;             // not enough players yet
        if (!t.addTeam(team)) return false;                     // e.g. same team name already there
        team.setTournament(t);
        return true;
    }
}