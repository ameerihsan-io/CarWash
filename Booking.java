public class Booking {
    private int id;
    private String customerName;
    private String plate;
    private String serviceName;
    private String bayName;
    private String status;
    private double total;
    private String createdAt;

    public Booking(int id, String customerName, String plate, String serviceName,
                   String bayName, String status, double total, String createdAt) {
        this.id = id;
        this.customerName = customerName;
        this.plate = plate;
        this.serviceName = serviceName;
        this.bayName = bayName == null ? "-" : bayName;
        this.status = status;
        this.total = total;
        this.createdAt = createdAt;
    }

    public int getId()              { return id; }
    public String getCustomerName() { return customerName; }
    public String getPlate()        { return plate; }
    public String getServiceName()  { return serviceName; }
    public String getBayName()      { return bayName; }
    public String getStatus()       { return status; }
    public double getTotal()        { return total; }
    public String getCreatedAt()    { return createdAt; }

    public Object[] toRow() {
        return new Object[]{id, customerName, plate, serviceName, bayName, status,
                String.format("%.2f", total), createdAt};
    }
}
