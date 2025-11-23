package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class DashboardFrame extends JFrame {
    int userId;
    String username;

    //Setting dashboard gui
    DashboardFrame(int userId, String username) {
        this.userId = userId;
        this.username = username;

        setTitle("Dashboard - " + username);
        setSize(400, 300);
        setLayout(new GridLayout(4, 1, 10, 10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //JLabel to welcom user to dashboard
        JLabel welcome = new JLabel("Welcome, " + username, SwingConstants.CENTER);
        add(welcome);

        //quiz JButtons
        JButton javaQuiz = new JButton("Java Quiz");
        JButton pythonQuiz = new JButton("Python Quiz");
        JButton cQuiz = new JButton("C Quiz");

        javaQuiz.addActionListener(e -> new QuizFrame(userId, "Java").setVisible(true));
        pythonQuiz.addActionListener(e -> new QuizFrame(userId, "Python").setVisible(true));
        cQuiz.addActionListener(e -> new QuizFrame(userId, "C").setVisible(true));

        add(javaQuiz);
        add(pythonQuiz);
        add(cQuiz);

        setVisible(true);
    }
}
