package org.example;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.example.domino.DominoChip;
import org.example.exception.InvalidServerPortException;
import org.example.game.GameListener;
import org.example.messageutil.Message;
import org.example.messageutil.MessageType;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Getter
@Setter
@RequiredArgsConstructor
public class Server {
    private final int port;
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private GameListener gameListener;
    private static final int MAX_USERS_QUANTITY = 2;

    public void start(){
        try {
            ServerSocket socket = createServerSocket();
            this.setServerSocket(socket);
            this.setGameListener(new GameListener());
            this.clients = new ArrayList<>();
            startServer();
        } catch (InvalidServerPortException e) {
            throw new RuntimeException(e);
        }
    }

    private ServerSocket createServerSocket(){
        ServerSocket serverSocket;
        try {
            serverSocket = new ServerSocket(port);
        } catch (Exception e){
            throw new InvalidServerPortException();
        }
        return serverSocket;
    }

    public void startServer(){
        try {
            while (!serverSocket.isClosed()){
                Socket socket = serverSocket.accept();
                if (clients.size() >= MAX_USERS_QUANTITY) {
                    System.out.println("SERVER: Connection attempt blocked. Max clients reached.");
                    sendLimitExceededMessage(socket);
                    continue;
                }
                ClientHandler clientHandler = new ClientHandler(socket, this, gameListener);
                clients.add(clientHandler);
                Thread thread = new Thread(clientHandler);
                thread.setDaemon(true);
                thread.start();
                if (clients.size() == MAX_USERS_QUANTITY){
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    startGame();
                }
            }
        } catch (IOException e) {
            closeServer();
        }
    }

    private void startGame() {
        System.out.println("SERVER: Starting game with 2 players");
        Random random = new Random();
        int firstPlayerId = random.nextBoolean() ? 1 : 2;
        gameListener.setLastPlayerId(firstPlayerId == 1 ? 2 : 1);
        broadcastStartMessageToAllUsers(new Message(
                MessageType.GAME_STARTED,
                null,
                null,
                firstPlayerId
        ));
    }

    private void broadcastStartMessageToAllUsers(Message message) {
        for (ClientHandler clientHandler: clients){
            clientHandler.broadcastStartMessage(message);
        }
    }

    public void closeServer(){
        try {
            if (serverSocket != null){
                broadcastMessageToAllUsers(new Message(MessageType.TEXT_MESSAGE, null, "Сервер прервал соединение", 0));
                for (ClientHandler clientHandler: clients){
                    clientHandler.closeEverything();
                }
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
    }

    public void sendLimitExceededMessage(Socket socket) throws IOException{
        try (BufferedWriter bufferedWriter =
                     new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {
            bufferedWriter.write("В этой игре уже есть 2 игрока");
            bufferedWriter.newLine();
            bufferedWriter.flush();
        } finally {
            socket.close();
        }
    }

    public void broadcastMessageToAllUsers(Message message){
        for (ClientHandler clientHandler: clients){
            clientHandler.broadcastMessage(message);
        }
    }
}
