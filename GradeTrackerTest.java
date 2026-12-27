import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Self-contained verification tests for Student and GradeTrackerService.
 */
public class GradeTrackerTest {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        testStudentCalculations();
        testParseGradesAndValidation();
        testServiceCrudSearchSortAndStats();
        testSummaryReportAndExport();
        System.out.println("ALL " + passed + " TESTS PASSED.");
    }

    private static void testStudentCalculations() {
        ArrayList<Double> scores = GradeTrackerService.parseGrades("90, 80, 100");
        Student s = new Student("S001", "Alice", scores);
        assertEquals("Alice", s.getName(), "Student name");
        assertEquals(3, s.getGradeCount(), "Grade count");
        assertNear(90.0, s.getAverage(), 1e-6, "Student average");
        assertNear(100.0, s.getHighest(), 1e-6, "Student highest");
        assertNear(80.0, s.getLowest(), 1e-6, "Student lowest");
        assertEquals("A", s.getLetterGrade(), "Letter grade A");

        s.addGrade(50.0);
        assertNear(80.0, s.getAverage(), 1e-6, "Updated student average");
        assertNear(50.0, s.getLowest(), 1e-6, "Updated student lowest");
        assertEquals("B", s.getLetterGrade(), "Letter grade B");

        Object[] row = s.toTableRow();
        assertEquals(8, row.length, "Table row array length");
        assertEquals("S001", row[0], "Table row ID");
    }

    private static void testParseGradesAndValidation() {
        ArrayList<Double> parsed = GradeTrackerService.parseGrades(" 75.5 ; 82 91, 100 ");
        assertEquals(4, parsed.size(), "Parsed grade count");
        assertNear(75.5, parsed.get(0).doubleValue(), 1e-6, "First parsed grade");

        expectIllegalArgument(() -> GradeTrackerService.parseGrades(""), "Empty grades rejected");
        expectIllegalArgument(() -> GradeTrackerService.parseGrades("105"), "Score > 100 rejected");
        expectIllegalArgument(() -> GradeTrackerService.parseGrades("-1"), "Score < 0 rejected");
        expectIllegalArgument(() -> GradeTrackerService.parseGrades("abc"), "Non-numeric score rejected");
    }

    private static void testServiceCrudSearchSortAndStats() {
        GradeTrackerService service = new GradeTrackerService();
        Student s1 = service.addStudent("", "Bob", GradeTrackerService.parseGrades("70, 80"));
        Student s2 = service.addStudent("", "Charlie", GradeTrackerService.parseGrades("95, 90"));
        Student s3 = service.addStudent("CUSTOM1", "Dana", GradeTrackerService.parseGrades("50, 55"));

        assertEquals("S001", s1.getId(), "Auto ID 1");
        assertEquals("S002", s2.getId(), "Auto ID 2");
        assertEquals(3, service.getAllStudents().size(), "Total students");

        expectIllegalArgument(
            () -> service.addStudent("s001", "Duplicate", GradeTrackerService.parseGrades("80")),
            "Duplicate ID rejected case-insensitively"
        );

        service.addGradeToStudent("S001", 90.0); // Bob: 70, 80, 90 -> avg 80.0
        assertNear(80.0, service.findById("S001").getAverage(), 1e-6, "Bob updated avg");

        ArrayList<Student> searchHits = service.queryStudents("dan", GradeTrackerService.SortBy.ADDED_ORDER);
        assertEquals(1, searchHits.size(), "Search result count");
        assertEquals("CUSTOM1", searchHits.get(0).getId(), "Search matched Dana");

        ArrayList<Student> sortedDesc = service.queryStudents("", GradeTrackerService.SortBy.AVERAGE_DESC);
        assertEquals("Charlie", sortedDesc.get(0).getName(), "Highest avg first");
        assertEquals("Dana", sortedDesc.get(2).getName(), "Lowest avg last");

        GradeTrackerService.SummaryStats stats = service.computeSummaryStats();
        assertEquals(3, stats.getTotalStudents(), "Stats total students");
        assertEquals(7, stats.getTotalGrades(), "Stats total grades");
        // Averages: Bob=80.0, Charlie=92.5, Dana=52.5 -> mean = 225.0/3 = 75.0
        assertNear(75.0, stats.getClassAverage(), 1e-6, "Class average");
        assertNear(95.0, stats.getHighestScore(), 1e-6, "Highest individual score");
        assertNear(50.0, stats.getLowestScore(), 1e-6, "Lowest individual score");
        assertEquals(2, stats.getPassingCount(), "Passing count (Bob & Charlie)");

        int[] dist = stats.getGradeDistribution();
        // Charlie=A(1), Bob=B(1), C=0, D=0, Dana=F(1)
        assertEquals(1, dist[0], "A count");
        assertEquals(1, dist[1], "B count");
        assertEquals(0, dist[2], "C count");
        assertEquals(0, dist[3], "D count");
        assertEquals(1, dist[4], "F count");

        service.updateStudent("CUSTOM1", "Dana Updated", GradeTrackerService.parseGrades("65"));
        assertEquals("Dana Updated", service.findById("CUSTOM1").getName(), "Updated name");
        assertEquals("D", service.findById("CUSTOM1").getLetterGrade(), "Updated letter grade");

        assertEquals(true, service.removeStudent("CUSTOM1"), "Removed student");
        assertEquals(2, service.getAllStudents().size(), "Remaining student count");
    }

    private static void testSummaryReportAndExport() throws Exception {
        GradeTrackerService service = new GradeTrackerService();
        int loaded = service.loadSampleData();
        assertEquals(6, loaded, "Loaded sample records");

        String report = service.buildSummaryReport();
        assertContains(report, "STUDENT GRADE TRACKER - SUMMARY REPORT", "Report header");
        assertContains(report, "Aarav Sharma", "Report contains sample student");
        assertContains(report, "Sneha Nair", "Report contains top scorer");
        assertContains(report, "Highest Individual Score: 98", "Report contains highest score");
        assertContains(report, "Lowest Individual Score : 55", "Report contains lowest score");

        Path tempFile = Files.createTempFile("grade-report-test-", ".txt");
        try {
            service.exportSummaryReport(tempFile);
            String fileContent = new String(Files.readAllBytes(tempFile), "UTF-8");
            assertContains(fileContent, "OVERALL STATISTICS", "Exported file contains stats");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + ": expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
    }

    private static void assertEquals(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
    }

    private static void assertEquals(boolean expected, boolean actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
    }

    private static void assertNear(double expected, double actual, double eps, String label) {
        if (Math.abs(expected - actual) > eps) {
            throw new AssertionError(label + ": expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
    }

    private static void assertContains(String text, String needle, String label) {
        if (text == null || !text.contains(needle)) {
            throw new AssertionError(label + ": expected report to contain '" + needle + "'");
        }
        passed++;
    }

    private static void expectIllegalArgument(Runnable action, String label) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            passed++;
            return;
        }
        throw new AssertionError(label + ": expected IllegalArgumentException");
    }
}
