import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Manages a collection of students, performs statistical calculations
 * (average, highest, lowest, grade distribution), and produces summary reports.
 */
public class GradeTrackerService {
    public static final String[] GRADE_LABELS = { "A", "B", "C", "D", "F" };

    public enum SortBy {
        ADDED_ORDER("Order Added"),
        NAME_ASC("Name (A-Z)"),
        AVERAGE_DESC("Average (High-Low)"),
        AVERAGE_ASC("Average (Low-High)"),
        HIGHEST_DESC("Highest Score (High-Low)");

        private final String label;

        SortBy(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static class SummaryStats {
        private final int totalStudents;
        private final int gradedStudents;
        private final int totalGrades;
        private final double classAverage;
        private final double allScoresAverage;
        private final double highestScore;
        private final String highestScoreStudent;
        private final double lowestScore;
        private final String lowestScoreStudent;
        private final double highestAverage;
        private final String highestAverageStudent;
        private final double lowestAverage;
        private final String lowestAverageStudent;
        private final int passingCount;
        private final int[] gradeDistribution;

        public SummaryStats(
            int totalStudents,
            int gradedStudents,
            int totalGrades,
            double classAverage,
            double allScoresAverage,
            double highestScore,
            String highestScoreStudent,
            double lowestScore,
            String lowestScoreStudent,
            double highestAverage,
            String highestAverageStudent,
            double lowestAverage,
            String lowestAverageStudent,
            int passingCount,
            int[] gradeDistribution
        ) {
            this.totalStudents = totalStudents;
            this.gradedStudents = gradedStudents;
            this.totalGrades = totalGrades;
            this.classAverage = classAverage;
            this.allScoresAverage = allScoresAverage;
            this.highestScore = highestScore;
            this.highestScoreStudent = highestScoreStudent;
            this.lowestScore = lowestScore;
            this.lowestScoreStudent = lowestScoreStudent;
            this.highestAverage = highestAverage;
            this.highestAverageStudent = highestAverageStudent;
            this.lowestAverage = lowestAverage;
            this.lowestAverageStudent = lowestAverageStudent;
            this.passingCount = passingCount;
            this.gradeDistribution = Arrays.copyOf(gradeDistribution, gradeDistribution.length);
        }

        public int getTotalStudents() { return totalStudents; }
        public int getGradedStudents() { return gradedStudents; }
        public int getTotalGrades() { return totalGrades; }
        public double getClassAverage() { return classAverage; }
        public double getAllScoresAverage() { return allScoresAverage; }
        public double getHighestScore() { return highestScore; }
        public String getHighestScoreStudent() { return highestScoreStudent; }
        public double getLowestScore() { return lowestScore; }
        public String getLowestScoreStudent() { return lowestScoreStudent; }
        public double getHighestAverage() { return highestAverage; }
        public String getHighestAverageStudent() { return highestAverageStudent; }
        public double getLowestAverage() { return lowestAverage; }
        public String getLowestAverageStudent() { return lowestAverageStudent; }
        public int getPassingCount() { return passingCount; }
        public double getPassRatePercent() {
            return gradedStudents == 0 ? 0.0 : (passingCount * 100.0) / gradedStudents;
        }
        public int[] getGradeDistribution() {
            return Arrays.copyOf(gradeDistribution, gradeDistribution.length);
        }
    }

    private final ArrayList<Student> students;
    private int nextIdCounter;

    public GradeTrackerService() {
        this.students = new ArrayList<Student>();
        this.nextIdCounter = 1;
    }

    /**
     * Parses a comma- and/or whitespace-separated list of numeric scores (0-100).
     */
    public static ArrayList<Double> parseGrades(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one grade between 0 and 100.");
        }
        String[] tokens = rawInput.trim().split("[,\\s;]+");
        ArrayList<Double> parsed = new ArrayList<Double>(tokens.length);
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            try {
                double value = Double.parseDouble(token);
                Student.validateScore(value);
                parsed.add(Double.valueOf(value));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid numeric grade: '" + token + "'.");
            }
        }
        if (parsed.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one grade between 0 and 100.");
        }
        return parsed;
    }

    public String generateNextId() {
        while (true) {
            String candidate = String.format("S%03d", Integer.valueOf(nextIdCounter));
            nextIdCounter++;
            if (findById(candidate) == null) {
                return candidate;
            }
        }
    }

    public Student addStudent(String id, String name, List<Double> grades) {
        if (grades == null || grades.isEmpty()) {
            throw new IllegalArgumentException("At least one grade is required.");
        }
        String finalId = (id == null || id.trim().isEmpty()) ? generateNextId() : id.trim();
        if (findById(finalId) != null) {
            throw new IllegalArgumentException("A student with ID '" + finalId + "' already exists.");
        }
        Student student = new Student(finalId, name, grades);
        students.add(student);
        return student;
    }

    public void addGradeToStudent(String id, double score) {
        Student student = requireById(id);
        student.addGrade(score);
    }

    public void updateStudent(String id, String newName, List<Double> newGrades) {
        Student student = requireById(id);
        student.setName(newName);
        student.setGrades(newGrades);
    }

    public boolean removeStudent(String id) {
        Student target = findById(id);
        if (target == null) {
            return false;
        }
        return students.remove(target);
    }

    public Student findById(String id) {
        if (id == null) {
            return null;
        }
        String needle = id.trim();
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(needle)) {
                return student;
            }
        }
        return null;
    }

    private Student requireById(String id) {
        Student student = findById(id);
        if (student == null) {
            throw new IllegalArgumentException("Student not found with ID: " + id);
        }
        return student;
    }

    public ArrayList<Student> getAllStudents() {
        return new ArrayList<Student>(students);
    }

    public ArrayList<Student> queryStudents(String searchQuery, SortBy sortBy) {
        String needle = (searchQuery == null) ? "" : searchQuery.trim().toLowerCase();
        ArrayList<Student> result = new ArrayList<Student>();
        for (Student s : students) {
            if (needle.isEmpty()
                || s.getId().toLowerCase().contains(needle)
                || s.getName().toLowerCase().contains(needle)) {
                result.add(s);
            }
        }
        if (sortBy != null && sortBy != SortBy.ADDED_ORDER) {
            sortStudents(result, sortBy);
        }
        return result;
    }

    private void sortStudents(List<Student> list, final SortBy sortBy) {
        Collections.sort(list, new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                switch (sortBy) {
                    case NAME_ASC:
                        return a.getName().compareToIgnoreCase(b.getName());
                    case AVERAGE_DESC:
                        return Double.compare(b.getAverage(), a.getAverage());
                    case AVERAGE_ASC:
                        return Double.compare(a.getAverage(), b.getAverage());
                    case HIGHEST_DESC:
                        return Double.compare(b.getHighest(), a.getHighest());
                    case ADDED_ORDER:
                    default:
                        return 0;
                }
            }
        });
    }

    public void clearAll() {
        students.clear();
        nextIdCounter = 1;
    }

    public int loadSampleData() {
        int added = 0;
        String[][] samples = {
            { "S001", "Aarav Sharma", "92, 88, 95" },
            { "S002", "Priya Patel", "84, 79, 86" },
            { "S003", "Rohan Verma", "71, 68, 75" },
            { "S004", "Sneha Nair", "96, 94, 98" },
            { "S005", "Kabir Mehta", "55, 62, 58" },
            { "S006", "Ananya Rao", "78, 82, 80" }
        };
        for (String[] row : samples) {
            if (findById(row[0]) == null) {
                addStudent(row[0], row[1], parseGrades(row[2]));
                added++;
            }
        }
        return added;
    }

    public SummaryStats computeSummaryStats() {
        int totalStudents = students.size();
        int gradedStudents = 0;
        int totalGrades = 0;
        double sumOfAverages = 0.0;
        double sumOfAllScores = 0.0;
        int passingCount = 0;
        int[] distribution = new int[GRADE_LABELS.length];

        double highestScore = Double.NEGATIVE_INFINITY;
        String highestScoreStudent = "-";
        double lowestScore = Double.POSITIVE_INFINITY;
        String lowestScoreStudent = "-";

        double highestAvg = Double.NEGATIVE_INFINITY;
        String highestAvgStudent = "-";
        double lowestAvg = Double.POSITIVE_INFINITY;
        String lowestAvgStudent = "-";

        for (Student s : students) {
            if (!s.hasGrades()) {
                continue;
            }
            gradedStudents++;
            double avg = s.getAverage();
            sumOfAverages += avg;

            if (s.isPassing()) {
                passingCount++;
            }

            String letter = s.getLetterGrade();
            for (int i = 0; i < GRADE_LABELS.length; i++) {
                if (GRADE_LABELS[i].equals(letter)) {
                    distribution[i]++;
                    break;
                }
            }

            if (avg > highestAvg) {
                highestAvg = avg;
                highestAvgStudent = s.getName() + " (" + s.getId() + ")";
            }
            if (avg < lowestAvg) {
                lowestAvg = avg;
                lowestAvgStudent = s.getName() + " (" + s.getId() + ")";
            }

            ArrayList<Double> scores = s.getGrades();
            for (Double d : scores) {
                double val = d.doubleValue();
                totalGrades++;
                sumOfAllScores += val;
                if (val > highestScore) {
                    highestScore = val;
                    highestScoreStudent = s.getName() + " (" + s.getId() + ")";
                }
                if (val < lowestScore) {
                    lowestScore = val;
                    lowestScoreStudent = s.getName() + " (" + s.getId() + ")";
                }
            }
        }

        if (gradedStudents == 0) {
            return new SummaryStats(
                totalStudents, 0, 0, 0.0, 0.0,
                0.0, "-", 0.0, "-",
                0.0, "-", 0.0, "-",
                0, distribution
            );
        }

        return new SummaryStats(
            totalStudents,
            gradedStudents,
            totalGrades,
            sumOfAverages / gradedStudents,
            sumOfAllScores / totalGrades,
            highestScore,
            highestScoreStudent,
            lowestScore,
            lowestScoreStudent,
            highestAvg,
            highestAvgStudent,
            lowestAvg,
            lowestAvgStudent,
            passingCount,
            distribution
        );
    }

    public String buildSummaryReport() {
        SummaryStats stats = computeSummaryStats();
        StringBuilder sb = new StringBuilder();
        String divider = "============================================================================================";
        String thinDivider = "--------------------------------------------------------------------------------------------";

        sb.append(divider).append(System.lineSeparator());
        sb.append("                             STUDENT GRADE TRACKER - SUMMARY REPORT").append(System.lineSeparator());
        sb.append("Generated: ")
          .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
          .append(System.lineSeparator());
        sb.append(divider).append(System.lineSeparator());

        if (students.isEmpty()) {
            sb.append("No student records available.").append(System.lineSeparator());
            sb.append(divider).append(System.lineSeparator());
            return sb.toString();
        }

        sb.append(String.format(
            "%-8s %-20s %-24s %7s %7s %7s %6s %-7s%n",
            "ID", "Name", "Scores", "Average", "Highest", "Lowest", "Grade", "Status"
        ));
        sb.append(thinDivider).append(System.lineSeparator());

        for (Student s : students) {
            String scoresText = truncate(s.getFormattedGrades(), 24);
            String nameText = truncate(s.getName(), 20);
            String avgText = s.hasGrades() ? String.format("%.2f", Double.valueOf(s.getAverage())) : "-";
            String highText = s.hasGrades() ? Student.formatScore(s.getHighest()) : "-";
            String lowText = s.hasGrades() ? Student.formatScore(s.getLowest()) : "-";
            String status = !s.hasGrades() ? "N/A" : (s.isPassing() ? "PASS" : "FAIL");

            sb.append(String.format(
                "%-8s %-20s %-24s %7s %7s %7s %6s %-7s%n",
                truncate(s.getId(), 8),
                nameText,
                scoresText,
                avgText,
                highText,
                lowText,
                s.getLetterGrade(),
                status
            ));
        }

        sb.append(thinDivider).append(System.lineSeparator());
        sb.append("OVERALL STATISTICS").append(System.lineSeparator());
        sb.append(String.format("  Total Students          : %d (Graded: %d)%n",
            Integer.valueOf(stats.getTotalStudents()), Integer.valueOf(stats.getGradedStudents())));
        sb.append(String.format("  Total Scores Recorded   : %d%n", Integer.valueOf(stats.getTotalGrades())));
        sb.append(String.format("  Class Average (Mean)    : %.2f%n", Double.valueOf(stats.getClassAverage())));
        sb.append(String.format("  All-Scores Average      : %.2f%n", Double.valueOf(stats.getAllScoresAverage())));
        sb.append(String.format("  Highest Individual Score: %s  [%s]%n",
            stats.getGradedStudents() > 0 ? Student.formatScore(stats.getHighestScore()) : "-",
            stats.getHighestScoreStudent()));
        sb.append(String.format("  Lowest Individual Score : %s  [%s]%n",
            stats.getGradedStudents() > 0 ? Student.formatScore(stats.getLowestScore()) : "-",
            stats.getLowestScoreStudent()));
        sb.append(String.format("  Highest Student Average : %s  [%s]%n",
            stats.getGradedStudents() > 0 ? String.format("%.2f", Double.valueOf(stats.getHighestAverage())) : "-",
            stats.getHighestAverageStudent()));
        sb.append(String.format("  Lowest Student Average  : %s  [%s]%n",
            stats.getGradedStudents() > 0 ? String.format("%.2f", Double.valueOf(stats.getLowestAverage())) : "-",
            stats.getLowestAverageStudent()));
        sb.append(String.format("  Pass Rate (>= 60.0)     : %d/%d (%.1f%%)%n",
            Integer.valueOf(stats.getPassingCount()),
            Integer.valueOf(stats.getGradedStudents()),
            Double.valueOf(stats.getPassRatePercent())));

        sb.append(System.lineSeparator());
        sb.append("GRADE DISTRIBUTION").append(System.lineSeparator());
        int[] dist = stats.getGradeDistribution();
        for (int i = 0; i < GRADE_LABELS.length; i++) {
            sb.append(String.format("  Grade %-2s : %2d ", GRADE_LABELS[i], Integer.valueOf(dist[i])));
            for (int b = 0; b < dist[i]; b++) {
                sb.append('#');
            }
            sb.append(System.lineSeparator());
        }
        sb.append(divider).append(System.lineSeparator());
        return sb.toString();
    }

    public void exportSummaryReport(Path destination) throws IOException {
        if (destination == null) {
            throw new IllegalArgumentException("Destination path cannot be null.");
        }
        Path parent = destination.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(destination, buildSummaryReport().getBytes(StandardCharsets.UTF_8));
    }

    private static String truncate(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, Math.max(0, maxLen - 3)) + "...";
    }
}
