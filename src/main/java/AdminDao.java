import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reads and writes the table admin. */
public class AdminDao
{
    // inserts the admin, or does nothing if an admin with the same cf is already saved
    public void insert(Connection c, Admin a) throws SQLException
    {
        String sql = "INSERT INTO admin (cf, name, surname) VALUES (?, ?, ?) ON CONFLICT (cf) DO NOTHING";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1, a.getCf());
            ps.setString(2, a.getName());
            ps.setString(3, a.getSurname());
            ps.executeUpdate();
        }
    }

    // all the admins, by cf
    public Map<String, Admin> findAll(Connection c) throws SQLException
    {
        Map<String, Admin> admins = new LinkedHashMap<>();
        try (Statement st = c.createStatement();
            ResultSet rs = st.executeQuery("SELECT cf, name, surname FROM admin ORDER BY cf"))
        {
            while (rs.next())
                admins.put(rs.getString("cf"),
                        new Admin(rs.getString("cf"), rs.getString("name"), rs.getString("surname")));
        }
        return admins;
    }
}