import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the table tournament. */
public class TournamentDao
{
    public void insert(Connection c, Tournament t, Admin organizer) throws SQLException
    {
        String sql = "INSERT INTO tournament (name, prize, admin_cf) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1, t.getName());
            ps.setInt(2, t.getPrize());
            ps.setString(3, organizer.getCf());
            ps.executeUpdate();
        }
    }

    // the saved name of the tournament (uppercase and lowercase are ignored), or null if there is none
    public String findName(Connection c, String name) throws SQLException
    {
        try (PreparedStatement ps = c.prepareStatement("SELECT name FROM tournament WHERE lower(name) = lower(?)"))
        {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    // the tournament rebuilt empty (teams and matches are added by the service), or null if it does not exist
    public Tournament findByName(Connection c, String name) throws SQLException
    {
        try (PreparedStatement ps = c.prepareStatement("SELECT name, prize FROM tournament WHERE name = ?"))
        {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? new Tournament(rs.getString("name"), rs.getInt("prize")) : null;
            }
        }
    }

    public List<String> findAllNames(Connection c) throws SQLException
    {
        return names(c, "SELECT name FROM tournament ORDER BY name");
    }

    // tournaments that still accept teams: the calendar has not been assembled, so there are no matches
    public List<String> findOpenNames(Connection c) throws SQLException
    {
        return names(c, "SELECT name FROM tournament t "
                + "WHERE NOT EXISTS (SELECT 1 FROM matches m WHERE m.tournament_name = t.name) ORDER BY name");
    }

    private List<String> names(Connection c, String sql) throws SQLException
    {
        List<String> list = new ArrayList<>();
        try (Statement st = c.createStatement();
            ResultSet rs = st.executeQuery(sql))
        {
            while (rs.next())
                list.add(rs.getString(1));
        }
        return list;
    }
}