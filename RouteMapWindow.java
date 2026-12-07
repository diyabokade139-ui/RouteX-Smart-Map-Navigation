


package com.routex;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RouteMapWindow extends JFrame {

    private final RouteMapPanel mapPanel;

    private JTextField sourceField;
    private JTextField destinationField;

    private JLabel distanceValue;
    private JLabel nodesValue;
    private JLabel timeValue;
    private JLabel statusLabel;

    private JButton calculateButton;
    private JButton saveButton;

    private JComboBox<RouteOption> routeSelector;

    private JTextArea instructionsArea;

    private JTable historyTable;
    private DefaultTableModel historyModel;

    private final RouteHistoryRepository repository =
            new RouteHistoryRepository();

    private RouteCalculator.RouteResult currentResult;

    private double[] currentSource;
    private double[] currentDestination;

    private List<Long> selectedPath;

    private double selectedDistance;

    private static final Color BACKGROUND =
            new Color(18, 22, 32);

    private static final Color PANEL =
            new Color(27, 33, 46);

    private static final Color ACCENT =
            new Color(65, 135, 255);

    private static final Color TEXT =
            new Color(235, 240, 250);

    private static final Color MUTED =
            new Color(155, 170, 195);

    public RouteMapWindow() {

        setTitle("RouteX | Smart Map Navigation");

        setSize(1400, 850);

        setMinimumSize(new Dimension(1050, 700));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        mapPanel = new RouteMapPanel();

        initializeComponents();

        buildHeader();

        buildSidebar();

        add(mapPanel, BorderLayout.CENTER);

        JLabel attribution = new JLabel(
                "Map data © OpenStreetMap contributors"
        );

        attribution.setForeground(Color.DARK_GRAY);

        attribution.setBorder(
                new EmptyBorder(5, 10, 5, 10)
        );

        add(attribution, BorderLayout.SOUTH);

        initializeDatabase();
    }

    private void initializeComponents() {

        sourceField = new JTextField(
                "21.1458, 79.0882"
        );

        destinationField = new JTextField(
                "21.1530, 79.0900"
        );

        distanceValue = createValueLabel("-- km");

        nodesValue = createValueLabel("--");

        timeValue = createValueLabel("-- min");

        statusLabel = createValueLabel(
                "Ready to navigate"
        );

        calculateButton = new JButton("Calculate Route");

        saveButton = new JButton("Save Route");

        routeSelector = new JComboBox<>();

        instructionsArea = new JTextArea();

        instructionsArea.setEditable(false);

        instructionsArea.setLineWrap(true);

        instructionsArea.setWrapStyleWord(true);

        instructionsArea.setBackground(PANEL);

        instructionsArea.setForeground(TEXT);

        instructionsArea.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        historyModel = new DefaultTableModel(
                new String[]{
                        "ID", "Distance", "Nodes", "Date"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyModel);

        historyTable.setBackground(PANEL);

        historyTable.setForeground(TEXT);

        historyTable.setSelectionBackground(ACCENT);

        historyTable.setRowHeight(25);
    }

    private void initializeDatabase() {

        try {

            repository.createTable();

            loadHistory();

        } catch (SQLException exception) {

            statusLabel.setText("Database unavailable");

            System.err.println(
                    "Database initialization failed: "
                            + exception.getMessage()
            );
        }
    }

    private void buildHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(BACKGROUND);

        header.setBorder(
                new EmptyBorder(15, 20, 15, 20)
        );

        JLabel title = new JLabel("ROUTEX");

        title.setForeground(Color.WHITE);

        title.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        JLabel subtitle = new JLabel(
                "SMART MAP NAVIGATION SYSTEM"
        );

        subtitle.setForeground(MUTED);

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );

        JPanel titlePanel = new JPanel(
                new GridLayout(2, 1)
        );

        titlePanel.setOpaque(false);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
    }

    private void buildSidebar() {

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Plan", buildPlanPanel());

        tabs.addTab("Directions", buildDirectionsPanel());

        tabs.addTab("History", buildHistoryPanel());

        tabs.setPreferredSize(
                new Dimension(365, 650)
        );

        tabs.setBackground(PANEL);

        add(tabs, BorderLayout.WEST);
    }

    private JPanel createSidebarPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(PANEL);

        panel.setBorder(
                new EmptyBorder(18, 16, 18, 16)
        );

        return panel;
    }

    private JPanel buildPlanPanel() {

        JPanel panel = createSidebarPanel();

        JLabel heading = new JLabel("Plan your journey");

        heading.setForeground(TEXT);

        heading.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);

        panel.add(Box.createVerticalStrut(22));

        addField(panel, "SOURCE LOCATION", sourceField);

        panel.add(Box.createVerticalStrut(18));

        addField(
                panel,
                "DESTINATION LOCATION",
                destinationField
        );

        panel.add(Box.createVerticalStrut(18));

        JLabel hint = new JLabel(
                "<html>Format: Latitude, Longitude</html>"
        );

        hint.setForeground(MUTED);

        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(hint);

        panel.add(Box.createVerticalStrut(20));

        styleButton(calculateButton, ACCENT);

        calculateButton.addActionListener(
                event -> calculateRoute()
        );

        panel.add(calculateButton);

        panel.add(Box.createVerticalStrut(10));

        JButton clearButton = new JButton("Clear Route");

        clearButton.addActionListener(event -> clearRoute());

        panel.add(clearButton);

        panel.add(Box.createVerticalStrut(10));

        saveButton.setEnabled(false);

        styleButton(saveButton, new Color(35, 145, 100));

        saveButton.addActionListener(
                event -> saveCurrentRoute()
        );

        panel.add(saveButton);

        panel.add(Box.createVerticalStrut(25));

        addSectionTitle(panel, "SELECT ROUTE");

        routeSelector.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        routeSelector.addActionListener(event -> {

            if (routeSelector.getSelectedItem() != null) {
                showSelectedRoute();
            }
        });

        panel.add(routeSelector);

        panel.add(Box.createVerticalStrut(25));

        addSectionTitle(panel, "ROUTE INFORMATION");

        addResult(panel, "Distance", distanceValue);

        addResult(panel, "Estimated Time", timeValue);

        addResult(panel, "Road Nodes", nodesValue);

        panel.add(Box.createVerticalStrut(25));

        addSectionTitle(panel, "STATUS");

        statusLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        panel.add(statusLabel);

        return createScrollPanel(panel);
    }

    private JPanel buildDirectionsPanel() {

        JPanel panel = createSidebarPanel();

        JLabel heading = new JLabel("Navigation Instructions");

        heading.setForeground(TEXT);

        heading.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);

        panel.add(Box.createVerticalStrut(15));

        instructionsArea.setText(
                "Calculate a route to see navigation instructions."
        );

        JScrollPane scrollPane =
                new JScrollPane(instructionsArea);

        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        scrollPane.setPreferredSize(
                new Dimension(320, 450)
        );

        panel.add(scrollPane);

        return panel;
    }

    private JPanel buildHistoryPanel() {

        JPanel panel = createSidebarPanel();

        JLabel heading = new JLabel("Saved Route History");

        heading.setForeground(TEXT);

        heading.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);

        panel.add(Box.createVerticalStrut(15));

        JScrollPane tableScroll = new JScrollPane(historyTable);

        tableScroll.setPreferredSize(
                new Dimension(320, 350)
        );

        tableScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(tableScroll);

        panel.add(Box.createVerticalStrut(15));

        JButton refreshButton = new JButton("Refresh History");

        refreshButton.addActionListener(
                event -> loadHistory()
        );

        panel.add(refreshButton);

        panel.add(Box.createVerticalStrut(10));

        JButton deleteButton = new JButton("Delete Selected");

        deleteButton.addActionListener(
                event -> deleteSelectedHistory()
        );

        panel.add(deleteButton);

        return panel;
    }

    private JPanel createScrollPanel(JPanel content) {

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.setBackground(PANEL);

        JScrollPane scroll = new JScrollPane(content);

        scroll.setBorder(null);

        scroll.getVerticalScrollBar().setUnitIncrement(15);

        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    private void addField(
            JPanel parent,
            String labelText,
            JTextField field) {

        JLabel label = new JLabel(labelText);

        label.setForeground(MUTED);

        label.setFont(
                new Font("Arial", Font.BOLD, 11)
        );

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        field.setBackground(
                new Color(39, 47, 64)
        );

        field.setForeground(Color.WHITE);

        field.setCaretColor(Color.WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(65, 80, 105)
                        ),
                        new EmptyBorder(8, 10, 8, 10)
                )
        );

        parent.add(label);

        parent.add(Box.createVerticalStrut(7));

        parent.add(field);
    }

    private void addSectionTitle(
            JPanel parent,
            String title) {

        JLabel label = new JLabel(title);

        label.setForeground(MUTED);

        label.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(label);

        parent.add(Box.createVerticalStrut(10));
    }

    private void addResult(
            JPanel parent,
            String title,
            JLabel value) {

        JLabel label = new JLabel(title);

        label.setForeground(MUTED);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(label);

        parent.add(Box.createVerticalStrut(4));

        parent.add(value);

        parent.add(Box.createVerticalStrut(12));
    }

    private JLabel createValueLabel(String value) {

        JLabel label = new JLabel(value);

        label.setForeground(Color.WHITE);

        label.setFont(
                new Font("Arial", Font.BOLD, 17)
        );

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private void styleButton(
            JButton button,
            Color color) {

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );
    }

    private double[] parseCoordinates(String value) {

        String[] parts = value.split(",");

        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Enter coordinates as latitude, longitude."
            );
        }

        double latitude =
                Double.parseDouble(parts[0].trim());

        double longitude =
                Double.parseDouble(parts[1].trim());

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {

            throw new IllegalArgumentException(
                    "Coordinates are outside valid ranges."
            );
        }

        return new double[]{latitude, longitude};
    }

    private void calculateRoute() {

        final double[] source;
        final double[] destination;

        try {

            source = parseCoordinates(sourceField.getText());

            destination =
                    parseCoordinates(destinationField.getText());

        } catch (Exception exception) {

            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Invalid Coordinates",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (calculateButton.isEnabled() == false) {
            return;
        }

        calculateButton.setEnabled(false);

        saveButton.setEnabled(false);

        statusLabel.setText("Loading road network...");

        distanceValue.setText("Calculating...");

        timeValue.setText("--");

        nodesValue.setText("--");

        SwingWorker<RouteCalculator.RouteResult, Void> worker =
                new SwingWorker<>() {

            @Override
            protected RouteCalculator.RouteResult doInBackground()
                    throws Exception {

                RouteCalculator calculator =
                        new RouteCalculator();

                return calculator.calculateRoute(
                        source[0],
                        source[1],
                        destination[0],
                        destination[1],
                        5000
                );
            }

            @Override
            protected void done() {

                calculateButton.setEnabled(true);

                try {

                    RouteCalculator.RouteResult result = get();

                    currentResult = result;

                    currentSource = source.clone();

                    currentDestination = destination.clone();

                    selectedPath = result.getPath();

                    selectedDistance = result.getDistance();

                    displayRouteOptions(result);

                    showSelectedRoute();

                    saveButton.setEnabled(true);

                    statusLabel.setText(
                            "Route calculated successfully"
                    );

                } catch (Exception exception) {

                    currentResult = null;

                    saveButton.setEnabled(false);

                    distanceValue.setText("-- km");

                    timeValue.setText("--");

                    nodesValue.setText("--");

                    statusLabel.setText("Route calculation failed");

                    Throwable cause = exception.getCause();

                    String message = cause != null
                            ? cause.getMessage()
                            : exception.getMessage();

                    JOptionPane.showMessageDialog(
                            RouteMapWindow.this,
                            message,
                            "RouteX Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void displayRouteOptions(
            RouteCalculator.RouteResult result) {

        routeSelector.removeAllItems();

        routeSelector.addItem(
                new RouteOption(
                        "Recommended Route",
                        result.getPath(),
                        result.getDistance()
                )
        );

        RouteAlternativeFinder finder =
                new RouteAlternativeFinder();

        List<RouteAlternativeFinder.AlternativeRoute> alternatives =
                finder.findAlternatives(
                        result.getGraph(),
                        result.getPath(),
                        3
                );

        int number = 1;

        for (RouteAlternativeFinder.AlternativeRoute alternative :
                alternatives) {

            routeSelector.addItem(
                    new RouteOption(
                            "Alternative " + number++,
                            alternative.getPath(),
                            alternative.getDistance()
                    )
            );
        }

        routeSelector.setSelectedIndex(0);
    }

    private void showSelectedRoute() {

        if (currentResult == null) {
            return;
        }

        RouteOption option =
                (RouteOption) routeSelector.getSelectedItem();

        if (option == null) {
            return;
        }

        selectedPath = option.path;

        selectedDistance = option.distance;

        Map<Long, RoadNode> nodes =
                currentResult.getNodes();

        Map<Long, List<RoadEdge>> graph =
                currentResult.getGraph();

        RoadNode sourceNode =
                nodes.get(selectedPath.get(0));

        RoadNode destinationNode =
                nodes.get(selectedPath.get(
                        selectedPath.size() - 1
                ));

        if (sourceNode == null || destinationNode == null) {
            statusLabel.setText("Route nodes unavailable");
            return;
        }

        RouteCalculator.RouteResult selectedResult =
                new RouteCalculator.RouteResult(
                        sourceNode,
                        destinationNode,
                        selectedPath,
                        selectedDistance,
                        nodes,
                        graph
                );

        mapPanel.displayRoute(selectedResult);

        distanceValue.setText(
                String.format("%.3f km", selectedDistance)
        );

        // Illustrative estimate using an average of 30 km/h.
        double estimatedMinutes =
                (selectedDistance / 30.0) * 60.0;

        timeValue.setText(
                String.format("%.1f min", estimatedMinutes)
        );

        nodesValue.setText(
                String.valueOf(selectedPath.size())
        );

        updateInstructions();
    }

    private void updateInstructions() {

        if (currentResult == null || selectedPath == null) {
            return;
        }

        TurnInstructionGenerator generator =
                new TurnInstructionGenerator();

        List<String> instructions =
                generator.generate(
                        selectedPath,
                        currentResult.getNodes()
                );

        StringBuilder text = new StringBuilder();

        int number = 1;

        for (String instruction : instructions) {

            text.append(number++)
                    .append(". ")
                    .append(instruction)
                    .append("\n\n");
        }

        instructionsArea.setText(text.toString());

        instructionsArea.setCaretPosition(0);
    }

    private void saveCurrentRoute() {

        if (currentResult == null
                || selectedPath == null
                || currentSource == null
                || currentDestination == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Calculate a route before saving.",
                    "RouteX",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        try {

            double estimatedMinutes =
                    (selectedDistance / 30.0) * 60.0;

            repository.saveRoute(
                    currentSource[0],
                    currentSource[1],
                    currentDestination[0],
                    currentDestination[1],
                    selectedDistance,
                    estimatedMinutes,
                    selectedPath.size(),
                    selectedPath
            );

            loadHistory();

            statusLabel.setText("Route saved successfully");

            JOptionPane.showMessageDialog(
                    this,
                    "Your route has been saved in MySQL.",
                    "Saved Successfully",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save route:\n"
                            + exception.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadHistory() {

        try {

            List<RouteHistoryRecord> records =
                    repository.getRecentRoutes();

            historyModel.setRowCount(0);

            for (RouteHistoryRecord record : records) {

                historyModel.addRow(new Object[]{
                        record.getId(),
                        String.format(
                                "%.3f km",
                                record.getDistance()
                        ),
                        record.getNodeCount(),
                        record.getCreatedAt()
                });
            }

        } catch (SQLException exception) {

            System.err.println(
                    "Could not load route history: "
                            + exception.getMessage()
            );
        }
    }

    private void deleteSelectedHistory() {

        int selectedRow =
                historyTable.getSelectedRow();

        if (selectedRow < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a route from history first.",
                    "Route History",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        long id = Long.parseLong(
                historyModel.getValueAt(selectedRow, 0).toString()
        );

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete selected route?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            repository.deleteRoute(id);

            loadHistory();

            statusLabel.setText("History record deleted");

        } catch (SQLException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearRoute() {

        mapPanel.clearRoute();

        currentResult = null;

        selectedPath = null;

        selectedDistance = 0;

        currentSource = null;

        currentDestination = null;

        routeSelector.removeAllItems();

        distanceValue.setText("-- km");

        timeValue.setText("--");

        nodesValue.setText("--");

        instructionsArea.setText(
                "Calculate a route to see navigation instructions."
        );

        saveButton.setEnabled(false);

        statusLabel.setText("Route cleared");
    }

    private static class RouteOption {

        private final String name;

        private final List<Long> path;

        private final double distance;

        RouteOption(
                String name,
                List<Long> path,
                double distance) {

            this.name = name;

            this.path = new ArrayList<>(path);

            this.distance = distance;
        }

        @Override
        public String toString() {

            return String.format(
                    "%s - %.3f km",
                    name,
                    distance
            );
        }
    }
}

