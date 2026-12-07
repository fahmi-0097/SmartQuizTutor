package smartquiztutor;

import javax.swing.*;
import java.awt.*;

// Educator dashboard (blue theme): Add Question, View Scores, Generate Report
public class EducatorPanel extends JPanel {

    private DataManager dm;
    private MainAppGUI app;

    private JTabbedPane tabs = new JTabbedPane();

    // ----- Add Question tab -----
    private JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Multiple Choice", "True/False"});
    private JTextField questionField = new JTextField(30);
    private JTextField optionAField = new JTextField(30);
    private JTextField optionBField = new JTextField(30);
    private JTextField optionCField = new JTextField(30);
    private JTextField optionDField = new JTextField(30);
    private JComboBox<String> correctBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
    private JTextField explanationField = new JTextField(30);
    private JLabel messageLabel = new JLabel(" ");

    // ----- View Scores and Report tabs -----
    private JTextArea scoresArea = new JTextArea();
    private JTextArea reportArea = new JTextArea();

    public EducatorPanel(DataManager dm, MainAppGUI app, Educator educator) {
        this.dm = dm;
        this.app = app;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // Top: blue header band with heading + welcome
        JLabel heading = new JLabel(educator.getDashboardTitle(), SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        JLabel welcome = new JLabel("Welcome, " + educator.getName()
                + " (" + educator.getDepartment() + ")", SwingConstants.CENTER);
        welcome.setForeground(Color.WHITE);

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(MainAppGUI.BLUE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        topPanel.add(heading);
        topPanel.add(welcome);

        // Centre: three tabs
        tabs.addTab("Add Question", buildAddQuestionTab());
        tabs.addTab("View Scores", buildScoresTab());
        tabs.addTab("Generate Report", buildReportTab());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) {
                refreshScores();             // update the scores when the tab is opened
            }
        });

        JPanel centrePanel = new JPanel(new BorderLayout());
        centrePanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        centrePanel.add(tabs, BorderLayout.CENTER);

        // Bottom: logout
        JButton logoutButton = new JButton("Logout");
        logoutButton.setPreferredSize(new Dimension(150, 34));
        logoutButton.addActionListener(e -> {
            dm.saveAll();                    // save, then back to the login screen
            app.showLogin();
        });
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(logoutButton);

        add(topPanel, BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // ================= TAB 1: ADD QUESTION =================

    private JPanel buildAddQuestionTab() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Type:", typeBox);
        addRow(form, c, 1, "Question:", questionField);
        addRow(form, c, 2, "Option A:", optionAField);
        addRow(form, c, 3, "Option B:", optionBField);
        addRow(form, c, 4, "Option C:", optionCField);
        addRow(form, c, 5, "Option D:", optionDField);
        addRow(form, c, 6, "Correct answer:", correctBox);
        addRow(form, c, 7, "Explanation:", explanationField);

        JButton addButton = new JButton("Add Question");
        addButton.setPreferredSize(new Dimension(160, 34));
        c.gridx = 1; c.gridy = 8;
        form.add(addButton, c);

        c.gridy = 9;
        form.add(messageLabel, c);

        // When the type changes: switch the answer choices and the option boxes
        typeBox.addActionListener(e -> updateType());
        addButton.addActionListener(e -> addQuestion());

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.add(form);
        return wrapper;
    }

    // Helper: one row = a label on the left and a field on the right
    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        p.add(field, c);
    }

    // Multiple Choice: A/B/C/D and 4 options. True/False: True/False and no options.
    private void updateType() {
        boolean mcq = typeBox.getSelectedIndex() == 0;
        optionAField.setEnabled(mcq);
        optionBField.setEnabled(mcq);
        optionCField.setEnabled(mcq);
        optionDField.setEnabled(mcq);
        if (mcq) {
            correctBox.setModel(new DefaultComboBoxModel<>(new String[]{"A", "B", "C", "D"}));
        } else {
            correctBox.setModel(new DefaultComboBoxModel<>(new String[]{"True", "False"}));
        }
    }

    // Reads the form, builds a question and gives it to DataManager.
    // DataManager throws InvalidInputException if something is wrong.
    private void addQuestion() {
        try {
            String text = questionField.getText().trim();
            String explanation = explanationField.getText().trim();
            String correct = (String) correctBox.getSelectedItem();

            Question q;
            if (typeBox.getSelectedIndex() == 0) {
                q = new MCQQuestion(text,
                        optionAField.getText().trim(), optionBField.getText().trim(),
                        optionCField.getText().trim(), optionDField.getText().trim(),
                        correct, explanation);
            } else {
                q = new TrueFalseQuestion(text, correct, explanation);
            }

            dm.addQuestion(q);        // may throw InvalidInputException
            dm.saveQuestions();       // save to questions.txt right away

            messageLabel.setForeground(MainAppGUI.GREEN);
            messageLabel.setText("Question added. Total questions: " + dm.getQuestionCount());
            clearForm();
        } catch (InvalidInputException ex) {
            messageLabel.setForeground(MainAppGUI.RED);
            messageLabel.setText(ex.getMessage());   // show the error, no crash
        }
    }

    private void clearForm() {
        questionField.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        explanationField.setText("");
    }

    // ================= TAB 2: VIEW SCORES =================

    private JPanel buildScoresTab() {
        scoresArea.setEditable(false);
        scoresArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshScores());

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JScrollPane(scoresArea), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);
        refreshScores();
        return panel;
    }

    // Loops through all attempts in DataManager and shows them as text
    private void refreshScores() {
        StringBuilder sb = new StringBuilder();
        if (dm.getAttemptCount() == 0) {
            sb.append("No quiz attempts yet.");
        } else {
            sb.append("STUDENT SCORES\n");
            sb.append("------------------------------------------\n");
            for (int i = 0; i < dm.getAttemptCount(); i++) {
                QuizAttempt a = dm.getAttempt(i);
                User u = dm.findUser(a.getUsername());
                String name = (u == null) ? a.getUsername()
                        : a.getUsername() + " - " + u.getName();
                sb.append(String.format("%s | %s | %d/%d (%.1f%%)%n",
                        name, a.getDate(), a.getScore(), a.getTotalQuestions(),
                        a.getPercentage()));
            }
        }
        scoresArea.setText(sb.toString());
    }

    // ================= TAB 3: GENERATE REPORT =================

    private JPanel buildReportTab() {
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JButton reportButton = new JButton("Generate report.txt");
        reportButton.addActionListener(e -> {
            try {
                reportArea.setText(dm.generateReport());   // writes report.txt and returns the text
                JOptionPane.showMessageDialog(this, "report.txt was created.");
            } catch (InvalidInputException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        panel.add(reportButton, BorderLayout.SOUTH);
        return panel;
    }
}