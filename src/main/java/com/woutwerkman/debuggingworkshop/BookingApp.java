package com.woutwerkman.debuggingworkshop;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/** A small desktop view of the in-memory booking store. */
public class BookingApp extends JFrame {
    private final BookingStore store = new BookingStore();
    private final DefaultListModel<DatePeriod> listModel = new DefaultListModel<>();
    private final JList<DatePeriod> bookingList = new JList<>(listModel);
    private final JSpinner startHour = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
    private final JSpinner endHour = new JSpinner(new SpinnerNumberModel(10, 1, 24, 1));
    private final JComboBox<String> timeFilter = new JComboBox<>(new String[] {
            "All bookings", "Morning starts", "Afternoon starts"
    });
    private final JLabel count = new JLabel("Showing 0 of 0 bookings · 0 hours");
    private final JLabel message = new JLabel("Choose whole hours for a booking.");

    public BookingApp() {
        super("Study room bookings");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(new JLabel("STUDY SPACE"));
        header.add(new JLabel("Room bookings"));
        header.add(new JLabel("Plan your day, one hour at a time."));

        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        entry.add(new JLabel("Start"));
        entry.add(startHour);
        entry.add(new JLabel("End"));
        entry.add(endHour);
        JButton add = new JButton("Add booking");
        add.addActionListener(event -> addBooking());
        entry.add(add);
        getRootPane().setDefaultButton(add);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.add(header, BorderLayout.NORTH);
        top.add(entry, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel listHeading = new JPanel(new BorderLayout());
        listHeading.add(new JLabel("Bookings"), BorderLayout.WEST);
        timeFilter.addActionListener(event -> refreshBookings());
        listHeading.add(timeFilter, BorderLayout.EAST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton remove = new JButton("Remove selected");
        remove.addActionListener(event -> removeBooking());
        actions.add(remove);
        JButton clear = new JButton("Clear all");
        clear.addActionListener(event -> clearBookings());
        actions.add(clear);
        JButton examples = new JButton("Add examples");
        examples.addActionListener(event -> addExamples());
        actions.add(examples);

        JPanel listFooter = new JPanel(new BorderLayout(0, 8));
        listFooter.add(count, BorderLayout.NORTH);
        listFooter.add(actions, BorderLayout.SOUTH);

        JPanel bookings = new JPanel(new BorderLayout(0, 8));
        bookings.add(listHeading, BorderLayout.NORTH);
        bookings.add(new JScrollPane(bookingList), BorderLayout.CENTER);
        bookings.add(listFooter, BorderLayout.SOUTH);
        add(bookings, BorderLayout.CENTER);

        getRootPane().setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(message, BorderLayout.SOUTH);

        setSize(720, 560);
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
        List<DatePeriod> allBookings = store.getBookings();
        List<DatePeriod> visibleBookings = allBookings.stream()
                .sorted((first, second) -> Integer.compare(first.getStartHour(), second.getStartHour()))
                .toList();
        if (timeFilter.getSelectedIndex() == 1) {
            visibleBookings = visibleBookings.stream()
                    .filter(booking -> booking.getStartHour() < 12)
                    .toList();
        } else if (timeFilter.getSelectedIndex() == 2) {
            visibleBookings = visibleBookings.stream()
                    .filter(booking -> booking.getStartHour() >= 12)
                    .toList();
        }
        for (DatePeriod booking : visibleBookings) {
            listModel.addElement(booking);
        }
        int hours = visibleBookings.stream()
                .mapToInt(booking -> booking.getEndHour() - booking.getStartHour())
                .sum();
        count.setText("Showing " + visibleBookings.size() + " of " + allBookings.size()
                + " bookings · " + hours + (hours == 1 ? " hour" : " hours"));
    }

    private void removeBooking() {
        DatePeriod selected = bookingList.getSelectedValue();
        if (selected == null) {
            message.setText("Select a booking to remove.");
            return;
        }
        store.removeBooking(selected);
        refreshBookings();
        message.setText("Booking removed.");
    }

    private void addExamples() {
        int added = 0;
        if (store.addBooking(9, 10)) added++;
        if (store.addBooking(11, 12)) added++;
        if (store.addBooking(14, 16)) added++;
        refreshBookings();
        message.setText("Added " + added + " of 3 example bookings.");
    }

    private void clearBookings() {
        int answer = JOptionPane.showConfirmDialog(this, "Remove all bookings?",
                "Clear bookings", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            store.clearBookings();
            refreshBookings();
            message.setText("All bookings removed.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookingApp().setVisible(true));
    }
}
