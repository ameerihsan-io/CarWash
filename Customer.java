public class Customer extends Person {
    public Customer(String name, String phone) {
        super(name.trim(), phone.trim());
    }

    @Override
    public String getRole() { return "Customer"; }
}
