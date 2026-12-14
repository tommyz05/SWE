import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The only class that talks to the database. Every operation does two things:
 * it runs the normal operation on the objects (Admin, Captain, ...) and, if it
 * worked, saves the change in the database, all in one transaction.
 * The tournaments are read from the database; each one is rebuilt in memory
 * only once (the maps below), so everybody works on the same objects.
 */
public class VolleyballService
{
    // a piece of work done on an open connection
    private interface DbWork<T>
    {
        T run(Connection c) throws SQLException;
    }

    private final Map<String, Admin> admins = new LinkedHashMap<>();
    private final Map<String, Tournament> tournaments = new LinkedHashMap<>();
    private final Map<String, Team> teams = new HashMap<>();
    private final Map<String, Player> players = new HashMap<>();

    private final AdminDao adminDao = new AdminDao();
    private final TournamentDao tournamentDao = new TournamentDao();
    private final TeamDao teamDao = new TeamDao();
    private final PlayerDao playerDao = new PlayerDao();
    private final GymDao gymDao = new GymDao();
    private final MatchDao matchDao = new MatchDao();
    private final PerformanceDao performanceDao = new PerformanceDao();

    // loads the saved admins and tournaments
    public VolleyballService()
    {
        inTransaction(c ->
        {
            admins.putAll(adminDao.findAll(c));
            for (String name : tournamentDao.findAllNames(c))
                getOrLoadTournament(c, name);
            return null;
        });
    }

    public Admin getAdmin(String cf) { return admins.get(cf); }

    // ------------------------------------------------------------ tournaments

    // all the tournaments saved in the database
    public List<Tournament> getAllTournaments()
    {
        return inTransaction(c -> tournamentsNamed(c, tournamentDao.findAllNames(c)));
    }

    // the tournaments that still accept teams
    public List<Tournament> getOpenTournaments()
    {
        return inTransaction(c -> tournamentsNamed(c, tournamentDao.findOpenNames(c)));
    }

    // the tournaments this captain can sign up to: none if he has no team or the team is already registered
    public List<Tournament> getTournamentsOpenTo(Captain captain)
    {
        Team team = captain.getTeam();
        if (team == null || team.isRegistered()) return new ArrayList<>();
        return getOpenTournaments();
    }

    // the tournament with this name (uppercase and lowercase are ignored), or null
    public Tournament findTournament(String name)
    {
        return inTransaction(c ->
        {
            String saved = tournamentDao.findName(c, name);
            return saved == null ? null : getOrLoadTournament(c, saved);
        });
    }

    public Tournament createTournament(Admin admin, String name, int prize)
    {
        return inTransaction(c ->
        {
            if (tournamentDao.findName(c, name) != null)
            {
                System.out.println("A tournament named " + name + " already exists");
                return null;
            }
            Tournament t = admin.createTournament(name, prize);
            adminDao.insert(c, admin);
            tournamentDao.insert(c, t, admin);
            tournaments.put(t.getName(), t);
            return t;
        });
    }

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

    public void assembleCalendar(Admin admin, Tournament t, List<Gym> gyms,
                                LocalDateTime start, Duration slot, boolean returnLeg)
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
            teams.put(team.getName(), team);
            players.put(captain.getCf(), captain);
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
            players.put(player.getCf(), player);
            return true;
        });
    }

        // the captain chooses the tournament in position "choice" of the list he was shown (1 is the first)
    public boolean chooseAndRegister(Captain captain, int choice)
    {
        return inTransaction(c ->
        {
            List<Tournament> options = captain.openTournaments(tournamentsNamed(c, tournamentDao.findAllNames(c)));
            if (choice < 1 || choice > options.size()) return false;

            if (!captain.registerToTournament(options.get(choice - 1))) return false;
            teamDao.updateTournament(c, captain.getTeam());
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

    // ---------------------------------------------------------------- loading

    private List<Tournament> tournamentsNamed(Connection c, List<String> names) throws SQLException
    {
        List<Tournament> list = new ArrayList<>();
        for (String name : names)
            list.add(getOrLoadTournament(c, name));
        return list;
    }

    // the tournament already in memory, or rebuilt from the database the first time it is needed
    private Tournament getOrLoadTournament(Connection c, String name) throws SQLException
    {
        Tournament t = tournaments.get(name);
        if (t != null) return t;

        t = tournamentDao.findByName(c, name);
        if (t == null) return null;

        // teams first: a tournament accepts teams only while its calendar is empty
        for (String teamName : teamDao.findNamesByTournament(c, name))
        {
            Team team = getOrLoadTeam(c, teamName);
            t.addTeam(team);
            team.setTournament(t);
        }

        List<Match> matches = matchDao.findByTournament(c, name, teams, gymDao.findAll(c));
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
        tournaments.put(name, t);
        return t;
    }

    // a team with its players (the captain is the first one)
    private Team getOrLoadTeam(Connection c, String teamName) throws SQLException
    {
        Team team = teams.get(teamName);
        if (team != null) return team;

        List<Player> list = playerDao.findByTeam(c, teamName);
        if (list.isEmpty() || !(list.get(0) instanceof Captain captain))
            throw new IllegalStateException("Team " + teamName + " has no captain in the database");

        team = new Team(teamName, captain);
        players.put(captain.getCf(), captain);
        for (int i = 1; i < list.size(); i++)
        {
            team.addPlayer(list.get(i));
            players.put(list.get(i).getCf(), list.get(i));
        }
        teams.put(teamName, team);
        return team;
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