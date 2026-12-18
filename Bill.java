/** Builds a printable bill for a booking. */
public class Bill {
    public static String generate(int bookingId, Customer c, Vehicle v, Service s) {
        double base = s.getBasePrice();
        double total = s.getAmount(v.getType());
        StringBuilder sb = new StringBuilder();
        sb.append("========== CAR WASH BILL ==========\n");
        sb.append("Booking No : ").append(bookingId).append("\n");
        sb.append("Customer   : ").append(c.getName()).append(" (").append(c.getPhone()).append(")\n");
        sb.append("Vehicle    : ").append(v.getPlate()).append(" - ").append(v.getType()).append("\n");
        sb.append("Service    : ").append(s.getName()).append("\n");
        sb.append("Details    : ").append(s.getDescription()).append("\n");
        sb.append("Base Price : Rs. ").append(String.format("%.2f", base)).append("\n");
        sb.append("-----------------------------------\n");
        sb.append("TOTAL      : Rs. ").append(String.format("%.2f", total)).append("\n");
        sb.append("Status     : QUEUED\n");
        sb.append("===================================");
        return sb.toString();
    }
}
