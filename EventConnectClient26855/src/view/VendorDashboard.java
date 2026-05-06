package view;

import model.Booking;
import model.User;
import model.Vendor;
import rmi.RMIClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VendorDashboard extends JFrame {

    private final User currentUser;
    private JTable bookingTable;
    private DefaultTableModel bookingModel;
    private Vendor myVendor;

    public VendorDashboard(User user) {
        this.currentUser = user;
        setTitle("EventConnect - Vendor Dashboard | " + user.getName());
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadMyVendorProfile();
        initUI();
    }

    private void loadMyVendorProfile() {
        try {
            myVendor = RMIClient.getService().getVendorByUserId(currentUser.getId());
        } catch (Exception ignored) {
            myVendor = null;
        }
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 100, 80));
        header.setPreferredSize(new Dimension(950, 60));
        JLabel title = new JLabel("  Vendor Dashboard - Welcome, " + currentUser.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(200, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Profile", buildProfilePanel());
        tabs.addTab("Booking Requests", buildBookingPanel());
        tabs.addTab("Assigned Events", buildAssignedEventsPanel());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ── Vendor Profile Panel ──────────────────────────────────────────────────
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JTextField businessNameField = new JTextField(20);
        JTextField serviceTypeField = new JTextField(20);
        JTextField priceField = new JTextField(20);
        JTextField locationField = new JTextField(20);
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);

        // Pre-fill if vendor exists
        if (myVendor != null) {
            businessNameField.setText(myVendor.getBusinessName());
            serviceTypeField.setText(myVendor.getServiceType());
            priceField.setText(String.valueOf(myVendor.getPrice()));
            locationField.setText(myVendor.getLocation());
            descArea.setText(myVendor.getDescription());
        }

        String[] labels = {"Business Name:", "Service Type:", "Price (RWF):", "Location:", "Description:"};
        Component[] fields = {businessNameField, serviceTypeField, priceField, locationField, new JScrollPane(descArea)};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1;
            panel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        JButton saveBtn = new JButton(myVendor == null ? "Create Profile" : "Update Profile");
        saveBtn.setBackground(new Color(0, 100, 80));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setPreferredSize(new Dimension(200, 38));

        gbc.gridx = 0; gbc.gridy = fields.length; gbc.gridwidth = 2;
        panel.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            String bName = businessNameField.getText().trim();
            String sType = serviceTypeField.getText().trim();
            String priceStr = priceField.getText().trim();
            String loc = locationField.getText().trim();
            String desc = descArea.getText().trim();

            if (bName.isEmpty() || sType.isEmpty() || priceStr.isEmpty() || loc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Business name, service type, price and location are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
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

            try {
                if (myVendor == null) {
                    myVendor = RMIClient.getService().createVendor(bName, sType, price, loc, desc, currentUser.getId());
                    JOptionPane.showMessageDialog(this, "Vendor profile created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    saveBtn.setText("Update Profile");
                } else {
                    myVendor = RMIClient.getService().updateVendor(myVendor.getId(), bName, sType, price, loc, desc);
                    JOptionPane.showMessageDialog(this, "Vendor profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    // ── Booking Requests Panel ────────────────────────────────────────────────
    private JPanel buildBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Booking ID", "Event Title", "Event Date", "Price Offered", "Message", "Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = new JTable(bookingModel);
        bookingTable.setRowHeight(28);
        bookingTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookingTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookingTable.getTableHeader().setBackground(new Color(0, 100, 80));
        bookingTable.getTableHeader().setForeground(Color.WHITE);

        JButton refreshBtn = new JButton("Refresh");
        JButton acceptBtn = new JButton("Accept");
        JButton rejectBtn = new JButton("Reject");

        refreshBtn.setBackground(new Color(30, 60, 120));
        refreshBtn.setForeground(Color.WHITE);
        acceptBtn.setBackground(new Color(0, 128, 0));
        acceptBtn.setForeground(Color.WHITE);
        rejectBtn.setBackground(new Color(200, 50, 50));
        rejectBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> refreshBookings());

        acceptBtn.addActionListener(e -> {
            int row = bookingTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking to accept.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            Long bookingId = (Long) bookingModel.getValueAt(row, 0);
            String currentStatus = (String) bookingModel.getValueAt(row, 5).toString();
            if (!currentStatus.equals("PENDING")) {
                JOptionPane.showMessageDialog(this, "Only PENDING bookings can be accepted.", "Invalid Action", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                RMIClient.getService().updateBookingStatus(bookingId, "ACCEPTED");
                JOptionPane.showMessageDialog(this, "Booking accepted successfully!", "Accepted", JOptionPane.INFORMATION_MESSAGE);
                refreshBookings();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        rejectBtn.addActionListener(e -> {
            int row = bookingTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking to reject.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            Long bookingId = (Long) bookingModel.getValueAt(row, 0);
            try {
                RMIClient.getService().updateBookingStatus(bookingId, "REJECTED");
                JOptionPane.showMessageDialog(this, "Booking rejected.", "Rejected", JOptionPane.INFORMATION_MESSAGE);
                refreshBookings();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(refreshBtn);
        btnPanel.add(acceptBtn);
        btnPanel.add(rejectBtn);

        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        refreshBookings();
        return panel;
    }

    // ── Assigned Events Panel ─────────────────────────────────────────────────
    private JPanel buildAssignedEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Event ID", "Event Title", "Type", "Date", "Location", "Budget (RWF)"};
        DefaultTableModel assignedModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable assignedTable = new JTable(assignedModel);
        assignedTable.setRowHeight(28);
        assignedTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        assignedTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        assignedTable.getTableHeader().setBackground(new Color(0, 100, 80));
        assignedTable.getTableHeader().setForeground(Color.WHITE);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(30, 60, 120));
        refreshBtn.setForeground(Color.WHITE);

        refreshBtn.addActionListener(e -> {
            assignedModel.setRowCount(0);
            loadAssignedEvents(assignedModel);
        });

        panel.add(new JScrollPane(assignedTable), BorderLayout.CENTER);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadAssignedEvents(assignedModel);
        return panel;
    }

    private void loadAssignedEvents(DefaultTableModel model) {
        if (myVendor == null) return;
        try {
            List<Booking> bookings = RMIClient.getService().getBookingsByVendor(myVendor.getId());
            for (Booking b : bookings) {
                if (b.getStatus() == Booking.BookingStatus.ACCEPTED && b.getEvent() != null) {
                    model.addRow(new Object[]{
                        b.getEvent().getId(), b.getEvent().getTitle(),
                        b.getEvent().getEventType(), b.getEvent().getDate(),
                        b.getEvent().getLocation(),
                        String.format("%.0f", b.getEvent().getBudget())
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load events: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshBookings() {
        if (bookingModel == null || myVendor == null) return;
        bookingModel.setRowCount(0);
        try {
            List<Booking> bookings = RMIClient.getService().getBookingsByVendor(myVendor.getId());
            for (Booking b : bookings) {
                bookingModel.addRow(new Object[]{
                    b.getId(),
                    b.getEvent() != null ? b.getEvent().getTitle() : "N/A",
                    b.getEvent() != null ? b.getEvent().getDate() : "N/A",
                    String.format("%.0f", b.getPriceOffered()),
                    b.getMessage(), b.getStatus()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load bookings: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
