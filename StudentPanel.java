
package smartquiztutor;

import javax.swing.*;
import java.awt.*;

public class StudentPanel extends JPanel {

    private DataManager dm;
    private Student student;
    private MainAppGUI app;

    public StudentPanel(DataManager dm, Student student, MainAppGUI app) {
        this.dm = dm;
        this.student = student;
        this.app = app;

        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                student.getDashboardTitle(),
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel welcome = new JLabel(
                "Welcome, " + student.getName() + "!",
                SwingConstants.CENTER
        );

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(heading);
        topPanel.add(welcome);

        JButton startQuizButton = new JButton("Start Quiz");
        JButton historyButton = new JButton("View Quiz History");
        JButton reviewButton = new JButton("Review Mistakes");
        JButton logoutButton = new JButton("Logout");

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));

        buttonPanel.add(startQuizButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(reviewButton);
        buttonPanel.add(logoutButton);

        startQuizButton.addActionListener(e -> startQuiz());
        historyButton.addActionListener(e -> showHistory());
        reviewButton.addActionListener(e -> reviewMistakes());

        logoutButton.addActionListener(e -> {
            dm.saveAll();
            app.showLogin();
        });

        add(topPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
    }

    private void startQuiz() {

        int count = dm.getQuestionCount();

        if (count == 0) {
            JOptionPane.showMessageDialog(this,
                    "There are no questions available yet.");
            return;
        }

        Question[] questions = new Question[count];

        for (int i = 0; i < count; i++) {
            questions[i] = dm.getQuestion(i);
        }

        JFrame quizFrame = new JFrame("Student Quiz");

        QuizPanel quizPanel = new QuizPanel(
                questions,
                student.getUserId(),
                dm
        );

        quizFrame.add(quizPanel);
        quizFrame.setSize(600, 400);
        quizFrame.setLocationRelativeTo(null);
        quizFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        quizFrame.setVisible(true);
    }

    private void showHistory() {

        QuizAttempt[] attempts =
                dm.getAttemptsForUser(student.getUserId());

        if (attempts.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "You have not completed any quizzes yet.");
            return;
        }

        StringBuilder history = new StringBuilder();

        history.append("YOUR QUIZ HISTORY\n\n");

        for (int i = 0; i < attempts.length; i++) {
            QuizAttempt a = attempts[i];

            history.append("Date: ").append(a.getDate()).append("\n");
            history.append("Score: ").append(a.getScore())
                    .append("/").append(a.getTotalQuestions()).append("\n");
            history.append("Percentage: ")
                    .append(String.format("%.1f", a.getPercentage()))
                    .append("%\n\n");
        }

        JTextArea area = new JTextArea(history.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(this,
                new JScrollPane(area),
                "Quiz History",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void reviewMistakes() {

        QuizAttempt[] attempts =
                dm.getAttemptsForUser(student.getUserId());

        StringBuilder mistakes = new StringBuilder();

        for (int i = 0; i < attempts.length; i++) {

            String wrong = attempts[i].getWrongQuestions();

            if (wrong != null && !wrong.trim().isEmpty()) {
                mistakes.append("Date: ")
                        .append(attempts[i].getDate())
                        .append("\n");

                mistakes.append(wrong).append("\n\n");
            }
        }

        if (mistakes.length() == 0) {
            mistakes.append("No mistakes recorded. Great work!");
        }

        JTextArea area = new JTextArea(mistakes.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(area),
                "Review Mistakes",
                JOptionPane.INFORMATION_MESSAGE);
    }
}

