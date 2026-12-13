import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Run it twice. The first time the database is empty, so the program creates and
 * saves everything. The second time it finds the data in the database and only
 * shows it: the objects have been rebuilt from the tables.
 */
public class PersistenceDemo
{
    public static void main(String[] args)
    {
        VolleyballService service = new VolleyballService();   // loads whatever is saved
        System.out.println("Tournaments found in the database: " + service.getCatalog().getAll());

        Tournament winterCup = service.getCatalog().findByName("Winter Cup");
        if (winterCup == null)
        {
            System.out.println("The database is empty: creating and saving everything.");
            winterCup = populate(service);
        }
        else
            System.out.println("Data loaded from the database.");

        System.out.println();
        System.out.println("Classific of the " + winterCup.getName() + ":");
        System.out.print(winterCup.getClassific());

        System.out.println();
        Team lions = null;
        for (Team t : winterCup.getTeams())
            if (t.getName().equals("Lions")) lions = t;
        System.out.println("Stats of the Lions:");
        for (Player p : lions.getPlayers())
            System.out.println("  " + p + ": " + p.getTotalPoints() + " pts, " + p.getTotalAces()
                    + " aces, " + p.getTotalBlocks() + " blocks");
        System.out.println();

        System.out.println("Matches of the calendar:");
        for (Match m : winterCup.getCalendar().getMatches())
            System.out.println("  #" + m.getId() + " " + m.getDateTime() + "  " + m.getTeam1() + " "
                    + (m.isPlayed() ? m.getResult() : "vs") + " " + m.getTeam2());
    }

    private static Tournament populate(VolleyballService service)
    {
        Admin admin = service.getOrCreateAdmin("RSSMRA80A01F205X", "Mario", "Rossi");
        Tournament winter = service.createTournament(admin, "Winter Cup", 5000);
        service.createTournament(admin, "Spring Cup", 2000);

        String[] names = {"Lions", "Tigers", "Eagles", "Wolves"};
        for (int t = 0; t < names.length; t++)
        {
            Captain captain = new Captain("CPT" + t, "Captain" + t, "Of" + names[t], 1, "Setter", 0, 0, 0);
            service.createTeam(captain, names[t]);
            for (int k = 2; k <= 6; k++)
                service.addPlayer(captain, new Player("P" + t + "-" + k, "Player" + k, "Of" + names[t],
                        k, "Outside hitter", 0, 0, 0));
            service.registerToTournament(captain, winter);
        }

        List<Gym> gyms = new ArrayList<>();
        gyms.add(new Gym("Parquet", "Via Roma 1, Milano"));
        gyms.add(new Gym("Synthetic", "Via Dante 5, Milano"));
        service.assembleCalendar(admin, winter, gyms, LocalDateTime.of(2027, 1, 16, 18, 0), Duration.ofHours(2), false);

        int[][] scores = {{3, 0}, {3, 1}, {2, 3}, {3, 2}, {1, 3}, {0, 3}};
        int i = 0;
        for (Match m : winter.getCalendar().getMatches())
        {
            service.recordResult(admin, winter, m, scores[i % scores.length][0], scores[i % scores.length][1]);
            i++;
            int seed = 0;
            for (Team team : new Team[]{m.getTeam1(), m.getTeam2()})
                for (Player p : team.getPlayers())
                {
                    seed++;
                    service.recordPerformance(admin, m, p, 4 + seed % 7, seed % 3, seed % 2);
                }
        }
        return winter;
    }
}