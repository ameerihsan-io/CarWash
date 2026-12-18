/** Abstract base class (Abstraction + Inheritance). */
public abstract class Person {
    private String name;
    private String phone;

    public Person(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName()  { return name; }
    public String getPhone() { return phone; }

    public abstract String getRole();

    public void validate() throws BookingException {
        if (name == null || name.trim().isEmpty())
            throw new BookingException("Name cannot be empty.");
        if (phone == null || !phone.matches("\\d{10}"))
            throw new BookingException("Phone number must be exactly 10 digits.");
    }
}
