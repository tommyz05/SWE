public class Performance
{
    private final Player player;
    private final int points;     // total points scored (includes aces and blocks)
    private final int aces;
    private final int blocks;

    public Performance(Player player, int points, int aces, int blocks)
    {
        if (player == null || points < 0 || aces < 0 || blocks < 0 || aces + blocks > points)
            throw new IllegalArgumentException("Invalid performance data");

        this.player = player;
        this.points = points;
        this.aces = aces;
        this.blocks = blocks;
    }

    public Player getPlayer() { return player; }
    public int getPoints() { return points; }
    public int getAces() { return aces; }
    public int getBlocks() { return blocks; }

    @Override
    public String toString()
    {
        return player + ": " + points + " pts, " + aces + " aces, " + blocks + " blocks";
    }
}