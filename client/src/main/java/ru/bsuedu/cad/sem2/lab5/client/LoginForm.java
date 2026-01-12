package ru.bsuedu.cad.sem2.lab5.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginButton;
    private JProgressBar progressBar;

    public LoginForm() {
        setTitle("Гостиничный комплекс «Весна» — Система управления");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Устанавливаем Nimbus Look and Feel для красивого интерфейса
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Если Nimbus не доступен, используем системный
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Основная панель с градиентным фоном
        JPanel mainPanel = new GradientPanel(new Color(33, 97, 140), new Color(12, 36, 58));
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        setContentPane(mainPanel);

        // Заголовок
        JLabel title = new JLabel("ГОСТИНИЧНЫЙ КОМПЛЕКС «ВЕСНА»");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(JLabel.CENTER);
        mainPanel.add(title, BorderLayout.NORTH);

        // Центральная панель с формой
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(new CompoundBorder(
            new LineBorder(new Color(255, 255, 255, 50), 1),
            new EmptyBorder(25, 25, 25, 25)
        ));

        // Подзаголовок
        JLabel subtitle = new JLabel("СИСТЕМА УПРАВЛЕНИЯ БРОНИРОВАНИЯМИ");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(200, 220, 240));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(subtitle);
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Панель с полями ввода
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Поле логина
        JLabel userLabel = new JLabel("Логин:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(userLabel, gbc);

        usernameField = createStyledTextField("Введите логин...");
        gbc.gridx = 1;
        inputPanel.add(usernameField, gbc);

        // Поле пароля
        JLabel passLabel = new JLabel("Пароль:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(passLabel, gbc);

        passwordField = createStyledPasswordField();
        gbc.gridx = 1;
        inputPanel.add(passwordField, gbc);

        // Тестовые пользователи
        JLabel testUsers = new JLabel("<html><div style='text-align: center; color: #a0c8ff;'>"
                + "Тестовые учетные записи:<br/>"
                + "• <b>reception</b> (сотрудник рецепции)<br/>"
                + "• <b>guest</b> (гость)<br/>"
                + "• <b>manager</b> (управляющий)<br/>"
                + "<small>Пароль для всех: <b>password</b></small>"
                + "</div></html>");
        testUsers.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        inputPanel.add(testUsers, gbc);

        formPanel.add(inputPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Прогресс бар
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(76, 175, 80));
        formPanel.add(progressBar);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Статус
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(255, 183, 77));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(statusLabel);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);

        // Кнопка тестовых данных
        JButton testButton = createStyledButton("ТЕСТОВЫЕ ДАННЫЕ", new Color(255, 152, 0));
        testButton.addActionListener(e -> {
            usernameField.setText("reception");
            passwordField.setText("password");
            statusLabel.setText(" ");
        });

        // Кнопка входа
        loginButton = createStyledButton("ВОЙТИ В СИСТЕМУ", new Color(33, 150, 243));
        loginButton.addActionListener(this::doLogin);

        buttonPanel.add(testButton);
        buttonPanel.add(loginButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Назначаем Enter для кнопки входа
        getRootPane().setDefaultButton(loginButton);

        // Фокус на поле логина
        SwingUtilities.invokeLater(() -> usernameField.requestFocus());
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(100, 150, 200), 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        field.setBackground(new Color(255, 255, 255, 220));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(100, 150, 200), 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        field.setBackground(new Color(255, 255, 255, 220));
        return field;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
            new LineBorder(color.darker(), 1),
            new EmptyBorder(12, 25, 12, 25)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Эффект при наведении
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    private void doLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            showError("Введите логин");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Введите пароль");
            passwordField.requestFocus();
            return;
        }

        String encodedAuth = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes());

        // Показываем прогресс
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        progressBar.setString("Проверка подключения...");
        loginButton.setEnabled(false);

        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> {
                    progressBar.setString("Проверка сервера...");
                });

                if (!isServerAvailable()) {
                    SwingUtilities.invokeLater(() -> {
                        showError("Сервер недоступен. Проверьте запуск сервера.");
                        resetLoginButton();
                    });
                    return;
                }

                SwingUtilities.invokeLater(() -> {
                    progressBar.setString("Проверка учетных данных...");
                });

                if (!testAuthentication(encodedAuth)) {
                    SwingUtilities.invokeLater(() -> {
                        showError("Неверный логин или пароль");
                        resetLoginButton();
                    });
                    return;
                }

                SwingUtilities.invokeLater(() -> {
                    progressBar.setString("Загрузка системы...");
                    statusLabel.setText("Успешная аутентификация!");
                    statusLabel.setForeground(new Color(76, 175, 80));
                });

                Thread.sleep(500); // Небольшая задержка для визуального эффекта

                SwingUtilities.invokeLater(() -> {
                    BookingManagerForm mainForm = new BookingManagerForm(encodedAuth, username);
                    mainForm.setVisible(true);
                    dispose();
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showError("Ошибка: " + ex.getMessage());
                    resetLoginButton();
                });
            }
        }).start();
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(new Color(244, 67, 54));
    }

    private void resetLoginButton() {
        progressBar.setVisible(false);
        progressBar.setIndeterminate(false);
        loginButton.setEnabled(true);
        passwordField.setText("");
        passwordField.requestFocus();
    }

    private boolean isServerAvailable() {
        try {
            URL url = new URL("http://localhost:8080/api/test");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            return conn.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean testAuthentication(String encodedAuth) {
        try {
            URL url = new URL("http://localhost:8080/api/auth-test");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + encodedAuth);
            conn.setConnectTimeout(3000);
            return conn.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    // Класс для градиентного фона
    class GradientPanel extends JPanel {
        private Color startColor;
        private Color endColor;
        
        public GradientPanel(Color startColor, Color endColor) {
            this.startColor = startColor;
            this.endColor = endColor;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, startColor, 0, h, endColor);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}