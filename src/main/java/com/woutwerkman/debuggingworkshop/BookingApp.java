package com.woutwerkman.debuggingworkshop;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/** A small desktop view of the in-memory booking store. */
public class BookingApp extends JFrame {
    private final BookingStore store = new BookingStore();
    private final DefaultListModel<DatePeriod> listModel = new DefaultListModel<>();
    private final JSpinner startHour = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
    private final JSpinner endHour = new JSpinner(new SpinnerNumberModel(10, 1, 24, 1));
    private final JLabel message = new JLabel("Choose whole hours for a booking.");

    public BookingApp() {
        super("Study room bookings");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel entry = new JPanel(new FlowLayout());
        entry.add(new JLabel("Start:"));
        entry.add(startHour);
        entry.add(new JLabel("End:"));
        entry.add(endHour);
        JButton add = new JButton("Add booking");
        add.addActionListener(event -> addBooking());
        entry.add(add);
        add(entry, BorderLayout.NORTH);

        JList<DatePeriod> bookingList = new JList<>(listModel);
        add(new JScrollPane(bookingList), BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);

        setSize(520, 360);
        setLocationRelativeTo(null);
    }

    private void addBooking() {
        int start = (Integer) startHour.getValue();
        int end = (Integer) endHour.getValue();
        if (store.addBooking(start, end)) {
            message.setText("Booking added.");
            refreshBookings();
        } else {
            message.setText("Booking rejected: check the hours and overlaps.");
        }
    }

    private void refreshBookings() {
        listModel.clear();
        for (DatePeriod booking : store.getBookings()) {
            listModel.addElement(booking);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingApp().setVisible(true));
    }
}
