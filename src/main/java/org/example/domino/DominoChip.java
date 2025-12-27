package org.example.domino;

import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Getter
@Setter
public class DominoChip implements Serializable {
    private static int nextVal = 1;

    private final int left;
    private final int right;
    private final int id;

    public DominoChip(int left, int right) {
        this.left = left;
        this.right = right;
        this.id = nextVal++;
    }

    public boolean isDouble(){
        return left == right;
    }
}




