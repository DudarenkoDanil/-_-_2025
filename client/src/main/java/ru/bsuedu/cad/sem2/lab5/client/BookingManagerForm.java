package ru.bsuedu.cad.sem2.lab5.client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.json.JSONArray;
import org.json.JSONObject;

public class BookingManagerForm extends JFrame {

    private final String authHeader;
    private final String currentUser;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel statusBar;
    private JComboBox<String> filterCombo;
    private JTextField searchField;
    private JLabel userInfoLabel;

    public BookingManagerForm(String authHeader, String username) {
        this.authHeader = authHeader;
        this.currentUser = username;

        initUI();
        loadBookings();
        updateUserInfo();
    }

    private void initUI() {
        setTitle("ГК «Весна» — Система управления бронированиями");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Устанавливаем красивый LookAndFeel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Используем системный по умолчанию
        }

        // Главная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 248, 250));
        setContentPane(mainPanel);

        // Верхняя панель - заголовок и пользователь
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Центральная панель с таблицей
        JPanel centerPanel = createCenterPanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Панель инструментов
        JPanel toolPanel = createToolPanel();
        mainPanel.add(toolPanel, BorderLayout.WEST);

        // Статус бар
        statusBar = new JLabel("Готово");
        statusBar.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
            new EmptyBorder(5, 10, 5, 10)
        ));
        statusBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mainPanel.add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(33, 97, 140));
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Заголовок
        JLabel title = new JLabel("УПРАВЛЕНИЕ БРОНИРОВАНИЯМИ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        panel.add(title, BorderLayout.WEST);

        // Информация о пользователе
        userInfoLabel = new JLabel();
        userInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userInfoLabel.setForeground(new Color(200, 220, 240));
        panel.add(userInfoLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(Color.WHITE);

        // Панель фильтров
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setBackground(Color.WHITE);

        JLabel filterLabel = new JLabel("Фильтр:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        filterCombo = new JComboBox<>(new String[]{"Все", "Активные", "Отмененные", "Завершенные"});
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterCombo.addActionListener(e -> filterTable());

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setToolTipText("Поиск по имени гостя или типу номера");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filterTable(); }
            public void removeUpdate(DocumentEvent e) { filterTable(); }
            public void insertUpdate(DocumentEvent e) { filterTable(); }
        });

        JButton clearFilterBtn = new JButton("Сбросить");
        clearFilterBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearFilterBtn.addActionListener(e -> {
            filterCombo.setSelectedIndex(0);
            searchField.setText("");
        });

        filterPanel.add(filterLabel);
        filterPanel.add(filterCombo);
        filterPanel.add(new JLabel("Поиск:"));
        filterPanel.add(searchField);
        filterPanel.add(clearFilterBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Таблица
        String[] columns = {"ID", "Имя гостя", "Тип номера", "Дата заезда", "Дата выезда", "Статус", "Действия"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Только колонка "Действия" редактируемая
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Long.class : String.class;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new CustomTableCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        // Панель статистики
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(new MatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
        
        JLabel statsLabel = new JLabel("Всего: 0 | Активных: 0 | Отменено: 0");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(100, 100, 100));
        statsPanel.add(statsLabel);
        
        panel.add(statsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createToolPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(Color.WHITE);

        JLabel toolsLabel = new JLabel("Панель управления");
        toolsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        toolsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(toolsLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Кнопки
        String[] buttons = {
            "Обновить список", "Новое бронирование", "Редактировать", 
            "Удалить", "Экспорт в CSV", "Статистика"
        };
        
        Color[] colors = {
            new Color(76, 175, 80), new Color(33, 150, 243), new Color(255, 152, 0),
            new Color(244, 67, 54), new Color(156, 39, 176), new Color(0, 150, 136)
        };

        for (int i = 0; i < buttons.length; i++) {
            JButton btn = createToolButton(buttons[i], colors[i]);
            panel.add(btn);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            switch (buttons[i]) {
                case "Обновить список": 
                    btn.addActionListener(e -> loadBookings()); 
                    break;
                case "Новое бронирование": 
                    btn.addActionListener(e -> showAddDialog()); 
                    break;
                case "Редактировать": 
                    btn.addActionListener(e -> editSelectedBooking()); 
                    break;
                case "Удалить": 
                    btn.addActionListener(e -> deleteSelectedBooking()); 
                    break;
                case "Экспорт в CSV": 
                    btn.addActionListener(e -> exportToCSV()); 
                    break;
                case "Статистика": 
                    btn.addActionListener(e -> showStatistics()); 
                    break;
            }
        }

        panel.add(Box.createVerticalGlue());

        // Кнопка выхода
        JButton logoutBtn = new JButton("Выйти");
        logoutBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutBtn.setBackground(new Color(189, 189, 189));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите выйти из системы?",
                "Подтверждение выхода",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                // Предполагается, что LoginForm существует
                new LoginForm().setVisible(true);
                dispose();
            }
        });
        panel.add(logoutBtn);

        return panel;
    }

    private JButton createToolButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
            new LineBorder(color.darker(), 1),
            new EmptyBorder(10, 15, 10, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 40));
        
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

    private void updateUserInfo() {
        userInfoLabel.setText("Пользователь: " + currentUser + " | " + getCurrentDateTime());
    }

    private String getCurrentDateTime() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    private void loadBookings() {
        setStatus("Загрузка данных...", new Color(33, 150, 243));
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    URL url = new URL("http://localhost:8080/api/bookings");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("Authorization", "Basic " + authHeader);
                    conn.setRequestProperty("Accept", "application/json");

                    int responseCode = conn.getResponseCode();
                    if (responseCode == 200) {
                        BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                        reader.close();

                        JSONArray bookings = new JSONArray(response.toString());
                        SwingUtilities.invokeLater(() -> updateTable(bookings));
                    } else {
                        SwingUtilities.invokeLater(() -> 
                            showError("Ошибка загрузки: " + responseCode));
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> 
                        showError("Ошибка соединения: " + e.getMessage()));
                }
                return null;
            }
            
            @Override
            protected void done() {
                setStatus("Готово", new Color(76, 175, 80));
                updateUserInfo();
            }
        };
        worker.execute();
    }

    private void updateTable(JSONArray bookings) {
        tableModel.setRowCount(0);
        for (int i = 0; i < bookings.length(); i++) {
            JSONObject booking = bookings.getJSONObject(i);
            tableModel.addRow(new Object[]{
                booking.getLong("id"),
                booking.getString("guestName"),
                booking.getString("roomType"),
                booking.getString("checkInDate"),
                booking.getString("checkOutDate"),
                booking.getString("bookingStatus"),
                "Действия"
            });
        }
        setStatus("Загружено " + bookings.length() + " записей", new Color(76, 175, 80));
    }

    private void showAddDialog() {
        BookingDialog dialog = new BookingDialog(this, "Добавить новое бронирование", null);
        if (dialog.showDialog()) {
            addBooking(dialog.getBookingData());
        }
    }

    private void editSelectedBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Выберите бронирование для редактирования");
            return;
        }

        Long id = (Long) table.getValueAt(selectedRow, 0);
        
        SwingWorker<JSONObject, Void> worker = new SwingWorker<JSONObject, Void>() {
            @Override
            protected JSONObject doInBackground() throws Exception {
                try {
                    URL url = new URL("http://localhost:8080/api/bookings/" + id);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("Authorization", "Basic " + authHeader);
                    conn.setRequestProperty("Accept", "application/json");

                    int responseCode = conn.getResponseCode();
                    if (responseCode == 200) {
                        BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                        reader.close();
                        
                        return new JSONObject(response.toString());
                    } else {
                        SwingUtilities.invokeLater(() -> 
                            showError("Ошибка загрузки: " + responseCode));
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> 
                        showError("Ошибка соединения: " + e.getMessage()));
                }
                return null;
            }
            
            @Override
            protected void done() {
                try {
                    JSONObject booking = get();
                    if (booking != null) {
                        BookingDialog dialog = new BookingDialog(BookingManagerForm.this, 
                            "Редактировать бронирование", booking);
                        if (dialog.showDialog()) {
                            updateBooking(id, dialog.getBookingData());
                        }
                    }
                } catch (Exception e) {
                    showError("Ошибка: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void addBooking(JSONObject bookingData) {
        setStatus("Добавление бронирования...", new Color(255, 152, 0));
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    URL url = new URL("http://localhost:8080/api/bookings");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Authorization", "Basic " + authHeader);
                    conn.setRequestProperty("Content-Type", "application/json; utf-8");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setDoOutput(true);

                    try (OutputStream os = conn.getOutputStream()) {
                        byte[] input = bookingData.toString().getBytes(StandardCharsets.UTF_8);
                        os.write(input, 0, input.length);
                    }

                    int responseCode = conn.getResponseCode();
                    SwingUtilities.invokeLater(() -> {
                        if (responseCode == 200) {
                            showSuccess("Бронирование успешно добавлено");
                            loadBookings();
                        } else if (responseCode == 401) {
                            showError("Ошибка авторизации: неверные учетные данные");
                        } else if (responseCode == 400) {
                            showError("Некорректные данные бронирования");
                        } else {
                            showError("Ошибка добавления: " + responseCode);
                        }
                    });
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> 
                        showError("Ошибка сети: " + e.getMessage()));
                }
                return null;
            }
        };
        worker.execute();
    }

    private void updateBooking(Long id, JSONObject bookingData) {
        setStatus("Обновление бронирования...", new Color(255, 152, 0));
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    URL url = new URL("http://localhost:8080/api/bookings/" + id);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("PUT");
                    conn.setRequestProperty("Authorization", "Basic " + authHeader);
                    conn.setRequestProperty("Content-Type", "application/json; utf-8");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setDoOutput(true);

                    try (OutputStream os = conn.getOutputStream()) {
                        byte[] input = bookingData.toString().getBytes(StandardCharsets.UTF_8);
                        os.write(input, 0, input.length);
                    }

                    int responseCode = conn.getResponseCode();
                    SwingUtilities.invokeLater(() -> {
                        if (responseCode == 200) {
                            showSuccess("Бронирование успешно обновлено");
                            loadBookings();
                        } else if (responseCode == 404) {
                            showError("Бронирование не найдено");
                        } else if (responseCode == 403) {
                            showError("У вас нет прав для обновления этого бронирования");
                        } else {
                            showError("Ошибка обновления: " + responseCode);
                        }
                    });
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> 
                        showError("Ошибка сети: " + e.getMessage()));
                }
                return null;
            }
        };
        worker.execute();
    }

    private void deleteSelectedBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Выберите бронирование для удаления");
            return;
        }

        Long id = (Long) table.getValueAt(selectedRow, 0);
        String guestName = (String) table.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Подтверждение удаления</b><br/>"
            + "Вы действительно хотите удалить бронирование?<br/>"
            + "ID: " + id + "<br/>"
            + "Гость: " + guestName + "</html>",
            "Удаление бронирования",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            deleteBooking(id);
        }
    }

    private void deleteBooking(Long id) {
        setStatus("Удаление бронирования...", new Color(244, 67, 54));
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    URL url = new URL("http://localhost:8080/api/bookings/" + id);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("DELETE");
                    conn.setRequestProperty("Authorization", "Basic " + authHeader);

                    int responseCode = conn.getResponseCode();
                    SwingUtilities.invokeLater(() -> {
                        if (responseCode == 204) {
                            showSuccess("Бронирование успешно удалено");
                            loadBookings();
                        } else if (responseCode == 403) {
                            showError("У вас нет прав для удаления");
                        } else if (responseCode == 404) {
                            showError("Бронирование не найдено");
                        } else {
                            showError("Ошибка удаления: " + responseCode);
                        }
                    });
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> 
                        showError("Ошибка сети: " + e.getMessage()));
                }
                return null;
            }
        };
        worker.execute();
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        String filter = (String) filterCombo.getSelectedItem();
        
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        
        if (!searchText.isEmpty() || !filter.equals("Все")) {
            RowFilter<DefaultTableModel, Integer> rowFilter = new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    boolean include = true;
                    
                    // Фильтрация по статусу
                    if (!filter.equals("Все")) {
                        String status = (String) entry.getValue(5);
                        switch (filter) {
                            case "Активные":
                                include = "ACTIVE".equals(status);
                                break;
                            case "Отмененные":
                                include = "CANCELLED".equals(status);
                                break;
                            case "Завершенные":
                                include = "COMPLETED".equals(status);
                                break;
                        }
                    }
                    
                    // Поиск по тексту
                    if (!searchText.isEmpty() && include) {
                        String guestName = ((String) entry.getValue(1)).toLowerCase();
                        String roomType = ((String) entry.getValue(2)).toLowerCase();
                        include = guestName.contains(searchText) || roomType.contains(searchText);
                    }
                    
                    return include;
                }
            };
            sorter.setRowFilter(rowFilter);
        } else {
            sorter.setRowFilter(null);
        }
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт в CSV");
        fileChooser.setSelectedFile(new File("бронирования_" + 
            LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
                // Заголовки
                for (int i = 0; i < table.getColumnCount() - 1; i++) {
                    writer.print(table.getColumnName(i));
                    if (i < table.getColumnCount() - 2) writer.print(";");
                }
                writer.println();
                
                // Данные
                for (int i = 0; i < table.getRowCount(); i++) {
                    for (int j = 0; j < table.getColumnCount() - 1; j++) {
                        Object value = table.getValueAt(i, j);
                        writer.print(value != null ? value.toString() : "");
                        if (j < table.getColumnCount() - 2) writer.print(";");
                    }
                    writer.println();
                }
                
                showSuccess("Данные экспортированы в " + file.getName());
            } catch (Exception e) {
                showError("Ошибка экспорта: " + e.getMessage());
            }
        }
    }

    private void showStatistics() {
        int total = table.getRowCount();
        int active = 0, cancelled = 0, completed = 0;
        
        for (int i = 0; i < total; i++) {
            String status = (String) table.getValueAt(i, 5);
            if ("ACTIVE".equals(status)) {
                active++;
            } else if ("CANCELLED".equals(status)) {
                cancelled++;
            } else if ("COMPLETED".equals(status)) {
                completed++;
            }
        }
        
        String message = "<html><div style='font-size: 14px;'>"
            + "<h3>Статистика бронирований</h3>"
            + "<table border='0' cellpadding='5'>"
            + "<tr><td><b>Всего записей:</b></td><td>" + total + "</td></tr>"
            + "<tr><td><b>Активных:</b></td><td>" + active + " (" + (total > 0 ? (active*100/total) : 0) + "%)</td></tr>"
            + "<tr><td><b>Отмененных:</b></td><td>" + cancelled + " (" + (total > 0 ? (cancelled*100/total) : 0) + "%)</td></tr>"
            + "<tr><td><b>Завершенных:</b></td><td>" + completed + " (" + (total > 0 ? (completed*100/total) : 0) + "%)</td></tr>"
            + "</table></div></html>";
        
        JOptionPane.showMessageDialog(this, message, "Статистика", JOptionPane.INFORMATION_MESSAGE);
    }

    // Вспомогательные методы для уведомлений
    private void setStatus(String message, Color color) {
        statusBar.setText(message);
        statusBar.setForeground(color);
    }

    private void showSuccess(String message) {
        setStatus(message, new Color(76, 175, 80));
        JOptionPane.showMessageDialog(this, message, "Успех", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        setStatus(message, new Color(244, 67, 54));
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        setStatus(message, new Color(255, 152, 0));
        JOptionPane.showMessageDialog(this, message, "Предупреждение", JOptionPane.WARNING_MESSAGE);
    }

    // Классы для кастомного рендеринга таблицы
    class CustomTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (column == 5) { // Колонка статуса
                String status = (String) value;
                if ("ACTIVE".equals(status)) {
                    c.setForeground(new Color(76, 175, 80));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if ("CANCELLED".equals(status)) {
                    c.setForeground(new Color(244, 67, 54));
                } else if ("COMPLETED".equals(status)) {
                    c.setForeground(new Color(33, 150, 243));
                }
            }
            
            // Чередование цветов строк
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? new Color(255, 255, 255) : new Color(248, 248, 248));
            }
            
            // Центрирование текста
            setHorizontalAlignment(column == 0 ? CENTER : LEFT);
            
            return c;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setText("Действия");
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setBackground(new Color(33, 150, 243));
            setForeground(Color.WHITE);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int row;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Действия");
            button.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            button.setBackground(new Color(33, 150, 243));
            button.setForeground(Color.WHITE);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            button.addActionListener(e -> {
                fireEditingStopped();
                showActionMenu(row);
            });
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            return button;
        }
        
        public Object getCellEditorValue() {
            return "Действия";
        }
        
        private void showActionMenu(int row) {
            Long id = (Long) table.getValueAt(row, 0);
            String guestName = (String) table.getValueAt(row, 1);
            
            JPopupMenu menu = new JPopupMenu();
            
            JMenuItem editItem = new JMenuItem("Редактировать");
            editItem.addActionListener(e -> editSelectedBooking());
            
            JMenuItem deleteItem = new JMenuItem("Удалить");
            deleteItem.addActionListener(e -> deleteSelectedBooking());
            
            JMenuItem viewItem = new JMenuItem("Просмотреть детали");
            viewItem.addActionListener(e -> {
                String details = "<html><b>Детали бронирования</b><br/>"
                    + "ID: " + id + "<br/>"
                    + "Гость: " + guestName + "<br/>"
                    + "Тип номера: " + table.getValueAt(row, 2) + "<br/>"
                    + "Заезд: " + table.getValueAt(row, 3) + "<br/>"
                    + "Выезд: " + table.getValueAt(row, 4) + "<br/>"
                    + "Статус: " + table.getValueAt(row, 5) + "</html>";
                JOptionPane.showMessageDialog(BookingManagerForm.this, details, "Детали", JOptionPane.INFORMATION_MESSAGE);
            });
            
            menu.add(viewItem);
            menu.addSeparator();
            menu.add(editItem);
            menu.add(deleteItem);
            
            menu.show(table, table.getCellRect(row, 6, true).x, 
                table.getCellRect(row, 6, true).y + table.getRowHeight());
        }
    }

    // Диалог для добавления/редактирования бронирования
    class BookingDialog extends JDialog {
        private JSONObject result;
        private boolean confirmed = false;
        
        private JTextField guestNameField;
        private JComboBox<String> roomTypeCombo;
        private JFormattedTextField checkInField;
        private JFormattedTextField checkOutField;
        private JComboBox<String> statusCombo;
        
        public BookingDialog(Frame owner, String title, JSONObject existingData) {
            super(owner, title, true);
            initComponents(existingData);
        }
        
        private void initComponents(JSONObject existingData) {
            setSize(500, 400);
            setLocationRelativeTo(getOwner());
            setLayout(new BorderLayout(10, 10));
            
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            
            // Имя гостя
            JLabel nameLabel = new JLabel("Имя гостя:*");
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(nameLabel, gbc);
            
            guestNameField = new JTextField(20);
            guestNameField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            gbc.gridx = 1;
            formPanel.add(guestNameField, gbc);
            
            // Тип номера
            JLabel roomLabel = new JLabel("Тип номера:*");
            roomLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(roomLabel, gbc);
            
            roomTypeCombo = new JComboBox<>(new String[]{"Стандарт", "Люкс", "Делюкс", "Президентский"});
            roomTypeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            gbc.gridx = 1;
            formPanel.add(roomTypeCombo, gbc);
            
            // Дата заезда
            JLabel checkInLabel = new JLabel("Дата заезда:*");
            checkInLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(checkInLabel, gbc);
            
            checkInField = new JFormattedTextField();
            checkInField.setValue(LocalDate.now().plusDays(1));
            checkInField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            gbc.gridx = 1;
            formPanel.add(checkInField, gbc);
            
            // Дата выезда
            JLabel checkOutLabel = new JLabel("Дата выезда:*");
            checkOutLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridx = 0; gbc.gridy = 3;
            formPanel.add(checkOutLabel, gbc);
            
            checkOutField = new JFormattedTextField();
            checkOutField.setValue(LocalDate.now().plusDays(3));
            checkOutField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            gbc.gridx = 1;
            formPanel.add(checkOutField, gbc);
            
            // Статус
            JLabel statusLabel = new JLabel("Статус:");
            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridx = 0; gbc.gridy = 4;
            formPanel.add(statusLabel, gbc);
            
            statusCombo = new JComboBox<>(new String[]{"ACTIVE", "CANCELLED", "COMPLETED"});
            statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            gbc.gridx = 1;
            formPanel.add(statusCombo, gbc);
            
            add(formPanel, BorderLayout.CENTER);
            
            // Кнопки
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            JButton cancelBtn = new JButton("Отмена");
            JButton saveBtn = new JButton("Сохранить");
            
            cancelBtn.addActionListener(e -> {
                confirmed = false;
                dispose();
            });
            
            saveBtn.addActionListener(e -> {
                if (validateData()) {
                    result = createBookingData();
                    confirmed = true;
                    dispose();
                }
            });
            
            buttonPanel.add(cancelBtn);
            buttonPanel.add(saveBtn);
            add(buttonPanel, BorderLayout.SOUTH);
            
            // Заполняем данные, если редактирование
            if (existingData != null) {
                guestNameField.setText(existingData.optString("guestName", ""));
                
                String roomType = existingData.optString("roomType", "Стандарт");
                roomTypeCombo.setSelectedItem(roomType);
                
                try {
                    LocalDate checkIn = LocalDate.parse(existingData.optString("checkInDate"));
                    checkInField.setValue(checkIn);
                    
                    LocalDate checkOut = LocalDate.parse(existingData.optString("checkOutDate"));
                    checkOutField.setValue(checkOut);
                } catch (Exception e) {
                    // Оставляем значения по умолчанию
                }
                
                String status = existingData.optString("bookingStatus", "ACTIVE");
                statusCombo.setSelectedItem(status);
            }
            
            getRootPane().setDefaultButton(saveBtn);
        }
        
        private boolean validateData() {
            if (guestNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите имя гостя", "Ошибка", JOptionPane.ERROR_MESSAGE);
                guestNameField.requestFocus();
                return false;
            }
            
            try {
                LocalDate checkIn = (LocalDate) checkInField.getValue();
                LocalDate checkOut = (LocalDate) checkOutField.getValue();
                
                if (checkIn == null || checkOut == null) {
                    JOptionPane.showMessageDialog(this, "Введите корректные даты", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                
                if (checkIn.isBefore(LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "Дата заезда не может быть в прошлом", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                
                if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
                    JOptionPane.showMessageDialog(this, "Дата выезда должна быть позже даты заезда", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Некорректный формат даты", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            return true;
        }
        
        private JSONObject createBookingData() {
            JSONObject data = new JSONObject();
            data.put("guestName", guestNameField.getText().trim());
            data.put("roomType", roomTypeCombo.getSelectedItem());
            data.put("checkInDate", ((LocalDate) checkInField.getValue()).toString());
            data.put("checkOutDate", ((LocalDate) checkOutField.getValue()).toString());
            data.put("bookingStatus", statusCombo.getSelectedItem());
            return data;
        }
        
        public boolean showDialog() {
            setVisible(true);
            return confirmed;
        }
        
        public JSONObject getBookingData() {
            return result;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Для тестирования формы
            String authHeader = "dXNlcjpwYXNzd29yZA=="; // "user:password" в Base64
            String username = "Администратор";
            new BookingManagerForm(authHeader, username).setVisible(true);
        });
    }
}