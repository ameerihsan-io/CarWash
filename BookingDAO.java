import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All database (JDBC) operations live here. */
public class BookingDAO {

    public List<Service> getServices() throws SQLException {
        List<Service> list = new ArrayList<>();
        String sql = "SELECT id, name, category, base_price, duration_min FROM services";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(ServiceFactory.create(rs.getInt("id"), rs.getString("name"),
                        rs.getString("category"), rs.getDouble("base_price"),
                        rs.getInt("duration_min")));
            }
        }
        return list;
    }

    /** Saves customer, vehicle and booking in one transaction. Returns booking id. */
    public int createBooking(Customer c, Vehicle v, Service s) throws SQLException, BookingException {
        c.validate();
        v.validate();
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int customerId = findOrInsertCustomer(con, c);
                int vehicleId = findOrInsertVehicle(con, v, customerId);

                String sql = "INSERT INTO bookings (customer_id, vehicle_id, service_id, total) VALUES (?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, customerId);
                    ps.setInt(2, vehicleId);
                    ps.setInt(3, s.getId());
                    ps.setDouble(4, s.getAmount(v.getType()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        int id = keys.getInt(1);
                        con.commit();
                        return id;
                    }
                }
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private int findOrInsertCustomer(Connection con, Customer c) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM customers WHERE phone=?")) {
            ps.setString(1, c.getPhone());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO customers (name, phone) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private int findOrInsertVehicle(Connection con, Vehicle v, int customerId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM vehicles WHERE plate=?")) {
            ps.setString(1, v.getPlate());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO vehicles (customer_id, plate, type) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setString(2, v.getPlate());
            ps.setString(3, v.getType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static final String BOOKING_SELECT =
        "SELECT b.id, c.name AS cname, v.plate, s.name AS sname, ba.name AS bname, " +
        "b.status, b.total, b.created_at FROM bookings b " +
        "JOIN customers c ON b.customer_id=c.id " +
        "JOIN vehicles v ON b.vehicle_id=v.id " +
        "JOIN services s ON b.service_id=s.id " +
        "LEFT JOIN bays ba ON b.bay_id=ba.id ";

    private List<Booking> runBookingQuery(String where) throws SQLException {
        List<Booking> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(BOOKING_SELECT + where)) {
            while (rs.next()) {
                list.add(new Booking(rs.getInt("id"), rs.getString("cname"), rs.getString("plate"),
                        rs.getString("sname"), rs.getString("bname"), rs.getString("status"),
                        rs.getDouble("total"), rs.getString("created_at")));
            }
        }
        return list;
    }

    public List<Booking> getActiveBookings() throws SQLException {
        return runBookingQuery("WHERE b.status IN ('QUEUED','IN_PROGRESS') ORDER BY b.created_at, b.id");
    }

    public List<Booking> getAllBookings() throws SQLException {
        return runBookingQuery("ORDER BY b.created_at DESC, b.id DESC");
    }

    public List<Bay> getBays() throws SQLException {
        List<Bay> list = new ArrayList<>();
        String sql = "SELECT ba.id, ba.name, ba.status, v.plate FROM bays ba " +
                     "LEFT JOIN bookings b ON b.bay_id=ba.id AND b.status='IN_PROGRESS' " +
                     "LEFT JOIN vehicles v ON b.vehicle_id=v.id ORDER BY ba.id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Bay(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
        }
        return list;
    }

    /** Moves the oldest queued booking into the first free bay. */
    public void startNext() throws SQLException, BookingException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int bayId = -1, bookingId = -1;
                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery("SELECT id FROM bays WHERE status='FREE' ORDER BY id LIMIT 1 FOR UPDATE")) {
                    if (rs.next()) bayId = rs.getInt(1);
                }
                if (bayId == -1) throw new BookingException("No free bay available right now.");

                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery("SELECT id FROM bookings WHERE status='QUEUED' ORDER BY created_at, id LIMIT 1 FOR UPDATE")) {
                    if (rs.next()) bookingId = rs.getInt(1);
                }
                if (bookingId == -1) throw new BookingException("The queue is empty.");

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE bookings SET status='IN_PROGRESS', bay_id=? WHERE id=?")) {
                    ps.setInt(1, bayId);
                    ps.setInt(2, bookingId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("UPDATE bays SET status='BUSY' WHERE id=?")) {
                    ps.setInt(1, bayId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | BookingException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Marks an in-progress booking as completed and frees its bay. */
    public void complete(int bookingId) throws SQLException, BookingException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int bayId = -1;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT bay_id FROM bookings WHERE id=? AND status='IN_PROGRESS' FOR UPDATE")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) bayId = rs.getInt(1);
                    }
                }
                if (bayId <= 0) throw new BookingException("Only bookings that are IN_PROGRESS can be completed.");

                try (PreparedStatement ps = con.prepareStatement("UPDATE bookings SET status='COMPLETED' WHERE id=?")) {
                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("UPDATE bays SET status='FREE' WHERE id=?")) {
                    ps.setInt(1, bayId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | BookingException e) {
                con.rollback();
                throw e;
            }
        }
    }

/** Deletes ALL bookings and frees every bay. */

    public double getTodayRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total),0) FROM bookings WHERE status='COMPLETED' AND DATE(created_at)=CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    public void deleteBooking(int id) throws SQLException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteBooking'");
    }
    /** Deletes ALL bookings and frees every bay. */
/** Deletes ALL bookings, frees every bay, and resets the Booking ID counter to 1. */
public void clearAllBookings1() throws SQLException {
    try (Connection con = DBConnection.getConnection()) {
        con.setAutoCommit(false);
        try (Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM bookings");
            st.executeUpdate("UPDATE bays SET status='FREE'");
            
            // This line resets the auto-increment primary key back to 1
            st.executeUpdate("ALTER TABLE bookings AUTO_INCREMENT = 1;");
            
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    }
}
}
