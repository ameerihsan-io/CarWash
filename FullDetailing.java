public class FullDetailing extends Service {
    private static final double KIT_FEE = 300;

    public FullDetailing(int id, String name, double price, int mins) { super(id, name, price, mins); }

    @Override
    public double getAmount(String vehicleType) {
        return getBasePrice() * vehicleFactor(vehicleType) + KIT_FEE;
    }

    @Override
    public String getDescription() { return "Exterior + interior + wax and ceramic coat"; }
}
