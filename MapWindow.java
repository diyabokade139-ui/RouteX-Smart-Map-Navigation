package com.routex;

import javax.swing.*;
import java.awt.*;

public class MapWindow extends JFrame {

    private MapPanel mapPanel;

    public MapWindow() {

        setTitle("RouteX | Smart Navigation System");

        setSize(1250, 750);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 25, 40));
        header.setPreferredSize(new Dimension(100, 65));

        JLabel title = new JLabel("  ROUTEX");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial",
                Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "SMART MAP NAVIGATION  ");
        subtitle.setForeground(Color.LIGHT_GRAY);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(
                sidebar, BoxLayout.Y_AXIS));

        sidebar.setBackground(new Color(28, 34, 52));
        sidebar.setPreferredSize(new Dimension(270, 600));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 15, 20, 15));

        JLabel navigation = new JLabel("Navigation");
        navigation.setForeground(Color.WHITE);
        navigation.setFont(new Font("Arial",
                Font.BOLD, 21));

        JTextField source = new JTextField(
                "Enter starting location");

        JTextField destination = new JTextField(
                "Enter destination");

        styleField(source);
        styleField(destination);

        JButton search = new JButton("Find Route");
        JButton reset = new JButton("Reset Map");

        styleButton(search);
        styleButton(reset);

        JLabel status = new JLabel(
                "Map loaded successfully");

        status.setForeground(Color.GREEN);

        JLabel info = new JLabel(
                "<html>PHASE 1<br><br>" +
                "Real-world map display<br>" +
                "Sample location markers<br>" +
                "Graph engine coming next" +
                "</html>");

        info.setForeground(Color.LIGHT_GRAY);

        sidebar.add(navigation);
        sidebar.add(Box.createVerticalStrut(25));
        sidebar.add(new JLabel("Starting Point"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(source);
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(new JLabel("Destination"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(destination);
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(search);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(reset);
        sidebar.add(Box.createVerticalStrut(25));
        sidebar.add(status);
        sidebar.add(Box.createVerticalStrut(30));
        sidebar.add(info);

        // Map
        mapPanel = new MapPanel();

        // Button actions
        reset.addActionListener(e -> mapPanel.resetMap());

        search.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        "Route calculation will be added " +
                        "in Phase 3."
                )
        );

        // Attribution
        JLabel attribution = new JLabel(
                " Map data © OpenStreetMap contributors "
        );
        attribution.setOpaque(true);
        attribution.setBackground(Color.WHITE);

        JPanel mapContainer = new JPanel(
                new BorderLayout());

        mapContainer.add(mapPanel, BorderLayout.CENTER);
        mapContainer.add(attribution, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(mapContainer, BorderLayout.CENTER);
    }

    private void styleField(JTextField field) {

        field.setMaximumSize(
                new Dimension(240, 38));

        field.setPreferredSize(
                new Dimension(240, 38));

        field.setForeground(Color.DARK_GRAY);
        field.setFont(new Font("Arial",
                Font.PLAIN, 13));
    }

    private void styleButton(JButton button) {

        button.setMaximumSize(
                new Dimension(240, 42));

        button.setBackground(
                new Color(80, 110, 255));

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(new Font("Arial",
                Font.BOLD, 14));
    }
}
