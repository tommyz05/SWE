public class Result
{
    public static final int SETS_TO_WIN = 3;

    private final int setsTeam1;
    private final int setsTeam2;

    public Result(int setsTeam1, int setsTeam2)
    {
        boolean valid = setsTeam1 >= 0 && setsTeam2 >= 0
                && Math.max(setsTeam1, setsTeam2) == SETS_TO_WIN
                && Math.min(setsTeam1, setsTeam2) < SETS_TO_WIN;
        if (!valid)
            throw new IllegalArgumentException("Invalid score: " + setsTeam1 + "-" + setsTeam2);

        this.setsTeam1 = setsTeam1;
        this.setsTeam2 = setsTeam2;
    }

    public int getSetsTeam1() { return setsTeam1; }
    public int getSetsTeam2() { return setsTeam2; }
    public boolean team1Won() { return setsTeam1 > setsTeam2; }
        // 3 points for a 3-0 or 3-1 win, 2 for a 3-2 win, 1 for a 2-3 loss, 0 for a 0-3 or 1-3 loss
    public int pointsTeam1() { return pointsFor(setsTeam1, setsTeam2); }
    public int pointsTeam2() { return pointsFor(setsTeam2, setsTeam1); }

    private static int pointsFor(int won, int lost)
    {
        if (won == SETS_TO_WIN) return lost <= 1 ? 3 : 2;
        return lost == SETS_TO_WIN && won == SETS_TO_WIN - 1 ? 1 : 0;
    }

    @Override
    public String toString() { return setsTeam1 + "-" + setsTeam2; }
}