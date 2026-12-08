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

    public void setCf(String cf) {
        this.cf = cf;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setSurname(String surname) {
        this.surname = surname;
    }
    public boolean createTournament(String name, int prize)
    {
        Tournament tournament = new Tournament(name, prize);
        System.out.println("Tournament created: " + name + " with prize: " + prize);
        return true;
    }
    
}