public class InteriorPolish extends Service {
    private static final double MATERIAL_FEE = 100;

    public InteriorPolish(int id, String name, double price, int mins) { super(id, name, price, mins); }

    @Override
    public double getAmount(String vehicleType) {
        return getBasePrice() * vehicleFactor(vehicleType) + MATERIAL_FEE;
    }

    @Override
    public String getDescription() { return "Vacuum, dashboard and seat polish"; }
}
