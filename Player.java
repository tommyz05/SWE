import java.util.Objects;

public class Player {
    private String cf;
    private String name;
    private String surname;
    private int number;
    private String role;
    private Team team;

    public Player(String cf, String name, String surname, int number, String role) {
        this.cf = cf;
        this.name = name;
        this.surname = surname;
        this.number = number;
        this.role = role;
        this.team = null;
    }

    public String getCf() { return cf; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public int getNumber() { return number; }
    public String getRole() { return role; }
    public Team getTeam() { return team; }

    public boolean hasTeam() { return team != null; }

    // package-private: only Team/Captain (same package) should call this,
    // so the link player <-> team stays consistent
    void setTeam(Team team) { this.team = team; }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Player)) return false;
        return cf.equals(((Player) o).cf);
    }

    @Override
    public int hashCode() { return Objects.hash(cf); }

    @Override
    public String toString() { return name + " " + surname; }

}
