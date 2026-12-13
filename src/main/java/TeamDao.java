import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the table team. */
public class TeamDao
{
    public boolean exists(Connection c, String name) throws SQLException
    {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM team WHERE name = ?"))
        {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
    }

    public void insert(Connection c, Team team) throws SQLException
    {
        String sql = "INSERT INTO team (name, tournament_name) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setString(1, team.getName());
            ps.setString(2, team.isRegistered() ? team.getTournament().getName() : null);
            ps.executeUpdate();
        }
    }

    // called when the team signs up to a tournament
    public void updateTournament(Connection c, Team team) throws SQLException
    {
        try (PreparedStatement ps = c.prepareStatement("UPDATE team SET tournament_name = ? WHERE name = ?"))
        {
            ps.setString(1, team.isRegistered() ? team.getTournament().getName() : null);
            ps.setString(2, team.getName());
            ps.executeUpdate();
        }
    }

    // the names of the teams registered to a tournament; the service builds the teams with their players
    public List<String> findNamesByTournament(Connection c, String tournamentName) throws SQLException
    {
        List<String> names = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT name FROM team WHERE tournament_name = ? ORDER BY name"))
        {
            ps.setString(1, tournamentName);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                    names.add(rs.getString(1));
            }
        }
        return names;
    }
}