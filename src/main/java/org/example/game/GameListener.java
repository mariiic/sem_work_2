package org.example.game;

import lombok.Getter;
import lombok.Setter;
import org.example.domino.DominoChip;
import org.example.domino.DominoFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class GameListener {
    private List<DominoChip> bank;
    private int lastPlayerId;
    private int leftSide;
    private int rightSide;
    private int skippedMoveQuantity;
    private Map<Integer, String> players;

    public GameListener() {
        this.lastPlayerId = -1;
        this.rightSide = -1;
        this.leftSide = -1;
        this.bank = DominoFactory.generateFullKit();
        this.skippedMoveQuantity = 0;
        this.players = new ConcurrentHashMap<>();
    }

    public List<DominoChip> getKitFromBank(){
        List<DominoChip> dominoChips = DominoFactory.getRandomKit(bank);
        bank.removeAll(dominoChips);
        return dominoChips;
    }

    public boolean isCorrectMove(DominoChip dominoChip){
        if (leftSide == -1 && rightSide == -1) {
            return true;
        }
        boolean isCorrectMove = false;
        if (dominoChip.getRight() == leftSide){
            isCorrectMove = true;
        } else if (dominoChip.getRight() == rightSide) {
            isCorrectMove = true;
        } else if (dominoChip.getLeft() == rightSide) {
            isCorrectMove = true;
        } else if (dominoChip.getLeft() == leftSide) {
            isCorrectMove = true;
        }
        return isCorrectMove;
    }

    public String makeMove(DominoChip dominoChip){
        String position = null;
        if (leftSide == -1 && rightSide == -1) {
            leftSide = dominoChip.getLeft();
            rightSide = dominoChip.getRight();
            position = "first-move";
        } else if (dominoChip.getRight() == leftSide){
            leftSide = dominoChip.getLeft();
            position = "chipRight-left";
        } else if (dominoChip.getRight() == rightSide) {
            rightSide = dominoChip.getLeft();
            position = "chipRight-right";
        } else if (dominoChip.getLeft() == rightSide) {
            rightSide = dominoChip.getRight();
            position = "chipLeft-right";
        } else if (dominoChip.getLeft() == leftSide) {
            leftSide = dominoChip.getRight();
            position = "chipLeft-left";
        }
        return position;
    }

    public DominoChip getChipFromBank(){
        if (isBankEmpty()){
            return null;
        }
        DominoChip dominoChip = DominoFactory.getRandomDominoChip(bank);
        bank.remove(dominoChip);
        return dominoChip;
    }

    public boolean canMakeMoveOnHand(List<DominoChip> dominoChips){
        if (rightSide == -1 || leftSide == -1){
            return true;
        }
        for (DominoChip chip: dominoChips){
            if (chip.getLeft() == rightSide || chip.getLeft() == leftSide
            || chip.getRight() == rightSide || chip.getRight() == leftSide){
                return true;
            }
        }
        return false;
    }

    public boolean isBankEmpty(){
        return bank.isEmpty();
    }

    public void skippedMoveQuantityInc(){
        skippedMoveQuantity++;
    }

    public void skippedMoveQuantityDec(){
        if(skippedMoveQuantity != 0){
            skippedMoveQuantity--;
        }
    }

    public void addPlayer(int id, String name){
        players.put(id, name);
    }

    public Map<Integer, String> getPlayers() {
        return Collections.unmodifiableMap(new HashMap<>(players));
    }
}
