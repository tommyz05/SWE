public class Gym 
{
    private String typeOfFloor;
    private String address;

    public Gym(String typeOfFloor, String address)
    {
        this.typeOfFloor = typeOfFloor;
        this.address = address;
    }
    public String getTypeOfFloor() {
        return typeOfFloor;
    }
    public String getAddress() {
        return address;
    }
}