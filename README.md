# Student Grade Tracker (Java)

A Java application to input, store, manage, and analyze student grades using `ArrayList` and arrays, supporting both a **Swing GUI** and an interactive **Console interface**.

## Features

- **Manage Student Records**: Add new students (with auto-generated or custom IDs), append additional scores, update names/grades, remove students, or load sample records.
- **Multi-Score & Single-Score Support**: Enter a single score (e.g. `88`) or multiple comma-separated scores (e.g. `85, 92, 78`) in the `0–100` range.
- **Automatic Statistics**:
  - Per-student **Average**, **Highest**, **Lowest**, and **Letter Grade** (`A`–`F`)
  - Class-wide **Average**, **Highest Score**, **Lowest Score**, **Pass Rate**, and **Grade Distribution**
- **Search & Sort**: Filter students by ID or name and sort by order added, name, average, or highest score.
- **Summary Report**: View a formatted report of all students and overall statistics, copy it to the clipboard, or export it to a `.txt` file.

## Project Files

- `Main.java` — Application entry point (launches Swing GUI by default, or Console mode with `--console`).
- `Student.java` — Student model storing scores in an `ArrayList<Double>` and computing student-level stats.
- `GradeTrackerService.java` — Core manager (`ArrayList<Student>` + `String[]`/`int[]` grade distribution arrays), search/sort, validation, statistics, and summary report generation.
- `GradeTrackerGUI.java` — Desktop Java Swing interface.
- `ConsoleGradeTracker.java` — Interactive terminal menu interface.
- `GradeTrackerTest.java` — Automated unit tests.

## Compile and Run

Compile all Java files:

```powershell
javac *.java
```

Run the Swing GUI (default):

```powershell
java Main
```

Run the Console interface:

```powershell
java Main --console
```

Or launch either interface directly:

```powershell
java GradeTrackerGUI
java ConsoleGradeTracker
```

Run the automated tests:

```powershell
java GradeTrackerTest
```
