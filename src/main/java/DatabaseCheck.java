import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Run this class to check that the program can talk to the database. */
public class DatabaseCheck
{
    public static void main(String[] args)
    {
        try (Connection c = Database.getConnection();
            Statement st = c.createStatement();
            ResultSet rs = st.executeQuery("SELECT version()"))
        {
            rs.next();
            System.out.println("Connected to: " + rs.getString(1));

            try (ResultSet tables = st.executeQuery(
                    "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public'"))
            {
                tables.next();
                System.out.println("Tables found in the database: " + tables.getInt(1) + " (expected 7 + 1 view)");
            }
        }
        catch (SQLException e)
        {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}