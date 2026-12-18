/** Creates the right Service subclass from a DB category. */
public class ServiceFactory {
    public static Service create(int id, String name, String category, double price, int mins) {
        switch (category) {
            case "INTERIOR":  return new InteriorPolish(id, name, price, mins);
            case "DETAILING": return new FullDetailing(id, name, price, mins);
            default:          return new BasicWash(id, name, price, mins);
        }
    }
}
