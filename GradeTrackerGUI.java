import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Swing desktop GUI for the Student Grade Tracker.
 */
public class GradeTrackerGUI extends JFrame {
    private static final Color BG_PAGE = new Color(244, 246, 251);
    private static final Color BG_HEADER = new Color(30, 41, 59);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_TEAL = new Color(13, 148, 136);
    private static final Color ACCENT_AMBER = new Color(217, 119, 6);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_SLATE = new Color(71, 85, 105);
    private static final Color ROW_ALT = new Color(248, 250, 252);
    private static final Color ROW_SELECTED = new Color(219, 234, 254);

    private static final String[] TABLE_COLUMNS = {
        "ID", "Student Name", "Scores", "Count", "Average", "Highest", "Lowest", "Grade"
    };

    private final GradeTrackerService service;

    private JTextField idField;
    private JTextField nameField;
    private JTextField scoresField;
    private JTextField searchField;
    private JComboBox<GradeTrackerService.SortBy> sortCombo;

    private JLabel totalStudentsValue;
    private JLabel totalStudentsSub;
    private JLabel classAverageValue;
    private JLabel classAverageSub;
    private JLabel highestScoreValue;
    private JLabel highestScoreSub;
    private JLabel lowestScoreValue;
    private JLabel lowestScoreSub;
    private JLabel statusLabel;

    private DefaultTableModel tableModel;
    private JTable studentTable;
    private JTextArea reportArea;

    public GradeTrackerGUI(GradeTrackerService service) {
        this.service = service;
        initializeFrame();
        refreshAll();
    }

    private void initializeFrame() {
        setTitle("Student Grade Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 720));
        setPreferredSize(new Dimension(1180, 780));

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_PAGE);
        setContentPane(root);

        root.add(buildHeaderPanel(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setBackground(BG_PAGE);
        body.setBorder(new EmptyBorder(14, 16, 10, 16));
        root.add(body, BorderLayout.CENTER);

        JPanel topSection = new JPanel(new BorderLayout(12, 12));
        topSection.setOpaque(false);
        topSection.add(buildStatsCardsPanel(), BorderLayout.NORTH);
        topSection.add(buildInputAndControlsPanel(), BorderLayout.CENTER);
        body.add(topSection, BorderLayout.NORTH);

        body.add(buildCenterSplitPane(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_HEADER);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Student Grade Tracker");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Manage student grades, calculate averages, highest & lowest scores, and view summary reports"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(203, 213, 225));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        JButton sampleBtn = createStyledButton("Load Sample Data", ACCENT_TEAL, Color.WHITE);
        sampleBtn.addActionListener(e -> handleLoadSampleData());

        JButton exportBtn = createStyledButton("Export Report (.txt)", ACCENT_BLUE, Color.WHITE);
        exportBtn.addActionListener(e -> handleExportReport());

        JButton clearAllBtn = createStyledButton("Clear All", ACCENT_RED, Color.WHITE);
        clearAllBtn.addActionListener(e -> handleClearAll());

        rightActions.add(sampleBtn);
        rightActions.add(exportBtn);
        rightActions.add(clearAllBtn);
        header.add(rightActions, BorderLayout.EAST);

        return header;
    }

    private JPanel buildStatsCardsPanel() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);

        totalStudentsValue = new JLabel("0");
        totalStudentsSub = new JLabel("0 scores recorded");
        grid.add(createStatCard("TOTAL STUDENTS", totalStudentsValue, totalStudentsSub, ACCENT_BLUE));

        classAverageValue = new JLabel("-");
        classAverageSub = new JLabel("Pass rate: 0.0%");
        grid.add(createStatCard("CLASS AVERAGE", classAverageValue, classAverageSub, ACCENT_TEAL));

        highestScoreValue = new JLabel("-");
        highestScoreSub = new JLabel("No data yet");
        grid.add(createStatCard("HIGHEST SCORE", highestScoreValue, highestScoreSub, new Color(22, 163, 74)));

        lowestScoreValue = new JLabel("-");
        lowestScoreSub = new JLabel("No data yet");
        grid.add(createStatCard("LOWEST SCORE", lowestScoreValue, lowestScoreSub, ACCENT_AMBER));

        return grid;
    }

    private JPanel createStatCard(String heading, JLabel valueLabel, JLabel subLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_LIGHT, 1, true),
            new CompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                new EmptyBorder(10, 14, 10, 14)
            )
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_PRIMARY);

        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_MUTED);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildInputAndControlsPanel() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));

        JPanel formStack = new JPanel();
        formStack.setLayout(new BoxLayout(formStack, BoxLayout.Y_AXIS));
        formStack.setOpaque(false);

        JPanel fieldsRow = new JPanel(new GridBagLayout());
        fieldsRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = createInputField(10);
        idField.setToolTipText("Leave blank to auto-generate (e.g. S001)");
        nameField = createInputField(22);
        nameField.setToolTipText("Enter student's full name");
        scoresField = createInputField(28);
        scoresField.setToolTipText("Single score or comma-separated scores (0-100), e.g. 85, 92, 78");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.16;
        fieldsRow.add(createFieldLabel("Student ID (optional)"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.34;
        fieldsRow.add(createFieldLabel("Student Name *"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.50;
        fieldsRow.add(createFieldLabel("Grade(s) 0-100 (comma-separated) *"), gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.16;
        fieldsRow.add(idField, gbc);
        gbc.gridx = 1; gbc.weightx = 0.34;
        fieldsRow.add(nameField, gbc);
        gbc.gridx = 2; gbc.weightx = 0.50;
        fieldsRow.add(scoresField, gbc);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnGroup.setOpaque(false);

        JButton addBtn = createStyledButton("Add Student", ACCENT_BLUE, Color.WHITE);
        addBtn.addActionListener(e -> handleAddStudent());

        JButton addScoreBtn = createStyledButton("+ Add Score(s) to Selected", ACCENT_TEAL, Color.WHITE);
        addScoreBtn.setToolTipText("Append score(s) from the Grade(s) field to the selected student");
        addScoreBtn.addActionListener(e -> handleAddScoresToSelected());

        JButton updateBtn = createStyledButton("Update Selected", ACCENT_AMBER, Color.WHITE);
        updateBtn.addActionListener(e -> handleUpdateSelected());

        JButton removeBtn = createStyledButton("Remove Selected", ACCENT_RED, Color.WHITE);
        removeBtn.addActionListener(e -> handleRemoveSelected());

        JButton clearFormBtn = createStyledButton("Reset Form", ACCENT_SLATE, Color.WHITE);
        clearFormBtn.addActionListener(e -> clearForm());

        btnGroup.add(addBtn);
        btnGroup.add(addScoreBtn);
        btnGroup.add(updateBtn);
        btnGroup.add(removeBtn);
        btnGroup.add(clearFormBtn);

        formStack.add(fieldsRow);
        formStack.add(Box.createVerticalStrut(4));
        formStack.add(btnGroup);

        scoresField.addActionListener(e -> handleAddStudent());

        JPanel filterRow = new JPanel(new BorderLayout(10, 0));
        filterRow.setOpaque(false);
        filterRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT));

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchLeft.setOpaque(false);
        searchLeft.add(createFieldLabel("Search:"));
        searchField = createInputField(22);
        searchField.setToolTipText("Filter by Student ID or Name");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        searchLeft.add(searchField);

        JPanel sortRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        sortRight.setOpaque(false);
        sortRight.add(createFieldLabel("Sort by:"));
        sortCombo = new JComboBox<GradeTrackerService.SortBy>(GradeTrackerService.SortBy.values());
        sortCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sortCombo.addActionListener(e -> refreshTable());
        sortRight.add(sortCombo);

        filterRow.add(searchLeft, BorderLayout.WEST);
        filterRow.add(sortRight, BorderLayout.EAST);

        card.add(formStack, BorderLayout.CENTER);
        card.add(filterRow, BorderLayout.SOUTH);
        return card;
    }

    private JSplitPane buildCenterSplitPane() {
        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setShowGrid(true);
        studentTable.setGridColor(BORDER_LIGHT);
        studentTable.setIntercellSpacing(new Dimension(1, 1));
        studentTable.setFillsViewportHeight(true);

        JTableHeader header = studentTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_PRIMARY);
        header.setReorderingAllowed(false);

        int[] widths = { 70, 170, 260, 60, 85, 85, 85, 70 };
        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer cellRenderer = new StudentTableCellRenderer();
        for (int i = 0; i < TABLE_COLUMNS.length; i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        studentTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    populateFormFromSelectedRow();
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(studentTable);
        tableScroll.setBorder(new LineBorder(BORDER_LIGHT, 1, true));
        tableScroll.getViewport().setBackground(Color.WHITE);

        JPanel tableContainer = new JPanel(new BorderLayout(0, 6));
        tableContainer.setOpaque(false);
        JLabel tableTitle = new JLabel("Student Records (Click a row to edit or add scores)");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        tableTitle.setForeground(TEXT_PRIMARY);
        tableContainer.add(tableTitle, BorderLayout.NORTH);
        tableContainer.add(tableScroll, BorderLayout.CENTER);

        JPanel reportContainer = new JPanel(new BorderLayout(0, 6));
        reportContainer.setOpaque(false);

        JPanel reportHeader = new JPanel(new BorderLayout());
        reportHeader.setOpaque(false);
        JLabel reportTitle = new JLabel("Summary Report");
        reportTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        reportTitle.setForeground(TEXT_PRIMARY);

        JButton copyReportBtn = createStyledButton("Copy Report", ACCENT_SLATE, Color.WHITE);
        copyReportBtn.addActionListener(e -> handleCopyReport());
        reportHeader.add(reportTitle, BorderLayout.WEST);
        reportHeader.add(copyReportBtn, BorderLayout.EAST);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setBackground(new Color(250, 251, 253));
        reportArea.setForeground(TEXT_PRIMARY);
        reportArea.setMargin(new Insets(10, 12, 10, 12));

        JScrollPane reportScroll = new JScrollPane(reportArea);
        reportScroll.setBorder(new LineBorder(BORDER_LIGHT, 1, true));

        reportContainer.add(reportHeader, BorderLayout.NORTH);
        reportContainer.add(reportScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableContainer, reportContainer);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(7);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        return splitPane;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(241, 245, 249));
        bar.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
            new EmptyBorder(6, 16, 6, 16)
        ));
        statusLabel = new JLabel("Ready. Enter a student name and grade(s) or click 'Load Sample Data'.");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private JTextField createInputField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(203, 213, 225), 1, true),
            new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(7, 12, 7, 12));
        return button;
    }

    private void handleAddStudent() {
        try {
            String id = idField.getText();
            String name = nameField.getText();
            ArrayList<Double> grades = GradeTrackerService.parseGrades(scoresField.getText());
            Student created = service.addStudent(id, name, grades);
            clearForm();
            refreshAll();
            setStatus("Added student " + created.getName() + " (" + created.getId() + ").");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddScoresToSelected() {
        String selectedId = getSelectedStudentId();
        if (selectedId == null) {
            showError("Please select a student row in the table first.");
            return;
        }
        try {
            ArrayList<Double> additional = GradeTrackerService.parseGrades(scoresField.getText());
            for (Double score : additional) {
                service.addGradeToStudent(selectedId, score.doubleValue());
            }
            refreshAll();
            reselectStudent(selectedId);
            setStatus("Added " + additional.size() + " score(s) to student " + selectedId + ".");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateSelected() {
        String selectedId = getSelectedStudentId();
        if (selectedId == null) {
            showError("Please select a student row in the table to update.");
            return;
        }
        try {
            String newName = nameField.getText();
            ArrayList<Double> newGrades = GradeTrackerService.parseGrades(scoresField.getText());
            service.updateStudent(selectedId, newName, newGrades);
            refreshAll();
            reselectStudent(selectedId);
            setStatus("Updated student " + selectedId + ".");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleRemoveSelected() {
        String selectedId = getSelectedStudentId();
        if (selectedId == null) {
            showError("Please select a student row in the table to remove.");
            return;
        }
        Student s = service.findById(selectedId);
        String displayName = (s != null) ? s.getName() + " (" + selectedId + ")" : selectedId;
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Remove student " + displayName + "?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            service.removeStudent(selectedId);
            clearForm();
            refreshAll();
            setStatus("Removed student " + displayName + ".");
        }
    }

    private void handleLoadSampleData() {
        int added = service.loadSampleData();
        refreshAll();
        if (added > 0) {
            setStatus("Loaded " + added + " sample student records.");
        } else {
            setStatus("Sample student records are already loaded.");
        }
    }

    private void handleClearAll() {
        if (service.getAllStudents().isEmpty()) {
            setStatus("No records to clear.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Clear all student records?",
            "Confirm Clear All",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            service.clearAll();
            clearForm();
            refreshAll();
            setStatus("All student records cleared.");
        }
    }

    private void handleCopyReport() {
        String text = reportArea.getText();
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        setStatus("Summary report copied to clipboard.");
    }

    private void handleExportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Summary Report");
        chooser.setSelectedFile(new File("student-grade-report.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getParentFile(), file.getName() + ".txt");
            }
            try {
                service.exportSummaryReport(file.toPath());
                setStatus("Report saved to: " + file.getAbsolutePath());
                JOptionPane.showMessageDialog(
                    this,
                    "Report saved successfully:\n" + file.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IOException ex) {
                showError("Failed to save report: " + ex.getMessage());
            }
        }
    }

    private void populateFormFromSelectedRow() {
        String selectedId = getSelectedStudentId();
        if (selectedId == null) {
            return;
        }
        Student s = service.findById(selectedId);
        if (s != null) {
            idField.setText(s.getId());
            nameField.setText(s.getName());
            scoresField.setText(s.getFormattedGrades());
        }
    }

    private String getSelectedStudentId() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        Object value = tableModel.getValueAt(row, 0);
        return value == null ? null : value.toString();
    }

    private void reselectStudent(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (id.equalsIgnoreCase(String.valueOf(tableModel.getValueAt(i, 0)))) {
                studentTable.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        scoresField.setText("");
        studentTable.clearSelection();
        nameField.requestFocusInWindow();
    }

    private void refreshAll() {
        refreshStatsCards();
        refreshTable();
        refreshReport();
    }

    private void refreshStatsCards() {
        GradeTrackerService.SummaryStats stats = service.computeSummaryStats();
        totalStudentsValue.setText(String.valueOf(stats.getTotalStudents()));
        totalStudentsSub.setText(stats.getTotalGrades() + " score(s) recorded");

        if (stats.getGradedStudents() == 0) {
            classAverageValue.setText("-");
            classAverageSub.setText("Pass rate: 0.0%");
            highestScoreValue.setText("-");
            highestScoreSub.setText("No data yet");
            lowestScoreValue.setText("-");
            lowestScoreSub.setText("No data yet");
        } else {
            classAverageValue.setText(String.format("%.2f", Double.valueOf(stats.getClassAverage())));
            classAverageSub.setText(String.format(
                "Pass rate: %.1f%% (%d/%d)",
                Double.valueOf(stats.getPassRatePercent()),
                Integer.valueOf(stats.getPassingCount()),
                Integer.valueOf(stats.getGradedStudents())
            ));
            highestScoreValue.setText(Student.formatScore(stats.getHighestScore()));
            highestScoreSub.setText(stats.getHighestScoreStudent());
            lowestScoreValue.setText(Student.formatScore(stats.getLowestScore()));
            lowestScoreSub.setText(stats.getLowestScoreStudent());
        }
    }

    private void refreshTable() {
        String selectedId = getSelectedStudentId();
        String query = searchField.getText();
        GradeTrackerService.SortBy sortBy = (GradeTrackerService.SortBy) sortCombo.getSelectedItem();
        ArrayList<Student> rows = service.queryStudents(query, sortBy);

        tableModel.setRowCount(0);
        for (Student s : rows) {
            tableModel.addRow(s.toTableRow());
        }
        if (selectedId != null) {
            reselectStudent(selectedId);
        }
    }

    private void refreshReport() {
        reportArea.setText(service.buildSummaryReport());
        reportArea.setCaretPosition(0);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
        setStatus("Error: " + message);
    }

    private static class StudentTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            Component comp = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );
            setBorder(new EmptyBorder(0, 8, 0, 8));

            if (isSelected) {
                comp.setBackground(ROW_SELECTED);
                comp.setForeground(TEXT_PRIMARY);
            } else {
                comp.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                comp.setForeground(TEXT_PRIMARY);
            }

            if (column == 0 || column >= 3) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (column == 7 && value != null) {
                String grade = value.toString();
                setFont(getFont().deriveFont(Font.BOLD));
                if (!isSelected) {
                    if ("A".equals(grade)) {
                        comp.setForeground(new Color(22, 163, 74));
                    } else if ("B".equals(grade)) {
                        comp.setForeground(ACCENT_BLUE);
                    } else if ("C".equals(grade)) {
                        comp.setForeground(ACCENT_AMBER);
                    } else if ("D".equals(grade)) {
                        comp.setForeground(new Color(234, 88, 12));
                    } else if ("F".equals(grade)) {
                        comp.setForeground(ACCENT_RED);
                    }
                }
            } else {
                setFont(getFont().deriveFont(Font.PLAIN));
            }
            return comp;
        }
    }

    public static void launch(final GradeTrackerService service) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Fallback to default Swing Look and Feel
                }
                GradeTrackerGUI frame = new GradeTrackerGUI(service);
                frame.setVisible(true);
            }
        });
    }

    public static void main(String[] args) {
        launch(new GradeTrackerService());
    }
}
