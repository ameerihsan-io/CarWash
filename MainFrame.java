import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Swing GUI with three tabs: New Booking, Queue & Bays, Reports. */
public class MainFrame extends JFrame {

    private final BookingDAO dao = new BookingDAO();

    private JTextField nameField, phoneField, plateField;
    private JComboBox<String> typeBox;
    private JComboBox<Service> serviceBox;
    private JLabel priceLabel, revenueLabel;
    private DefaultTableModel queueModel, bayModel, reportModel;
    private JTable queueTable;
    private JTable reportTable;

    private static final String[] BOOKING_COLS =
        {"ID", "Customer", "Vehicle", "Service", "Bay", "Status", "Total (Rs)", "Created"};

    public MainFrame() {
        super("Car Wash & Detailing Bay Scheduler");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("New Booking", buildBookingPanel());
        tabs.addTab("Queue & Bays", buildQueuePanel());
        tabs.addTab("Reports", buildReportPanel());
        tabs.addChangeListener(e -> refreshAll());
        add(tabs);

        loadServices();
        refreshAll();
    }

    // ---------- Tab 1: New Booking ----------
    private JPanel buildBookingPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(20);
        phoneField = new JTextField(20);
        plateField = new JTextField(20);
        typeBox = new JComboBox<>(new String[]{"Hatchback", "Sedan", "SUV"});
        serviceBox = new JComboBox<>();
        priceLabel = new JLabel("Rs. 0.00");
        priceLabel.setFont(priceLabel.getFont().deriveFont(Font.BOLD, 18f));

        addRow(form, g, 0, "Customer Name:", nameField);
        addRow(form, g, 1, "Phone (10 digits):", phoneField);
        addRow(form, g, 2, "Vehicle Number:", plateField);
        addRow(form, g, 3, "Vehicle Type:", typeBox);
        addRow(form, g, 4, "Service Package:", serviceBox);
        addRow(form, g, 5, "Estimated Bill:", priceLabel);

        JButton bookBtn = new JButton("Book & Generate Bill");
        JButton clearBtn = new JButton("Clear");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btns.add(bookBtn);
        btns.add(clearBtn);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        form.add(btns, g);

        // Event handling
        typeBox.addActionListener(e -> updatePrice());
        serviceBox.addActionListener(e -> updatePrice());
        bookBtn.addActionListener(e -> onBook());
        clearBtn.addActionListener(e -> clearForm());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridwidth = 1;
        g.gridy = row;
        g.gridx = 0; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(field, g);
    }

    private void loadServices() {
        try {
            for (Service s : dao.getServices()) serviceBox.addItem(s);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void updatePrice() {
        Service s = (Service) serviceBox.getSelectedItem();
        if (s != null) {
            priceLabel.setText(String.format("Rs. %.2f", s.getAmount((String) typeBox.getSelectedItem())));
        }
    }

    private void onBook() {
        try {
            Customer c = new Customer(nameField.getText(), phoneField.getText());
            Vehicle v = new Vehicle(plateField.getText(), (String) typeBox.getSelectedItem());
            Service s = (Service) serviceBox.getSelectedItem();
            if (s == null) throw new BookingException("Please select a service.");

            int id = dao.createBooking(c, v, s);
            JTextArea bill = new JTextArea(Bill.generate(id, c, v, s));
            bill.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            bill.setEditable(false);
            JOptionPane.showMessageDialog(this, bill, "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (BookingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        plateField.setText("");
        typeBox.setSelectedIndex(0);
        if (serviceBox.getItemCount() > 0) serviceBox.setSelectedIndex(0);
        updatePrice();
    }

    // ---------- Tab 2: Queue & Bays ----------
    private JPanel buildQueuePanel() {
        queueModel = new DefaultTableModel(BOOKING_COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        queueTable = new JTable(queueModel);
        queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        bayModel = new DefaultTableModel(new String[]{"Bay", "Status", "Current Vehicle"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable bayTable = new JTable(bayModel);

        JButton startBtn = new JButton("Start Next in Queue");
        JButton doneBtn = new JButton("Mark Selected Completed");
        JButton refreshBtn = new JButton("Refresh");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btns.add(startBtn);
        btns.add(doneBtn);
        btns.add(refreshBtn);

        startBtn.addActionListener(e -> {
            try {
                dao.startNext();
                refreshAll();
            } catch (BookingException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Start", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        doneBtn.addActionListener(e -> {
            int row = queueTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a booking first.");
                return;
            }
            try {
                dao.complete((Integer) queueModel.getValueAt(row, 0));
                refreshAll();
            } catch (BookingException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Complete", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                showDbError(ex);
            }
        });

        refreshBtn.addActionListener(e -> refreshAll());

        JScrollPane bayScroll = new JScrollPane(bayTable);
        bayScroll.setBorder(BorderFactory.createTitledBorder("Bay Availability"));
        bayScroll.setPreferredSize(new Dimension(0, 130));
        JScrollPane queueScroll = new JScrollPane(queueTable);
        queueScroll.setBorder(BorderFactory.createTitledBorder("Today's Queue"));

        JPanel p = new JPanel(new BorderLayout());
        p.add(btns, BorderLayout.NORTH);
        p.add(queueScroll, BorderLayout.CENTER);
        p.add(bayScroll, BorderLayout.SOUTH);
        return p;
    }

    // ---------- Tab 3: Reports ----------
    private JPanel buildReportPanel() {
    reportModel = new DefaultTableModel(BOOKING_COLS, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    reportTable = new JTable(reportModel);
    reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    revenueLabel = new JLabel("Today's revenue (completed): Rs. 0.00");
    revenueLabel.setFont(revenueLabel.getFont().deriveFont(Font.BOLD, 15f));

    JButton deleteBtn = new JButton("Delete Selected Entry");
    deleteBtn.addActionListener(e -> onDeleteReport());

    JButton clearBtn = new JButton("Clear All");
    clearBtn.addActionListener(e -> onClearAll());

    JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    btns.add(deleteBtn);
    btns.add(clearBtn);

    JPanel top = new JPanel(new BorderLayout());
    top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    top.add(revenueLabel, BorderLayout.WEST);
    top.add(btns, BorderLayout.EAST);

    JPanel p = new JPanel(new BorderLayout());
    p.add(top, BorderLayout.NORTH);
    p.add(new JScrollPane(reportTable), BorderLayout.CENTER);
    return p;
}
private void onDeleteReport() {
        int row = reportTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an entry to delete first.");
            return;
        }
        int id = (Integer) reportModel.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete booking #" + id + "? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        try {
            dao.deleteBooking(id);
            refreshAll();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }
    private void onClearAll() {
    if (reportModel.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "There are no entries to clear.");
        return;
    }
    int choice = JOptionPane.showConfirmDialog(this,
            "Delete ALL " + reportModel.getRowCount() + " bookings and free all bays?\nThis cannot be undone.",
            "Confirm Clear All", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (choice != JOptionPane.YES_OPTION) return;

    try {
        dao.clearAllBookings1();
        refreshAll();
    } catch (SQLException ex) {
        showDbError(ex);
    }
}

    // ---------- Refresh ----------
    private void refreshAll() {
        if (queueModel == null || reportModel == null) return;
        try {
            queueModel.setRowCount(0);
            for (Booking b : dao.getActiveBookings()) queueModel.addRow(b.toRow());

            bayModel.setRowCount(0);
            for (Bay b : dao.getBays())
                bayModel.addRow(new Object[]{b.getName(), b.getStatus(), b.getCurrentVehicle()});

            reportModel.setRowCount(0);
            List<Booking> all = dao.getAllBookings();
            for (Booking b : all) reportModel.addRow(b.toRow());

            revenueLabel.setText(String.format("Today's revenue (completed): Rs. %.2f", dao.getTodayRevenue()));
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
