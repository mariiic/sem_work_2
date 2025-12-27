package org.example;

import lombok.Getter;
import lombok.Setter;
import org.example.domino.DominoChip;
import org.example.messageutil.Message;
import org.example.messageutil.MessageReader;
import org.example.messageutil.MessageType;
import org.example.messageutil.MessageWriter;
import org.example.views.ClientView;

import javax.swing.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Client {
    private Socket socket;
    private MessageReader reader;
    private MessageWriter writer;
    private ClientView view;
    private String username;
    @Setter
    private int playerId;
    private volatile boolean isMyTurn = false;
    private volatile boolean gameStarted = false;
    @Getter
    private List<DominoChip> myHand = new ArrayList<>();
    private ExecutorService executor = Executors.newCachedThreadPool();

    public Client(ClientView view) {
        this.view = view;
    }

    public void createGame(String host, int port, String username) {
        executor.submit(() -> {
            try {
                this.username = username;
                startServer(port);
                while (true){
                    try {
                        Socket socket1 = new Socket(host, port);
                        connectToServer(socket1);
                        break;
                    } catch (IOException e) {
                        Thread.sleep(100);
                    }
                }
                SwingUtilities.invokeLater(() -> {
                    view.showWaitingScreen();
                });
            } catch (Exception e) {
                view.showError("Не удалось создать игру: " + e.getMessage());
            }
        });
    }

    private void startServer(int port) {
        Server server;
        Thread serverThread;
        server = new Server(port);
        serverThread = new Thread(() -> {
            try {
                System.out.println("Запуск сервера на порту " + port);
                server.start();
            } catch (Exception e) {
                view.showError("Ошибка сервера: " + e.getMessage());
            }
        });
        serverThread.start();
    }

    public void joinGame(String host, int port, String username) {
        executor.submit(() -> {
            try {
                this.username = username;
                connectToServer(new Socket(host, port));
            } catch (Exception e) {
                view.showError("Не удалось подключиться: " + e.getMessage());
            }
        });
    }

    private void connectToServer(Socket socket) throws IOException {
        this.socket = socket;
        OutputStream out = socket.getOutputStream();
        this.writer = new MessageWriter(out);
        InputStream in = socket.getInputStream();
        this.reader = new MessageReader(in);
        startMessageListener();
    }

    private void startMessageListener() {
        executor.submit(() -> {
            try {
                while (socket != null && socket.isConnected() && !socket.isClosed()) {
                    Message message = reader.readMessage();
                    switch (message.getType()) {
                        case GAME_STARTED:
                            String opponentName = message.getMessageText();
                            view.setOpponentName(opponentName);
                            gameStarted = true;
                            if (message.getAuthorId() == playerId){
                                view.setOpponentStatus("Ожидает ваш ход");
                                view.setButtonsEnabled(true);
                                isMyTurn = true;
                            } else {
                                view.setOpponentStatus("Ходит");
                            }
                            view.startGame();
                            if (myHand != null && !myHand.isEmpty()) {
                                view.updateMyHand(myHand);
                            }
                            break;
                        case PLAYER_JOINED:
                            this.myHand = message.getDominoChips();
                            this.playerId = message.getAuthorId();
                            writer.writeTextMessage(MessageType.TEXT_MESSAGE, username, playerId);
                            view.updateMyHand(myHand);
                            break;
                        case CORRECT_MOVE:
                            DominoChip movedChip = message.getDominoChip();
                            String position = message.getMessageText();
                            int moverId = message.getAuthorId();
                            handleCorrectMove(moverId, movedChip, position);
                            break;
                        case MOVE_SKIPPED:
                            int skippedPlayerId = message.getAuthorId();
                            if (skippedPlayerId == playerId) {
                                isMyTurn = false;
                                view.setButtonsEnabled(false);
                            } else {
                                isMyTurn = true;
                                view.setButtonsEnabled(true);
                            }
                            break;
                        case BANK_RESPONSE:
                            DominoChip newChip = message.getDominoChip();
                            if (newChip != null) {
                                myHand.add(newChip);
                                Timer timer = new Timer(500, e -> {
                                    view.updateMyHand(myHand);
                                });
                                timer.setRepeats(false);
                                timer.start();
                            }
                            break;
                        case INCORRECT_MOVE:
                            view.showError("Некорректный ход");
                            break;
                        case INCORRECT_TURN:
                            view.showError("Сейчас не ваш ход");
                            break;
                        case INCORRECT_BANK_REQUEST:
                            view.showError(message.getMessageText());
                            break;
                        case GAME_OVER:
                            int winnerId = message.getAuthorId();
                            if (winnerId == playerId) {
                                view.showGameOver("Вы победили!");
                            } else {
                                view.showGameOver(message.getMessageText());
                            }
                            break;
                        case DRAW:
                            view.showGameOver("Игра окончена ничьёй");
                            break;
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                if (!socket.isClosed()) {
                    view.showError("Соединение с сервером потеряно");
                }
            }
        });
    }

    private void handleCorrectMove(int moverId, DominoChip movedChip, String position) {
        if (moverId == playerId) {
            removeChipFromHand(movedChip);
            SwingUtilities.invokeLater(() -> {
                view.updateMyHand(myHand);
                view.showMove(movedChip, position);
                view.setOpponentStatus("Ходит");
            });
            isMyTurn = false;
            view.setButtonsEnabled(false);
        } else {
            SwingUtilities.invokeLater(() -> {
                view.showMove(movedChip, position);
                view.setOpponentStatus("Ожидает ваш ход");
            });
            isMyTurn = true;
            view.setButtonsEnabled(true);
        }
    }

    private void removeChipFromHand(DominoChip chipToRemove) {
        DominoChip chipToDelete = null;
        for (DominoChip chip : myHand) {
            if (chip.getLeft() == chipToRemove.getLeft() &&
                    chip.getRight() == chipToRemove.getRight()) {
                chipToDelete = chip;
                break;
            }
        }
        if (chipToDelete != null) {
            myHand.remove(chipToDelete);
        }
    }

    public void makeMove(DominoChip chip) {
        if (!isMyTurn || !gameStarted) return;
        executor.submit(() -> {
            try {
                Message moveMessage = new Message(MessageType.MOVE, chip, playerId);
                writer.writeMessage(moveMessage);
            } catch (IOException e) {
                view.showError("Ошибка отправки хода");
            }
        });
    }

    public void requestFromBank() {
        if (!isMyTurn || !gameStarted) return;
        executor.submit(() -> {
            try {
                writer.writeSimpleMessage(MessageType.BANK_REQUEST, playerId);
            } catch (IOException e) {
                view.showError("Ошибка запроса к банку");
            }
        });
    }

    public void skipMove() {
        if (!isMyTurn || !gameStarted) return;
        executor.submit(() -> {
            try {
                writer.writeSimpleMessage(MessageType.SKIP_MOVE, playerId);
            } catch (IOException e) {
                view.showError("Ошибка при пропуске хода");
            }
        });
    }
}
