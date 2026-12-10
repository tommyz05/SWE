import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Admin
{
    private String cf;
    private String name;
    private String surname;

    public Admin(String cf, String name, String surname)
    {
        this.cf = cf;
        this.name = name;
        this.surname = surname;
    }

    public Tournament createTournament(TournamentCatalog catalog, String name, int prize)
    {
        Tournament tournament = new Tournament(name, prize);
        if (!catalog.add(tournament))
        {
            System.out.println("A tournament named " + name + " already exists");
            return null;
        }
        System.out.println("Tournament created: " + name + " with prize: " + prize);
        return tournament;
    }
    
    public void assembleCalendar(Tournament t, List<Gym> gyms, LocalDateTime start, Duration slot)
    {
        if (gyms.isEmpty())
            throw new IllegalArgumentException("At least one gym is needed");

        Calendar calendar = new Calendar();
        t.setCalendar(calendar);

        List<Team> teams = new ArrayList<>(t.getTeams());
        Collections.shuffle(teams);

        LocalDateTime time = start;
        int g = 0;
        for (int i = 0; i + 1 < teams.size(); i += 2)
        {
            calendar.addMatch(new Match(teams.get(i), teams.get(i + 1), gyms.get(g), time));
            g++;
            if (g == gyms.size())
            {
                g = 0;
                time = time.plus(slot);
            }
        }

        calendar.sort();
        t.updateClassific();
    }

    public boolean recordResult(Tournament t, Match m, int setsTeam1, int setsTeam2)
    {
        try
        {
            m.setResult(new Result(setsTeam1, setsTeam2));
            t.updateClassific();
            return true;
        }
        catch (IllegalArgumentException e)
        {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean recordPerformance(Match m, Player p, int points, int aces, int blocks)
    {
        try
        {
            return m.addPerformance(new Performance(p, points, aces, blocks));
        }
        catch (IllegalArgumentException e)
        {
            System.out.println(e.getMessage());
            return false;
        }
    }
}