public class Vehicle {
    private String plate;
    private String type;   // Hatchback, Sedan, SUV

    public Vehicle(String plate, String type) {
        this.plate = plate.trim().toUpperCase();
        this.type = type;
    }

    public String getPlate() { return plate; }
    public String getType()  { return type; }

    public void validate() throws BookingException {
        if (plate.isEmpty())
            throw new BookingException("Vehicle number cannot be empty.");
    }
}
