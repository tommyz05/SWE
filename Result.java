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

    @Override
    public String toString() { return setsTeam1 + "-" + setsTeam2; }
}