package org.example.messageutil;

import lombok.Getter;
import org.example.domino.DominoChip;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

public class MessageWriter {
    private final ObjectOutputStream objectOutputStream;
    @Getter
    private volatile boolean isClosed = false;

    public MessageWriter(OutputStream outputStream) throws IOException {
        this.objectOutputStream = new ObjectOutputStream(outputStream);
    }

    public void writeMessage(Message message) throws IOException {
        if (isClosed) {
            throw new IOException("MessageWriter is closed");
        }

        synchronized (objectOutputStream) {
            objectOutputStream.writeObject(message);
            objectOutputStream.flush();
        }
    }

    public void writeTextMessage(MessageType type, String messageText, int authorId) throws IOException {
        Message message = new Message(type, null, null, messageText, authorId);
        writeMessage(message);
    }

    public void writeChipMessage(MessageType type, DominoChip dominoChip, int authorId) throws IOException {
        Message message = new Message(type, dominoChip, authorId);
        writeMessage(message);
    }

    public void writeSimpleMessage(MessageType type, int authorId) throws IOException {
        Message message = new Message(type, null, null, null, authorId);
        writeMessage(message);
    }

    public void close() throws IOException {
        if (!isClosed) {
            isClosed = true;
            objectOutputStream.close();
        }
    }
}
