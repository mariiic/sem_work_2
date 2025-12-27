package org.example.views;

import lombok.Getter;
import org.example.domino.DominoChip;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;

public class DominoButton extends JButton {
    @Getter
    private DominoChip chip;
    private static final int HAND_WIDTH = 50;
    private static final int HAND_HEIGHT = 100;
    private float appearScale = 0.1f;
    private float disappearScale = 1.0f;
    private boolean isAppearing = false;
    private boolean isDisappearing = false;
    private long animationStartTime;
    private final int ANIMATION_DURATION = 500;
    private Color fillColor = new Color(184, 140, 158);
    private Color darkColor = new Color(56, 29, 42);

    public DominoButton(DominoChip chip) {
        this.chip = chip;
        setPreferredSize(new Dimension(HAND_WIDTH, HAND_HEIGHT));
        setToolTipText(chip.getLeft() + " | " + chip.getRight());
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
    }

    public void startAppearAnimation() {
        isAppearing = true;
        isDisappearing = false;
        appearScale = 0.1f;
        animationStartTime = System.currentTimeMillis();
        Timer animationTimer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - animationStartTime;
            float progress = Math.min(1.0f, (float) elapsed / ANIMATION_DURATION);
            progress = easeOutBack(progress);
            appearScale = 0.1f + 0.9f * progress;
            repaint();
            if (progress >= 1.0f) {
                ((Timer)e.getSource()).stop();
                isAppearing = false;
                appearScale = 1.0f;
                repaint();
            }
        });
        animationTimer.start();
    }

    public void startDisappearAnimation() {
        isDisappearing = true;
        isAppearing = false;
        disappearScale = 1.0f;
        animationStartTime = System.currentTimeMillis();
        Timer animationTimer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - animationStartTime;
            float progress = Math.min(1.0f, (float) elapsed / ANIMATION_DURATION);
            progress = easeInBack(progress);
            disappearScale = 1.0f - 0.9f * progress;
            repaint();
            if (progress >= 1.0f) {
                ((Timer)e.getSource()).stop();
                isDisappearing = false;
                disappearScale = 0.1f;
                setVisible(false);
            }
        });
        animationTimer.start();
    }

    private float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1;
        return (float) (1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2));
    }

    private float easeInBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1;
        return (c3 * t * t * t - c1 * t * t);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float scale = 1.0f;
        if (isAppearing) {
            scale = appearScale;
        } else if (isDisappearing) {
            scale = disappearScale;
        }
        if (scale != 1.0f) {
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            g2d.translate(centerX, centerY);
            g2d.scale(scale, scale);
            g2d.translate(-centerX, -centerY);
        }
        g2d.setColor(fillColor);
        g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
        g2d.setColor(darkColor);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
        int middleY = getHeight() / 2;
        g2d.drawLine(5, middleY, getWidth() - 5, middleY);
        drawDots(g2d, chip.getLeft(), true);
        drawDots(g2d, chip.getRight(), false);
        if (getModel().isRollover() || getModel().isPressed()) {
            g2d.setColor(new Color(100, 149, 237, 100));
            g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
        }
        if (scale != 1.0f) {
            g2d.setTransform(new AffineTransform());
        }
    }

    private void drawDots(Graphics2D g2d, int value, boolean isTop) {
        int centerX = getWidth() / 2;
        int centerY = isTop ? getHeight() / 4 : 3 * getHeight() / 4;
        int dotSize = 5;

        g2d.setColor(Color.BLACK);

        int spacing = 10;

        switch (value) {
            case 0:
                break;
            case 1:
                g2d.fillOval(centerX - dotSize/2, centerY - dotSize/2, dotSize, dotSize);
                break;
            case 2:
                g2d.fillOval(centerX - spacing, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY + spacing - dotSize, dotSize, dotSize);
                break;
            case 3:
                g2d.fillOval(centerX - dotSize/2, centerY - dotSize/2, dotSize, dotSize);
                g2d.fillOval(centerX - spacing, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY + spacing - dotSize, dotSize, dotSize);
                break;
            case 4:
                g2d.fillOval(centerX - spacing, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX - spacing, centerY + spacing - dotSize, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY + spacing - dotSize, dotSize, dotSize);
                break;
            case 5:
                g2d.fillOval(centerX - dotSize/2, centerY - dotSize/2, dotSize, dotSize);
                g2d.fillOval(centerX - spacing, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX - spacing, centerY + spacing - dotSize, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY + spacing - dotSize, dotSize, dotSize);
                break;
            case 6:
                g2d.fillOval(centerX - spacing, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX - dotSize/2, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY - spacing, dotSize, dotSize);
                g2d.fillOval(centerX - spacing, centerY + spacing - dotSize, dotSize, dotSize);
                g2d.fillOval(centerX - dotSize/2, centerY + spacing - dotSize, dotSize, dotSize);
                g2d.fillOval(centerX + spacing - dotSize, centerY + spacing - dotSize, dotSize, dotSize);
                break;
        }
    }
}
