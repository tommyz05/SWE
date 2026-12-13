import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reads and writes the table gym (a gym is identified by its address). */
public class GymDao
{
    // inserts the gym, or does nothing if a gym with the same address is already saved
    public void insert(Connection c, Gym g) throws SQLException
    {
        String sql = "INSERT INTO gym (address, type_of_floor) VALUES (?, ?) ON CONFLICT (address) DO NOTHING";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1, g.getAddress());
            ps.setString(2, g.getTypeOfFloor());
            ps.executeUpdate();
        }
    }

    // all the gyms, by address
    public Map<String, Gym> findAll(Connection c) throws SQLException
    {
        Map<String, Gym> gyms = new LinkedHashMap<>();
        try (Statement st = c.createStatement();
            ResultSet rs = st.executeQuery("SELECT address, type_of_floor FROM gym ORDER BY address"))
        {
            while (rs.next())
                gyms.put(rs.getString("address"), new Gym(rs.getString("type_of_floor"), rs.getString("address")));
        }
        return gyms;
    }
}