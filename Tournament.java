import java.util.HashSet;

public class Tournament
{
    private String name;
    private int prize;
    private HashSet<Team> teams;

    public Tournament(String name, int prize)
    {
        this.name = name;
        this.prize = prize;
        this.teams = new HashSet<>();
    }

}
