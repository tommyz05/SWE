import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the PostgreSQL database.
 * The url, user and password are read from the file db.properties (in the project
 * folder), so the password is never written in the code or committed to GitHub.
 */
public final class Database
{
    private static final String CONFIG_FILE = "db.properties";
    private static Properties config;

    private Database() { }

    // every call returns a new connection: the caller must close it (try-with-resources)
    public static Connection getConnection() throws SQLException
    {
        Properties p = loadConfig();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }

    private static synchronized Properties loadConfig()
    {
        if (config == null)
        {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(CONFIG_FILE))
            {
                p.load(in);
            }
            catch (IOException e)
            {
                throw new IllegalStateException("Cannot read " + CONFIG_FILE
                        + ": create it in the project folder (see db.properties.example)", e);
            }
            for (String key : new String[]{"db.url", "db.user", "db.password"})
                if (p.getProperty(key) == null)
                    throw new IllegalStateException(CONFIG_FILE + " is missing the key " + key);
            config = p;
        }
        return config;
    }
}