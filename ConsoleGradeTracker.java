import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Interactive console-based interface for the Student Grade Tracker.
 */
public class ConsoleGradeTracker {
    private final GradeTrackerService service;
    private final Scanner scanner;

    public ConsoleGradeTracker(GradeTrackerService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("=========================================");
        System.out.println("   STUDENT GRADE TRACKER (CONSOLE MODE)");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option (0-9): ");
            if (choice == null) {
                break;
            }
            choice = choice.trim();

            if ("1".equals(choice)) {
                handleAddStudent();
            } else if ("2".equals(choice)) {
                handleAddScoresToStudent();
            } else if ("3".equals(choice)) {
                handleUpdateStudent();
            } else if ("4".equals(choice)) {
                handleRemoveStudent();
            } else if ("5".equals(choice)) {
                handleViewStudents();
            } else if ("6".equals(choice)) {
                System.out.println();
                System.out.print(service.buildSummaryReport());
            } else if ("7".equals(choice)) {
                int added = service.loadSampleData();
                System.out.println("Loaded " + added + " sample student(s).");
            } else if ("8".equals(choice)) {
                handleExportReport();
            } else if ("9".equals(choice)) {
                service.clearAll();
                System.out.println("All student records cleared.");
            } else if ("0".equals(choice)) {
                running = false;
                System.out.println("Goodbye!");
            } else {
                System.out.println("Invalid option. Please enter a number from 0 to 9.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("--- Menu ---");
        System.out.println("1. Add Student & Grade(s)");
        System.out.println("2. Add Score(s) to Existing Student");
        System.out.println("3. Update Student Name / Grades");
        System.out.println("4. Remove Student");
        System.out.println("5. List / Search / Sort Students");
        System.out.println("6. View Full Summary Report");
        System.out.println("7. Load Sample Student Data");
        System.out.println("8. Export Summary Report to .txt File");
        System.out.println("9. Clear All Records");
        System.out.println("0. Exit");
    }

    private void handleAddStudent() {
        String id = readLine("Student ID (press Enter to auto-generate): ");
        String name = readLine("Student Name: ");
        String scoresInput = readLine("Grade(s) 0-100 (comma-separated, e.g. 88, 92, 79): ");
        try {
            ArrayList<Double> grades = GradeTrackerService.parseGrades(scoresInput);
            Student created = service.addStudent(id, name, grades);
            System.out.println("Added: " + created);
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleAddScoresToStudent() {
        String id = readLine("Enter Student ID: ");
        if (service.findById(id) == null) {
            System.out.println("Error: Student not found with ID '" + id + "'.");
            return;
        }
        String scoresInput = readLine("Score(s) to add (0-100, comma-separated): ");
        try {
            ArrayList<Double> grades = GradeTrackerService.parseGrades(scoresInput);
            for (Double score : grades) {
                service.addGradeToStudent(id, score.doubleValue());
            }
            System.out.println("Updated: " + service.findById(id));
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleUpdateStudent() {
        String id = readLine("Enter Student ID to update: ");
        Student existing = service.findById(id);
        if (existing == null) {
            System.out.println("Error: Student not found with ID '" + id + "'.");
            return;
        }
        System.out.println("Current record: " + existing);
        String newName = readLine("New Name (leave blank to keep '" + existing.getName() + "'): ");
        if (newName == null || newName.trim().isEmpty()) {
            newName = existing.getName();
        }
        String newScoresInput = readLine(
            "New Grade(s) (leave blank to keep [" + existing.getFormattedGrades() + "]): "
        );
        try {
            ArrayList<Double> grades = (newScoresInput == null || newScoresInput.trim().isEmpty())
                ? existing.getGrades()
                : GradeTrackerService.parseGrades(newScoresInput);
            service.updateStudent(id, newName, grades);
            System.out.println("Updated: " + service.findById(id));
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleRemoveStudent() {
        String id = readLine("Enter Student ID to remove: ");
        if (service.removeStudent(id)) {
            System.out.println("Removed student " + id + ".");
        } else {
            System.out.println("No student found with ID '" + id + "'.");
        }
    }

    private void handleViewStudents() {
        String query = readLine("Search filter (leave blank for all): ");
        System.out.println("Sort options: 1=Order Added, 2=Name (A-Z), 3=Average (High-Low), 4=Average (Low-High)");
        String sortChoice = readLine("Choose sort (default 1): ");
        GradeTrackerService.SortBy sortBy = GradeTrackerService.SortBy.ADDED_ORDER;
        if ("2".equals(sortChoice)) {
            sortBy = GradeTrackerService.SortBy.NAME_ASC;
        } else if ("3".equals(sortChoice)) {
            sortBy = GradeTrackerService.SortBy.AVERAGE_DESC;
        } else if ("4".equals(sortChoice)) {
            sortBy = GradeTrackerService.SortBy.AVERAGE_ASC;
        }

        ArrayList<Student> list = service.queryStudents(query, sortBy);
        if (list.isEmpty()) {
            System.out.println("No matching students found.");
            return;
        }
        System.out.println();
        for (Student s : list) {
            System.out.println("  " + s);
        }
    }

    private void handleExportReport() {
        String pathInput = readLine("Output filename (default 'student-grade-report.txt'): ");
        if (pathInput == null || pathInput.trim().isEmpty()) {
            pathInput = "student-grade-report.txt";
        }
        try {
            service.exportSummaryReport(Paths.get(pathInput.trim()));
            System.out.println("Report exported to " + Paths.get(pathInput.trim()).toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Export failed: " + ex.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String line = scanner.nextLine();
        if (line.startsWith("\uFEFF")) {
            line = line.substring(1);
        }
        return line;
    }

    public static void main(String[] args) {
        new ConsoleGradeTracker(new GradeTrackerService()).run();
    }
}
