package org.example.domino;

import org.example.exception.EmptyBankException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DominoFactory {
    public static List<DominoChip> generateFullKit() {
        List<DominoChip> dominoChips = new ArrayList<>();
        for (int i = 0; i <= 6; i++) {
            for (int j = i; j <= 6; j++) {
                dominoChips.add(new DominoChip(i, j));
            }
        }
        return dominoChips;
    }

    public static List<DominoChip> getRandomKit(List<DominoChip> dominoChips){
        List<DominoChip> hand = new ArrayList<>();
        Collections.shuffle(dominoChips);
        for (int i = 0; i < 7; i++) {
            hand.add(dominoChips.remove(0));
        }
        return hand;
    }

    public static DominoChip getRandomDominoChip(List<DominoChip> dominoChips){
        if (dominoChips.isEmpty()){
            throw new EmptyBankException();
        }
        Collections.shuffle(dominoChips);
        return dominoChips.removeFirst();
    }
}
