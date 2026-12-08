public class Admin
{
    private String cf;
    private String name;
    private String surname;

    public Admin(String cf, String name, String surname)
    {
        this.cf = cf;
        this.name = name;
        this.surname = surname;
    }
    public boolean createTournament(String name, int prize)
    {
        Tournament tournament = new Tournament(name, prize);
        System.out.println("Tournament created: " + name + " with prize: " + prize);
        return true;
    }

}