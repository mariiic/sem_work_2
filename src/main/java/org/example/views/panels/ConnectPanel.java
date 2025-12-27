package org.example.views.panels;

import javax.swing.*;
import java.awt.*;

public class ConnectPanel extends JPanel {
    private JTextField hostField;
    private JTextField portField;
    private JTextField nameField;

    public ConnectPanel(ConnectListener listener) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel hostLabel = new JLabel("Хост:");
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        add(hostLabel, gbc);
        hostField = new JTextField("localhost", 15);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        add(hostField, gbc);

        JLabel portLabel = new JLabel("Порт:");
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        add(portLabel, gbc);
        portField = new JTextField("12", 15);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        add(portField, gbc);

        JLabel nameLabel = new JLabel("Имя:");
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        add(nameLabel, gbc);
        nameField = new JTextField("Игрок", 15);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        add(nameField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton connectButton = new JButton("Подключиться");
        connectButton.addActionListener(e -> listener.onConnect(getHost(), getPort(), getName()));
        buttonPanel.add(connectButton);

        JButton createButton = new JButton("Создать игру");
        createButton.addActionListener(e -> listener.onCreateGame(getHost(), getPort(), getName()));
        buttonPanel.add(createButton);
        JButton backButton = new JButton("Назад");
        backButton.addActionListener(e -> listener.onBack());
        buttonPanel.add(backButton);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(buttonPanel, gbc);
    }

    public String getHost() { return hostField.getText(); }
    public int getPort() {
        try {
            return Integer.parseInt(portField.getText());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    public String getName() { return nameField.getText(); }

    public interface ConnectListener {
        void onConnect(String host, int port, String name);
        void onCreateGame(String host, int port, String name);
        void onBack();
    }
}
