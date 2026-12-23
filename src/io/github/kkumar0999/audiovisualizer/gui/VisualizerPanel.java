package io.github.kkumar0999.audiovisualizer.gui;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.ArrayList;
import java.io.ByteArrayInputStream;
import javax.sound.sampled.Clip;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.swing.SwingWorker;
import io.github.kkumar0999.audiovisualizer.audio.AudioData;
import io.github.kkumar0999.audiovisualizer.util.FFT;

//since jul 30
//TODO make optimizations to microsecond polling and remove clip in favor of smth else
public class VisualizerPanel extends JPanel {
    private AudioData<?> audioData;
    private final Clip clip;
    private long microsecondLength;

    private float[] precomputedFrames;
    private int totalFrames;

    private final int fps = 60;
    private final int barCount = 96;
    private final int windowSize = 512; //Rule of thumb: you get n/2 useful bins
    private final float[] barHeights;
    private final float[] targetHeights;
    private final float attackSpeed = 18.0f;
    private final float decaySpeed = 18.0f;

    private int frameStep;
    private double currentSeconds;
    private double t;
    private long microsecondAnchor;
    private long nanoAnchor;
    private int pollFrame;

    private VisualizerMode mode;
    private boolean isRainbow;

    private final List<VisualizerListener> listeners;
    private final Timer refresh;

    public VisualizerPanel() {
        clip = loadClip();
        microsecondLength = 0L;

        totalFrames = 0;
        frameStep = 0;
        currentSeconds = 0.0;
        barHeights = new float[barCount];
        targetHeights = new float[barCount];
        t = 0.0;
        microsecondAnchor = 0;
        nanoAnchor = 0;

        mode = VisualizerMode.BAR;
        isRainbow = false;

        refresh = new Timer((int)(1000.0 / fps), e -> {
            update();
        });
        listeners = new ArrayList<>();

        setBackground(new Color(30, 30, 30));
    }

    //TODO make handling better
    private Clip loadClip() {
        Clip c = null;
        try {
            c = AudioSystem.getClip();
        }
        catch(Exception e) {
            System.err.println("could not load clip");
            System.exit(1);
        }

        return c;
    }

    public void initializeData(AudioData<?> audioData) {
        this.audioData = audioData;
        t = 0.0;
        loadAudioData();
        resetBarHeights();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    precomputeFrames();
                }
                catch(Throwable t) {
                    t.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                repaint();
            }
        }.execute();
    }

    //TODO make work for other types of encoding, finish
    private void loadAudioData() {
        AudioFormat format = audioData.getFormat();
        byte[] rawBytes = audioData.getRawBytesUnsafe();

        ByteArrayInputStream bais = new ByteArrayInputStream(rawBytes);
        AudioInputStream audioStream = new AudioInputStream(bais, format, rawBytes.length);

        if(clip.isOpen()) {
            clip.close();
        }

        try {
            clip.open(audioStream);
            microsecondLength = clip.getMicrosecondLength();
        }
        catch(Exception e) {
            System.err.println("could not open clip");
            System.exit(1);
        }
    }

    //TODO implement independent system
    private void update() {
        if(precomputedFrames == null) {
            return;
        }


        pollFrame++;    //Polls 1 time per 2 seconds
        pollFrame = pollFrame % (fps * 2);

        long pos = getMicrosecondPosition();
        long totalLen = microsecondLength;
        long wrappedPos = (totalLen > 0) ? pos % totalLen : pos;
        currentSeconds = (double) wrappedPos / 1000000;

        for(VisualizerListener l : listeners) {
            l.update();
        }

        t += 0.016; //60 FPS
        t = t % (2 * Math.PI);
        updateBarHeights();
        repaint();
    }

    private long getMicrosecondPosition() {
        if(pollFrame == 0) {
            microsecondAnchor = clip.getMicrosecondPosition();
            nanoAnchor = System.nanoTime();
            return microsecondAnchor;
        }

        long elapsedMicros = (System.nanoTime() - nanoAnchor) / 1000L;
        return microsecondAnchor + elapsedMicros;
    }

    public void addVisualizerListener(VisualizerListener l) {
        listeners.add(l);
    }

    //TODO add guards
    public void start() {
        clip.start();
        clip.loop(Clip.LOOP_CONTINUOUSLY);
        microsecondAnchor = clip.getMicrosecondPosition();
        nanoAnchor = System.nanoTime();
        pollFrame = 0;
        refresh.start();
    }

    //TODO add guards
    public void stop() {
        clip.stop();
        refresh.stop();
    }

    public void setMode(VisualizerMode mode) {
        this.mode = mode;
        repaint();
    }

    public void setRainbow(boolean isRainbow) {
        this.isRainbow = isRainbow;
        repaint();
    }

    public void seekTo(double seconds) {
        clip.setMicrosecondPosition((long)(seconds * 1000000.0));
        microsecondAnchor = clip.getMicrosecondPosition();
        nanoAnchor = System.nanoTime();
        this.currentSeconds = microsecondAnchor / 1000000L;
        refresh.restart();
        updateBarHeights();
        repaint();
    }

    public boolean hasLoadedData() {
        return clip != null && audioData != null;
    }

    public double getCurrentSeconds() {
        return currentSeconds;
    }

    public double getDurationSeconds() {
        return audioData.getDurationSeconds();
    }

    private void resetBarHeights() {
        for(int i = 0; i < barCount; i++) {
            barHeights[i] = 0;
        }
    }

    private float[] averageChannels() {
        int numChannels = audioData.getNumChannels();
        float[] channel0 = audioData.getChannelUnsafe(0);

        if(numChannels == 1) {
            return channel0;
        }

        int totalFrames = channel0.length;             //Total frames
        float[][] channels = new float[numChannels][];
        channels[0] = channel0;
        for(int i = 1; i < numChannels; i++) {
            channels[i] = audioData.getChannelUnsafe(i);
        }

        float[] avg = new float[totalFrames];
        for(int i = 0; i < totalFrames; i++) {
            float total = 0.0f;
            for(int j = 0; j < numChannels; j++) {
                float[] channel = channels[j];
                total += channel[i];
            }
            avg[i] = total / numChannels;
        }

        return avg;
    }

    //TODO make work for multiple channels
    private void precomputeFrames() {
        float[] channel = averageChannels();
        int sampleRate = audioData.getSampleRate();
        int totalSamples = channel.length;
        frameStep = (int)(sampleRate * (1.0 / fps));

        totalFrames = totalSamples / frameStep;
        precomputedFrames = new float[totalFrames * barCount];

        //FFT math
        float[] real = new float[windowSize];
        float[] imag = new float[windowSize];
        float[] magnitudes = new float[windowSize / 2];
        float[] currBarHeights = new float[barCount];
        for(int frameIndex = 0; frameIndex < totalFrames; frameIndex++) {
            int sampleOffset = frameIndex * frameStep;

            for(int i = 0; i < windowSize; i++) {
                int idx = sampleOffset + i;
                if(idx < totalSamples) {
                    real[i] = channel[idx];
                }
                else {
                    real[i] = 0.0f;
                }

                imag[i] = 0.0f;
            }

            FFT.fft(real, imag);

            for(int i = 0; i < magnitudes.length; i++) {
                magnitudes[i] = (float) Math.sqrt(real[i] * real[i] + imag[i] * imag[i]);
            }

            //Assigns magnitudes to bars
            int magsPerBar = magnitudes.length / barCount;
            for(int i = 0; i < barCount; i++) {
                int start = i * magsPerBar;
                int end = start + magsPerBar;
                currBarHeights[i] = getMaximumValue(magnitudes, start, end);
            }

            //Normalizes magnitudes
            float max = getMaximumValue(currBarHeights);
            if(max > 0) {
                for(int i = 0; i < currBarHeights.length; i++) {
                    currBarHeights[i] /= max;
                }
            }

            //Copies magnitudes into precomputed frames
            System.arraycopy(currBarHeights, 0, precomputedFrames, frameIndex * barCount, barCount);
        }
    }

    private void updateBarHeights() {
        int sampleRate = audioData.getSampleRate();
        int currSampleIndex = (int)(currentSeconds * sampleRate);
        int frameIndex = (frameStep > 0) ? currSampleIndex / frameStep : 0;
        frameIndex = Math.max(0, Math.min(frameIndex, totalFrames-1));

        System.arraycopy(precomputedFrames, frameIndex * barCount, targetHeights, 0, barCount);

        float dt = 1.0f / fps;
        for (int i = 0; i < barCount; i++) {
            float target = targetHeights[i];
            float current = barHeights[i];
            float speed = (target > current) ? attackSpeed : decaySpeed;
            float alpha = 1.0f - (float) Math.exp(-speed * dt);             //Smoothing factor
            barHeights[i] = current + (target - current) * alpha;
        }
    }

    //TODO implement sliding
    private void updateBarHeightsSliding() {
        long pos = clip.getMicrosecondPosition();
        long totalLen = clip.getMicrosecondLength();
        long wrappedPos = (totalLen > 0) ? pos % totalLen : pos;
        double currentSeconds = (double) wrappedPos / 1000000;

        int sampleRate = audioData.getSampleRate();
        int frameIndex = (int)(currentSeconds * sampleRate);

        //TODO make work for multi-channels
        float[] channel = new float[audioData.getChannel(0).length];
        int numChannels = audioData.getNumChannels();
        for(int ch = 0; ch < numChannels; ch++) {
            float[] chan = audioData.getChannelUnsafe(ch);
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

        Graphics2D g2d = (Graphics2D) gr;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if(isRainbow) {
            float r = (float)(Math.sin(t) * 127 + 128);
            float g = (float)(Math.sin(t + 2) * 127 + 128);
            float b = (float)(Math.sin(t + 4) * 127 + 128);

            g2d.setColor(new Color((int) r, (int) g, (int) b));
        }
        else {
            g2d.setColor(Color.WHITE);
        }

        g2d.setStroke(new BasicStroke(3));

        if(mode == VisualizerMode.BAR) {
            drawBars(g2d, false);
        }
        else if(mode == VisualizerMode.WAVE) {
            drawWave(g2d, false);
        }
        else if(mode == VisualizerMode.CIRCLE_WAVE) {
            drawCircle(g2d);
        }
        else if(mode == VisualizerMode.BAR_REFLECTED) {
            drawBars(g2d, true);
        }
        else if(mode == VisualizerMode.WAVE_REFLECTED) {
            drawWave(g2d, true);
        }
        else if(mode == VisualizerMode.WAVE_FILLED) {
            drawWaveFilled(g2d);
        }

        if(mode != VisualizerMode.CIRCLE_WAVE) {
            drawLine(g2d);
        }
    }

    private void drawLine(Graphics2D g2d) {
        float centerY = getHeight() / 2.0f;

        if(isRainbow) {
            g2d.setColor(Color.WHITE);
        }
        else {
            g2d.setColor(new Color(120, 120, 120));
        }

        g2d.drawLine(0, (int) centerY, getWidth(), (int) centerY);
    }

    private float scaleValue(float f) {
        return (float) Math.pow(f, 0.7f);
        //return f;
        //return (float) Math.sqrt(f);
    }

    private void drawBars(Graphics2D g2d, boolean reflect) {
        int width = getWidth();
        int height = getHeight() / 2;
        int barWidth = width / barCount;

        for(int i = 0; i < barCount; i++) {
            float val = scaleValue(barHeights[i]); //To make it pop
            int barHeight = (int)(val * height);

            int x = i * (barWidth + 1);
            int y = height - (barHeight + 5);

            g2d.fillRoundRect(x, y, barWidth, barHeight + 5, 5, 5);

            if(reflect) {
                g2d.fillRoundRect(x, height, barWidth, barHeight + 5, 5, 5);
            }
        }
    }

    private void drawCircle(Graphics2D g2d) {

    }

    private void drawWaveFilled(Graphics2D g2d) {
        Path2D.Float filled = new Path2D.Float();
        float spacing = (float) getWidth() / (barCount - 1);
        float centerY = getHeight() / 2.0f;

        for(int i = 0; i < barCount; i++) {
            float x = i * spacing;
            float val = scaleValue(barHeights[i]); //To make it pop
            float waveHeight = val * (getHeight() / 2.0f);
            float y = centerY - waveHeight;

            if(i == 0) {
                filled.moveTo(x, y);
            }
            else {
                filled.lineTo(x, y);
            }
        }

        for(int i = barCount - 1; i >= 0; i--) {
            float x = i * spacing;
            float val = scaleValue(barHeights[i]); //To make it pop
            float waveHeight = val * (getHeight() / 2.0f);
            float y = centerY + waveHeight;

            filled.lineTo(x, y);
        }

        filled.closePath();
        g2d.fill(filled);
    }

    private void drawWave(Graphics2D g2d, boolean reflect) {
        Path2D.Float wave = new Path2D.Float();
        float spacing = (float) getWidth() / (barCount - 1);
        float centerY = getHeight() / 2.0f;

        for(int i = 0; i < barCount; i++) {
            float x = i * spacing;
            float val = scaleValue(barHeights[i]); //To make it pop
            float waveHeight = val * (getHeight() / 2.0f);
            float y = centerY - waveHeight;

            if(i == 0) {
                wave.moveTo(x, y);
            }
            else {
                wave.lineTo(x, y);
            }
        }

        if(reflect) {
            Path2D.Float mirror = new Path2D.Float();
            for(int i = 0; i < barCount; i++) {
                float x = i * spacing;
                float val = scaleValue(barHeights[i]); //To make it pop
                float waveHeight = val * (getHeight() / 2.0f);
                float y = centerY + waveHeight;

                if(i == 0) {
                    mirror.moveTo(x, y);
                }
                else {
                    mirror.lineTo(x, y);
                }
            }

            g2d.draw(mirror);
        }

        g2d.draw(wave);
    }
}
