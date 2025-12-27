package org.example.messageutil;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.example.domino.DominoChip;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Message implements Serializable {
    private MessageType type;
    private DominoChip dominoChip;
    private List<DominoChip> dominoChips;
    private String messageText;
    private int authorId;

    public Message(MessageType type, DominoChip dominoChip, int authorId) {
        this.type = type;
        this.dominoChip = dominoChip;
        this.authorId = authorId;
        this.messageText = null;
        this.dominoChips = null;
    }

    public Message(MessageType type, DominoChip dominoChip, String messageText, int authorId) {
        this.type = type;
        this.dominoChip = dominoChip;
        this.messageText = messageText;
        this.authorId = authorId;
        this.dominoChips = null;
    }

    public Message(MessageType type, List<DominoChip> dominoChips, int authorId) {
        this.type = type;
        this.dominoChips = dominoChips;
        this.authorId = authorId;
        this.dominoChip = null;
        this.messageText = null;
    }
}
