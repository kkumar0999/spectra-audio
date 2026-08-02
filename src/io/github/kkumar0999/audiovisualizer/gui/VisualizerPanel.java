package io.github.kkumar0999.audiovisualizer.gui;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

//since jul 30
public class VisualizerPanel extends JPanel {
    private int barCount;
    private final int[] barHeights;
    private final Timer tm;

    public VisualizerPanel() {
        barCount = 100;
        barHeights = new int[barCount];

        setBackground(new Color(30, 30, 30));
        tm = new Timer(33, e -> {
            updateBarHeights();
            repaint();
        });
    }

    public void startVisualizer() {
        tm.start();
    }

    public void stopVisualizer() {
        tm.stop();
    }

    public void setBarCount(int barCount) {
        this.barCount = barCount;
    }

    public void resetBarHeights() {
        for(int i = 0; i < barCount; i++) {
            barHeights[i] = 0;
        }
    }

    private void updateBarHeights() {
        for(int i = 0; i < barCount; i++) {
            barHeights[i] = (int)(Math.random() * (getHeight()-10));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int barWidth = (width / barCount) - 2;

        g2d.setColor(Color.WHITE);
        for(int i = 0; i < barCount; i++) {
            int barHeight = barHeights[i] + 5;
            int x = i * (barWidth + 2);
            int y = height - barHeight;

            g2d.fillRect(x, y, barWidth, barHeight);
        }
    }
}
