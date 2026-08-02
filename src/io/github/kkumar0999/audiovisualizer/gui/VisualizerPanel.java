package io.github.kkumar0999.audiovisualizer.gui;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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

    public VisualizerPanel() {
        audioData = null;
        currentSeconds = 0.0;
        barHeights = new float[barCount];

        setBackground(new Color(30, 30, 30));
    }

    public void initializeData(FormatChunk fmt, AudioData audioData) {
        this.fmt = fmt;
        this.audioData = audioData;
        resetBarHeights();
        repaint();
    }

    public void update(double currentSeconds) {
        this.currentSeconds = currentSeconds;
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
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight() - 50;
        int barWidth = (width / barCount) - 2;

        g2d.setColor(Color.WHITE);
        for(int i = 0; i < barCount; i++) {
            int barHeight = (int)(barHeights[i] * height);
            int x = i * (barWidth + 2);
            int y = height - (barHeight + 5);

            g2d.fillRect(x, y, barWidth, barHeight + 5);
        }
    }
}
