import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main
{
    public static void main(String[] args)
    {
        // ---------------------------------------------------------------- 1. admin and tournaments
        System.out.println("=== 1. The admin creates two tournaments ===");
        TournamentCatalog catalog = new TournamentCatalog();
        Admin admin = new Admin("RSSMRA80A01F205X", "Mario", "Rossi");
        System.out.println("The admin Mario Rossi is created and will now create two tournaments.");

        Tournament winterCup = admin.createTournament(catalog, "Winter Cup", 5000);
        Tournament springCup = admin.createTournament(catalog, "Spring Cup", 2000);

        System.out.println("The catalog now contains " + catalog.getAll().size() + " tournaments: "
                + catalog.getAll());

        System.out.println("The admin tries to create 'Winter Cup' again, it must be refused:");
        admin.createTournament(catalog, "Winter Cup", 100);

        // ---------------------------------------------------------------- 2. captains and teams
        System.out.println();
        System.out.println("=== 2. Four captains create their teams and add players ===");
        Captain c1 = new Captain("CPT1", "Luca", "Bianchi", 1, "Setter", 0, 0, 0);
        Captain c2 = new Captain("CPT2", "Marco", "Verdi", 1, "Opposite", 0, 0, 0);
        Captain c3 = new Captain("CPT3", "Paolo", "Neri", 1, "Libero", 0, 0, 0);
        Captain c4 = new Captain("CPT4", "Andrea", "Gialli", 1, "Setter", 0, 0, 0);

        Team lions = c1.createTeam("Lions");
        Team tigers = c2.createTeam("Tigers");
        Team eagles = c3.createTeam("Eagles");
        Team wolves = c4.createTeam("Wolves");
        System.out.println("Each captain created a team: " + lions + ", " + tigers + ", " + eagles + ", " + wolves
                + ". The captain is automatically the first player of his team.");

        Captain[] captains = {c1, c2, c3, c4};
        Team[] teams = {lions, tigers, eagles, wolves};
        String[] roles = {"Outside hitter", "Middle blocker", "Opposite", "Libero", "Setter"};
        for (int t = 0; t < captains.length; t++)
        {
            for (int k = 2; k <= 6; k++)
            {
                Player p = new Player("P" + (t + 1) + "-" + k, "Player" + k, "Of" + teams[t].getName(),
                        k, roles[k - 2], 0, 0, 0);
                captains[t].addPlayer(p);
            }
            System.out.println("Captain " + captains[t].getName() + " added 5 players to " + teams[t].getName()
                    + ", which now has " + teams[t].getPlayers().size() + " players.");
        }

        System.out.println("Captain Luca tries to add a player with shirt number 3, already used in Lions:");
        boolean added = c1.addPlayer(new Player("P1-X", "Extra", "OfLions", 3, "Setter", 0, 0, 0));
        System.out.println("Player added? " + added + " (shirt numbers must be unique in a team)");

        // ---------------------------------------------------------------- 3. registration
        System.out.println();
        System.out.println("=== 3. All the captains register their team to the Winter Cup ===");
        for (int t = 0; t < captains.length; t++)
        {
            boolean ok = captains[t].registerToTournament(winterCup);
            System.out.println(teams[t].getName() + " registered to Winter Cup? " + ok);
        }
        System.out.println("Lions try to register to the Spring Cup too (a team can join only one tournament): "
                + c1.registerToTournament(springCup));
        System.out.println(winterCup);
        System.out.println("Tournaments still open to new teams (empty calendar): " + catalog.getOpen());

        // ---------------------------------------------------------------- 4. calendar
        System.out.println();
        System.out.println("=== 4. The admin assembles and sorts the calendar ===");
        List<Gym> gyms = new ArrayList<>();
        gyms.add(new Gym("Parquet", "Via Roma 1, Milano"));
        gyms.add(new Gym("Synthetic", "Via Dante 5, Milano"));
        LocalDateTime start = LocalDateTime.of(2027, 1, 16, 18, 0);
        admin.assembleCalendar(winterCup, gyms, start, Duration.ofHours(2), false);   // true = andata e ritorno
        System.out.println("The admin shuffled the teams, paired them and sorted the matches by date. "
                + "Now the tournament is closed to new teams: " + winterCup);
        List<Match> matches = winterCup.getCalendar().getMatches();
        for (Match m : matches)
            System.out.println("  " + m.getDateTime() + "  " + m.getTeam1() + " vs " + m.getTeam2()
                    + " at " + m.getGym().getAddress() + " (" + m.getGym().getTypeOfFloor() + ")");

        // ---------------------------------------------------------------- 5. results and stats
        System.out.println();
        System.out.println("=== 5. The admin records results and player statistics ===");
        int[][] scores = {{3, 1}, {2, 3}};
        for (int i = 0; i < matches.size(); i++)
        {
            Match m = matches.get(i);
            boolean ok = admin.recordResult(winterCup, m, scores[i][0], scores[i][1]);
            System.out.println("Result " + scores[i][0] + "-" + scores[i][1] + " recorded for "
                    + m.getTeam1() + " vs " + m.getTeam2() + ": " + ok + ". Winner: " + m.getWinner());
        }
        System.out.println("The admin tries an impossible result 4-0:");
        admin.recordResult(winterCup, matches.get(0), 4, 0);

        // every player of the two teams gets a performance: points, aces, blocks
        for (Match m : matches)
        {
            int seed = 0;
            for (Team team : new Team[]{m.getTeam1(), m.getTeam2()})
                for (Player p : team.getPlayers())
                {
                    seed++;
                    admin.recordPerformance(m, p, 4 + seed % 7, seed % 3, seed % 2);
                }
            System.out.println("Performances recorded for all players of " + m.getTeam1() + " and "
                    + m.getTeam2() + ": " + m.getPerformances().size() + " in total.");
        }

        // ---------------------------------------------------------------- 6. classific
        System.out.println();
        System.out.println("=== 6. Classific of the Winter Cup ===");
        System.out.println("The classific is recalculated after every result (3 points for a 3-0 or 3-1 win, "
                + "2 for 3-2, 1 for a 2-3 loss):");
        System.out.print(winterCup.getClassific());

        // ---------------------------------------------------------------- 7. player stats
        System.out.println();
        System.out.println("=== 7. Stats of one player ===");
        Player star = lions.getPlayers().get(1);
        System.out.println("We look at " + star + " (number " + star.getNumber() + ", " + star.getRole()
                + ") of " + star.getTeam() + ".");
        System.out.println("Total: " + star.getTotalPoints() + " points, " + star.getTotalAces() + " aces, "
                + star.getTotalBlocks() + " blocks.");
        System.out.println("The admin corrects his performance in the match (a correction replaces the old numbers):");
        Match lionsMatch = matches.get(0).hasTeam(lions) ? matches.get(0) : matches.get(1);
        admin.recordPerformance(lionsMatch, star, 10, 2, 1);
        System.out.println("After the correction: " + star.getTotalPoints() + " points, " + star.getTotalAces()
                + " aces, " + star.getTotalBlocks() + " blocks (not counted twice).");
        System.out.println("The stats of his team mates:");
        System.out.print(star.viewTeamStats());
        System.out.println("The classific seen by the player:");
        System.out.print(star.viewClassific());
    }
}