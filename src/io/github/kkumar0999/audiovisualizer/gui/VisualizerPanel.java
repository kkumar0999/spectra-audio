package io.github.kkumar0999.audiovisualizer.gui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.Path2D;
import io.github.kkumar0999.audiovisualizer.audio.AudioData;
import io.github.kkumar0999.audiovisualizer.audio.FormatChunk;
import io.github.kkumar0999.audiovisualizer.util.FFT;

//since jul 30
public class VisualizerPanel extends JPanel {
    private FormatChunk fmt;
    private AudioData audioData;
    private final int barCount = 32;
    private final int windowSize = 512; //Rule of thumb: you get n/2 useful bins
    private final float[] barHeights;
    private double currentSeconds;
    private double t;

    public VisualizerPanel() {
        audioData = null;
        currentSeconds = 0.0;
        barHeights = new float[barCount];
        t = 0.0;

        setBackground(new Color(30, 30, 30));
    }

    public void initializeData(FormatChunk fmt, AudioData audioData) {
        this.fmt = fmt;
        this.audioData = audioData;
        t = 0.0;
        resetBarHeights();
        repaint();
    }

    public void update(double currentSeconds) {
        this.currentSeconds = currentSeconds;
        t += 0.016;
        t = t % (2 * Math.PI);
        updateBarHeights();
        repaint();
    }

    private void resetBarHeights() {
        for(int i = 0; i < barCount; i++) {
            barHeights[i] = 0;
        }
    }

    private void updateBarHeights() {
        long sampleRate = fmt.getSampleRate();
        int frameIndex = (int)(currentSeconds * sampleRate);

        float[] real = new float[windowSize];
        float[] imag = new float[windowSize];

        for(int i = 0; i < windowSize; i++) {
            int idx = frameIndex + i;
            if(idx < audioData.getChannel(0).length) {
                real[i] = audioData.getChannel(0)[idx];
            }
            else {
                real[i] = 0.0f;
            }
        }

        FFT.fft(real, imag);

        float[] magnitudes = new float[windowSize / 2];
        for(int i = 0; i < magnitudes.length; i++) {
            magnitudes[i] = (float) Math.sqrt(real[i] * real[i] + imag[i] * imag[i]);
        }

        int magsPerBar = magnitudes.length / barCount;
        for(int i = 0; i < barCount; i++) {
            int start = i * magsPerBar;
            int end = start + magsPerBar;
            barHeights[i] = getAverage(magnitudes, start, end);
        }

        float max = getMaximumValue(barHeights);
        for(int i = 0; i < barHeights.length; i++) {
            barHeights[i] /= max;
        }
    }

    //TODO implement sliding
    private void updateBarHeightsSliding() {
        long sampleRate = fmt.getSampleRate();
        int frameIndex = (int)(currentSeconds * sampleRate);

        //TODO make work for multi-channels
        float[] channel = new float[audioData.getChannel(0).length];
        int numChannels = audioData.getNumChannels();
        for(int ch = 0; ch < numChannels; ch++) {
            float[] chan = audioData.getChannel(ch);
            for(int i = 0; i < chan.length; i++) {
                channel[i] += chan[i];
            }
        }

        for(int i = 0; i < channel.length; i++) {
            channel[i] /= numChannels;
        }

        for(int i = 0; i < barCount; i++) {
            int startBound = frameIndex + i * windowSize;
            int endBound = Math.min(startBound + windowSize, channel.length);
            barHeights[i] = getMaximumValue(channel, startBound, endBound);
        }
    }


    private float getAverage(float[] arr, int start, int end) {
        float total = 0.0f;
        for(int i = start; i < end; i++) {
            total += arr[i];
        }

        return total / (end - start + 1);
    }

    private float getMaximumValue(float[] arr) {
        return getMaximumValue(arr, 0, arr.length);
    }

    private float getMaximumValue(float[] arr, int start, int end) {
        float max = 0.0f;
        for(int i = start; i < end; i++) {
            if(arr[i] > max) {
                max = arr[i];
            }
        }

        return max;
    }

    @Override
    protected void paintComponent(Graphics gr) {
        super.paintComponent(gr);

        float r = (float)(Math.sin(t) * 127 + 128);
        float g = (float)(Math.sin(t + 2) * 127 + 128);
        float b = (float)(Math.sin(t + 4) * 127 + 128);

        Graphics2D g2d = (Graphics2D) gr;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color((int) r, (int) g, (int) b));
        g2d.setStroke(new BasicStroke(3));

        drawBars(g2d);
        //drawWave(g2d);
        drawLine(g2d);
    }

    private void drawLine(Graphics2D g2d) {
        float centerY = getHeight() / 2.0f;

        g2d.setColor(Color.WHITE);
        g2d.drawLine(0, (int) centerY, getWidth(), (int) centerY);
    }

    private void drawBars(Graphics2D g2d) {
        int width = getWidth();
        int height = getHeight() / 2;
        int barWidth = (width / barCount) - 2;

        for(int i = 0; i < barCount; i++) {
            float sqrtVal = (float) Math.sqrt(barHeights[i]); //To make it pop
            int barHeight = (int)(sqrtVal * height);
            int x = i * (barWidth + 2);
            int y = height - (barHeight + 5);

            g2d.fillRect(x, y, barWidth, barHeight + 5);
        }
    }

    private void drawWave(Graphics2D g2d) {
        Path2D.Float wave = new Path2D.Float();
        float spacing = (float) getWidth() / (barCount - 1);
        float centerY = getHeight() / 2.0f;

        for(int i = 0; i < barCount; i++) {
            float x = i * spacing;
            float sqrtVal = (float) Math.sqrt(barHeights[i]); //To make it pop
            float waveHeight = sqrtVal * 120.0f;
            float y = centerY - waveHeight;

            if(i == 0) {
                wave.moveTo(x, y);
            }
            else {
                wave.lineTo(x, y);
            }
        }

        g2d.draw(wave);
    }
}
