package view;

import model.Booking;
import model.Event;
import model.User;
import model.Vendor;
import rmi.RMIClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PlannerDashboard extends JFrame {

    private final User currentUser;
    private JTable vendorTable, eventTable, bookingTable;
    private DefaultTableModel vendorModel, eventModel, bookingModel;

    public PlannerDashboard(User user) {
        this.currentUser = user;
        setTitle("EventConnect - Planner Dashboard | " + user.getName());
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 60, 120));
        header.setPreferredSize(new Dimension(950, 60));
        JLabel title = new JLabel("  Event Planner Dashboard - Welcome, " + currentUser.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(200, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Create Event", buildCreateEventPanel());
        tabs.addTab("Browse Vendors", buildVendorPanel());
        tabs.addTab("My Events", buildMyEventsPanel());
        tabs.addTab("My Bookings", buildMyBookingsPanel());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ── Create Event Panel ────────────────────────────────────────────────────
    private JPanel buildCreateEventPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JTextField titleField = new JTextField(20);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"WEDDING", "CONFERENCE", "BIRTHDAY", "CORPORATE", "CONCERT", "OTHER"});
        JTextField dateField = new JTextField("yyyy-MM-dd", 20);
        JTextField budgetField = new JTextField(20);
        JTextField locationField = new JTextField(20);
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);

        String[][] rows = {
            {"Event Title:", null}, {"Event Type:", null}, {"Date (yyyy-MM-dd):", null},
            {"Budget (RWF):", null}, {"Location:", null}, {"Description:", null}
        };
        Component[] fields = {titleField, typeCombo, dateField, budgetField, locationField, new JScrollPane(descArea)};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1;
            panel.add(new JLabel(rows[i][0]), gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        JButton createBtn = new JButton("Create Event");
        createBtn.setBackground(new Color(30, 60, 120));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.setPreferredSize(new Dimension(200, 38));

        gbc.gridx = 0; gbc.gridy = fields.length; gbc.gridwidth = 2;
        panel.add(createBtn, gbc);

        createBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            String date = dateField.getText().trim();
            String budgetStr = budgetField.getText().trim();
            String location = locationField.getText().trim();
            String desc = descArea.getText().trim();

            if (title.isEmpty() || date.isEmpty() || budgetStr.isEmpty() || location.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title, date, budget and location are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double budget;
            try {
                budget = Double.parseDouble(budgetStr);
                if (budget <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Budget must be a positive number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Event event = RMIClient.getService().createEvent(title, type, date, budget, location, desc, currentUser.getId());
                JOptionPane.showMessageDialog(this, "Event '" + event.getTitle() + "' created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                titleField.setText(""); dateField.setText("yyyy-MM-dd");
                budgetField.setText(""); locationField.setText(""); descArea.setText("");
                refreshMyEvents();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    // ── Browse Vendors Panel ──────────────────────────────────────────────────
    private JPanel buildVendorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Business Name", "Service Type", "Price (RWF)", "Location", "Description"};
        vendorModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        vendorTable = new JTable(vendorModel);
        vendorTable.setRowHeight(28);
        vendorTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        vendorTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        vendorTable.getTableHeader().setBackground(new Color(30, 60, 120));
        vendorTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(vendorTable);

        // Booking form
        JPanel bookPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bookPanel.setBorder(BorderFactory.createTitledBorder("Book Selected Vendor"));

        JComboBox<String> eventCombo = new JComboBox<>();
        JTextField priceField = new JTextField(10);
        JTextField msgField = new JTextField(15);
        JButton bookBtn = new JButton("Book Vendor");
        JButton refreshBtn = new JButton("Refresh");

        bookPanel.add(new JLabel("Select Event:"));
        bookPanel.add(eventCombo);
        bookPanel.add(new JLabel("Price Offered:"));
        bookPanel.add(priceField);
        bookPanel.add(new JLabel("Message:"));
        bookPanel.add(msgField);
        bookPanel.add(bookBtn);
        bookPanel.add(refreshBtn);

        bookBtn.setBackground(new Color(0, 128, 96));
        bookBtn.setForeground(Color.WHITE);
        refreshBtn.setBackground(new Color(30, 60, 120));
        refreshBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> {
            loadVendors();
            loadEventCombo(eventCombo);
        });

        bookBtn.addActionListener(e -> {
            int row = vendorTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a vendor from the table.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (eventCombo.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "You have no events. Create an event first.", "No Events", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Long vendorId = (Long) vendorModel.getValueAt(row, 0);
            String priceStr = priceField.getText().trim();
            String msg = msgField.getText().trim();

            if (priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Price offered is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price must be a positive number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String selectedEvent = (String) eventCombo.getSelectedItem();
            if (selectedEvent == null) return;
            Long eventId = Long.parseLong(selectedEvent.split("\\|")[0].trim());

            try {
                Booking booking = RMIClient.getService().createBooking(eventId, vendorId, price, msg);
                JOptionPane.showMessageDialog(this, "Booking sent successfully! Status: " + booking.getStatus(), "Booking Created", JOptionPane.INFORMATION_MESSAGE);
                priceField.setText(""); msgField.setText("");
                refreshMyBookings();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bookPanel, BorderLayout.SOUTH);

        loadVendors();
        loadEventCombo(eventCombo);
        return panel;
    }

    // ── My Events Panel ───────────────────────────────────────────────────────
    private JPanel buildMyEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Title", "Type", "Date", "Budget (RWF)", "Location"};
        eventModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        eventTable = new JTable(eventModel);
        eventTable.setRowHeight(28);
        eventTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        eventTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        eventTable.getTableHeader().setBackground(new Color(30, 60, 120));
        eventTable.getTableHeader().setForeground(Color.WHITE);

        JButton refreshBtn = new JButton("Refresh");
        JButton deleteBtn = new JButton("Delete Selected");
        refreshBtn.setBackground(new Color(30, 60, 120));
        refreshBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(200, 50, 50));
        deleteBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> refreshMyEvents());
        deleteBtn.addActionListener(e -> {
            int row = eventTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an event to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            Long eventId = (Long) eventModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this event?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    RMIClient.getService().deleteEvent(eventId);
                    JOptionPane.showMessageDialog(this, "Event deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    refreshMyEvents();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(refreshBtn);
        btnPanel.add(deleteBtn);

        panel.add(new JScrollPane(eventTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        refreshMyEvents();
        return panel;
    }

    // ── My Bookings Panel ─────────────────────────────────────────────────────
    private JPanel buildMyBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Booking ID", "Event", "Vendor", "Price Offered", "Status", "Date"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = new JTable(bookingModel);
        bookingTable.setRowHeight(28);
        bookingTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookingTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookingTable.getTableHeader().setBackground(new Color(30, 60, 120));
        bookingTable.getTableHeader().setForeground(Color.WHITE);

        JButton refreshBtn = new JButton("Refresh");
        JButton cancelBtn = new JButton("Cancel Booking");
        refreshBtn.setBackground(new Color(30, 60, 120));
        refreshBtn.setForeground(Color.WHITE);
        cancelBtn.setBackground(new Color(200, 100, 0));
        cancelBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> refreshMyBookings());
        cancelBtn.addActionListener(e -> {
            int row = bookingTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking to cancel.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            Long bookingId = (Long) bookingModel.getValueAt(row, 0);
            try {
                RMIClient.getService().updateBookingStatus(bookingId, "CANCELLED");
                JOptionPane.showMessageDialog(this, "Booking cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                refreshMyBookings();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(refreshBtn);
        btnPanel.add(cancelBtn);

        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        refreshMyBookings();
        return panel;
    }

    // ── Data Loaders ──────────────────────────────────────────────────────────
    private void loadVendors() {
        vendorModel.setRowCount(0);
        try {
            List<Vendor> vendors = RMIClient.getService().getAllVendors();
            for (Vendor v : vendors) {
                vendorModel.addRow(new Object[]{
                    v.getId(), v.getBusinessName(), v.getServiceType(),
                    String.format("%.0f", v.getPrice()), v.getLocation(), v.getDescription()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load vendors: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadEventCombo(JComboBox<String> combo) {
        combo.removeAllItems();
        try {
            List<Event> events = RMIClient.getService().getEventsByPlanner(currentUser.getId());
            for (Event ev : events) {
                combo.addItem(ev.getId() + " | " + ev.getTitle());
            }
        } catch (Exception ignored) {}
    }

    private void refreshMyEvents() {
        if (eventModel == null) return;
        eventModel.setRowCount(0);
        try {
            List<Event> events = RMIClient.getService().getEventsByPlanner(currentUser.getId());
            for (Event ev : events) {
                eventModel.addRow(new Object[]{
                    ev.getId(), ev.getTitle(), ev.getEventType(),
                    ev.getDate(), String.format("%.0f", ev.getBudget()), ev.getLocation()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load events: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshMyBookings() {
        if (bookingModel == null) return;
        bookingModel.setRowCount(0);
        try {
            List<Event> events = RMIClient.getService().getEventsByPlanner(currentUser.getId());
            for (Event ev : events) {
                List<Booking> bookings = RMIClient.getService().getBookingsByEvent(ev.getId());
                for (Booking b : bookings) {
                    bookingModel.addRow(new Object[]{
                        b.getId(), ev.getTitle(),
                        b.getVendor() != null ? b.getVendor().getBusinessName() : "N/A",
                        String.format("%.0f", b.getPriceOffered()),
                        b.getStatus(), b.getCreatedAt()
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load bookings: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
