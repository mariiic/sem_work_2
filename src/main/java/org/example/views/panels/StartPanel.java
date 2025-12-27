package org.example.views.panels;

import javax.swing.*;
import java.awt.*;

public class StartPanel extends JPanel {
    public StartPanel(StartPanelListener listener) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("ДОМИНО", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 50, 0);
        add(title, gbc);

        JButton createButton = new JButton("Создать игру");
        createButton.setFont(new Font("Arial", Font.PLAIN, 20));
        createButton.setPreferredSize(new Dimension(200, 50));
        createButton.addActionListener(e -> listener.onCreateGame());
        gbc.gridy = 1; gbc.insets = new Insets(10, 0, 10, 0);
        add(createButton, gbc);

        JButton joinButton = new JButton("Войти в игру");
        joinButton.setFont(new Font("Arial", Font.PLAIN, 20));
        joinButton.setPreferredSize(new Dimension(200, 50));
        joinButton.addActionListener(e -> listener.onJoinGame());
        gbc.gridy = 2;
        add(joinButton, gbc);
    }

    public interface StartPanelListener {
        void onCreateGame();
        void onJoinGame();
    }
}
