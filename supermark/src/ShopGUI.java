import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс Графический интерфейс для модели магазина
 * Обеспечивает визуальное взаимодействие пользователя с программой
 */
public class ShopGUI extends JFrame {
    // ==================== ПЕРЕМЕННЫЕ ====================
    
    private Simulation simulation;      // объект моделирования
    private Store store;                // магазин
    private Statistics statistics;      // статистика
    private Timer simulationTimer;      // таймер для пошагового выполнения
    private int currentDay;             // текущий день моделирования
    private boolean isRunning;          // флаг работы моделирования
    
    // ПАРАМЕТРЫ МОДЕЛИРОВАНИЯ (значения по умолчанию)
    private int numCashiers = 3;        
    private int maxQueueLength = 8;     
    private double stepMinutes = 30;    
    private double minArrival = 0;      
    private double maxArrival = 7;      
    private double minService = 1;      
    private double maxService = 7;      
    private double minAmount = 30;      
    private double maxAmount = 9000;    
    private boolean isSupermarket = true;   
    private boolean hasAdvertising = false; 
    private double discountPercent = 0;     
    
    // ПРЕДУСТАНОВЛЕННЫЕ НАБОРЫ ПАРАМЕТРОВ
    private final String[] PRESET_NAMES = {"Быстрый (3 кассы)", "Средний (5 касс)", "Крупный (7 касс)", "Магазин (1 касса)"};
    
    // КОМПОНЕНТЫ ИНТЕРФЕЙСА
    private JPanel rightPanel;              
    private CardLayout rightCardLayout;     
    private JTextArea logArea;              
    private JTextArea statsArea;            
    private JLabel statusLabel;             
    private JProgressBar progressBar;       
    
    // ТАБЛИЦЫ
    private JTable cashiersTable;               
    private DefaultTableModel cashiersModel;    
    
    // ПОЛЯ ВВОДА ПАРАМЕТРОВ (теперь нередактируемые или выпадающие списки)
    private JComboBox<String> cmbPreset;        // выпадающий список предустановок
    private JLabel lblCashiers;                 // отображение количества кассиров
    private JLabel lblQueueLength;              // отображение длины очереди
    private JLabel lblStep;                     // отображение шага
    private JLabel lblMinArrival;               
    private JLabel lblMaxArrival;               
    private JLabel lblMinService;               
    private JLabel lblMaxService;               
    private JLabel lblMinAmount;                
    private JLabel lblMaxAmount;                
    private JCheckBox chkSupermarket;           
    private JCheckBox chkAdvertising;           
    private JComboBox<String> cmbDiscount;      // выпадающий список скидок
    
    // ==================== КОНСТРУКТОР ====================
    public ShopGUI() {
        initComponents();
        initSimulation();
    }
    
    // ==================== ИНИЦИАЛИЗАЦИЯ КОМПОНЕНТОВ ====================
    private void initComponents() {
        setTitle("МОДЕЛЬ РАБОТЫ МАГАЗИНА / СУПЕРМАРКЕТА");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setDividerLocation(250);
        mainSplitPane.setDividerSize(5);
        
        JPanel leftMenuPanel = createLeftMenuPanel();
        mainSplitPane.setLeftComponent(leftMenuPanel);
        
        rightCardLayout = new CardLayout();
        rightPanel = new JPanel(rightCardLayout);
        rightPanel.setBackground(new Color(240, 248, 255));
        
        rightPanel.add(createWelcomePanel(), "WELCOME");
        rightPanel.add(createSettingsPanel(), "SETTINGS");
        rightPanel.add(createSimulationPanel(), "SIMULATION");
        rightPanel.add(createStatsPanel(), "STATS");
        rightPanel.add(createCashiersPanel(), "CASHIERS");
        
        mainSplitPane.setRightComponent(rightPanel);
        
        add(mainSplitPane, BorderLayout.CENTER);
        
        statusLabel = new JLabel(" Готов к работе. Настройте параметры и запустите моделирование");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        add(statusLabel, BorderLayout.SOUTH);
        
        rightCardLayout.show(rightPanel, "WELCOME");
    }
    
    private JPanel createLeftMenuPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(50, 80, 120));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        
        JLabel menuTitle = new JLabel("М Е Н Ю");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        menuTitle.setForeground(Color.WHITE);
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(menuTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        JButton btnWelcome = createLeftMenuButton("ГЛАВНАЯ");
        JButton btnSettings = createLeftMenuButton("НАСТРОЙКИ");
        JButton btnStart = createLeftMenuButton("ЗАПУСК");
        JButton btnStats = createLeftMenuButton("СТАТИСТИКА");
        JButton btnCashiers = createLeftMenuButton("КАССИРЫ");
        JButton btnExit = createLeftMenuButton("ВЫХОД");
        
        panel.add(btnWelcome);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnSettings);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnStart);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnStats);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnCashiers);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(btnExit);
        
        panel.add(Box.createVerticalGlue());
        
        btnWelcome.addActionListener(e -> rightCardLayout.show(rightPanel, "WELCOME"));
        btnSettings.addActionListener(e -> rightCardLayout.show(rightPanel, "SETTINGS"));
        btnStart.addActionListener(e -> startSimulation());
        btnStats.addActionListener(e -> { updateStatsDisplay(); rightCardLayout.show(rightPanel, "STATS"); });
        btnCashiers.addActionListener(e -> { updateCashiersTable(); rightCardLayout.show(rightPanel, "CASHIERS"); });
        btnExit.addActionListener(e -> System.exit(0));
        
        return panel;
    }
    
    private JButton createLeftMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(220, 220, 220));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setMaximumSize(new Dimension(200, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(190, 190, 190));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(220, 220, 220));
            }
        });
        
        return button;
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setBackground(new Color(40, 80, 120));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        header.setLayout(new BorderLayout());
        
        JLabel title = new JLabel("МОДЕЛЬ РАБОТЫ МАГАЗИНА");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel subtitle = new JLabel("Имитационное моделирование очередей и обслуживания покупателей");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 220, 220));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);
        
        header.add(textPanel, BorderLayout.CENTER);
        
        return header;
    }
    
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        
        JPanel welcomeCard = new JPanel();
        welcomeCard.setLayout(new BoxLayout(welcomeCard, BoxLayout.Y_AXIS));
        welcomeCard.setBackground(Color.WHITE);
        welcomeCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 150, 200), 2),
            BorderFactory.createEmptyBorder(40, 60, 40, 60)
        ));
        
        JLabel title = new JLabel("ДОБРО ПОЖАЛОВАТЬ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(40, 80, 120));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Модель работы магазина / супермаркета");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitle.setForeground(new Color(80, 80, 100));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel desc = new JLabel("<html><center>Программа имитационного моделирования<br>" +
                                  "очередей и обслуживания покупателей<br><br>" +
                                  "Выберите пункт меню слева для начала работы</center></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(new Color(100, 100, 120));
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        welcomeCard.add(title);
        welcomeCard.add(Box.createRigidArea(new Dimension(0, 20)));
        welcomeCard.add(subtitle);
        welcomeCard.add(Box.createRigidArea(new Dimension(0, 30)));
        welcomeCard.add(desc);
        
        panel.add(welcomeCard);
        
        return panel;
    }
    
    /**
     * Панель настроек с ВЫБОРОМ параметров из списка
     */
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("ПАРАМЕТРЫ МОДЕЛИРОВАНИЯ"),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // ВЫБОР ПРЕДУСТАНОВЛЕННОГО НАБОРА
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Выберите режим:"), gbc);
        
        cmbPreset = new JComboBox<String>(PRESET_NAMES);
        cmbPreset.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        formPanel.add(cmbPreset, gbc);
        
        JButton btnApplyPreset = new JButton("Применить");
        btnApplyPreset.setBackground(new Color(200, 220, 200));
        btnApplyPreset.setForeground(Color.BLACK);
        gbc.gridx = 2;
        formPanel.add(btnApplyPreset, gbc);
        
        // РАЗДЕЛИТЕЛЬ
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)), gbc);
        
        // ОТОБРАЖЕНИЕ ПАРАМЕТРОВ (только для просмотра)
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Количество кассиров
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Количество кассиров (1-7):"), gbc);
        lblCashiers = new JLabel(String.valueOf(numCashiers));
        lblCashiers.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCashiers.setForeground(new Color(40, 80, 120));
        gbc.gridx = 1;
        formPanel.add(lblCashiers, gbc);
        
        // Макс. длина очереди
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Макс. длина очереди (5-8):"), gbc);
        lblQueueLength = new JLabel(String.valueOf(maxQueueLength));
        lblQueueLength.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblQueueLength.setForeground(new Color(40, 80, 120));
        gbc.gridx = 1;
        formPanel.add(lblQueueLength, gbc);
        
        // Шаг моделирования
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("Шаг моделирования (10-60 мин):"), gbc);
        lblStep = new JLabel(String.valueOf((int)stepMinutes));
        lblStep.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblStep.setForeground(new Color(40, 80, 120));
        gbc.gridx = 1;
        formPanel.add(lblStep, gbc);
        
        // Интервал прихода
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("Интервал прихода (мин):"), gbc);
        lblMinArrival = new JLabel(String.valueOf((int)minArrival) + " - " + String.valueOf((int)maxArrival));
        lblMinArrival.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMinArrival.setForeground(new Color(40, 80, 120));
        gbc.gridx = 1;
        formPanel.add(lblMinArrival, gbc);
        
        // Время обслуживания
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(new JLabel("Время обслуживания (мин):"), gbc);
        lblMinService = new JLabel(String.valueOf((int)minService) + " - " + String.valueOf((int)maxService));
        lblMinService.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMinService.setForeground(new Color(40, 80, 120));
        gbc.gridx = 1;
        formPanel.add(lblMinService, gbc);
        
        // Сумма покупки
        gbc.gridx = 0;
        gbc.gridy = 7;
        formPanel.add(new JLabel("Сумма покупки (руб):"), gbc);
        lblMinAmount = new JLabel(String.valueOf((int)minAmount) + " - " + String.valueOf((int)maxAmount));
        lblMinAmount.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMinAmount.setForeground(new Color(40, 80, 120));
        gbc.gridx = 1;
        formPanel.add(lblMinAmount, gbc);
        
        // Тип магазина
        gbc.gridx = 0;
        gbc.gridy = 8;
        formPanel.add(new JLabel("Тип магазина:"), gbc);
        chkSupermarket = new JCheckBox("Супермаркет (круглосуточно)", isSupermarket);
        chkSupermarket.setBackground(Color.WHITE);
        gbc.gridx = 1;
        formPanel.add(chkSupermarket, gbc);
        
        // Реклама
        gbc.gridx = 0;
        gbc.gridy = 9;
        formPanel.add(new JLabel("Реклама:"), gbc);
        chkAdvertising = new JCheckBox("Реклама (+7000 руб/день, +10% потока)", hasAdvertising);
        chkAdvertising.setBackground(Color.WHITE);
        gbc.gridx = 1;
        formPanel.add(chkAdvertising, gbc);
        
        // Скидка (выпадающий список)
        gbc.gridx = 0;
        gbc.gridy = 10;
        formPanel.add(new JLabel("Скидка (%):"), gbc);
        String[] discounts = {"0%", "3%", "5%", "7%", "10%", "15%", "20%"};
        cmbDiscount = new JComboBox<String>(discounts);
        cmbDiscount.setSelectedIndex(0);
        cmbDiscount.setPreferredSize(new Dimension(100, 30));
        gbc.gridx = 1;
        formPanel.add(cmbDiscount, gbc);
        
        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnSave = new JButton("СОХРАНИТЬ НАСТРОЙКИ");
        JButton btnReset = new JButton("СБРОСИТЬ");
        
        btnSave.setBackground(new Color(50, 120, 80));
        btnSave.setForeground(Color.BLACK);
        btnReset.setBackground(new Color(180, 180, 180));
        btnReset.setForeground(Color.BLACK);
        
        btnSave.addActionListener(e -> saveSettings());
        btnReset.addActionListener(e -> resetToDefault());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnReset);
        
        gbc.gridx = 0;
        gbc.gridy = 11;
        gbc.gridwidth = 3;
        formPanel.add(buttonPanel, gbc);
        
        // Действие для выбора предустановки
        btnApplyPreset.addActionListener(e -> applyPreset());
        
        panel.add(formPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Применение выбранной предустановки
     */
    private void applyPreset() {
        int selected = cmbPreset.getSelectedIndex();
        
        if (selected == 0) { // Быстрый (3 кассы)
            numCashiers = 3;
            maxQueueLength = 8;
            stepMinutes = 30;
            minArrival = 0;
            maxArrival = 5;
            minService = 1;
            maxService = 4;
            minAmount = 30;
            maxAmount = 5000;
        } else if (selected == 1) { // Средний (5 касс)
            numCashiers = 5;
            maxQueueLength = 8;
            stepMinutes = 30;
            minArrival = 0;
            maxArrival = 4;
            minService = 1;
            maxService = 5;
            minAmount = 50;
            maxAmount = 7000;
        } else if (selected == 2) { // Крупный (7 касс)
            numCashiers = 7;
            maxQueueLength = 8;
            stepMinutes = 30;
            minArrival = 0;
            maxArrival = 3;
            minService = 1;
            maxService = 6;
            minAmount = 100;
            maxAmount = 9000;
        } else if (selected == 3) { // Магазин (1 касса)
            numCashiers = 1;
            maxQueueLength = 5;
            stepMinutes = 30;
            minArrival = 0;
            maxArrival = 10;
            minService = 2;
            maxService = 8;
            minAmount = 30;
            maxAmount = 3000;
            chkSupermarket.setSelected(false);
        }
        
        // Обновляем отображение
        updateSettingsDisplay();
        JOptionPane.showMessageDialog(this, "Применён режим: " + PRESET_NAMES[selected], "Предустановка", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Обновление отображения параметров на панели
     */
    private void updateSettingsDisplay() {
        lblCashiers.setText(String.valueOf(numCashiers));
        lblQueueLength.setText(String.valueOf(maxQueueLength));
        lblStep.setText(String.valueOf((int)stepMinutes));
        lblMinArrival.setText(String.valueOf((int)minArrival) + " - " + String.valueOf((int)maxArrival));
        lblMinService.setText(String.valueOf((int)minService) + " - " + String.valueOf((int)maxService));
        lblMinAmount.setText(String.valueOf((int)minAmount) + " - " + String.valueOf((int)maxAmount));
    }
    
    /**
     * Сброс к параметрам по умолчанию
     */
    private void resetToDefault() {
        numCashiers = 3;
        maxQueueLength = 8;
        stepMinutes = 30;
        minArrival = 0;
        maxArrival = 7;
        minService = 1;
        maxService = 7;
        minAmount = 30;
        maxAmount = 9000;
        isSupermarket = true;
        hasAdvertising = false;
        
        chkSupermarket.setSelected(true);
        chkAdvertising.setSelected(false);
        cmbDiscount.setSelectedIndex(0);
        cmbPreset.setSelectedIndex(0);
        
        updateSettingsDisplay();
        JOptionPane.showMessageDialog(this, "Параметры сброшены к значениям по умолчанию", "Сброс", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Сохранение настроек
     */
    private void saveSettings() {
        // Получаем скидку из выпадающего списка
        String discountStr = (String) cmbDiscount.getSelectedItem();
        discountPercent = Integer.parseInt(discountStr.replace("%", ""));
        
        isSupermarket = chkSupermarket.isSelected();
        hasAdvertising = chkAdvertising.isSelected();
        
        statusLabel.setText(" Настройки сохранены: кассиров=" + numCashiers + 
                           ", очередь=" + maxQueueLength + ", шаг=" + (int)stepMinutes + " мин, скидка=" + discountPercent + "%");
        JOptionPane.showMessageDialog(this, "Настройки сохранены!", "Информация", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private JPanel createSimulationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        logArea = new JTextArea();
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setEditable(false);
        logArea.setBackground(new Color(30, 30, 35));
        logArea.setForeground(new Color(200, 200, 200));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("ЛОГ МОДЕЛИРОВАНИЯ"));
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(50, 150, 100));
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(progressBar, BorderLayout.SOUTH);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        statsArea = new JTextArea();
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        statsArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("СТАТИСТИКА"));
        
        JButton btnRefresh = new JButton("ОБНОВИТЬ");
        btnRefresh.setBackground(new Color(200, 220, 200));
        btnRefresh.setForeground(Color.BLACK);
        btnRefresh.addActionListener(e -> updateStatsDisplay());
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setOpaque(false);
        topPanel.add(btnRefresh);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateStatsDisplay() {
        if (simulation == null || store == null) {
            statsArea.setText("Моделирование не запущено. Запустите моделирование сначала.");
            return;
        }
        
        statsArea.setText("");
        statsArea.append("========================================\n");
        statsArea.append("       СТАТИСТИКА МОДЕЛИРОВАНИЯ\n");
        statsArea.append("========================================\n\n");
        
        statsArea.append("--- ОБСЛУЖИВАНИЕ ---\n");
        statsArea.append("Обслужено покупателей: " + store.getServedCustomers() + "\n");
        statsArea.append("Потеряно покупателей: " + store.getLostCustomers() + "\n");
        double lostPercent = 0;
        if (store.getServedCustomers() + store.getLostCustomers() > 0) {
            lostPercent = (double)store.getLostCustomers() / (store.getServedCustomers() + store.getLostCustomers()) * 100;
        }
        statsArea.append("Процент потерь: " + String.format("%.2f", lostPercent) + "%\n\n");
        
        statsArea.append("--- ПРИБЫЛЬ ---\n");
        statsArea.append("Валовая прибыль: " + String.format("%.2f", store.getTotalProfit()) + " руб.\n");
        double totalSalary = store.getTotalSalaryCost() * 7;
        statsArea.append("Затраты на зарплату: " + String.format("%.2f", totalSalary) + " руб.\n");
        statsArea.append("Чистая прибыль: " + String.format("%.2f", store.getTotalProfit() - totalSalary) + " руб.\n\n");
        
        statsArea.append("--- ОЧЕРЕДИ ---\n");
        statsArea.append("Средняя длина очереди: " + String.format("%.2f", store.getAverageQueueLength()) + "\n");
        statsArea.append("Среднее время ожидания: " + String.format("%.2f", store.getAverageWaitTime()) + " мин.\n\n");
        
        statsArea.append("--- ЗАГРУЗКА КАССИРОВ ---\n");
        List<Cashier> cashiers = store.getCashiers();
        for (int i = 0; i < cashiers.size(); i++) {
            double load = cashiers.get(i).getLoadPercent(77);
            statsArea.append("Кассир " + (i+1) + ": " + String.format("%.1f", load) + "%\n");
        }
        
        statsArea.append("\n========================================\n");
    }
    
    private JPanel createCashiersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"№", "Имя", "Занят", "Загрузка", "Зарплата"};
        cashiersModel = new DefaultTableModel(columns, 0);
        cashiersTable = new JTable(cashiersModel);
        cashiersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cashiersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        cashiersTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(cashiersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("КАССИРЫ"));
        
        JButton btnRefresh = new JButton("ОБНОВИТЬ");
        btnRefresh.setBackground(new Color(200, 220, 200));
        btnRefresh.setForeground(Color.BLACK);
        btnRefresh.addActionListener(e -> updateCashiersTable());
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setOpaque(false);
        topPanel.add(btnRefresh);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateCashiersTable() {
        cashiersModel.setRowCount(0);
        
        if (simulation == null || store == null) {
            return;
        }
        
        List<Cashier> cashiers = store.getCashiers();
        for (int i = 0; i < cashiers.size(); i++) {
            Cashier c = cashiers.get(i);
            Object[] row = {
                i + 1,
                c.getName(),
                c.isBusy() ? "ДА" : "НЕТ",
                String.format("%.1f", c.getLoadPercent(77)) + "%",
                String.format("%.0f", c.getSalary()) + " руб."
            };
            cashiersModel.addRow(row);
        }
    }
    
    private void startSimulation() {
        rightCardLayout.show(rightPanel, "SIMULATION");
        
        logArea.setText("");
        logArea.append("========================================\n");
        logArea.append("ЗАПУСК МОДЕЛИРОВАНИЯ МАГАЗИНА\n");
        logArea.append("========================================\n\n");
        logArea.append("Параметры:\n");
        logArea.append("  Кассиров: " + numCashiers + "\n");
        logArea.append("  Макс. длина очереди: " + maxQueueLength + "\n");
        logArea.append("  Шаг моделирования: " + (int)stepMinutes + " мин\n");
        logArea.append("  Интервал прихода: " + (int)minArrival + "-" + (int)maxArrival + " мин\n");
        logArea.append("  Время обслуживания: " + (int)minService + "-" + (int)maxService + " мин\n");
        logArea.append("  Сумма покупки: " + (int)minAmount + "-" + (int)maxAmount + " руб\n");
        logArea.append("  Тип: " + (isSupermarket ? "Супермаркет (круглосуточно)" : "Магазин") + "\n");
        logArea.append("  Реклама: " + (hasAdvertising ? "ДА (+7000 руб/день)" : "НЕТ") + "\n");
        logArea.append("  Скидка: " + discountPercent + "%\n\n");
        
        simulation = new Simulation(numCashiers, maxQueueLength, stepMinutes,
                                    minArrival, maxArrival, minService, maxService,
                                    minAmount, maxAmount, isSupermarket);
        
        simulation.setAdvertising(hasAdvertising);
        simulation.setDiscount(discountPercent);
        
        store = simulation.getStore();
        
        progressBar.setValue(0);
        currentDay = 0;
        isRunning = true;
        
        simulationTimer = new Timer(800, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (currentDay < 7 && isRunning) {
                    currentDay++;
                    logArea.append("\n--- ДЕНЬ " + currentDay + " ---\n");
                    
                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    java.io.PrintStream ps = new java.io.PrintStream(baos);
                    java.io.PrintStream old = System.out;
                    System.setOut(ps);
                    
                    simulation.simulateDay(currentDay);
                    
                    System.setOut(old);
                    logArea.append(baos.toString());
                    
                    int percent = (currentDay * 100) / 7;
                    progressBar.setValue(percent);
                    progressBar.setString(percent + "%");
                    statusLabel.setText(" Моделирование: день " + currentDay + " из 7");
                    
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                    
                    if (currentDay >= 7) {
                        simulationTimer.stop();
                        logArea.append("\n========================================\n");
                        logArea.append("МОДЕЛИРОВАНИЕ ЗАВЕРШЕНО!\n");
                        logArea.append("========================================\n");
                        statusLabel.setText(" Моделирование завершено!");
                        progressBar.setValue(100);
                        
                        showResultsDialog();
                    }
                }
            }
        });
        
        simulationTimer.start();
    }
    
    private void showResultsDialog() {
        if (store == null) return;
        
        double totalSalary = store.getTotalSalaryCost() * 7;
        double netProfit = store.getTotalProfit() - totalSalary;
        double avgLoad = store.getAverageCashierLoad(77);
        double lostPercent = 0;
        if (store.getServedCustomers() + store.getLostCustomers() > 0) {
            lostPercent = (double)store.getLostCustomers() / (store.getServedCustomers() + store.getLostCustomers()) * 100;
        }
        
        String message = "========================================\n" +
                        "РЕЗУЛЬТАТЫ МОДЕЛИРОВАНИЯ\n" +
                        "========================================\n\n" +
                        "Обслужено: " + store.getServedCustomers() + "\n" +
                        "Потеряно: " + store.getLostCustomers() + "\n" +
                        "Процент потерь: " + String.format("%.1f", lostPercent) + "%\n\n" +
                        "Прибыль валовая: " + String.format("%.2f", store.getTotalProfit()) + " руб.\n" +
                        "Затраты на зарплату: " + String.format("%.2f", totalSalary) + " руб.\n" +
                        "ЧИСТАЯ ПРИБЫЛЬ: " + String.format("%.2f", netProfit) + " руб.\n\n" +
                        "Средняя загрузка кассиров: " + String.format("%.1f", avgLoad) + "%\n" +
                        "Средняя длина очереди: " + String.format("%.2f", store.getAverageQueueLength()) + "\n" +
                        "Среднее время ожидания: " + String.format("%.2f", store.getAverageWaitTime()) + " мин.\n" +
                        "========================================";
        
        int option = JOptionPane.showConfirmDialog(this, message + "\n\nПоказать рекомендации?", 
                                                   "Результаты", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            showRecommendations(netProfit, avgLoad, lostPercent);
        }
    }
    
    private void showRecommendations(double netProfit, double avgLoad, double lostPercent) {
        String rec = "РЕКОМЕНДАЦИИ:\n\n";
        
        if (avgLoad > 90) {
            rec += "• Загрузка кассиров (" + String.format("%.1f", avgLoad) + "%) слишком высокая.\n";
            rec += "  Рекомендуется увеличить количество кассиров до " + (numCashiers + 1) + ".\n\n";
        } else if (avgLoad < 50) {
            rec += "• Загрузка кассиров (" + String.format("%.1f", avgLoad) + "%) слишком низкая.\n";
            rec += "  Рекомендуется уменьшить количество кассиров до " + Math.max(1, numCashiers - 1) + ".\n\n";
        } else {
            rec += "• Загрузка кассиров (" + String.format("%.1f", avgLoad) + "%) оптимальна.\n\n";
        }
        
        if (lostPercent > 10) {
            rec += "• Потери покупателей (" + String.format("%.1f", lostPercent) + "%) высокие.\n";
            rec += "  Рекомендуется включить рекламу или увеличить скидки.\n\n";
        }
        
        if (netProfit < 0) {
            rec += "• Прибыль отрицательная!\n";
            rec += "  Рекомендуется увеличить наценку или уменьшить зарплаты.\n\n";
        }
        
        rec += "ОПТИМАЛЬНЫЕ ПАРАМЕТРЫ:\n";
        rec += "• Количество кассиров: " + numCashiers + "\n";
        rec += "• Макс. длина очереди: " + maxQueueLength + "\n";
        rec += "• Реклама: " + (hasAdvertising ? "ВКЛЮЧЕНА" : "ВЫКЛЮЧЕНА") + "\n";
        rec += "• Скидка: " + discountPercent + "%\n";
        
        JOptionPane.showMessageDialog(this, rec, "Рекомендации", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void initSimulation() {
        simulation = new Simulation(numCashiers, maxQueueLength, stepMinutes,
                                    minArrival, maxArrival, minService, maxService,
                                    minAmount, maxAmount, isSupermarket);
        simulation.setAdvertising(hasAdvertising);
        simulation.setDiscount(discountPercent);
        store = simulation.getStore();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                new ShopGUI().setVisible(true);
            }
        });
    }
}