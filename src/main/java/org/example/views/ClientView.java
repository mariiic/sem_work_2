package org.example.views;

import org.example.Client;
import org.example.domino.DominoChip;
import org.example.views.panels.ConnectPanel;
import org.example.views.panels.GamePanel;
import org.example.views.panels.StartPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ClientView {
    private Client client;
    private JFrame mainFrame;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private StartPanel startPanel;
    private ConnectPanel connectPanel;
    private JPanel waitingPanel;
    private GamePanel gamePanel;

    private AnimationManager animationManager;
    private Color layoutColor = new Color(112, 76, 94);
    private Color fillColor = new Color(246, 216, 228);

    public ClientView() {
        this.client = new Client(this);
        this.animationManager = new AnimationManager(this);
        initUI();
    }

    private void initUI() {
        mainFrame = new JFrame("Домино");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1000, 700);
        mainFrame.setMinimumSize(new Dimension(800, 600));
        mainFrame.setBackground(fillColor);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        createPanels();

        mainFrame.add(mainPanel);
        mainFrame.setVisible(true);
    }

    private void createPanels() {
        startPanel = new StartPanel(new StartPanel.StartPanelListener() {
            @Override
            public void onCreateGame() {
                cardLayout.show(mainPanel, "CONNECT");
            }

            @Override
            public void onJoinGame() {
                cardLayout.show(mainPanel, "CONNECT");
            }
        });
        mainPanel.add(startPanel, "START");

        connectPanel = new ConnectPanel(new ConnectPanel.ConnectListener() {
            @Override
            public void onConnect(String host, int port, String name) {
                client.joinGame(host, port, name);
            }

            @Override
            public void onCreateGame(String host, int port, String name) {
                client.createGame(host, port, name);
            }

            @Override
            public void onBack() {
                cardLayout.show(mainPanel, "START");
            }
        });
        mainPanel.add(connectPanel, "CONNECT");

        waitingPanel = createWaitingPanel();
        mainPanel.add(waitingPanel, "WAITING");

        gamePanel = new GamePanel(new GamePanel.GamePanelListener() {
            @Override
            public void onBankRequest() {
                client.requestFromBank();
            }

            @Override
            public void onSkipMove() {
                client.skipMove();
            }

            @Override
            public void onChipSelected(DominoChip chip) {
                client.makeMove(chip);
            }
        }, animationManager);
        mainPanel.add(gamePanel, "GAME");
    }

    public void setOpponentName(String name) {
        SwingUtilities.invokeLater(() -> {
            if (gamePanel != null) {
                gamePanel.setOpponentName(name);
            }
        });
    }

    public void setOpponentStatus(String status){
        SwingUtilities.invokeLater(() -> {
            if (gamePanel != null) {
                gamePanel.setOpponentStatus(status);
            }
        });
    }

    private JPanel createWaitingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel waitingLabel = new JLabel("Ожидание противника...", SwingConstants.CENTER);
        waitingLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        panel.add(waitingLabel, BorderLayout.CENTER);
        return panel;
    }

    public void showWaitingScreen() {
        cardLayout.show(mainPanel, "WAITING");
    }

    public void startGame() {
        cardLayout.show(mainPanel, "GAME");
        gamePanel.updateStatus("Игра началась!");
    }

    public void showError(String error) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(mainFrame, error, "Ошибка", JOptionPane.ERROR_MESSAGE);
        });
    }

    public void showGameOver(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(mainFrame, message, "Игра окончена", JOptionPane.INFORMATION_MESSAGE);
            gamePanel.setButtonsEnabled(false);
        });
    }

    public void setButtonsEnabled(boolean enabled) {
        SwingUtilities.invokeLater(() -> {
            gamePanel.setButtonsEnabled(enabled);
        });
    }

    public void showMove(DominoChip chip, String position) {
        SwingUtilities.invokeLater(() -> {
            BoardChip boardChip = new BoardChip(chip, position);
            gamePanel.addBoardChip(boardChip);
            Point center = new Point(300, 150);
            animationManager.startBoardChipAnimation(chip, position, center);
        });
    }

    public void updateMyHand(List<DominoChip> hand) {
        SwingUtilities.invokeLater(() -> {
            gamePanel.updateMyHand(hand);
        });
    }

    public void repaintBoard() {
        SwingUtilities.invokeLater(() -> {
            if (gamePanel != null) {
                gamePanel.repaintBoard();
            }
        });
    }

    public void repaintMyHand() {
        SwingUtilities.invokeLater(() -> {
            if (gamePanel != null) {
                gamePanel.repaintMyHand();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ClientView();
        });
    }
}
