/** Custom checked exception for validation / business-rule errors. */
public class BookingException extends Exception {
    public BookingException(String message) {
        super(message);
    }
}
