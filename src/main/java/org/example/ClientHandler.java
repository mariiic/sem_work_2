package org.example;

import lombok.Getter;
import org.example.domino.DominoChip;
import org.example.game.GameListener;
import org.example.messageutil.Message;
import org.example.messageutil.MessageReader;
import org.example.messageutil.MessageType;
import org.example.messageutil.MessageWriter;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Getter
public class ClientHandler implements Runnable{
    private Socket clientSocket;
    private Server server;
    private GameListener gameListener;
    private MessageReader reader;
    private MessageWriter writer;
    private volatile boolean shouldExit;
    private List<DominoChip> currentHand;
    private int playerId;

    public ClientHandler(Socket clientSocket, Server server, GameListener gameListener) {
        this.shouldExit = false;
        this.clientSocket = clientSocket;
        this.server = server;
        this.gameListener = gameListener;
        this.currentHand = gameListener.getKitFromBank();
        this.playerId = server.getClients().size() + 1;
        try {
            OutputStream out = clientSocket.getOutputStream();
            this.writer = new MessageWriter(out);
            InputStream in = clientSocket.getInputStream();
            this.reader = new MessageReader(in);
            broadcastMessage(new Message(MessageType.PLAYER_JOINED, null, currentHand, null, playerId));
        } catch (IOException e) {
            System.err.println("Ошибка создания потоков: " + e.getMessage());
            closeEverything();
        }
    }

    public void run() {
        Message messageFromClient;
        try {
            while (clientSocket.isConnected() && !clientSocket.isClosed() && !shouldExit){
                messageFromClient = reader.readMessage();
                MessageType type = messageFromClient.getType();
                int authorId = messageFromClient.getAuthorId();
                switch (type){
                    case TEXT_MESSAGE:
                        gameListener.addPlayer(authorId, messageFromClient.getMessageText());
                        break;
                    case MOVE:
                        DominoChip dominoChip = messageFromClient.getDominoChip();
                        handleMove(authorId, dominoChip);
                        break;
                    case BANK_REQUEST:
                        handleBankRequest(authorId);
                        break;
                    case SKIP_MOVE:
                        handleSkipMove(authorId);
                        break;
                }
            }
        } catch (IOException | ClassNotFoundException e ) {

        } finally {
            closeEverything();
        }
    }

    private void handleMove(int authorId, DominoChip dominoChip) throws IOException {
        if (gameListener.getLastPlayerId() == authorId){
            writer.writeSimpleMessage(MessageType.INCORRECT_TURN, authorId);
        }
        if (!gameListener.isCorrectMove(dominoChip)){
            writer.writeSimpleMessage(MessageType.INCORRECT_MOVE, authorId);
        } else {
            String move = gameListener.makeMove(dominoChip);
            broadcastMessageToAllUsers(new Message(MessageType.CORRECT_MOVE, dominoChip, null, move, authorId));
            removeChipFromHand(dominoChip);
            gameListener.setLastPlayerId(authorId);
            gameListener.skippedMoveQuantityDec();
            if (currentHand.isEmpty()){
                String winnerName = gameListener.getPlayers().get(authorId);
                broadcastMessageToAllUsers(new Message(MessageType.GAME_OVER, null, null, "Игра окончена! Победил игрок %s".formatted(winnerName), authorId));
            }
        }
    }

    private void handleBankRequest(int authorId) throws IOException {
        if (gameListener.isBankEmpty()){
            writer.writeMessage(new Message(MessageType.INCORRECT_BANK_REQUEST, null, "В банке нет фишек", authorId));
            return;
        }
        if (gameListener.canMakeMoveOnHand(currentHand)){
            writer.writeMessage(new Message(MessageType.INCORRECT_BANK_REQUEST, null, "У вас есть по крайней мере один доступный ход", authorId));
        } else {
            DominoChip newChip = gameListener.getChipFromBank();
            writer.writeChipMessage(MessageType.BANK_RESPONSE, newChip, authorId);
            currentHand.add(newChip);
        }
    }

    private void handleSkipMove(int authorId) throws IOException {
        if (!gameListener.isBankEmpty()){
            writer.writeMessage(new Message(MessageType.INCORRECT_BANK_REQUEST, null, "Обратитесь в банк за новой фишкой", authorId));
            return;
        }
        if (gameListener.canMakeMoveOnHand(currentHand)){
            writer.writeMessage(new Message(MessageType.INCORRECT_BANK_REQUEST, null, "У вас есть по крайней мере один доступный ход", authorId));
        } else {
            gameListener.setLastPlayerId(authorId);
            gameListener.skippedMoveQuantityInc();
            if (gameListener.getSkippedMoveQuantity() >= 2){
                broadcastMessageToAllUsers(new Message(MessageType.DRAW, null, null, null, 0));
            } else {
                broadcastMessageToAllUsers(new Message(MessageType.MOVE_SKIPPED, null, null, null, authorId));
            }
        }
    }

    private void removeChipFromHand(DominoChip dominoChip) {
        Iterator<DominoChip> iterator = currentHand.iterator();
        while (iterator.hasNext()) {
            DominoChip chip = iterator.next();
            if (chip.getLeft() == dominoChip.getLeft() &&
                    chip.getRight() == dominoChip.getRight()) {
                iterator.remove();
                return;
            }
        }
    }

    public void broadcastMessageToAllUsers(Message message){
        server.broadcastMessageToAllUsers(message);
    }

    public void broadcastMessage(Message message){
        try {
            if (clientSocket.isConnected() && !shouldExit && !clientSocket.isClosed()){
                writer.writeMessage(message);
            }
        } catch (IOException e) {
            closeEverything();
        }
    }

    public void broadcastStartMessage(Message message){
        message.setMessageText(getOpponentName(playerId));
        broadcastMessage(message);
    }

    private String getOpponentName(int playerId){
        Map<Integer, String> players = gameListener.getPlayers();

        return players.entrySet().stream()
                .filter(e -> e.getKey() != playerId)
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse("Соперник");
    }

    public void closeEverything(){
        try {
            shouldExit = true;
            if (reader != null){
                reader.close();
            }
            if (writer != null){
                writer.close();
            }
            if (clientSocket != null){
                clientSocket.close();
            }
        } catch (IOException ignored)  {
        }
    }
}
