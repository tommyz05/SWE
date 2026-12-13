import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads and writes the table performance (one row per player per match). */
public class PerformanceDao
{
    public void insert(Connection c, int matchId, String playerCf, int points, int aces, int blocks)
            throws SQLException
    {
        String sql = "INSERT INTO performance (match_id, player_cf, points, aces, blocks) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setInt(1, matchId);
            ps.setString(2, playerCf);
            ps.setInt(3, points);
            ps.setInt(4, aces);
            ps.setInt(5, blocks);
            ps.executeUpdate();
        }
    }

    public List<Performance> findByMatch(Connection c, int matchId, Map<String, Player> players)
            throws SQLException
    {
        String sql = "SELECT player_cf, points, aces, blocks FROM performance WHERE match_id = ?";
        List<Performance> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setInt(1, matchId);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                    list.add(new Performance(players.get(rs.getString("player_cf")),
                            rs.getInt("points"), rs.getInt("aces"), rs.getInt("blocks")));
            }
        }
        return list;
    }
}