import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a student and their recorded numerical grades (0.0 to 100.0).
 */
public class Student {
    private static final DecimalFormat SCORE_FORMAT = new DecimalFormat("0.##");

    private final String id;
    private String name;
    private final ArrayList<Double> grades;

    public Student(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.grades = new ArrayList<Double>();
    }

    public Student(String id, String name, List<Double> initialGrades) {
        this(id, name);
        if (initialGrades != null) {
            for (Double score : initialGrades) {
                if (score == null) {
                    throw new IllegalArgumentException("Grade value cannot be null.");
                }
                addGrade(score.doubleValue());
            }
        }
    }

    public static void validateScore(double score) {
        if (Double.isNaN(score) || Double.isInfinite(score) || score < 0.0 || score > 100.0) {
            throw new IllegalArgumentException(
                "Score must be a valid number between 0 and 100 (got: " + score + ")."
            );
        }
    }

    public static String formatScore(double score) {
        return SCORE_FORMAT.format(score);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.name = name.trim();
    }

    public ArrayList<Double> getGrades() {
        return new ArrayList<Double>(grades);
    }

    public int getGradeCount() {
        return grades.size();
    }

    public boolean hasGrades() {
        return !grades.isEmpty();
    }

    public void addGrade(double score) {
        validateScore(score);
        grades.add(Double.valueOf(score));
    }

    public void setGrades(List<Double> newGrades) {
        if (newGrades == null || newGrades.isEmpty()) {
            throw new IllegalArgumentException("At least one grade is required.");
        }
        ArrayList<Double> validated = new ArrayList<Double>(newGrades.size());
        for (Double score : newGrades) {
            if (score == null) {
                throw new IllegalArgumentException("Grade value cannot be null.");
            }
            validateScore(score.doubleValue());
            validated.add(score);
        }
        grades.clear();
        grades.addAll(validated);
    }

    public void removeGradeAt(int index) {
        if (index < 0 || index >= grades.size()) {
            throw new IndexOutOfBoundsException("Invalid grade index: " + index);
        }
        grades.remove(index);
    }

    public double getAverage() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Double score : grades) {
            sum += score.doubleValue();
        }
        return sum / grades.size();
    }

    public double getHighest() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double max = grades.get(0).doubleValue();
        for (int i = 1; i < grades.size(); i++) {
            double val = grades.get(i).doubleValue();
            if (val > max) {
                max = val;
            }
        }
        return max;
    }

    public double getLowest() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double min = grades.get(0).doubleValue();
        for (int i = 1; i < grades.size(); i++) {
            double val = grades.get(i).doubleValue();
            if (val < min) {
                min = val;
            }
        }
        return min;
    }

    public String getLetterGrade() {
        if (grades.isEmpty()) {
            return "N/A";
        }
        double avg = getAverage();
        if (avg >= 90.0) {
            return "A";
        } else if (avg >= 80.0) {
            return "B";
        } else if (avg >= 70.0) {
            return "C";
        } else if (avg >= 60.0) {
            return "D";
        } else {
            return "F";
        }
    }

    public boolean isPassing() {
        return hasGrades() && getAverage() >= 60.0;
    }

    public String getFormattedGrades() {
        if (grades.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < grades.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(formatScore(grades.get(i).doubleValue()));
        }
        return sb.toString();
    }

    /**
     * Returns an array representation suitable for tabular display.
     */
    public Object[] toTableRow() {
        return new Object[] {
            id,
            name,
            getFormattedGrades(),
            Integer.valueOf(grades.size()),
            hasGrades() ? String.format("%.2f", Double.valueOf(getAverage())) : "-",
            hasGrades() ? formatScore(getHighest()) : "-",
            hasGrades() ? formatScore(getLowest()) : "-",
            getLetterGrade()
        };
    }

    @Override
    public String toString() {
        return String.format(
            "%s (%s) | Scores: [%s] | Avg: %.2f | High: %s | Low: %s | Grade: %s",
            name,
            id,
            getFormattedGrades(),
            Double.valueOf(getAverage()),
            hasGrades() ? formatScore(getHighest()) : "-",
            hasGrades() ? formatScore(getLowest()) : "-",
            getLetterGrade()
        );
    }
}
