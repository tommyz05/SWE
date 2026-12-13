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

    // the tournaments are rebuilt empty: teams and matches are added by the service
    public List<Tournament> findAll(Connection c) throws SQLException
    {
        List<Tournament> list = new ArrayList<>();
        try (Statement st = c.createStatement();
            ResultSet rs = st.executeQuery("SELECT name, prize FROM tournament ORDER BY name"))
        {
            while (rs.next())
                list.add(new Tournament(rs.getString("name"), rs.getInt("prize")));
        }
        return list;
    }
}