package io.github.kkumar0999.audiovisualizer.audio;

import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt8;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readInt16;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readInt24;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readInt32;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readFloat32;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readFloat64;

/**
 * @author  Krish Kumar
 * @since   July 23, 2026
 */
public class AudioData {
    private final FormatChunk fmt;
    private final float[][] channels;
    private final double durationSeconds;

    public AudioData(WavFile wavFile) {
        fmt = (FormatChunk) wavFile.getChunk("fmt");

        WavChunk dataChunk = wavFile.getChunk("data");
        byte[] dataBytes = dataChunk.getPayload();
        channels = decodeChannels(dataBytes);
        durationSeconds = calculateDuration(dataBytes);
    }

    private double calculateDuration(byte[] rawBytes) {
        int numChannels = fmt.getNumChannels();
        int bitsPerSample = fmt.getBitsPerSample();
        int bytesPerSample = bitsPerSample / 8;
        int frameSize = numChannels * bytesPerSample;
        int totalFrames = rawBytes.length / frameSize;
        long sampleRate = fmt.getSampleRate();

        return (double) totalFrames / sampleRate;
    }

    private float[][] decodeChannels(byte[] rawBytes) {
        int numChannels = fmt.getNumChannels();
        AudioEncoding encoding = fmt.getEncoding();
        int bitsPerSample = fmt.getBitsPerSample();
        int bytesPerSample = bitsPerSample / 8;
        int frameSize = numChannels * bytesPerSample;   //Bytes required for one frame
        int totalFrames = rawBytes.length / frameSize;  //Total frames

        float[][] channels = new float[numChannels][totalFrames];

        int byteIndex = 0;
        for(int frame = 0; frame < totalFrames; frame++) {
            for(int ch = 0; ch < numChannels; ch++) {
                float normalizedSample = convertBytesToFloat(rawBytes, byteIndex, bitsPerSample, encoding);
                channels[ch][frame] = normalizedSample;

                byteIndex += bytesPerSample;
            }
        }

        return channels;
    }

    private float convertBytesToFloat(byte[] rawBytes, int byteIndex, int bitsPerSample, AudioEncoding encoding) {
        float result;

        //Uncompressed PCM Integer Audio
        if(encoding == AudioEncoding.PCM) {
            switch(bitsPerSample) {
                case 8 -> {
                    int val = readUInt8(rawBytes, byteIndex);
                    result = (val - 128) / 128.0f;
                }
                case 16 -> result = readInt16(rawBytes, byteIndex) / 32768.0f;
                case 24 -> result = readInt24(rawBytes, byteIndex) / 8388608.0f;
                case 32 -> result = readInt32(rawBytes, byteIndex) / 2147483648.0f;
                default -> throw new IllegalArgumentException("Unsupported integer bit depth: " + bitsPerSample);
            }
        }
        //IEEE Floating Point
        else if(encoding == AudioEncoding.IEEE_FLOAT) {
            switch (bitsPerSample) {
                case 32 -> result = readFloat32(rawBytes, byteIndex);
                case 64 -> result = (float) readFloat64(rawBytes, byteIndex);
                default -> throw new IllegalArgumentException("Unsupported float bit depth: " + bitsPerSample);
            }
        }
        //TODO add other
        else {
            throw new IllegalArgumentException("Unsupported audio format type: " + encoding);
        }

        return result;
    }

    public float[] getChannel(int index) {
        return channels[index];
    }

    public int getNumChannels() {
        return channels.length;
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }
}
