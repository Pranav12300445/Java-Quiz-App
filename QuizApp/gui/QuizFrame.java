package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import db.DBConnection;
import model.Question;

public class QuizFrame extends JFrame {
    int userId, qIndex = 0, score = 0;
    String category;

    // UI Components
    JTextArea questionArea;
    JLabel timerLabel;
    JRadioButton[] options = new JRadioButton[4];
    ButtonGroup group = new ButtonGroup();
    JButton nextBtn, prevBtn;

    // Quiz-related data
    List<Question> questions = new ArrayList<>();
    Set<Integer> answeredIndices = new HashSet<>();
    List<Integer> wrongIndices = new ArrayList<>();
    int[] selectedAnswers;
    int timeLeft = 120; // quiz timer in seconds

    // Constructor
    public QuizFrame(int userId, String category) {
        this.userId = userId;
        this.category = category;

        // Load questions from the database
        fetchQuestions();

        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions found for category: " + category);
            dispose();
            new DashboardFrame(userId, "").setVisible(true);
            return;
        }

        // Initialize selectedAnswers array with -1 (not answered)
        selectedAnswers = new int[questions.size()];
        Arrays.fill(selectedAnswers, -1);

        // UI setup
        setTitle(category + " Quiz");
        setSize(600, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Question display area
        questionArea = new JTextArea();
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setEditable(false);
        JScrollPane jsp = new JScrollPane(questionArea);
        jsp.setBounds(30, 30, 500, 60);
        add(jsp);

        // Timer label
        timerLabel = new JLabel("Time left: " + timeLeft + " sec");
        timerLabel.setBounds(400, 5, 200, 30);
        add(timerLabel);

        // Options radio buttons
        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            options[i].setBounds(50, 100 + i * 40, 500, 30);
            group.add(options[i]);
            add(options[i]);
        }

        // Navigation buttons
        nextBtn = new JButton("Next");
        nextBtn.setBounds(350, 280, 100, 30);
        add(nextBtn);

        prevBtn = new JButton("Previous");
        prevBtn.setBounds(150, 280, 100, 30);
        add(prevBtn);

        // Action listeners for navigation buttons
        nextBtn.addActionListener(e -> handleNavigation(true));
        prevBtn.addActionListener(e -> handleNavigation(false));

        // Display the first question and start the timer
        showQuestion();
        startTimer();

        setVisible(true);
    }

    /**
     * Fetches random questions from the database for the selected category.
     */
    void fetchQuestions() {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                    "SELECT * FROM questions WHERE category=? ORDER BY RAND() LIMIT 10");
            pst.setString(1, category);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                questions.add(new Question(
                        rs.getString("question_text"),
                        new String[] {
                                rs.getString("option_a"),
                                rs.getString("option_b"),
                                rs.getString("option_c"),
                                rs.getString("option_d")
                        },
                        rs.getString("correct_option")));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Displays the current question and previously selected answer (if any).
     */
    void showQuestion() {
        if (qIndex < 0 || qIndex >= questions.size())
            return;

        group.clearSelection();
        Question q = questions.get(qIndex);
        questionArea.setText("Q" + (qIndex + 1) + ": " + q.text);
        for (int i = 0; i < 4; i++) {
            options[i].setText(q.options[i]);
        }

        // Restore previously selected answer
        if (selectedAnswers[qIndex] != -1) {
            options[selectedAnswers[qIndex]].setSelected(true);
        }

        // Enable/disable navigation buttons based on current index
        prevBtn.setEnabled(qIndex > 0);
        nextBtn.setText(qIndex == questions.size() - 1 ? "Finish" : "Next");
    }

    /**
     * Handles navigation between questions and triggers score computation at the
     * end.
     *
     * @param next true if navigating to next question, false if going back
     */
    void handleNavigation(boolean next) {
        // Save selected answer
        for (int i = 0; i < 4; i++) {
            if (options[i].isSelected()) {
                selectedAnswers[qIndex] = i;
                break;
            }
        }

        // Navigate forward or backward
        if (next) {
            if (qIndex < questions.size() - 1) {
                qIndex++;
                showQuestion();
            } else {
                computeScore();
                endQuiz();
            }
        } else {
            if (qIndex > 0) {
                qIndex--;
                showQuestion();
            }
        }
    }

    /**
     * Computes the user's final score and identifies wrong answers.
     */
    void computeScore() {
        score = 0;
        wrongIndices.clear();

        String[] options = { "A", "B", "C", "D" };

        for (int i = 0; i < questions.size(); i++) {
            String correct = questions.get(i).answer; // already string from DB
            String selected = (selectedAnswers[i] >= 0) ? options[selectedAnswers[i]] : null;

            if (selected != null && selected.equalsIgnoreCase(correct)) {
                score++;
            } else {
                wrongIndices.add(i);
            }
        }
    }

    /**
     * Starts the countdown timer in a separate thread.
     * Ends the quiz automatically when time is up.
     */
    void startTimer() {
        new Thread(() -> {
            while (timeLeft >= 0) {
                SwingUtilities.invokeLater(() -> timerLabel.setText("Time left: " + timeLeft + " sec"));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {
                }
                timeLeft--;
            }
            computeScore();
            endQuiz(); // Automatically end quiz when time runs out
        }).start();
    }

    /**
     * Displays final score and wrongly answered questions in a scrollable dialog.
     */
    void endQuiz() {
        StringBuilder message = new StringBuilder("Quiz Over! Score: " + score + "/" + questions.size());

        String[] optionLetters = { "A", "B", "C", "D" };

        // Show detailed report for incorrect answers
        if (!wrongIndices.isEmpty()) {
            message.append("\n\nIncorrect Answers:\n");
            for (int idx : wrongIndices) {
                Question q = questions.get(idx);

                // ---- Your Answer ----
                String yourAnswer;
                if (selectedAnswers[idx] == -1) {
                    yourAnswer = "Not Answered";
                } else {
                    yourAnswer = optionLetters[selectedAnswers[idx]] + ". " + q.options[selectedAnswers[idx]];
                }

                // ---- Correct Answer ----
                int correctIndex = -1;
                for (int i = 0; i < optionLetters.length; i++) {
                    if (optionLetters[i].equalsIgnoreCase(q.answer)) {
                        correctIndex = i;
                        break;
                    }
                }
                String correctAnswer = (correctIndex != -1)
                        ? optionLetters[correctIndex] + ". " + q.options[correctIndex]
                        : q.answer; // fallback

                // ---- Append to report ----
                message.append("Q").append(idx + 1).append(": ").append(q.text).append("\n")
                        .append("Your Answer: ").append(yourAnswer).append("\n")
                        .append("Correct Answer: ").append(correctAnswer).append("\n\n");
            }
        }

        // Display results in a scrollable text area
        JTextArea resultArea = new JTextArea(message.toString());
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Quiz Result", JOptionPane.INFORMATION_MESSAGE);

        // Go back to dashboard
        dispose();
        new DashboardFrame(userId, "").setVisible(true);
    }

}
