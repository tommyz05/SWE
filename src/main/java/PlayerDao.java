import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the table player (captains are players with is_captain = true). */
public class PlayerDao
{
    public boolean exists(Connection c, String cf) throws SQLException
    {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM player WHERE cf = ?"))
        {
            ps.setString(1, cf);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
    }

    public void insert(Connection c, Player p, Team team, boolean captain) throws SQLException
    {
        String sql = "INSERT INTO player (cf, name, surname, number, role, team_name, is_captain) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1, p.getCf());
            ps.setString(2, p.getName());
            ps.setString(3, p.getSurname());
            ps.setInt(4, p.getNumber());
            ps.setString(5, p.getRole());
            ps.setString(6, team.getName());
            ps.setBoolean(7, captain);
            ps.executeUpdate();
        }
    }

    // the players of a team: the captain (a Captain object) comes first.
    // Totals start at 0: they are rebuilt when the performances are loaded.
    public List<Player> findByTeam(Connection c, String teamName) throws SQLException
    {
        String sql = "SELECT cf, name, surname, number, role, is_captain FROM player "
                + "WHERE team_name = ? ORDER BY is_captain DESC, number";
        List<Player> players = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1, teamName);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    String cf = rs.getString("cf");
                    String name = rs.getString("name");
                    String surname = rs.getString("surname");
                    int number = rs.getInt("number");
                    String role = rs.getString("role");
                    if (rs.getBoolean("is_captain"))
                        players.add(new Captain(cf, name, surname, number, role, 0, 0, 0));
                    else
                        players.add(new Player(cf, name, surname, number, role, 0, 0, 0));
                }
            }
        }
        return players;
    }
}