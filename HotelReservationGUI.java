package hotel;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class HotelReservationGUI extends JFrame {
    private final HotelManager manager;
    private final CardLayout cardLayout;
    private final JPanel mainContentPanel;

    // Modern Hospitality Theme (Deep Charcoal, Warm Gold, Crisp Slate & Emerald)
    private static final Color HEADER_DARK = new Color(17, 24, 39);       // #111827 Rich Obsidian
    private static final Color NAV_BTN_BG = new Color(31, 41, 55);        // #1F2937 Slate Gray
    private static final Color NAV_BTN_ACTIVE = new Color(217, 119, 6);   // #D97706 Warm Amber/Gold
    private static final Color ACCENT_PRIMARY = new Color(5, 150, 105);   // #059669 Emerald Green
    private static final Color ACCENT_SECONDARY = new Color(37, 99, 235); // #2563EB Royal Blue
    private static final Color BG_CANVAS = new Color(243, 244, 246);      // #F3F4F6 Soft Cool Gray
    private static final Color CARD_SURFACE = Color.WHITE;
    private static final Color BORDER_SUBTLE = new Color(209, 213, 219);  // #D1D5DB
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);      // #111827
    private static final Color TEXT_SECONDARY = new Color(75, 85, 99);    // #4B5563
    private static final Color DANGER_CRIMSON = new Color(220, 38, 38);   // #DC2626
    private static final Color TABLE_ALT_ROW = new Color(249, 250, 251);  // #F9FAFB
    private static final Color TABLE_SELECT = new Color(209, 250, 229);   // #D1FAE5 Soft Mint

    // Navigation Buttons
    private JButton btnNavBook;
    private JButton btnNavManage;
    private JButton btnNavOverview;

    // Search & Book Components
    private JComboBox<String> categoryFilterCombo;
    private JCheckBox onlyAvailableCheck;
    private DefaultTableModel roomsTableModel;
    private JTable roomsTable;
    private JTextField selectedRoomField;
    private JTextField guestNameField;
    private JTextField guestContactField;
    private JSpinner nightsSpinner;
    private JComboBox<String> paymentMethodCombo;
    private JLabel estimatedTotalLabel;

    // Manage Reservations Components
    private DefaultTableModel bookingsTableModel;
    private JTable bookingsTable;

    // Overview Components
    private JLabel totalRoomsStatLabel;
    private JLabel availableRoomsStatLabel;
    private JLabel bookedRoomsStatLabel;
    private JLabel revenueStatLabel;

    public HotelReservationGUI() {
        manager = new HotelManager();

        setTitle("Grand Horizon Hotel — Reservation Management System");
        setSize(1040, 690);
        setMinimumSize(new Dimension(920, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        add(createHeaderBar(), BorderLayout.NORTH);

        // CardLayout Container
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(BG_CANVAS);

        mainContentPanel.add(createSearchAndBookPanel(), "BOOK");
        mainContentPanel.add(createManageBookingsPanel(), "MANAGE");
        mainContentPanel.add(createOverviewPanel(), "OVERVIEW");

        add(mainContentPanel, BorderLayout.CENTER);

        // Load Initial Data
        refreshRoomsTable();
        refreshBookingsTable();
        refreshOverviewStats();
        highlightActiveNav(btnNavBook);
    }

    private JPanel createHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_DARK);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 3, 0, NAV_BTN_ACTIVE),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel title = new JLabel("GRAND HORIZON HOTEL  |  Reservation Portal");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(title, BorderLayout.WEST);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navButtons.setOpaque(false);

        btnNavBook = createNavButton("Search & Book Rooms");
        btnNavManage = createNavButton("Manage Reservations");
        btnNavOverview = createNavButton("Hotel Overview");

        btnNavBook.addActionListener(e -> {
            refreshRoomsTable();
            highlightActiveNav(btnNavBook);
            cardLayout.show(mainContentPanel, "BOOK");
        });
        btnNavManage.addActionListener(e -> {
            refreshBookingsTable();
            highlightActiveNav(btnNavManage);
            cardLayout.show(mainContentPanel, "MANAGE");
        });
        btnNavOverview.addActionListener(e -> {
            refreshOverviewStats();
            highlightActiveNav(btnNavOverview);
            cardLayout.show(mainContentPanel, "OVERVIEW");
        });

        navButtons.add(btnNavBook);
        navButtons.add(btnNavManage);
        navButtons.add(btnNavOverview);
        header.add(navButtons, BorderLayout.EAST);

        return header;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        styleFlatButton(btn, NAV_BTN_BG, Color.WHITE, 13);
        return btn;
    }

    private void highlightActiveNav(JButton activeBtn) {
        JButton[] all = {btnNavBook, btnNavManage, btnNavOverview};
        for (JButton b : all) {
            if (b == activeBtn) {
                b.setBackground(NAV_BTN_ACTIVE);
            } else {
                b.setBackground(NAV_BTN_BG);
            }
        }
    }

    private void styleFlatButton(JButton btn, Color bg, Color fg, int fontSize) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ==================== VIEW 1: SEARCH & BOOK ====================
    private JPanel createSearchAndBookPanel() {
        JPanel container = new JPanel(new BorderLayout(16, 16));
        container.setBackground(BG_CANVAS);
        container.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Filter Bar
        JPanel filterCard = createCardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 6));

        JLabel filterLbl = new JLabel("Room Category:");
        filterLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        filterLbl.setForeground(TEXT_PRIMARY);

        categoryFilterCombo = new JComboBox<>(new String[]{"All", "Standard", "Deluxe", "Suite"});
        categoryFilterCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        categoryFilterCombo.addActionListener(e -> refreshRoomsTable());

        onlyAvailableCheck = new JCheckBox("Show Available Rooms Only", true);
        onlyAvailableCheck.setOpaque(false);
        onlyAvailableCheck.setFont(new Font("SansSerif", Font.BOLD, 13));
        onlyAvailableCheck.setForeground(TEXT_SECONDARY);
        onlyAvailableCheck.addActionListener(e -> refreshRoomsTable());

        filterCard.add(filterLbl);
        filterCard.add(categoryFilterCombo);
        filterCard.add(onlyAvailableCheck);
        container.add(filterCard, BorderLayout.NORTH);

        // Split Center: Left = Room Table, Right = Booking Form
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(560);
        splitPane.setDividerSize(10);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        // Left Table Panel
        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = new JLabel("Room Inventory (Click a row to select)");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        tableTitle.setForeground(TEXT_PRIMARY);
        tableCard.add(tableTitle, BorderLayout.NORTH);

        roomsTableModel = new DefaultTableModel(
                new String[]{"Room #", "Category", "Price / Night (₹)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomsTable = new JTable(roomsTableModel);
        styleTable(roomsTable, true);
        roomsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRoomRowSelected();
            }
        });

        JScrollPane roomScroll = new JScrollPane(roomsTable);
        roomScroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        tableCard.add(roomScroll, BorderLayout.CENTER);
        splitPane.setLeftComponent(tableCard);

        // Right Booking Form Panel
        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel formTitle = new JLabel("Reservation & Payment Checkout");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        formTitle.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formCard.add(formTitle, gbc);

        gbc.gridwidth = 1;
        selectedRoomField = createStyledTextField(false);
        selectedRoomField.setBackground(new Color(243, 244, 246));
        selectedRoomField.setFont(new Font("SansSerif", Font.BOLD, 13));

        guestNameField = createStyledTextField(true);
        guestContactField = createStyledTextField(true);
        nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
        nightsSpinner.setFont(new Font("SansSerif", Font.PLAIN, 13));
        nightsSpinner.addChangeListener(e -> updateEstimatedTotal());

        paymentMethodCombo = new JComboBox<>(new String[]{
                "Credit / Debit Card", "UPI / QR Instant Pay", "Net Banking", "Pay at Front Desk"
        });
        paymentMethodCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        estimatedTotalLabel = new JLabel("₹ 0.00");
        estimatedTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        estimatedTotalLabel.setForeground(ACCENT_PRIMARY);

        addFormRow(formCard, gbc, 1, "Selected Room #:", selectedRoomField);
        addFormRow(formCard, gbc, 2, "Guest Full Name:", guestNameField);
        addFormRow(formCard, gbc, 3, "Phone / Email:", guestContactField);
        addFormRow(formCard, gbc, 4, "Number of Nights:", nightsSpinner);
        addFormRow(formCard, gbc, 5, "Payment Method:", paymentMethodCombo);
        addFormRow(formCard, gbc, 6, "Total Payable:", estimatedTotalLabel);

        JButton confirmBtn = new JButton("Simulate Payment & Confirm Booking");
        styleFlatButton(confirmBtn, ACCENT_PRIMARY, Color.WHITE, 14);
        confirmBtn.setBorder(new EmptyBorder(12, 16, 12, 16));
        confirmBtn.addActionListener(e -> handleBookingSubmission());

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 4, 8);
        formCard.add(confirmBtn, gbc);

        splitPane.setRightComponent(formCard);
        container.add(splitPane, BorderLayout.CENTER);

        return container;
    }

    // ==================== VIEW 2: MANAGE BOOKINGS ====================
    private JPanel createManageBookingsPanel() {
        JPanel container = new JPanel(new BorderLayout(16, 16));
        container.setBackground(BG_CANVAS);
        container.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel heading = new JLabel("Active & Confirmed Reservations");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setForeground(TEXT_PRIMARY);
        topRow.add(heading, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);

        JButton viewReceiptBtn = new JButton("View Booking Receipt");
        styleFlatButton(viewReceiptBtn, ACCENT_SECONDARY, Color.WHITE, 13);
        viewReceiptBtn.addActionListener(e -> handleViewReceipt());

        JButton cancelBookingBtn = new JButton("Cancel Selected Reservation");
        styleFlatButton(cancelBookingBtn, DANGER_CRIMSON, Color.WHITE, 13);
        cancelBookingBtn.addActionListener(e -> handleCancelReservation());

        actionBtns.add(viewReceiptBtn);
        actionBtns.add(cancelBookingBtn);
        topRow.add(actionBtns, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);

        bookingsTableModel = new DefaultTableModel(
                new String[]{"Booking ID", "Guest Name", "Contact", "Room #", "Category", "Nights", "Total (₹)", "Payment", "Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(bookingsTableModel);
        styleTable(bookingsTable, false);

        JScrollPane bookingScroll = new JScrollPane(bookingsTable);
        bookingScroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        card.add(bookingScroll, BorderLayout.CENTER);
        container.add(card, BorderLayout.CENTER);

        return container;
    }

    // ==================== VIEW 3: OVERVIEW ====================
    private JPanel createOverviewPanel() {
        JPanel container = new JPanel(new BorderLayout(16, 16));
        container.setBackground(BG_CANVAS);
        container.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);

        totalRoomsStatLabel = new JLabel("0");
        availableRoomsStatLabel = new JLabel("0");
        bookedRoomsStatLabel = new JLabel("0");
        revenueStatLabel = new JLabel("₹ 0.00");

        grid.add(createStatCard("Total Hotel Rooms", totalRoomsStatLabel, HEADER_DARK));
        grid.add(createStatCard("Available Rooms Ready", availableRoomsStatLabel, ACCENT_PRIMARY));
        grid.add(createStatCard("Currently Occupied Rooms", bookedRoomsStatLabel, NAV_BTN_ACTIVE));
        grid.add(createStatCard("Total Confirmed Revenue", revenueStatLabel, ACCENT_SECONDARY));

        container.add(grid, BorderLayout.NORTH);

        JPanel infoCard = createCardPanel();
        infoCard.setLayout(new BorderLayout());
        JTextArea notes = new JTextArea(
                "Room Tier Guide:\n" +
                "• Standard Rooms (101–104): Cozy single/double rooms with Wi-Fi, workspace, and breakfast option.\n" +
                "• Deluxe Rooms (201–203): Spacious corner rooms with city view, king bed, and complimentary mini-bar.\n" +
                "• Executive Suites (301–302): Luxury living area, panoramic balcony, lounge access, and priority service.\n\n" +
                "All bookings and room availability updates are automatically saved to 'data/rooms.csv' and 'data/bookings.csv'."
        );
        notes.setEditable(false);
        notes.setOpaque(false);
        notes.setFont(new Font("SansSerif", Font.PLAIN, 14));
        notes.setForeground(TEXT_PRIMARY);
        infoCard.add(notes, BorderLayout.CENTER);

        container.add(infoCard, BorderLayout.CENTER);
        return container;
    }

    private JPanel createStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 6, 0, 0, accent),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel title = new JLabel(label);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        valueLabel.setForeground(accent);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ==================== EVENT HANDLERS & HELPERS ====================
    private void onRoomRowSelected() {
        int row = roomsTable.getSelectedRow();
        if (row < 0) return;
        String roomNum = roomsTableModel.getValueAt(row, 0).toString();
        String status = roomsTableModel.getValueAt(row, 3).toString();
        if (!status.equalsIgnoreCase("Available")) {
            selectedRoomField.setText("");
            estimatedTotalLabel.setText("Room Occupied");
            estimatedTotalLabel.setForeground(DANGER_CRIMSON);
            return;
        }
        estimatedTotalLabel.setForeground(ACCENT_PRIMARY);
        selectedRoomField.setText(roomNum);
        updateEstimatedTotal();
    }

    private void updateEstimatedTotal() {
        String roomNum = selectedRoomField.getText().trim();
        if (roomNum.isEmpty()) {
            estimatedTotalLabel.setText("₹ 0.00");
            return;
        }
        Room room = manager.findRoomByNumber(roomNum);
        if (room != null) {
            int nights = (Integer) nightsSpinner.getValue();
            double total = room.getPricePerNight() * nights;
            estimatedTotalLabel.setText(String.format("₹ %.2f", total));
        }
    }

    private void handleBookingSubmission() {
        String roomNum = selectedRoomField.getText().trim();
        String guestName = guestNameField.getText().trim();
        String guestContact = guestContactField.getText().trim();
        int nights = (Integer) nightsSpinner.getValue();
        String paymentMethod = (String) paymentMethodCombo.getSelectedItem();

        if (roomNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an available room from the table first.",
                    "No Room Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (guestName.isEmpty() || guestContact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Guest Name and Contact details.",
                    "Missing Guest Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Room room = manager.findRoomByNumber(roomNum);
        double amount = room.getPricePerNight() * nights;

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Process simulated payment of ₹ %.2f via %s for Room %s (%s)?",
                        amount, paymentMethod, roomNum, room.getCategory()),
                "Payment Simulation Gateway",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        Reservation booking = manager.bookRoom(guestName, guestContact, roomNum, nights, paymentMethod);
        if (booking != null) {
            showReceiptDialog(booking);
            guestNameField.setText("");
            guestContactField.setText("");
            selectedRoomField.setText("");
            nightsSpinner.setValue(1);
            estimatedTotalLabel.setText("₹ 0.00");
            refreshRoomsTable();
            refreshBookingsTable();
            refreshOverviewStats();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to complete reservation. Room may no longer be available.",
                    "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleViewReceipt() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a reservation row first to view its receipt.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String bookingId = bookingsTableModel.getValueAt(row, 0).toString();
        for (Reservation res : manager.getAllReservations()) {
            if (res.getBookingId().equals(bookingId)) {
                showReceiptDialog(res);
                return;
            }
        }
    }

    private void handleCancelReservation() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a reservation row first to cancel.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String bookingId = bookingsTableModel.getValueAt(row, 0).toString();
        String guestName = bookingsTableModel.getValueAt(row, 1).toString();
        String roomNum = bookingsTableModel.getValueAt(row, 3).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + bookingId + " for " + guestName + " (Room " + roomNum + ")?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (manager.cancelReservation(bookingId)) {
                JOptionPane.showMessageDialog(this,
                        "Reservation cancelled. Room " + roomNum + " is now Available again.");
                refreshBookingsTable();
                refreshRoomsTable();
                refreshOverviewStats();
            }
        }
    }

    private void showReceiptDialog(Reservation r) {
        String receipt = String.format(
                "=========================================\n" +
                "       GRAND HORIZON HOTEL RECEIPT       \n" +
                "=========================================\n" +
                "Booking ID     : %s\n" +
                "Booking Date   : %s\n" +
                "Guest Name     : %s\n" +
                "Contact        : %s\n" +
                "-----------------------------------------\n" +
                "Room Number    : %s (%s)\n" +
                "Duration       : %d Night(s)\n" +
                "Payment Method : %s\n" +
                "Payment Status : %s\n" +
                "-----------------------------------------\n" +
                "TOTAL PAID     : ₹ %.2f\n" +
                "=========================================",
                r.getBookingId(), r.getBookingDate(), r.getGuestName(), r.getGuestContact(),
                r.getRoomNumber(), r.getCategory(), r.getNights(),
                r.getPaymentMethod(), r.getPaymentStatus(), r.getTotalAmount()
        );

        JTextArea area = new JTextArea(receipt);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Booking Confirmation — " + r.getBookingId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshRoomsTable() {
        roomsTableModel.setRowCount(0);
        String category = (String) categoryFilterCombo.getSelectedItem();
        boolean onlyAvail = onlyAvailableCheck.isSelected();
        List<Room> filtered = manager.searchRooms(category, onlyAvail);
        for (Room r : filtered) {
            roomsTableModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getCategory(),
                    String.format("%.2f", r.getPricePerNight()),
                    r.isAvailable() ? "Available" : "Booked"
            });
        }
    }

    private void refreshBookingsTable() {
        bookingsTableModel.setRowCount(0);
        for (Reservation res : manager.getAllReservations()) {
            bookingsTableModel.addRow(new Object[]{
                    res.getBookingId(),
                    res.getGuestName(),
                    res.getGuestContact(),
                    res.getRoomNumber(),
                    res.getCategory(),
                    res.getNights(),
                    String.format("%.2f", res.getTotalAmount()),
                    res.getPaymentMethod(),
                    res.getBookingDate()
            });
        }
    }

    private void refreshOverviewStats() {
        int total = manager.getTotalRoomsCount();
        int avail = manager.getAvailableRoomsCount();
        int booked = total - avail;
        double rev = manager.getTotalRevenue();

        totalRoomsStatLabel.setText(String.valueOf(total));
        availableRoomsStatLabel.setText(String.valueOf(avail));
        bookedRoomsStatLabel.setText(String.valueOf(booked));
        revenueStatLabel.setText(String.format("₹ %.2f", rev));
    }

    private JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(CARD_SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        return p;
    }

    private JTextField createStyledTextField(boolean editable) {
        JTextField tf = new JTextField();
        tf.setEditable(editable);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return tf;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_PRIMARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private void styleTable(JTable table, boolean hasStatusColumn) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(TABLE_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(229, 231, 235));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBackground(HEADER_DARK);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(TEXT_PRIMARY);
                }
                if (hasStatusColumn && col == 3 && val != null) {
                    String status = val.toString();
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (!isSelected) {
                        setForeground(status.equalsIgnoreCase("Available") ? ACCENT_PRIMARY : DANGER_CRIMSON);
                    }
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    public static void main(String[] args) {
        // Cross-platform LookAndFeel ensures custom button & header colors render accurately
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new HotelReservationGUI().setVisible(true);
        });
    }
}