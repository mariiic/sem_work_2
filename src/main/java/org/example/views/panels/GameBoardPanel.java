package org.example.views.panels;

import lombok.Getter;
import org.example.views.AnimationManager;
import org.example.views.BoardChip;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameBoardPanel extends JPanel {
    @Getter
    private List<BoardChip> boardChips = new ArrayList<>();
    private AnimationManager animationManager;
    private Color fillColor = new Color(250, 231, 221);

    private int tableRight;
    private int tableBottom;
    private int tablePadding = 20;

    private int panelWidth = 600;
    private int panelHeight = 300;

    private int drawingOffsetX = 0;

    public GameBoardPanel(AnimationManager animationManager) {
        this.animationManager = animationManager;
        setPreferredSize(new Dimension(600, 300));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        tableRight = getWidth() - 50;
        tableBottom = getHeight() - 50;
        drawBoard(g);
    }

    private void drawBoard(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(fillColor);
        g2d.fillRoundRect(50, 50, getWidth() - 100, getHeight() - 100, 20, 20);
        drawDominoChipsOnBoard(g2d);
    }

    private void drawDominoChipsOnBoard(Graphics2D g2d) {
        if (boardChips.isEmpty()) return;
        int centerY = getHeight() / 2;
        int spacing = 10;
        int firstW = boardChips.get(0).getWidthOnBoard();
        int tempLeftX = 0, tempRightX = 0;
        int leftMostX = -firstW / 2, rightMostX = firstW / 2;
        int lastL = tempLeftX, lastR = tempRightX;
        int lastLW = firstW, lastRW = firstW;

        for (int i = 1; i < boardChips.size(); i++) {
            BoardChip bc = boardChips.get(i);
            int curW = bc.getWidthOnBoard();
            if (bc.getPosition().contains("-left")) {
                lastL -= (lastLW / 2 + curW / 2 + spacing);
                leftMostX = Math.min(leftMostX, lastL - curW / 2);
                lastLW = curW;
            } else if (bc.getPosition().contains("-right")) {
                lastR += (lastRW / 2 + curW / 2 + spacing);
                rightMostX = Math.max(rightMostX, lastR + curW / 2);
                lastRW = curW;
            }
        }
        int totalW = rightMostX - leftMostX;
        int requiredWidth = totalW + (tablePadding * 2);

        int newPanelWidth = Math.max(panelWidth, requiredWidth);
        if (newPanelWidth > panelWidth) {
            panelWidth = newPanelWidth;
            setPreferredSize(new Dimension(panelWidth, panelHeight));
            revalidate();
        }

        int visibleCenterX = getWidth() / 2;
        drawingOffsetX = visibleCenterX - (leftMostX + totalW / 2);

        BoardChip first = boardChips.get(0);
        Float scale = animationManager.getAnimationScale(first.getChip(), true);
        first.draw(g2d, drawingOffsetX, centerY, scale);

        int curLX = drawingOffsetX, curRX = drawingOffsetX;
        int prevLW = first.getWidthOnBoard(), prevRW = prevLW;

        for (int i = 1; i < boardChips.size(); i++) {
            BoardChip bc = boardChips.get(i);
            int curW = bc.getWidthOnBoard();
            scale = animationManager.getAnimationScale(bc.getChip(), true);

            if (bc.getPosition().contains("-left")) {
                curLX -= (prevLW / 2 + curW / 2 + spacing);
                bc.draw(g2d, curLX, centerY, scale);
                prevLW = curW;
            } else if (bc.getPosition().contains("-right")) {
                curRX += (prevRW / 2 + curW / 2 + spacing);
                bc.draw(g2d, curRX, centerY, scale);
                prevRW = curW;
            }
        }
    }

    public void addBoardChip(BoardChip boardChip) {
        boardChips.add(boardChip);
        repaint();
    }
}
