import java.awt.GraphicsEnvironment;

/**
 * Entry point for the Student Grade Tracker.
 * Launches the Swing GUI by default, or Console mode when --console / -c is passed
 * (or when running in a headless terminal environment).
 */
public class Main {
    public static void main(String[] args) {
        boolean forceConsole = false;
        if (args != null) {
            for (String arg : args) {
                if ("--console".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                    forceConsole = true;
                } else if ("--help".equalsIgnoreCase(arg) || "-h".equalsIgnoreCase(arg)) {
                    printUsage();
                    return;
                }
            }
        }

        GradeTrackerService service = new GradeTrackerService();
        if (forceConsole || GraphicsEnvironment.isHeadless()) {
            new ConsoleGradeTracker(service).run();
        } else {
            GradeTrackerGUI.launch(service);
        }
    }

    private static void printUsage() {
        System.out.println("Student Grade Tracker");
        System.out.println("Usage:");
        System.out.println("  java Main             Launch Swing GUI (falls back to console if headless)");
        System.out.println("  java Main --console   Launch interactive console interface");
        System.out.println("  java ConsoleGradeTracker  Launch console interface directly");
        System.out.println("  java GradeTrackerGUI      Launch GUI interface directly");
    }
}
