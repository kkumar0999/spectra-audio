package io.github.kkumar0999.audiovisualizer.audio;

import java.util.Arrays;

//aug 4
public class ParsedData {
    private final int numChannels;
    private final int sampleRate;
    private final int byteRate;
    private final int blockAlign;
    private final int bitsPerSample;
    private final int validBitsPerSample;
    private final int channelMask;

    private final double durationSeconds;
    private final byte[] bytes;
    private final float[][] channels;

    private ParsedData(Builder b) {
        numChannels = b.numChannels;
        sampleRate = b.sampleRate;
        byteRate = b.byteRate;
        blockAlign = b.blockAlign;
        bitsPerSample = b.bitsPerSample;
        validBitsPerSample = b.validBitsPerSample;
        channelMask = b.channelMask;
        durationSeconds = b.durationSeconds;
        bytes = b.bytes;
        channels = b.channels;
    }

    public static Builder start() {
        return new Builder();
    }

    public static class Builder {
        private int numChannels;
        private int sampleRate;
        private int byteRate;
        private int blockAlign;
        private int bitsPerSample;
        private int validBitsPerSample; //TODO make optional
        private int channelMask;

        private double durationSeconds;
        private byte[] bytes;
        private float[][] channels;

        public Builder numChannels(int numChannels) {
            this.numChannels = numChannels;
            return this;
        }

        public Builder sampleRate(int sampleRate) {
            this.sampleRate = sampleRate;
            return this;
        }

        public Builder byteRate(int byteRate) {
            this.byteRate = byteRate;
            return this;
        }

        public Builder blockAlign(int blockAlign) {
            this.blockAlign = blockAlign;
            return this;
        }

        public Builder bitsPerSample(int bitsPerSample) {
            this.bitsPerSample = bitsPerSample;
            return this;
        }

        public Builder validBitsPerSample(int validBitsPerSample) {
            this.validBitsPerSample = validBitsPerSample;
            return this;
        }

        public Builder channelMask(int channelMask) {
            this.channelMask = channelMask;
            return this;
        }

        public Builder durationSeconds(double durationSeconds) {
            this.durationSeconds = durationSeconds;
            return this;
        }

        public Builder bytes(byte[] bytes) {
            this.bytes = bytes;
            return this;
        }

        public Builder channels(float[][] channels) {
            this.channels = channels;
            return this;
        }

        public ParsedData build() {
            return new ParsedData(this);
        }
    }

    public int getBitsPerSample() {
        return bitsPerSample;
    }

    public int getBlockAlign() {
        return blockAlign;
    }

    public int getByteRate() {
        return byteRate;
    }

    public int getChannelMask() {
        return channelMask;
    }

    public int getNumChannels() {
        return numChannels;
    }

    public int getSampleRate() {
        return sampleRate;
    }

    public int getValidBitsPerSample() {
        return validBitsPerSample;
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }

    public byte[] getBytes() {
        return Arrays.copyOf(bytes, bytes.length);
    }

    public byte[] getBytesUnsafe() {
        return bytes;
    }

    public float[][] getChannels() {
        float[][] copy = new float[channels.length][];
        for(int i = 0; i < channels.length; i++) {
            float[] channel = channels[i];
            copy[i] = Arrays.copyOf(channel, channel.length);
        }
        return copy;
    }

    public float[][] getChannelsUnsafe() {
        return channels;
    }
}
