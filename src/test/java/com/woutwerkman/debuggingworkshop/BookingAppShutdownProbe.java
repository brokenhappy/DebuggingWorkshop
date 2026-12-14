package com.woutwerkman.debuggingworkshop;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Separate JVM so the test can observe the application's real exit. */
public class BookingAppShutdownProbe {
    public static void main(String[] args) {
        String scenario = args[0];
        Path file = Path.of(args[1]);

        // A live non-daemon thread makes waiting for Swing's automatic shutdown observable.
        new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }, "shutdown-probe").start();

        SwingUtilities.invokeLater(() -> {
            try {
                BookingApp app = new BookingApp(file);
                app.setVisible(true);
                if (!scenario.equals("clean")) findButton(app, "Add examples").doClick();
                if (!scenario.equals("clean")) answerCloseDialog(scenario);
                if (scenario.equals("save-fails")) closeSaveError();

                app.dispatchEvent(new WindowEvent(app, WindowEvent.WINDOW_CLOSING));
                if (scenario.equals("cancel") || scenario.equals("save-fails")) {
                    if (!app.isVisible() || !findButton(app, "Save changes").isEnabled()) {
                        System.err.println("The window or unsaved changes were lost");
                        System.exit(1);
                    }
                    System.exit(0);
                }
                System.err.println("The approved close returned without exiting");
            } catch (Exception exception) {
                exception.printStackTrace();
                System.exit(1);
            }
        });
    }

    private static void answerCloseDialog(String scenario) {
        String answer = scenario.equals("discard") ? "No" : scenario.equals("cancel") ? "Cancel" : "Yes";
        Timer timer = new Timer(100, event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog && window.isShowing()
                        && "Unsaved changes".equals(((JDialog) window).getTitle())) {
                    ((Timer) event.getSource()).stop();
                    findButton(window, answer).doClick();
                }
            }
        });
        timer.start();
    }

    private static void closeSaveError() {
        Timer timer = new Timer(100, event -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog && window.isShowing()
                        && "Save failed".equals(((JDialog) window).getTitle())) {
                    ((Timer) event.getSource()).stop();
                    findButton(window, "OK").doClick();
                }
            }
        });
        timer.start();
    }

    private static JButton findButton(Component component, String text) {
        if (component instanceof JButton && text.equals(((JButton) component).getText())) {
            return (JButton) component;
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                JButton found = findButton(child, text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
