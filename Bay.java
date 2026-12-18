public class Bay {
    private int id;
    private String name;
    private String status;
    private String currentVehicle;

    public Bay(int id, String name, String status, String currentVehicle) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.currentVehicle = currentVehicle == null ? "-" : currentVehicle;
    }

    public int getId()                { return id; }
    public String getName()           { return name; }
    public String getStatus()         { return status; }
    public String getCurrentVehicle() { return currentVehicle; }
}
