import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the table team. */
public class TeamDao
{
    // a row of the table: the team is built by the service, together with its players
    public record TeamRow(String name, String tournamentName) { }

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

    public List<TeamRow> findAll(Connection c) throws SQLException
    {
        List<TeamRow> rows = new ArrayList<>();
        try (Statement st = c.createStatement();
            ResultSet rs = st.executeQuery("SELECT name, tournament_name FROM team ORDER BY name"))
        {
            while (rs.next())
                rows.add(new TeamRow(rs.getString("name"), rs.getString("tournament_name")));
        }
        return rows;
    }
}
