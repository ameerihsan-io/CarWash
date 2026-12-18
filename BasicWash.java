public class BasicWash extends Service {
    public BasicWash(int id, String name, double price, int mins) { super(id, name, price, mins); }

    @Override
    public double getAmount(String vehicleType) {
        return getBasePrice() * vehicleFactor(vehicleType);
    }

    @Override
    public String getDescription() { return "Exterior foam wash and dry"; }
}
