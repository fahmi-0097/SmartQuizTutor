
package smartquiztutor;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/**
 * Student quiz screen.
 * Uses Question objects created from MCQQuestion
 * and TrueFalseQuestion.
 */
public class QuizPanel extends JPanel {

    // Questions received from the application
    private Question[] questions;
    private String username;
    private DataManager dataManager;

    // Quiz progress
    private int currentQuestion = 0;
    private int score = 0;

    // GUI components
    private JLabel questionLabel;
    private JPanel answerPanel;
    private JRadioButton[] answerButtons;
    private ButtonGroup answerGroup;
    private JButton nextButton;
    private JButton aiTutorButton;


    // Stores questions answered incorrectly
    private StringBuilder wrongQuestions = new StringBuilder();

    // Stores the completed quiz result
    private QuizAttempt quizAttempt;

    // Constructor
    public QuizPanel(Question[] questions, String username,
                 DataManager dataManager) {

        if (questions == null || questions.length == 0) {
            throw new IllegalArgumentException(
                    "The quiz must contain at least one question."
            );
        }

        this.questions = questions;
        this.username = username;
        this.dataManager = dataManager;
        setLayout(new BorderLayout(10, 10));

        // Question heading
        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 18));

        add(questionLabel, BorderLayout.NORTH);

        // Answer choices
        answerPanel = new JPanel(new GridLayout(4, 1, 5, 5));

        answerButtons = new JRadioButton[4];
        answerGroup = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            answerButtons[i] = new JRadioButton();

            answerGroup.add(answerButtons[i]);
            answerPanel.add(answerButtons[i]);
        }

        add(answerPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel();

        // Next question button
        nextButton = new JButton("Next Question");
        nextButton.addActionListener(e -> checkAnswer());

        // AI Tutor button
        aiTutorButton = new JButton("Ask AI Tutor"); //creates an Ai button
        aiTutorButton.addActionListener(e -> askAITutor());
        
        // Add both buttons to the panel
        buttonPanel.add(nextButton);//buttonPanel.add() places both the buttons side by side
        buttonPanel.add(aiTutorButton);// puts them at the bottom of the quiz screen

        // Add the panel to the bottom
        add(buttonPanel, BorderLayout.SOUTH);
        // Display the first question
        displayQuestion();
    }

    // Displays the current question
    private void displayQuestion() {

        Question question = questions[currentQuestion];

        questionLabel.setText(
                "<html><div style='text-align:center;'>"
                + "Question " + (currentQuestion + 1)
                + " of " + questions.length
                + "<br><br>" + question.getQuestionText()
                + "</div></html>"
        );

        answerGroup.clearSelection();

        // Display MCQ choices
        if (question instanceof MCQQuestion) {

            MCQQuestion mcq = (MCQQuestion) question;

            answerButtons[0].setText("A) " + mcq.getOptionA());
            answerButtons[1].setText("B) " + mcq.getOptionB());
            answerButtons[2].setText("C) " + mcq.getOptionC());
            answerButtons[3].setText("D) " + mcq.getOptionD());

            for (int i = 0; i < 4; i++) {
                answerButtons[i].setVisible(true);
            }

        } else if (question instanceof TrueFalseQuestion) {

            answerButtons[0].setText("True");
            answerButtons[1].setText("False");

            answerButtons[0].setVisible(true);
            answerButtons[1].setVisible(true);
            answerButtons[2].setVisible(false);
            answerButtons[3].setVisible(false);
        }

        // Update the button text
        if (currentQuestion == questions.length - 1) {
            nextButton.setText("Finish Quiz");
        } else {
            nextButton.setText("Next Question");
        }

        answerPanel.revalidate();
        answerPanel.repaint();
    }

    // Checks the selected answer
    private void checkAnswer() {

        String selectedAnswer = null;

        // Get the selected answer
        for (int i = 0; i < 4; i++) {

            if (answerButtons[i].isSelected()) {

                selectedAnswer = answerButtons[i].getText();

                // Remove A), B), C), or D) from MCQ answers
                if (selectedAnswer.startsWith("A) ")
                        || selectedAnswer.startsWith("B) ")
                        || selectedAnswer.startsWith("C) ")
                        || selectedAnswer.startsWith("D) ")) {

                    selectedAnswer = selectedAnswer.substring(3);
                }

                break;
            }
        }

        if (selectedAnswer == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an answer first.");
            return;
        }

        Question question = questions[currentQuestion];

        // Convert the selected MCQ option into its letter
        if (question instanceof MCQQuestion) {

            for (int i = 0; i < 4; i++) {

                if (answerButtons[i].isSelected()) {
                    selectedAnswer = String.valueOf((char) ('A' + i));
                    break;
                }
            }
        }

        // Check the answer using Ahmad's Question method
        if (question.checkAnswer(selectedAnswer)) {

            score++;

            JOptionPane.showMessageDialog(this,
                    "Correct!\n\n" + question.getExplanation());

        } else {

            wrongQuestions.append(question.getQuestionText())
                    .append("; ");

            JOptionPane.showMessageDialog(this,
                    "Incorrect.\n\nCorrect answer: "
                    + question.getCorrectAnswer()
                    + "\n\nExplanation: "
                    + question.getExplanation());
        }

        // Move to the next question or finish
        if (currentQuestion < questions.length - 1) {

            currentQuestion++;
            displayQuestion();

        } else {

            finishQuiz();
        }
    }

    // Creates and displays the final quiz result
    private void finishQuiz() {

        String wrongAnswers = wrongQuestions.toString();

        quizAttempt = new QuizAttempt(
                username,
                score,
                questions.length,
                LocalDate.now().toString(),
                wrongAnswers
        );

if (dataManager != null) {
    try {
        dataManager.addAttempt(quizAttempt);
        dataManager.saveAttempts();

    } catch (InvalidInputException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not save quiz result: " + ex.getMessage());
    }
}

        JOptionPane.showMessageDialog(this,
                "Quiz completed!\n\n"
                + "Score: " + score + " / " + questions.length
                + "\nPercentage: "
                + String.format("%.1f", quizAttempt.getPercentage())
                + "%");

        // Disable the quiz after completion
        nextButton.setEnabled(false);

        for (int i = 0; i < 4; i++) {
            answerButtons[i].setEnabled(false);
        }
    }
        // Gets an explanation from the AI Tutor
     private void askAITutor() {

        Question question = questions[currentQuestion];

        String prompt = "Explain the following question "
            + "in simple words for a beginner student. "
            + "Do not just give the answer. "
            + "Help the student understand the concept.\n\n"
            + "Question: " + question.getQuestionText();

     try {

        String explanation = AIHelper.ask(prompt);

        JOptionPane.showMessageDialog(
                this,
                explanation,
                "AI Tutor Explanation",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (AIServiceException e) {

        JOptionPane.showMessageDialog(
                this,
                "AI Tutor is unavailable: " + e.getMessage(),
                "AI Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
    // Returns the completed quiz attempt
    public QuizAttempt getQuizAttempt() {
        return quizAttempt;
    }
}

