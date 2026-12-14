package com.woutwerkman.debuggingworkshop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Run explicitly with a graphical desktop: mvn -Dtest=BookingAppShutdownIT test. */
class BookingAppShutdownIT {
    @TempDir
    Path directory;

    @Test
    void exitsAfterAnApprovedCloseButKeepsCanceledOrFailedSavesOpen() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "A graphical desktop is required");

        for (String scenario : new String[] {"clean", "discard", "save", "cancel", "save-fails"}) {
            Path folder = directory.resolve(scenario);
            if (!scenario.equals("save-fails")) Files.createDirectories(folder);
            Path file = folder.resolve("bookings.csv");
            runProbe(scenario, file);

            if (scenario.equals("save")) {
                assertEquals(3, Files.readAllLines(file).size());
            } else {
                assertFalse(Files.exists(file), scenario + " should not write a file");
            }
        }
    }

    private void runProbe(String scenario, Path file) throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        String java = Path.of(System.getProperty("java.home"), "bin", executable).toString();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Process process = new ProcessBuilder(java, "-Duser.language=en", "-Duser.country=US", "-cp", classpath,
                BookingAppShutdownProbe.class.getName(), scenario, file.toString())
                .redirectErrorStream(true).start();
        boolean exited = process.waitFor(8, TimeUnit.SECONDS);
        if (!exited) {
            process.destroyForcibly();
            process.waitFor();
        }
        assertTrue(exited, scenario + " did not exit promptly");
        String output = new String(process.getInputStream().readAllBytes());
        assertEquals(0, process.exitValue(), scenario + ": " + output);
    }
}
