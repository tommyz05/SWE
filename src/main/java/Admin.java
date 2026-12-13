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
    public String getCf() { return cf; }
    public String getName() { return name; }
    public String getSurname() { return surname; }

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
    
        // round-robin ("all'italiana"): every team plays every other team once
    // (twice, home and away, if returnLeg is true). Uses the "circle method".
    public void assembleCalendar(Tournament t, List<Gym> gyms, LocalDateTime start,Duration slot, boolean returnLeg)
    {
        if (gyms.isEmpty())
            throw new IllegalArgumentException("At least one gym is needed");

        Calendar calendar = new Calendar();
        t.setCalendar(calendar);

        List<Team> teams = new ArrayList<>(t.getTeams());
        Collections.shuffle(teams);                  // random order, so the pairings change each time
        if (teams.size() % 2 == 1) teams.add(null);  // odd number of teams: someone rests each round

        int n = teams.size();
        int rounds = n - 1;
        int totalRounds = returnLeg ? rounds * 2 : rounds;

        for (int round = 0; round < totalRounds; round++)
        {
            boolean secondLeg = round >= rounds;
            LocalDateTime time = start.plusDays(round);   // one round per day
            int g = 0;

            for (int i = 0; i < n / 2; i++)
            {
                Team home = teams.get(i);
                Team away = teams.get(n - 1 - i);
                if (home == null || away == null) continue;   // the resting team

                // alternate home and away, and swap them in the return leg
                boolean swap = ((round + i) % 2 == 1) ^ secondLeg;
                if (swap) { Team tmp = home; home = away; away = tmp; }

                calendar.addMatch(new Match(home, away, gyms.get(g), time));
                g++;
                if (g == gyms.size())
                {
                    g = 0;
                    time = time.plus(slot);
                }
            }
            // circle method: the first team stays, the others rotate by one position
            teams.add(1, teams.remove(n - 1));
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