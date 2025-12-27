package org.example.messageutil;

import lombok.Getter;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.InputStream;

public class MessageReader {
    private final ObjectInputStream objectInputStream;
    @Getter
    private volatile boolean isClosed = false;

    public MessageReader(InputStream inputStream) throws IOException {
        this.objectInputStream = new ObjectInputStream(inputStream);
    }

    public Message readMessage() throws IOException, ClassNotFoundException {
        if (isClosed) {
            throw new IOException("MessageReader is closed");
        }

        synchronized (objectInputStream) {
            return (Message) objectInputStream.readObject();
        }
    }

    public void close() throws IOException {
        if (!isClosed) {
            isClosed = true;
            objectInputStream.close();
        }
    }
}
