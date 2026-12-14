package com.woutwerkman.debuggingworkshop;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.text.ParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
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

/** A small desktop view of the booking store. */
public class BookingApp extends JFrame {
    private final BookingStore store;
    private final Path bookingFile;
    private final DefaultListModel<DatePeriod> listModel = new DefaultListModel<>();
    private final JList<DatePeriod> bookingList = new JList<>(listModel);
    private final JSpinner startHour = new JSpinner(new SpinnerNumberModel(9, 0, 23, 1));
    private final JSpinner endHour = new JSpinner(new SpinnerNumberModel(10, 1, 24, 1));
    private final JComboBox<String> timeFilter = new JComboBox<>(new String[] {
            "All bookings", "Morning (before 12:00)", "Afternoon (12:00 onward)"
    });
    private final JLabel count = new JLabel("Showing 0 of 0 bookings · 0 hours");
    private final JLabel message = new JLabel("Choose whole hours for a booking.");
    private final JLabel saveStatus = new JLabel("No unsaved changes");
    private final JButton save = new JButton("Save changes");
    private boolean unsavedChanges;

    public BookingApp() throws IOException {
        this(defaultBookingFile());
    }

    public BookingApp(Path file) throws IOException {
        super("Study room bookings");
        bookingFile = file.toAbsolutePath();
        store = new BookingStore(BookingFile.load(bookingFile));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeWindow();
            }
        });
        setLayout(new BorderLayout(0, 16));
        Color background = new Color(245, 247, 251);
        Color ink = new Color(27, 38, 59);
        Color muted = new Color(91, 107, 130);
        Color border = new Color(218, 226, 237);
        getContentPane().setBackground(background);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("STUDY SPACE");
        eyebrow.setFont(eyebrow.getFont().deriveFont(Font.BOLD, 11f));
        eyebrow.setForeground(new Color(69, 89, 190));
        JLabel title = new JLabel("Room bookings");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 27f));
        title.setForeground(ink);
        JLabel subtitle = new JLabel("Plan your day in whole hours.");
        subtitle.setForeground(muted);
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(4));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        entry.setBackground(Color.WHITE);
        entry.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel startLabel = new JLabel("Start");
        startLabel.setLabelFor(startHour);
        entry.add(startLabel);
        entry.add(startHour);
        JLabel endLabel = new JLabel("End");
        endLabel.setLabelFor(endHour);
        entry.add(endLabel);
        entry.add(endHour);
        JButton add = new JButton("Add booking");
        add.addActionListener(event -> addBooking());
        entry.add(add);
        JButton location = new JButton("Save location");
        location.setToolTipText("Show the file used to save bookings");
        location.addActionListener(event -> JOptionPane.showMessageDialog(this,
                "Bookings are saved to:\n" + bookingFile, "Save location", JOptionPane.INFORMATION_MESSAGE));
        entry.add(location);
        getRootPane().setDefaultButton(add);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(entry, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel listHeading = new JPanel(new BorderLayout());
        listHeading.setOpaque(false);
        JLabel listTitle = new JLabel("Bookings");
        listTitle.setFont(listTitle.getFont().deriveFont(Font.BOLD, 16f));
        listTitle.setForeground(ink);
        listHeading.add(listTitle, BorderLayout.WEST);
        timeFilter.getAccessibleContext().setAccessibleName("Filter bookings by start time");
        timeFilter.addActionListener(event -> refreshBookings());
        listHeading.add(timeFilter, BorderLayout.EAST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        save.setEnabled(false);
        save.addActionListener(event -> saveChanges());
        actions.add(save);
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
        listFooter.setOpaque(false);
        count.setForeground(muted);
        listFooter.add(count, BorderLayout.NORTH);
        listFooter.add(actions, BorderLayout.SOUTH);

        JPanel bookings = new JPanel(new BorderLayout(0, 8));
        bookings.setOpaque(false);
        bookings.add(listHeading, BorderLayout.NORTH);
        bookingList.setBackground(Color.WHITE);
        bookingList.setForeground(ink);
        bookingList.setSelectionBackground(new Color(224, 232, 255));
        bookingList.setSelectionForeground(ink);
        bookingList.setFont(bookingList.getFont().deriveFont(15f));
        bookingList.setFixedCellHeight(42);
        bookingList.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        JScrollPane listScroll = new JScrollPane(bookingList);
        listScroll.setBorder(BorderFactory.createLineBorder(border));
        bookings.add(listScroll, BorderLayout.CENTER);
        bookings.add(listFooter, BorderLayout.SOUTH);
        add(bookings, BorderLayout.CENTER);

        getRootPane().setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        message.setForeground(muted);
        saveStatus.setForeground(muted);
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.add(message, BorderLayout.CENTER);
        footer.add(saveStatus, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        setSize(720, 560);
        setMinimumSize(new Dimension(620, 520));
        setLocationRelativeTo(null);
        refreshBookings();
    }

    private void addBooking() {
        try {
            startHour.commitEdit();
            endHour.commitEdit();
        } catch (ParseException exception) {
            showMessage("Enter valid whole hours before adding a booking.", true);
            return;
        }
        int start = (Integer) startHour.getValue();
        int end = (Integer) endHour.getValue();
        if (start < 0 || end > 24 || start >= end) {
            showMessage("Choose a start before the end, between 0 and 24.", true);
            return;
        }
        if (store.addBooking(start, end)) {
            setUnsavedChanges(true);
            showMessage("Booking added.", false);
            refreshBookings();
        } else {
            showMessage("Booking rejected: that time conflicts with an existing booking.", true);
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
                + (allBookings.size() == 1 ? " booking · " : " bookings · ")
                + hours + (hours == 1 ? " hour" : " hours"));
    }

    private void removeBooking() {
        DatePeriod selected = bookingList.getSelectedValue();
        if (selected == null) {
            showMessage("Select a booking to remove.", true);
            return;
        }
        store.removeBooking(selected);
        setUnsavedChanges(true);
        refreshBookings();
        showMessage("Booking removed.", false);
    }

    private void addExamples() {
        int added = 0;
        if (store.addBooking(9, 10)) added++;
        if (store.addBooking(11, 12)) added++;
        if (store.addBooking(14, 16)) added++;
        if (added > 0) setUnsavedChanges(true);
        refreshBookings();
        showMessage("Added " + added + " of 3 example bookings.", false);
    }

    private void clearBookings() {
        if (store.getBookings().isEmpty()) {
            showMessage("There are no bookings to clear.", false);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Remove all bookings?",
                "Clear bookings", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            store.clearBookings();
            setUnsavedChanges(true);
            refreshBookings();
            showMessage("All bookings removed.", false);
        }
    }

    private void showMessage(String text, boolean problem) {
        message.setText(text);
        message.setForeground(problem ? new Color(174, 45, 54) : new Color(91, 107, 130));
    }

    private void setUnsavedChanges(boolean unsaved) {
        unsavedChanges = unsaved;
        save.setEnabled(unsaved);
        saveStatus.setText(unsaved ? "Unsaved changes" : "No unsaved changes");
    }

    private boolean saveChanges() {
        try {
            BookingFile.save(bookingFile, store.getBookings());
            setUnsavedChanges(false);
            showMessage("Changes saved.", false);
            return true;
        } catch (IOException exception) {
            showMessage("Could not save changes.", true);
            JOptionPane.showMessageDialog(this, "Could not save bookings to " + bookingFile
                    + ".\n" + exception.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void closeWindow() {
        if (unsavedChanges) {
            int answer = JOptionPane.showConfirmDialog(this, "Save changes before closing?",
                    "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                if (!saveChanges()) return;
            } else if (answer != JOptionPane.NO_OPTION) {
                return;
            }
        }
        // JFrame exits after the close listener returns.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private static Path defaultBookingFile() {
        String defaultPath = Path.of(System.getProperty("user.home"), ".study-room-bookings.csv").toString();
        return Path.of(System.getProperty("booking.file", defaultPath));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Path file = defaultBookingFile();
            try {
                new BookingApp(file).setVisible(true);
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null, "Could not load bookings from " + file
                        + ". The saved file was not changed.\n" + exception.getMessage(),
                        "Load failed", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
