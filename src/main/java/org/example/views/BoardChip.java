package org.example.views;

import lombok.Getter;
import lombok.Setter;
import org.example.domino.DominoChip;

import java.awt.*;
import java.awt.geom.AffineTransform;

@Setter
@Getter
public class BoardChip {
    private DominoChip chip;
    private String position;

    private static final int TABLE_CHIP_WIDTH = 20;
    private static final int TABLE_CHIP_HEIGHT = 40;
    private static final int DOT_SIZE = 3;
    private static final int SMALL_SPACING = 4;
    private static final int MEDIUM_SPACING = 2;
    private Color fillColor = new Color(184, 140, 158);
    private Color darkColor = new Color(56, 29, 42);

    public BoardChip(DominoChip chip, String position) {
        this.chip = chip;
        this.position = position;
    }

    public void draw(Graphics2D g2d, int x, int y, Float scale) {
        if (scale != null && scale != 1.0f) {
            AffineTransform originalTransform = g2d.getTransform();
            g2d.translate(x, y);
            g2d.scale(scale, scale);
            g2d.translate(-x, -y);
            drawChipInternal(g2d, x, y);
            g2d.setTransform(originalTransform);
        } else {
            drawChipInternal(g2d, x, y);
        }
    }

    private void drawChipInternal(Graphics2D g2d, int x, int y) {
        boolean isDouble = chip.isDouble();
        boolean horizontal = !isDouble;
        int chipWidth, chipHeight;
        if (horizontal) {
            chipWidth = TABLE_CHIP_HEIGHT;
            chipHeight = TABLE_CHIP_WIDTH;
        } else {
            chipWidth = TABLE_CHIP_WIDTH;
            chipHeight = TABLE_CHIP_HEIGHT;
        }
        int drawX = x - chipWidth / 2;
        int drawY = y - chipHeight / 2;
        g2d.setColor(fillColor);
        g2d.fillRoundRect(drawX, drawY, chipWidth, chipHeight, 6, 6);
        g2d.setColor(darkColor);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(drawX, drawY, chipWidth, chipHeight, 6, 6);
        boolean flipChip = needFlip();
        if (horizontal) {
            int middleX = x;
            g2d.drawLine(middleX, drawY + 5, middleX, drawY + chipHeight - 5);
            int leftValue = flipChip ? chip.getRight() : chip.getLeft();
            int rightValue = flipChip ? chip.getLeft() : chip.getRight();
            drawDots(g2d, leftValue, drawX + chipWidth / 4, y, chipWidth, chipHeight, true, horizontal);
            drawDots(g2d, rightValue, drawX + 3 * chipWidth / 4, y, chipWidth, chipHeight, false, horizontal);
        } else {
            int middleY = y;
            g2d.drawLine(drawX + 5, middleY, drawX + chipWidth - 5, middleY);
            int value = chip.getLeft();
            int topCenterX = x;
            int topCenterY = drawY + chipHeight / 4;
            int bottomCenterX = x;
            int bottomCenterY = drawY + 3 * chipHeight / 4;
            drawDots(g2d, value, topCenterX, topCenterY, chipWidth, chipHeight, true, horizontal);
            drawDots(g2d, value, bottomCenterX, bottomCenterY, chipWidth, chipHeight, false, horizontal);
        }
    }

    private boolean needFlip() {
        if (chip.isDouble()) return false;
        if (position.contains("-left")) {
            if (position.startsWith("chipLeft-")) {
                return true;
            } else if (position.startsWith("chipRight-")) {
                return false;
            }
        } else if (position.contains("-right")) {
            if (position.startsWith("chipLeft-")) {
                return false;
            } else if (position.startsWith("chipRight-")) {
                return true;
            }
        }
        return false;
    }

    private void drawDots(Graphics2D g2d, int value, int centerX, int centerY,
                          int chipWidth, int chipHeight, boolean isLeftOrTop,
                          boolean horizontal) {
        g2d.setColor(darkColor);
        if (horizontal) {
            if (isLeftOrTop) {
                centerX -= SMALL_SPACING;
            } else {
                centerX += SMALL_SPACING;
            }
        } else {
            if (isLeftOrTop) {
                centerY -= SMALL_SPACING;
            } else {
                centerY += SMALL_SPACING;
            }
        }

        switch (value) {
            case 1:
                g2d.fillOval(centerX - DOT_SIZE/2, centerY - DOT_SIZE/2, DOT_SIZE, DOT_SIZE);
                break;
            case 2:
                g2d.fillOval(centerX - SMALL_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                break;
            case 3:
                g2d.fillOval(centerX - DOT_SIZE/2, centerY - DOT_SIZE/2, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - SMALL_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                break;
            case 4:
                g2d.fillOval(centerX - SMALL_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - SMALL_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                break;
            case 5:
                g2d.fillOval(centerX - DOT_SIZE/2, centerY - DOT_SIZE/2, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - SMALL_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - SMALL_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                break;
            case 6:
                g2d.fillOval(centerX - SMALL_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - DOT_SIZE/2, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY - SMALL_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - SMALL_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX - DOT_SIZE/2, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                g2d.fillOval(centerX + MEDIUM_SPACING, centerY + MEDIUM_SPACING, DOT_SIZE, DOT_SIZE);
                break;
        }
    }

    public int getWidthOnBoard() {
        return chip.isDouble() ? TABLE_CHIP_WIDTH : TABLE_CHIP_HEIGHT;
    }
}

