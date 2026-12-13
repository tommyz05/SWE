import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The only class that talks to the database. Every operation does two things:
 * it runs the normal operation on the objects (Admin, Captain, ...) and, if it
 * worked, saves the change in the database, all in one transaction.
 * When the service is created, it rebuilds all the objects from the database.
 */
public class VolleyballService
{
    // a piece of work done on an open connection
    private interface DbWork<T>
    {
        T run(Connection c) throws SQLException;
    }

    private final TournamentCatalog catalog = new TournamentCatalog();
    private final Map<String, Admin> admins = new LinkedHashMap<>();

    private final AdminDao adminDao = new AdminDao();
    private final TournamentDao tournamentDao = new TournamentDao();
    private final TeamDao teamDao = new TeamDao();
    private final PlayerDao playerDao = new PlayerDao();
    private final GymDao gymDao = new GymDao();
    private final MatchDao matchDao = new MatchDao();
    private final PerformanceDao performanceDao = new PerformanceDao();

    public VolleyballService()
    {
        loadAll();
    }

    public TournamentCatalog getCatalog() { return catalog; }

    public Admin getAdmin(String cf) { return admins.get(cf); }

    // ------------------------------------------------------------------ admin

    // returns the saved admin with this cf, or creates and saves a new one
    public Admin getOrCreateAdmin(String cf, String name, String surname)
    {
        Admin existing = admins.get(cf);
        if (existing != null) return existing;

        Admin admin = new Admin(cf, name, surname);
        inTransaction(c ->
        {
            adminDao.insert(c, admin);
            return null;
        });
        admins.put(cf, admin);
        return admin;
    }

    public Tournament createTournament(Admin admin, String name, int prize)
    {
        return inTransaction(c ->
        {
            Tournament t = admin.createTournament(catalog, name, prize);   // null if the name is taken
            if (t == null) return null;
            adminDao.insert(c, admin);
            tournamentDao.insert(c, t, admin);
            return t;
        });
    }

    // --------------------------------------------------------------- captains

    public Team createTeam(Captain captain, String teamName)
    {
        return inTransaction(c ->
        {
            if (teamDao.exists(c, teamName))
            {
                System.out.println("A team named " + teamName + " already exists");
                return null;
            }
            if (playerDao.exists(c, captain.getCf()))
            {
                System.out.println("A player with cf " + captain.getCf() + " already exists");
                return null;
            }
            Team team = captain.createTeam(teamName);   // null if the captain already has a team
            if (team == null) return null;
            teamDao.insert(c, team);
            playerDao.insert(c, captain, team, true);
            return team;
        });
    }

    public boolean addPlayer(Captain captain, Player player)
    {
        return inTransaction(c ->
        {
            if (playerDao.exists(c, player.getCf()))
            {
                System.out.println("A player with cf " + player.getCf() + " already exists");
                return false;
            }
            if (!captain.addPlayer(player)) return false;
            playerDao.insert(c, player, captain.getTeam(), false);
            return true;
        });
    }

    public boolean registerToTournament(Captain captain, Tournament t)
    {
        return inTransaction(c ->
        {
            if (!captain.registerToTournament(t)) return false;
            teamDao.updateTournament(c, captain.getTeam());
            return true;
        });
    }

    // ------------------------------------------------------------------ admin

    public void assembleCalendar(Admin admin, Tournament t, List<Gym> gyms,LocalDateTime start, Duration slot, boolean returnLeg)
    {
        inTransaction(c ->
        {
            admin.assembleCalendar(t, gyms, start, slot, returnLeg);
            matchDao.deleteByTournament(c, t.getName());          // in case it was assembled before
            for (Gym g : gyms)
                gymDao.insert(c, g);
            for (Match m : t.getCalendar().getMatches())
                matchDao.insert(c, m, t.getName());
            return null;
        });
    }

    public boolean recordResult(Admin admin, Tournament t, Match m, int setsTeam1, int setsTeam2)
    {
        return inTransaction(c ->
        {
            if (!admin.recordResult(t, m, setsTeam1, setsTeam2)) return false;
            matchDao.updateResult(c, m);
            return true;
        });
    }

    public boolean recordPerformance(Admin admin, Match m, Player p, int points, int aces, int blocks)
    {
        return inTransaction(c ->
        {
            if (!admin.recordPerformance(m, p, points, aces, blocks)) return false;
            performanceDao.insert(c, m.getId(), p.getCf(), points, aces, blocks);
            return true;
        });
    }

    // ---------------------------------------------------------------- loading

    // rebuilds in memory everything that is saved in the database
    private void loadAll()
    {
        inTransaction(c ->
        {
            admins.putAll(adminDao.findAll(c));
            Map<String, Gym> gyms = gymDao.findAll(c);

            // teams, with their players (the captain is the first one)
            Map<String, Team> teams = new LinkedHashMap<>();
            Map<String, Player> players = new HashMap<>();
            Map<String, String> tournamentOfTeam = new HashMap<>();
            for (TeamDao.TeamRow row : teamDao.findAll(c))
            {
                List<Player> list = playerDao.findByTeam(c, row.name());
                if (list.isEmpty() || !(list.get(0) instanceof Captain captain))
                    throw new IllegalStateException("Team " + row.name() + " has no captain in the database");

                Team team = new Team(row.name(), captain);
                players.put(captain.getCf(), captain);
                for (int i = 1; i < list.size(); i++)
                {
                    team.addPlayer(list.get(i));
                    players.put(list.get(i).getCf(), list.get(i));
                }
                teams.put(row.name(), team);
                if (row.tournamentName() != null)
                    tournamentOfTeam.put(row.name(), row.tournamentName());
            }

            for (Tournament t : tournamentDao.findAll(c))
            {
                // teams first: a tournament accepts teams only while its calendar is empty
                for (Map.Entry<String, String> e : tournamentOfTeam.entrySet())
                    if (e.getValue().equals(t.getName()))
                    {
                        Team team = teams.get(e.getKey());
                        t.addTeam(team);
                        team.setTournament(t);
                    }

                List<Match> matches = matchDao.findByTournament(c, t.getName(), teams, gyms);
                if (!matches.isEmpty())
                {
                    Calendar calendar = new Calendar();
                    for (Match m : matches)
                        calendar.addMatch(m);
                    t.setCalendar(calendar);

                    // adding the performances again rebuilds the totals of the players
                    for (Match m : matches)
                        for (Performance p : performanceDao.findByMatch(c, m.getId(), players))
                            m.addPerformance(p);
                }
                t.updateClassific();
                catalog.add(t);
            }
            return null;
        });
    }

    // ------------------------------------------------------------ transaction

    // opens a connection, runs the work, then commits; if anything fails, undoes all the changes
    private <T> T inTransaction(DbWork<T> work)
    {
        try (Connection c = Database.getConnection())
        {
            c.setAutoCommit(false);
            try
            {
                T result = work.run(c);
                c.commit();
                return result;
            }
            catch (SQLException | RuntimeException e)
            {
                c.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }
}