package org.example.views.panels;

import org.example.domino.DominoChip;
import org.example.views.AnimationManager;
import org.example.views.BoardChip;
import org.example.views.DominoButton;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GamePanel extends JPanel {
    private JLabel statusLabel;
    private OpponentPanel opponentPanel;
    private GameBoardPanel boardPanel;
    private JPanel myHandPanel;
    private JButton bankButton;
    private JButton skipButton;
    private GamePanelListener listener;
    private Color fillColor = new Color(246, 216, 228);

    public GamePanel(GamePanelListener listener, AnimationManager animationManager) {
        this.listener = listener;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("Ожидание начала игры...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(statusLabel, BorderLayout.NORTH);

        opponentPanel = new OpponentPanel();
        add(opponentPanel, BorderLayout.NORTH);

        boardPanel = new GameBoardPanel(animationManager);
        JScrollPane boardScrollPane = new JScrollPane(boardPanel);
        boardScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        boardScrollPane.setWheelScrollingEnabled(true);
        boardScrollPane.getHorizontalScrollBar().setUnitIncrement(10);
        boardScrollPane.getHorizontalScrollBar().setBlockIncrement(100);
        boardScrollPane.getHorizontalScrollBar().addAdjustmentListener(e -> {
        });
        add(boardScrollPane, BorderLayout.CENTER);

        myHandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        myHandPanel.setPreferredSize(new Dimension(0, 150));
        myHandPanel.setBackground(fillColor);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        bankButton = new JButton("Обратиться в банк");
        bankButton.addActionListener(e -> listener.onBankRequest());
        bankButton.setEnabled(false);

        skipButton = new JButton("Пропустить ход");
        skipButton.addActionListener(e -> listener.onSkipMove());
        skipButton.setEnabled(false);

        buttonPanel.add(bankButton);
        buttonPanel.add(skipButton);
        buttonPanel.setBackground(fillColor);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(myHandPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);
    }

    public void updateStatus(String text) {
        statusLabel.setText(text);
    }

    public void addBoardChip(BoardChip boardChip) {
        boardPanel.addBoardChip(boardChip);
        JScrollPane scrollPane = (JScrollPane) boardPanel.getParent().getParent();
        JScrollBar hbar = scrollPane.getHorizontalScrollBar();
        hbar.setValue(hbar.getMaximum());
    }

    public void updateMyHand(List<DominoChip> hand) {
        for (Component comp : myHandPanel.getComponents()) {
            if (comp instanceof DominoButton) {
                DominoButton button = (DominoButton) comp;
                if (!hand.contains(button.getChip())) {
                    button.startDisappearAnimation();
                    Timer removeTimer = new Timer(500, e -> {
                        myHandPanel.remove(button);
                        myHandPanel.revalidate();
                        myHandPanel.repaint();
                    });
                    removeTimer.setRepeats(false);
                    removeTimer.start();
                }
            }
        }
        for (DominoChip chip : hand) {
            boolean found = false;
            for (Component comp : myHandPanel.getComponents()) {
                if (comp instanceof DominoButton) {
                    DominoButton button = (DominoButton) comp;
                    if (button.getChip().equals(chip)) {
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                DominoButton chipButton = new DominoButton(chip);
                chipButton.addActionListener(e -> {
                    if (chipButton.isEnabled()) {
                        listener.onChipSelected(chip);

                    }
                });
                myHandPanel.add(chipButton);
                chipButton.startAppearAnimation();
            }
        }
        myHandPanel.revalidate();
        myHandPanel.repaint();
    }

    public void setButtonsEnabled(boolean enabled) {
        bankButton.setEnabled(enabled);
        skipButton.setEnabled(enabled);
    }

    public void repaintBoard() {
        if (boardPanel != null) {
            boardPanel.repaint();
        }
    }

    public void repaintMyHand() {
        if (myHandPanel != null) {
            myHandPanel.repaint();
        }
    }

    public void setOpponentName(String name) {
        if (opponentPanel != null) {
            opponentPanel.setOpponentName(name);
        }
    }

    public void setOpponentStatus(String status) {
        if (opponentPanel != null) {
            opponentPanel.setOpponentStatus(status);
        }
    }

    public interface GamePanelListener {
        void onBankRequest();
        void onSkipMove();
        void onChipSelected(DominoChip chip);
    }
}
