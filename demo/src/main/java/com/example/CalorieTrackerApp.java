package com.example;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * A comprehensive fitness tracker application with a modern, dark-themed UI.
 * It includes meal logging, exercise tracking, and weight progress monitoring,
 * all connected to a MySQL database.
 */
public class CalorieTrackerApp extends JFrame {

    // --- UI Styling Constants ---
    private static final Color COLOR_BACKGROUND = new Color(0x333333);       // Dark Gray
    private static final Color COLOR_CARD = new Color(0x474747);           // Lighter Gray
    private static final Color COLOR_PRIMARY_TEXT = Color.WHITE;
    private static final Color COLOR_SECONDARY_TEXT = new Color(200, 200, 200); // Light Gray
    private static final Color COLOR_ACCENT_PINK = new Color(0xFD105E);       // #FD105E
    private static final Color COLOR_ACCENT_PINK_HOVER = new Color(225, 14, 82); // Darker pink
    private static final Color COLOR_BORDER = new Color(0x666666);           // Border Gray
    private static final Font FONT_PRIMARY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 38);
    private static final Font FONT_CARD_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_STAT = new Font("Segoe UI", Font.BOLD, 32);

    // --- Main Panels ---
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel loginPanel;
    private JPanel dashboardPanel;

    // --- Profile/Login Components ---
    private JTextField nameField, roomNoField;
    private JTextField ageField, weightField, heightField;
    private JComboBox<String> genderComboBox, activityComboBox;

    // --- Dashboard Components ---
    private JLabel welcomeLabel;
    private JLabel caloriesGoalLabel, proteinGoalLabel, netCaloriesLabel;
    private JLabel caloriesProgressLabel, proteinProgressLabel;
    private JLabel currentDateLabel;
    private JProgressBar caloriesProgressBar, proteinProgressBar;
    private JTable mealTable, exerciseTable, weightTable;
    private DefaultTableModel mealTableModel, exerciseTableModel, weightTableModel;
    private JComboBox<MenuItem> foodItemComboBox;
    private JTextField caloriesField, proteinField;
    private JComboBox<Object> exerciseComboBox;
    private JTextField durationField;
    private JTextField currentWeightField;

    // --- Data Management ---
    private final DatabaseManager dbManager;
    private UserProfile currentUserProfile;
    private LocalDate currentDate;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");

    public CalorieTrackerApp() {
        setTitle("Personalized Fitness Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Set to launch in full screen

        try {
            dbManager = new DatabaseManager();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not connect to the database. Check settings.", "Database Error", JOptionPane.ERROR_MESSAGE);
            throw new RuntimeException("Database connection failed", e);
        }

        currentDate = LocalDate.now();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(COLOR_BACKGROUND);

        createLoginPanel();
        createDashboardPanel();

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(dashboardPanel, "Dashboard");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    private void createLoginPanel() {
        loginPanel = new ImagePanel("background myplate.jpg");
        loginPanel.setLayout(new GridBagLayout());
        
        RoundedPanel formPanel = new RoundedPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        formPanel.setBackground(new Color(0x47, 0x47, 0x47, 220)); // Semi-transparent card

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Welcome!");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(COLOR_PRIMARY_TEXT);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 30, 10);
        formPanel.add(titleLabel, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(12, 12, 12, 12);

        addField(formPanel, gbc, 1, "Name:", nameField = new RoundJTextField(15));
        addField(formPanel, gbc, 2, "Room No:", roomNoField = new RoundJTextField(15));

        JButton startButton = createStyledButton("Start Tracking", COLOR_ACCENT_PINK, COLOR_ACCENT_PINK_HOVER, COLOR_PRIMARY_TEXT);
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(30, 10, 10, 10);
        formPanel.add(startButton, gbc);

        startButton.addActionListener(e -> loginAndSwitch());

        // Add the semi-transparent form panel to the main image panel
        loginPanel.add(formPanel, new GridBagConstraints());
    }

    private void createDashboardPanel() {
        dashboardPanel = new JPanel(new BorderLayout(0, 20)); // VGap 20
        dashboardPanel.setBackground(COLOR_BACKGROUND);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        dashboardPanel.add(createTopPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(COLOR_BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 20, 20); // Bottom and right margin
        gbc.weightx = 0.33;
        gbc.weighty = 0.4;

        // Stat Cards
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(createStatCard("Calorie Goal", caloriesGoalLabel = new JLabel("0"), "kcal"), gbc);
        gbc.gridx = 1;
        centerPanel.add(createStatCard("Protein Goal", proteinGoalLabel = new JLabel("0"), "g"), gbc);
        gbc.gridx = 2; gbc.insets.right = 0; // No right margin for last element
        centerPanel.add(createStatCard("Net Calories", netCaloriesLabel = new JLabel("0"), "kcal"), gbc);
        gbc.insets.right = 20; // Reset margin

        // Tabbed Pane
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 3; // Span all 3 columns
        gbc.weighty = 0.6;
        gbc.insets.bottom = 0;
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_BOLD);
        tabbedPane.setBackground(COLOR_CARD);
        tabbedPane.setForeground(COLOR_SECONDARY_TEXT);
        tabbedPane.addTab("  Meal Log  ", createMealLogPanel());
        tabbedPane.addTab("  Exercise Log  ", createExerciseLogPanel());
        tabbedPane.addTab("  Weight Progress  ", createWeightProgressPanel());
        
        RoundedPanel tabContainer = new RoundedPanel(new BorderLayout());
        tabContainer.add(tabbedPane, BorderLayout.CENTER);
        centerPanel.add(tabContainer, gbc);

        dashboardPanel.add(centerPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, String unit) {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_CARD_TITLE);
        titleLabel.setForeground(COLOR_SECONDARY_TEXT);
        card.add(titleLabel, BorderLayout.NORTH);

        valueLabel.setFont(FONT_STAT);
        valueLabel.setForeground(COLOR_PRIMARY_TEXT);
        
        JLabel unitLabel = new JLabel(unit);
        unitLabel.setFont(FONT_BOLD);
        unitLabel.setForeground(COLOR_SECONDARY_TEXT);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        valuePanel.setOpaque(false);
        valuePanel.add(valueLabel);
        valuePanel.add(unitLabel);
        
        card.add(valuePanel, BorderLayout.CENTER);
        return card;
    }


    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(20, 10));
        topPanel.setOpaque(false);

        welcomeLabel = new JLabel("Welcome, User!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(COLOR_PRIMARY_TEXT);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton editProfileButton = createStyledButton("Edit Profile", COLOR_CARD, new Color(0x555555), COLOR_PRIMARY_TEXT);
        JButton switchUserButton = createStyledButton("Switch User", COLOR_CARD, new Color(0x555555), COLOR_PRIMARY_TEXT);
        buttonPanel.add(editProfileButton);
        buttonPanel.add(switchUserButton);

        JPanel welcomeContainer = new JPanel(new VerticalFlowLayout());
        welcomeContainer.setOpaque(false);
        welcomeContainer.add(welcomeLabel);
        welcomeContainer.add(buttonPanel);
        
        topPanel.add(welcomeContainer, BorderLayout.WEST);
        
        editProfileButton.addActionListener(e -> createAndShowProfileDialog());
        switchUserButton.addActionListener(e -> switchUser());

        JPanel dateControlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        dateControlPanel.setOpaque(false);
        JButton prevDayButton = new JButton("<");
        styleNavButton(prevDayButton);
        JButton nextDayButton = new JButton(">");
        styleNavButton(nextDayButton);
        JButton todayButton = new JButton("Today");
        styleNavButton(todayButton);
        JButton calendarButton = new JButton("Calendar");
        styleNavButton(calendarButton);

        currentDateLabel = new JLabel(currentDate.format(dateFormatter));
        currentDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        currentDateLabel.setForeground(COLOR_PRIMARY_TEXT);

        dateControlPanel.add(prevDayButton);
        dateControlPanel.add(currentDateLabel);
        dateControlPanel.add(nextDayButton);
        dateControlPanel.add(todayButton);
        dateControlPanel.add(calendarButton);
        topPanel.add(dateControlPanel, BorderLayout.EAST);

        prevDayButton.addActionListener(e -> changeDate(-1));
        nextDayButton.addActionListener(e -> changeDate(1));
        todayButton.addActionListener(e -> changeDate(0));
        calendarButton.addActionListener(e -> createAndShowCalendarDialog());

        return topPanel;
    }

    private JPanel createMealLogPanel() {
        JPanel mealPanel = new JPanel(new BorderLayout(10, 10));
        mealPanel.setOpaque(false);
        mealPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel tablesAndProgress = new JPanel(new GridLayout(2, 1, 10, 10));
        tablesAndProgress.setOpaque(false);

        String[] mealColumnNames = {"Food Item", "Calories", "Protein (g)"};
        mealTableModel = new DefaultTableModel(mealColumnNames, 0);
        mealTable = createStyledTable(mealTableModel);
        
        JScrollPane mealScrollPane = new JScrollPane(mealTable);
        mealScrollPane.getViewport().setOpaque(false);
        mealScrollPane.setOpaque(false);
        tablesAndProgress.add(mealScrollPane);

        tablesAndProgress.add(createProgressPanel());
        mealPanel.add(tablesAndProgress, BorderLayout.CENTER);

        JPanel logMealPanel = new JPanel(new GridBagLayout());
        logMealPanel.setOpaque(false);
        logMealPanel.setBorder(createTitledBorder("Log a Meal"));
        setupMealLogInput(logMealPanel);
        mealPanel.add(logMealPanel, BorderLayout.SOUTH);

        return mealPanel;
    }
    
    private JPanel createProgressPanel() {
        JPanel progressPanel = new JPanel(new GridLayout(2, 1, 15, 10));
        progressPanel.setOpaque(false);
        progressPanel.setBorder(BorderFactory.createEmptyBorder(10,0,0,0));

        caloriesProgressLabel = new JLabel("Calories Consumed: 0");
        caloriesProgressLabel.setFont(FONT_BOLD);
        caloriesProgressLabel.setForeground(COLOR_PRIMARY_TEXT);
        caloriesProgressBar = createProgressBar(COLOR_ACCENT_PINK);

        proteinProgressLabel = new JLabel("Protein Intake: 0 g");
        proteinProgressLabel.setFont(FONT_BOLD);
        proteinProgressLabel.setForeground(COLOR_PRIMARY_TEXT);
        proteinProgressBar = createProgressBar(new Color(200, 200, 200));

        progressPanel.add(caloriesProgressLabel);
        progressPanel.add(caloriesProgressBar);
        progressPanel.add(proteinProgressLabel);
        progressPanel.add(proteinProgressBar);
        return progressPanel;
    }


    private JPanel createExerciseLogPanel() {
        JPanel exercisePanel = new JPanel(new BorderLayout(10, 10));
        exercisePanel.setOpaque(false);
        exercisePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] exerciseColumnNames = {"Exercise", "Duration (min)", "Calories Burned"};
        exerciseTableModel = new DefaultTableModel(exerciseColumnNames, 0);
        exerciseTable = createStyledTable(exerciseTableModel);
        
        JScrollPane exerciseScrollPane = new JScrollPane(exerciseTable);
        exerciseScrollPane.getViewport().setOpaque(false);
        exerciseScrollPane.setOpaque(false);
        exercisePanel.add(exerciseScrollPane, BorderLayout.CENTER);

        JPanel logExercisePanel = new JPanel(new GridBagLayout());
        logExercisePanel.setOpaque(false);
        logExercisePanel.setBorder(createTitledBorder("Log an Exercise"));
        setupExerciseLogInput(logExercisePanel);
        exercisePanel.add(logExercisePanel, BorderLayout.SOUTH);

        return exercisePanel;
    }

    private JPanel createWeightProgressPanel() {
        JPanel weightPanel = new JPanel(new BorderLayout(10, 10));
        weightPanel.setOpaque(false);
        weightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] weightColumnNames = {"Date", "Weight (kg)"};
        weightTableModel = new DefaultTableModel(weightColumnNames, 0);
        weightTable = createStyledTable(weightTableModel);
        
        JScrollPane weightScrollPane = new JScrollPane(weightTable);
        weightScrollPane.getViewport().setOpaque(false);
        weightScrollPane.setOpaque(false);
        weightPanel.add(weightScrollPane, BorderLayout.CENTER);

        JPanel logWeightPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        logWeightPanel.setOpaque(false);
        logWeightPanel.setBorder(createTitledBorder("Log Today's Weight"));

        JLabel weightLabel = new JLabel("Weight (kg):");
        weightLabel.setForeground(COLOR_PRIMARY_TEXT);
        logWeightPanel.add(weightLabel);

        currentWeightField = new RoundJTextField(10);
        logWeightPanel.add(currentWeightField);
        JButton logWeightButton = createStyledButton("Log Weight", COLOR_ACCENT_PINK, COLOR_ACCENT_PINK_HOVER, COLOR_PRIMARY_TEXT);
        logWeightButton.addActionListener(e -> logWeight());
        logWeightPanel.add(logWeightButton);

        weightPanel.add(logWeightPanel, BorderLayout.SOUTH);

        return weightPanel;
    }

    private void setupMealLogInput(JPanel logMealPanel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        addLabelToGrid(logMealPanel, gbc, 0, "Food/Meal:");
        addLabelToGrid(logMealPanel, gbc, 1, "Calories:");
        addLabelToGrid(logMealPanel, gbc, 2, "Protein (g):");

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        foodItemComboBox = new JComboBox<>();
        styleComboBox(foodItemComboBox);
        foodItemComboBox.setPrototypeDisplayValue(new MenuItem("A very long food item name to set width", 100, 10));
        gbc.gridx = 0;
        logMealPanel.add(foodItemComboBox, gbc);

        caloriesField = new RoundJTextField(8);
        gbc.gridx = 1;
        logMealPanel.add(caloriesField, gbc);

        proteinField = new RoundJTextField(8);
        gbc.gridx = 2;
        logMealPanel.add(proteinField, gbc);

        foodItemComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                MenuItem selected = (MenuItem) foodItemComboBox.getSelectedItem();
                if (selected != null) {
                    caloriesField.setText(String.valueOf(selected.getCalories()));
                    proteinField.setText(String.valueOf(selected.getProtein()));
                }
            }
        });

        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.gridx = 3;
        gbc.insets = new Insets(5, 20, 5, 5);
        JButton addMealButton = createStyledButton("Add Meal", COLOR_ACCENT_PINK, COLOR_ACCENT_PINK_HOVER, COLOR_PRIMARY_TEXT);
        logMealPanel.add(addMealButton, gbc);
        addMealButton.addActionListener(e -> logMeal());

        JButton addNewFoodButton = createStyledButton("Add New Food", COLOR_SECONDARY_TEXT, new Color(120, 120, 120), COLOR_PRIMARY_TEXT);
        gbc.gridx = 4;
        logMealPanel.add(addNewFoodButton, gbc);
        addNewFoodButton.addActionListener(e -> createAndShowNewFoodDialog());
    }

    private void setupExerciseLogInput(JPanel logExercisePanel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        addLabelToGrid(logExercisePanel, gbc, 0, "Exercise:");
        addLabelToGrid(logExercisePanel, gbc, 1, "Duration (minutes):");

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        exerciseComboBox = new JComboBox<>();
        styleComboBox(exerciseComboBox);
        exerciseComboBox.setEditable(true); // Allow users to type custom exercises
        gbc.gridx = 0;
        logExercisePanel.add(exerciseComboBox, gbc);

        durationField = new RoundJTextField(10);
        gbc.gridx = 1;
        logExercisePanel.add(durationField, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.gridx = 2;
        gbc.insets = new Insets(5, 20, 5, 5);
        JButton addExerciseButton = createStyledButton("Add Exercise", COLOR_ACCENT_PINK, COLOR_ACCENT_PINK_HOVER, COLOR_PRIMARY_TEXT);
        logExercisePanel.add(addExerciseButton, gbc);
        addExerciseButton.addActionListener(e -> logExercise());
    }

    private void addLabelToGrid(JPanel panel, GridBagConstraints gbc, int x, String text) {
        JLabel label = new JLabel(text);
        label.setForeground(COLOR_PRIMARY_TEXT);
        gbc.gridx = x;
        panel.add(label, gbc);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? COLOR_CARD : new Color(0x505050));
                }
                c.setForeground(COLOR_PRIMARY_TEXT);
                return c;
            }
        };
        table.setFont(FONT_PRIMARY);
        table.setForeground(COLOR_PRIMARY_TEXT);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setOpaque(false);
        table.setGridColor(COLOR_BORDER);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(100, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(COLOR_CARD);
                c.setForeground(COLOR_SECONDARY_TEXT);
                c.setFont(FONT_BOLD);
                c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10))
                );
                c.setHorizontalAlignment(SwingConstants.LEFT);
                return c;
            }
        });
        return table;
    }

    private void createAndShowProfileDialog() {
        JDialog profileDialog = new JDialog(this, "Your Profile Details", true);
        profileDialog.setSize(500, 500);
        profileDialog.setLocationRelativeTo(this);
        profileDialog.setLayout(new GridBagLayout());
        profileDialog.getContentPane().setBackground(COLOR_BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ageField = new RoundJTextField(15);
        genderComboBox = new JComboBox<>(new String[]{"Male", "Female"});
        weightField = new RoundJTextField(15);
        heightField = new RoundJTextField(15);
        activityComboBox = new JComboBox<>(new String[]{
                "Sedentary (little or no exercise)", "Lightly active", "Moderately active", "Very active", "Super active"});

        if (currentUserProfile != null && currentUserProfile.isProfileSet()) {
            ageField.setText(String.valueOf(currentUserProfile.getAge()));
            genderComboBox.setSelectedItem(currentUserProfile.getGender());
            weightField.setText(String.valueOf(currentUserProfile.getWeight()));
            heightField.setText(String.valueOf(currentUserProfile.getHeight()));
            activityComboBox.setSelectedIndex(currentUserProfile.getActivityIndex());
        }

        addField((JPanel) profileDialog.getContentPane(), gbc, 1, "Age:", ageField);
        addField((JPanel) profileDialog.getContentPane(), gbc, 2, "Gender:", genderComboBox);
        addField((JPanel) profileDialog.getContentPane(), gbc, 3, "Weight (kg):", weightField);
        addField((JPanel) profileDialog.getContentPane(), gbc, 4, "Height (cm):", heightField);
        addField((JPanel) profileDialog.getContentPane(), gbc, 5, "Activity Level:", activityComboBox);

        JButton saveButton = createStyledButton("Save Changes", COLOR_ACCENT_PINK, COLOR_ACCENT_PINK_HOVER, COLOR_PRIMARY_TEXT);
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        profileDialog.add(saveButton, gbc);

        saveButton.addActionListener(e -> {
            saveProfileDetails();
            profileDialog.dispose();
        });

        profileDialog.setVisible(true);
    }

    private void createAndShowNewFoodDialog() {
        JDialog newFoodDialog = new JDialog(this, "Add a New Custom Food", true);
        newFoodDialog.setSize(400, 300);
        newFoodDialog.setLocationRelativeTo(this);
        newFoodDialog.setLayout(new GridBagLayout());
        newFoodDialog.getContentPane().setBackground(COLOR_BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField newFoodName = new RoundJTextField(20);
        JTextField newFoodCals = new RoundJTextField(10);
        JTextField newFoodProtein = new RoundJTextField(10);

        addField((JPanel) newFoodDialog.getContentPane(), gbc, 1, "Food Name:", newFoodName);
        addField((JPanel) newFoodDialog.getContentPane(), gbc, 2, "Calories:", newFoodCals);
        addField((JPanel) newFoodDialog.getContentPane(), gbc, 3, "Protein (g):", newFoodProtein);

        JButton saveButton = createStyledButton("Save Food", COLOR_ACCENT_PINK, COLOR_ACCENT_PINK_HOVER, COLOR_PRIMARY_TEXT);
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        newFoodDialog.add(saveButton, gbc);

        saveButton.addActionListener(e -> {
            try {
                String name = newFoodName.getText().trim();
                double cals = Double.parseDouble(newFoodCals.getText());
                double protein = Double.parseDouble(newFoodProtein.getText());
                if (!name.isEmpty()) {
                    dbManager.addMenuItem(currentUserProfile.getId(), name, cals, protein);
                    populateFoodComboBox();
                    newFoodDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(newFoodDialog, "Food name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(newFoodDialog, "Please enter valid numbers for calories and protein.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        newFoodDialog.setVisible(true);
    }
    
    private void createAndShowCalendarDialog() {
        JDialog calendarDialog = new JDialog(this, "Select a Date", true);
        calendarDialog.setLayout(new BorderLayout());
        calendarDialog.setSize(400, 350);
        calendarDialog.setLocationRelativeTo(this);
        calendarDialog.getContentPane().setBackground(COLOR_CARD);

        final YearMonth[] currentMonth = {YearMonth.from(currentDate)};

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel monthLabel = new JLabel(currentMonth[0].format(DateTimeFormatter.ofPattern("MMMM yyyy")), SwingConstants.CENTER);
        monthLabel.setFont(FONT_BOLD);
        monthLabel.setForeground(COLOR_PRIMARY_TEXT);

        JButton prevMonth = new JButton("<");
        styleNavButton(prevMonth);
        JButton nextMonth = new JButton(">");
        styleNavButton(nextMonth);
        headerPanel.add(prevMonth, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(nextMonth, BorderLayout.EAST);

        JPanel daysPanel = new JPanel(new GridLayout(0, 7, 5, 5));
        daysPanel.setOpaque(false);

        prevMonth.addActionListener(e -> {
            currentMonth[0] = currentMonth[0].minusMonths(1);
            monthLabel.setText(currentMonth[0].format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            populateDays(daysPanel, currentMonth[0], calendarDialog);
        });

        nextMonth.addActionListener(e -> {
            currentMonth[0] = currentMonth[0].plusMonths(1);
            monthLabel.setText(currentMonth[0].format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            populateDays(daysPanel, currentMonth[0], calendarDialog);
        });

        populateDays(daysPanel, currentMonth[0], calendarDialog);

        calendarDialog.add(headerPanel, BorderLayout.NORTH);
        calendarDialog.add(daysPanel, BorderLayout.CENTER);
        calendarDialog.setVisible(true);
    }

    private void populateDays(JPanel panel, YearMonth month, JDialog parentDialog) {
        panel.removeAll();
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String dayName : dayNames) {
            JLabel dayLabel = new JLabel(dayName, SwingConstants.CENTER);
            dayLabel.setForeground(COLOR_SECONDARY_TEXT);
            panel.add(dayLabel);
        }

        LocalDate firstOfMonth = month.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday is 0

        for (int i = 0; i < dayOfWeek; i++) {
            panel.add(new JLabel(""));
        }

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.setForeground(COLOR_PRIMARY_TEXT);
            dayButton.setBackground(COLOR_CARD);
            dayButton.setFocusPainted(false);
            LocalDate date = month.atDay(day);
            dayButton.addActionListener(e -> {
                currentDate = date;
                updateUIData();
                parentDialog.dispose();
            });
            if(date.equals(LocalDate.now())){
                dayButton.setFont(FONT_BOLD);
                dayButton.setForeground(COLOR_ACCENT_PINK);
            }
            panel.add(dayButton);
        }
        panel.revalidate();
        panel.repaint();
    }


    private void saveProfileDetails() {
        try {
            currentUserProfile.setAge(Integer.parseInt(ageField.getText()));
            currentUserProfile.setWeight(Double.parseDouble(weightField.getText()));
            currentUserProfile.setHeight(Double.parseDouble(heightField.getText()));
            currentUserProfile.setGender((String) genderComboBox.getSelectedItem());
            currentUserProfile.setActivityIndex(activityComboBox.getSelectedIndex());
            currentUserProfile.setProfileSet(true);

            dbManager.saveUserProfile(currentUserProfile);
            calculateGoals();
            updateUIData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for age, weight, and height.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int y, String label, JComponent component) {
        JLabel jLabel = new JLabel(label);
        jLabel.setFont(FONT_BOLD);
        jLabel.setForeground(COLOR_PRIMARY_TEXT);
        gbc.gridy = y; gbc.gridx = 0;
        panel.add(jLabel, gbc);

        component.setForeground(COLOR_PRIMARY_TEXT);
        if (component instanceof JComboBox){
            styleComboBox((JComboBox<?>) component);
        } else if (component instanceof JTextField) {
            component.setForeground(COLOR_PRIMARY_TEXT);
        }
        gbc.gridx = 1;
        panel.add(component, gbc);
    }

    private void loginAndSwitch() {
        String name = nameField.getText().trim();
        String roomNo = roomNoField.getText().trim();
        if (name.isEmpty() || roomNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Room No cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentUserProfile = dbManager.getUserProfile(name, roomNo);
        if (currentUserProfile == null) {
            JOptionPane.showMessageDialog(this, "Could not load or create a profile.", "Profile Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (currentUserProfile.isProfileSet()) {
            calculateGoals();
        }

        updateUIData();
        cardLayout.show(mainPanel, "Dashboard");
    }

    private void switchUser() {
        currentUserProfile = null;
        nameField.setText("");
        roomNoField.setText("");
        cardLayout.show(mainPanel, "Login");
    }

    private void logMeal() {
        try {
            MenuItem selectedItem = (MenuItem) foodItemComboBox.getSelectedItem();
            if (selectedItem == null) {
                JOptionPane.showMessageDialog(this, "Please select a food item.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            double calories = Double.parseDouble(caloriesField.getText());
            double protein = Double.parseDouble(proteinField.getText());
            Meal meal = new Meal(selectedItem.getFoodName(), calories, protein);

            dbManager.addMealLog(currentUserProfile.getId(), currentDate, meal);
            updateUIData();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for calories and protein.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logExercise() {
        try {
            Object selected = exerciseComboBox.getSelectedItem();
            if (selected == null || durationField.getText().trim().isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Please select an exercise and enter a duration.", "Input Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            String exerciseName;
            double caloriesPerMinute = 5.0; // Default estimate
            int duration = Integer.parseInt(durationField.getText());

            if (selected instanceof ExerciseItem) {
                ExerciseItem selectedExercise = (ExerciseItem) selected;
                exerciseName = selectedExercise.getExerciseName();
                caloriesPerMinute = selectedExercise.getCaloriesPerMinute();
            } else {
                exerciseName = selected.toString(); // Custom exercise typed by user
            }

            if (exerciseName.isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Exercise name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            double caloriesBurned = duration * caloriesPerMinute;
            ExerciseLog exercise = new ExerciseLog(exerciseName, duration, caloriesBurned);
            dbManager.addExerciseLog(currentUserProfile.getId(), currentDate, exercise);
            updateUIData();
            durationField.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for duration.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logWeight() {
        try {
            double weight = Double.parseDouble(currentWeightField.getText());
            WeightLog log = new WeightLog(LocalDate.now(), weight);
            dbManager.addOrUpdateWeightLog(currentUserProfile.getId(), log);
            updateUIData();
            currentWeightField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for weight.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changeDate(int dayOffset) {
        if (dayOffset == 0) {
            currentDate = LocalDate.now();
        } else {
            currentDate = currentDate.plusDays(dayOffset);
        }
        updateUIData();
    }

    private void calculateGoals() {
        if (!currentUserProfile.isProfileSet()) return;
        double bmr;
        if (currentUserProfile.getGender().equalsIgnoreCase("Male")) {
            bmr = 88.362 + (13.397 * currentUserProfile.getWeight()) + (4.799 * currentUserProfile.getHeight()) - (5.677 * currentUserProfile.getAge());
        } else {
            bmr = 447.593 + (9.247 * currentUserProfile.getWeight()) + (3.098 * currentUserProfile.getHeight()) - (4.330 * currentUserProfile.getAge());
        }
        double[] activityMultipliers = {1.2, 1.375, 1.55, 1.725, 1.9};
        double tdee = bmr * activityMultipliers[currentUserProfile.getActivityIndex()];
        currentUserProfile.setDailyCalorieGoal(tdee);
        currentUserProfile.setDailyProteinGoal(currentUserProfile.getWeight() * 1.6); // 1.6g of protein per kg of body weight
    }

    private void updateUIData() {
        currentDateLabel.setText(currentDate.format(dateFormatter));
        welcomeLabel.setText("Welcome, " + currentUserProfile.getName() + " (Room: " + currentUserProfile.getRoomNo() + ")");

        // Update Goals display
        caloriesGoalLabel.setText(String.format("%,.0f", currentUserProfile.getDailyCalorieGoal()));
        proteinGoalLabel.setText(String.format("%.0f", currentUserProfile.getDailyProteinGoal()));

        // Fetch and display data for all tables
        List<Meal> meals = dbManager.getMealsForDate(currentUserProfile.getId(), currentDate);
        List<ExerciseLog> exercises = dbManager.getExercisesForDate(currentUserProfile.getId(), currentDate);
        List<WeightLog> weights = dbManager.getWeightLogs(currentUserProfile.getId());

        // Populate meal table
        mealTableModel.setRowCount(0);
        double totalCalories = 0, totalProtein = 0;
        for (Meal meal : meals) {
            mealTableModel.addRow(new Object[]{meal.getFoodName(), meal.getCalories(), meal.getProtein()});
            totalCalories += meal.getCalories();
            totalProtein += meal.getProtein();
        }

        // Populate exercise table
        exerciseTableModel.setRowCount(0);
        double totalCaloriesBurned = 0;
        for (ExerciseLog ex : exercises) {
            exerciseTableModel.addRow(new Object[]{ex.getExerciseName(), ex.getDurationMinutes(), ex.getCaloriesBurned()});
            totalCaloriesBurned += ex.getCaloriesBurned();
        }
        
        // Populate weight table
        weightTableModel.setRowCount(0);
        for(WeightLog log : weights){
             weightTableModel.addRow(new Object[]{log.getLogDate().format(dateFormatter), log.getWeight()});
        }

        // Update progress bars and labels
        double netCals = totalCalories - totalCaloriesBurned;
        netCaloriesLabel.setText(String.format("%,.0f", netCals));
        updateProgressBar(caloriesProgressBar, caloriesProgressLabel, totalCalories, currentUserProfile.getDailyCalorieGoal(), "Calories Consumed: %,.0f / %,.0f kcal");
        updateProgressBar(proteinProgressBar, proteinProgressLabel, totalProtein, currentUserProfile.getDailyProteinGoal(), "Protein Intake: %.0f / %.0f g");

        // Populate combo boxes
        populateFoodComboBox();
        populateExerciseComboBox();
    }

    private void populateFoodComboBox() {
        foodItemComboBox.removeAllItems();
        String dayOfWeek = currentDate.getDayOfWeek().name();
        List<MenuItem> menuItems = dbManager.getMenuItems(currentUserProfile.getId(), dayOfWeek);
        for (MenuItem item : menuItems) {
            foodItemComboBox.addItem(item);
        }
    }

    private void populateExerciseComboBox() {
        exerciseComboBox.removeAllItems();
        List<ExerciseItem> exercises = dbManager.getDefaultExercises();
        for (ExerciseItem item : exercises) {
            exerciseComboBox.addItem(item);
        }
    }


    private void updateProgressBar(JProgressBar bar, JLabel label, double current, double goal, String format) {
        label.setText(String.format(format, current, goal));
        if (goal > 0) {
            int percentage = (int) ((current / goal) * 100);
            bar.setValue(Math.min(percentage, 100));
            bar.setString(percentage + "%");
        } else {
            bar.setValue(0);
            bar.setString("0%");
        }
    }

    private JProgressBar createProgressBar(Color color) {
        JProgressBar progressBar = new JProgressBar();
        progressBar.setForeground(color);
        progressBar.setBackground(new Color(0x555555));
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = c.getWidth();
                int height = c.getHeight();
                RoundRectangle2D backgroundRect = new RoundRectangle2D.Double(0, 0, width - 1, height - 1, 12, 12);
                g2d.setColor(progressBar.getBackground());
                g2d.fill(backgroundRect);
                int progressAmount = (int) (width * progressBar.getPercentComplete());
                if (progressAmount > 0) {
                    RoundRectangle2D progressRect = new RoundRectangle2D.Double(0, 0, progressAmount, height - 1, 12, 12);
                    g2d.setColor(progressBar.getForeground());
                    g2d.fill(progressRect);
                }
                if (progressBar.isStringPainted()) {
                    String progressString = progressBar.getString();
                    FontMetrics fm = g2d.getFontMetrics();
                    int stringWidth = fm.stringWidth(progressString);
                    Point textPos = new Point((width - stringWidth) / 2, (height + fm.getAscent()) / 2 - 1);
                    g2d.setColor(new Color(0, 0, 0, 100));
                    g2d.drawString(progressString, textPos.x + 1, textPos.y + 1);
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(progressString, textPos.x, textPos.y);
                }
                g2d.dispose();
            }

            @Override
            protected void paintString(Graphics g, int x, int y, int width, int height, int amount, Insets b) {}
        });
        return progressBar;
    }

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setUI(new BasicButtonUI());
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void styleNavButton(JButton button) {
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBackground(COLOR_CARD);
        button.setForeground(COLOR_PRIMARY_TEXT);
        button.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
    }
    
    private Border createTitledBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COLOR_BORDER), 
            title, 
            TitledBorder.DEFAULT_JUSTIFICATION, 
            TitledBorder.DEFAULT_POSITION, 
            FONT_BOLD, 
            COLOR_SECONDARY_TEXT
        );
    }
    
    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(COLOR_CARD);
        comboBox.setForeground(COLOR_PRIMARY_TEXT);
        comboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = super.createArrowButton();
                button.setBackground(COLOR_CARD);
                return button;
            }
        });
    }

    // Custom JTextField with rounded corners
    class RoundJTextField extends JTextField {
        public RoundJTextField(int size) {
            super(size);
            setOpaque(false);
            setBorder(new EmptyBorder(5, 10, 5, 10));
            setBackground(COLOR_CARD);
            setForeground(COLOR_PRIMARY_TEXT);
            setCaretColor(COLOR_PRIMARY_TEXT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            super.paintComponent(g);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COLOR_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.dispose();
        }
    }
    
    // Custom JPanel with rounded corners for the card layout
    class RoundedPanel extends JPanel {
        private final int cornerRadius = 15;

        public RoundedPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }
        
        public RoundedPanel() {
            super();
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(cornerRadius, cornerRadius);
            int width = getWidth();
            int height = getHeight();
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draws the rounded panel with borders.
            graphics.setColor(getBackground());
            if (isOpaque()){
                 graphics.setColor(COLOR_CARD);
            }
            graphics.fillRoundRect(0, 0, width-1, height-1, arcs.width, arcs.height);
            graphics.setColor(COLOR_BORDER);
            graphics.drawRoundRect(0, 0, width-1, height-1, arcs.width, arcs.height);
        }
    }
    
    // Custom JPanel with a background image
    class ImagePanel extends JPanel {
        private Image backgroundImage;

        public ImagePanel(String fileName) {
            try {
                backgroundImage = ImageIO.read(getClass().getResourceAsStream("/" + fileName));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    
    // A simple vertical layout manager
    class VerticalFlowLayout implements LayoutManager {
        @Override public void addLayoutComponent(String name, Component comp) {}
        @Override public void removeLayoutComponent(Component comp) {}
        @Override public Dimension preferredLayoutSize(Container parent) {
            int width = 0, height = 0;
            for (Component comp : parent.getComponents()) {
                Dimension d = comp.getPreferredSize();
                width = Math.max(width, d.width);
                height += d.height;
            }
            Insets insets = parent.getInsets();
            return new Dimension(width + insets.left + insets.right, height + insets.top + insets.bottom);
        }
        @Override public Dimension minimumLayoutSize(Container parent) {
            return preferredLayoutSize(parent);
        }
        @Override public void layoutContainer(Container parent) {
            Insets insets = parent.getInsets();
            int x = insets.left, y = insets.top;
            for (Component comp : parent.getComponents()) {
                Dimension d = comp.getPreferredSize();
                comp.setBounds(x, y, d.width, d.height);
                y += d.height;
            }
        }
    }


    // Main method to run the application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                 // Set UIManager properties for dark theme
                UIManager.put("control", new Color(0x333333));
                UIManager.put("info", new Color(0x474747));
                UIManager.put("nimbusBase", new Color(0x333333));
                UIManager.put("nimbusAlertYellow", new Color(255, 220, 0));
                UIManager.put("nimbusDisabledText", new Color(128, 128, 128));
                UIManager.put("nimbusFocus", new Color(0xFD105E));
                UIManager.put("nimbusGreen", new Color(0, 153, 51));
                UIManager.put("nimbusInfoBlue", new Color(102, 178, 255));
                UIManager.put("nimbusLightBackground", new Color(0x474747));
                UIManager.put("nimbusOrange", new Color(255, 153, 0));
                UIManager.put("nimbusRed", new Color(255, 51, 51));
                UIManager.put("nimbusSelectedText", Color.WHITE);
                UIManager.put("nimbusSelectionBackground", new Color(0xFD105E));
                UIManager.put("text", Color.WHITE);
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            new CalorieTrackerApp().setVisible(true);
        });
    }
}

