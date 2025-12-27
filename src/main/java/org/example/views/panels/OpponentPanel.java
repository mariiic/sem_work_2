package org.example.views.panels;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;

public class OpponentPanel extends JPanel {
    private ImageIcon icon;
    private Color fillColor = new Color(246, 216, 228);
    private String opponentName;
    private String status;

    public OpponentPanel() {
        this.icon = loadOpponentIcon();
        setPreferredSize(new Dimension(200, 120));
        setBackground(fillColor);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
    }

    public void setOpponentName(String name) {
        this.opponentName = name != null ? name : "Соперник";
        repaint();
    }

    public void setOpponentStatus(String status) {
        this.status = status;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int iconWidth = (icon != null && icon.getImage() != null) ? icon.getIconWidth() : 80;
        int textAreaWidth = getWidth() - iconWidth - 20;
        if (icon != null && icon.getImage() != null) {
            int iconX = 10;
            int iconY = (getHeight() - icon.getIconHeight()) / 2;
            icon.paintIcon(this, g, iconX, iconY);
        } else {
            int iconX = 10;
            int iconY = (getHeight() - 80) / 2;
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(iconX, iconY, 80, 80);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(iconX, iconY, 80, 80);
        }
        int textX = iconWidth + 20;
        int textY = getHeight() / 2;
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        String displayName = opponentName;
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(displayName);
        if (textWidth > textAreaWidth) {
            while (textWidth > textAreaWidth && displayName.length() > 3) {
                displayName = displayName.substring(0, displayName.length() - 1);
                textWidth = fm.stringWidth(displayName + "...");
            }
            displayName = displayName + "...";
        }
        int textBaselineY = textY + fm.getAscent() / 2 - fm.getHeight() / 2;
        g2d.drawString(displayName, textX, textBaselineY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.setColor(Color.DARK_GRAY);
        int statusY = textBaselineY + 20;
        g2d.drawString(status, textX, statusY);
    }

    private ImageIcon loadOpponentIcon() {
        try {
            URL imageUrl = getClass().getClassLoader().getResource("player.png");
            if (imageUrl != null) {
                ImageIcon icon = new ImageIcon(imageUrl);
                Image scaledImage = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }
            File file = new File("opponent.png");
            if (file.exists()) {
                ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                Image scaledImage = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }
        } catch (Exception e) {
            System.err.println("Не удалось загрузить иконку соперника: " + e.getMessage());
        }
        return null;
    }
}
