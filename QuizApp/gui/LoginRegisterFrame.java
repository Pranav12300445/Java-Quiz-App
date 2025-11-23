package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import db.DBConnection;

public class LoginRegisterFrame extends JFrame {
    JPanel loginPanel, registerPanel, mainPanel;
    CardLayout cardLayout;
    JTextField loginUsernameField, registerUsernameField;
    JPasswordField loginPasswordField, registerPasswordField;
    ImageIcon scaledIcon;

    public LoginRegisterFrame() {
        setTitle("Quiz App - Login/Register");
        setSize(400, 450);  // Set window size (increased height for spacing)
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // Center on screen

        // Load and scale logo image from resources
        ImageIcon logoIcon = new ImageIcon("resources/logo.png");
        Image scaled = logoIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        scaledIcon = new ImageIcon(scaled);
        setIconImage(scaled);  // Set application icon (visible in taskbar)

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);  // Container to hold both login and register panels

        // Initialize UI panels
        createLoginPanel();
        createRegisterPanel();

        // Add panels to main panel
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(registerPanel, "Register");

        // Add main panel to the frame
        add(mainPanel);
        cardLayout.show(mainPanel, "Login");  // Show login panel initially
        setVisible(true);
    }

    /**
     * Creates and sets up the login form UI components.
     */
    private void createLoginPanel() {
        loginPanel = new JPanel(null);  // Using absolute positioning

        // Logo at top center
        JLabel logoLabel = new JLabel(scaledIcon);
        logoLabel.setBounds(150, 10, 100, 100);
        loginPanel.add(logoLabel);

        // Login title
        JLabel title = new JLabel("Login", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(100, 110, 200, 30);
        loginPanel.add(title);

        // Username input
        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 160, 80, 25);
        loginPanel.add(userLabel);

        loginUsernameField = new JTextField();
        loginUsernameField.setBounds(150, 160, 180, 25);
        loginPanel.add(loginUsernameField);

        // Password input
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 200, 80, 25);
        loginPanel.add(passLabel);

        loginPasswordField = new JPasswordField();
        loginPasswordField.setBounds(150, 200, 180, 25);
        loginPanel.add(loginPasswordField);

        // Login button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(80, 260, 100, 30);
        loginPanel.add(loginBtn);

        // Switch to register panel
        JButton switchToRegister = new JButton("Register");
        switchToRegister.setBounds(200, 260, 100, 30);
        loginPanel.add(switchToRegister);

        // Action listeners
        loginBtn.addActionListener(e -> login());
        switchToRegister.addActionListener(e -> cardLayout.show(mainPanel, "Register"));
    }

    /**
     * Creates and sets up the registration form UI components.
     */
    private void createRegisterPanel() {
        registerPanel = new JPanel(null);  // Using absolute positioning

        // Logo
        JLabel logoLabel = new JLabel(scaledIcon);
        logoLabel.setBounds(150, 10, 100, 100);
        registerPanel.add(logoLabel);

        // Register title
        JLabel title = new JLabel("Register", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(100, 110, 200, 30);
        registerPanel.add(title);

        // Username input
        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 160, 80, 25);
        registerPanel.add(userLabel);

        registerUsernameField = new JTextField();
        registerUsernameField.setBounds(150, 160, 180, 25);
        registerPanel.add(registerUsernameField);

        // Password input
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 200, 80, 25);
        registerPanel.add(passLabel);

        registerPasswordField = new JPasswordField();
        registerPasswordField.setBounds(150, 200, 180, 25);
        registerPanel.add(registerPasswordField);

        // Register button
        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(80, 260, 100, 30);
        registerPanel.add(registerBtn);

        // Switch to login panel
        JButton switchToLogin = new JButton("Login");
        switchToLogin.setBounds(200, 260, 100, 30);
        registerPanel.add(switchToLogin);

        // Action listeners
        registerBtn.addActionListener(e -> register());
        switchToLogin.addActionListener(e -> cardLayout.show(mainPanel, "Login"));
    }

    /**
     * Handles login logic: checks credentials in the database and navigates to dashboard if valid.
     */
    void login() {
        String user = loginUsernameField.getText();
        String pass = new String(loginPasswordField.getPassword());

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            pst.setString(1, user);
            pst.setString(2, pass);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();  // Close login/register window
                new DashboardFrame(rs.getInt("id"), user).setVisible(true);  // Open dashboard
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username/password");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Handles user registration: checks for existing usernames, then inserts new user.
     */
    void register() {
        String user = registerUsernameField.getText().trim();
        String pass = new String(registerPasswordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password cannot be empty!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            // Check if username already exists
            PreparedStatement check = con.prepareStatement("SELECT * FROM users WHERE username=?");
            check.setString(1, user);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }

            // Insert new user into database
            PreparedStatement pst = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)");
            pst.setString(1, user);
            pst.setString(2, pass);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration successful! You can now login.");
            cardLayout.show(mainPanel, "Login");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
