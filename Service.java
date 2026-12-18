/** Abstract service; subclasses override pricing (Polymorphism). */
public abstract class Service implements Billable {
    private int id;
    private String name;
    private double basePrice;
    private int durationMin;

    public Service(int id, String name, double basePrice, int durationMin) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.durationMin = durationMin;
    }

    public int getId()           { return id; }
    public String getName()      { return name; }
    public double getBasePrice() { return basePrice; }
    public int getDurationMin()  { return durationMin; }

    /** Bigger vehicles cost more. */
    protected double vehicleFactor(String type) {
        switch (type) {
            case "Sedan": return 1.2;
            case "SUV":   return 1.5;
            default:      return 1.0;   // Hatchback
        }
    }

    public abstract String getDescription();

    @Override
    public String toString() {
        return name + " (" + durationMin + " min)";
    }
}
