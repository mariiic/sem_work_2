package org.example.views;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import org.example.domino.DominoChip;
import java.awt.*;

public class AnimationManager {
    private Timer scaleAnimationTimer;
    private ScaleAnimationData currentScaleAnimation;
    private ClientView clientView;

    private static class ScaleAnimationData {
        DominoChip chip;
        String position;
        Point targetPoint;
        boolean isAppearing;
        boolean isBoardAnimation;
        float scale;
        long startTime;
        int duration = 500;

        ScaleAnimationData(DominoChip chip, String position, Point targetPoint,
                           boolean isAppearing, boolean isBoardAnimation) {
            this.chip = chip;
            this.position = position;
            this.targetPoint = targetPoint;
            this.isAppearing = isAppearing;
            this.isBoardAnimation = isBoardAnimation;
            this.scale = isAppearing ? 0.1f : 1.0f;
            this.startTime = System.currentTimeMillis();
        }
    }

    public AnimationManager(ClientView clientView) {
        this.clientView = clientView;
        initScaleAnimation();
    }

    private void initScaleAnimation() {
        scaleAnimationTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateScaleAnimation();
            }
        });
    }

    private void updateScaleAnimation() {
        if (currentScaleAnimation == null) return;
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - currentScaleAnimation.startTime;
        float progress = Math.min(1.0f, (float) elapsed / currentScaleAnimation.duration);
        progress = easeOutBack(progress);
        if (currentScaleAnimation.isAppearing) {
            currentScaleAnimation.scale = 0.1f + 0.9f * progress;
        } else {
            currentScaleAnimation.scale = 1.0f - 0.9f * progress;
        }
        if (currentScaleAnimation.isBoardAnimation) {
            clientView.repaintBoard();
        } else {
            clientView.repaintMyHand();
        }
        if (progress >= 1.0f) {
            scaleAnimationTimer.stop();
            currentScaleAnimation = null;
        }
    }

    private float easeOutBack(float t) {
        float c1 = 1.70158f;
        float c3 = c1 + 1;
        return (float) (1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2));
    }

    public void startBoardChipAnimation(DominoChip chip, String position, Point targetPoint) {
        currentScaleAnimation = new ScaleAnimationData(chip, position, targetPoint, true, true);
        scaleAnimationTimer.start();
    }

    public Float getAnimationScale(DominoChip chip, boolean isBoardAnimation) {
        if (currentScaleAnimation != null &&
                currentScaleAnimation.chip != null &&
                currentScaleAnimation.chip.equals(chip) &&
                currentScaleAnimation.isBoardAnimation == isBoardAnimation) {
            return currentScaleAnimation.scale;
        }
        return null;
    }
}
