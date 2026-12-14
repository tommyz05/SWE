import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Team
{
    private final String name;
    private final Captain captain;
    private final List<Player> players = new ArrayList<>();
    private Tournament tournament;           // null until registered (only one allowed)
    public static final int MIN_PLAYERS = 6;    // to register to a tournament
    public static final int MAX_PLAYERS = 14;

    // package-private: teams are created through Captain.createTeam
    Team(String name, Captain captain)
    {
        this.name = name;
        this.captain = captain;
        players.add(captain);                // the captain is also a player of the team
        captain.setTeam(this);
        tournament = null;                // not registered yet
    }

    public String getName() { return name; }
    public Captain getCaptain() { return captain; }
    public Tournament getTournament() { return tournament; }
    public boolean isRegistered() { return tournament != null; }

    public List<Player> getPlayers()
    {
        return Collections.unmodifiableList(players);
    }

    // package-private: called by Captain.registerToTournament
    void setTournament(Tournament t) { this.tournament = t; }

    public boolean addPlayer(Player p)
    {
        if (p == null || p.hasTeam()) return false;      // a player belongs to just one team
        if (players.size() >= MAX_PLAYERS) return false; // roster full
        if (isNumberTaken(p.getNumber())) return false;  // shirt numbers are unique in a team

        players.add(p);
        p.setTeam(this);
        return true;
    }

    public boolean hasEnoughPlayers() { return players.size() >= MIN_PLAYERS; }

    public boolean isNumberTaken(int number)
    {
        return players.stream().anyMatch(p -> p.getNumber() == number);
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Team)) return false;
        return name.equals(((Team) o).name);
    }

    @Override
    public int hashCode() { return java.util.Objects.hash(name); }

    @Override
    public String toString() { return name; }
}