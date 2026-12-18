/** Interface: anything that can produce a price for a given vehicle type. */
public interface Billable {
    double getAmount(String vehicleType);
}
