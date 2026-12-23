package io.github.kkumar0999.audiovisualizer.audio;

import javax.sound.sampled.AudioFormat;

/**
 * @author  Krish Kumar
 * @since   July 23, 2026
 */
public class AudioData<T extends AudioFile> {
    private ParsedData parsedData;

    private final AudioFormat format;

    public AudioData(T file, AudioFileParser<T> parser) {
        parsedData = parser.getParsedData(file);

        //TODO make other formats
        format = new AudioFormat(
                parsedData.getSampleRate(),
                parsedData.getBitsPerSample(),
                parsedData.getNumChannels(),
                true,
                false
        );
    }

    public float[] getChannel(int index) {
        return parsedData.getChannels()[index];
    }

    public float[] getChannelUnsafe(int index) {
        return parsedData.getChannelsUnsafe()[index];
    }

    public int getNumChannels() {
        return parsedData.getNumChannels();
    }

    public int getSampleRate() {
        return parsedData.getSampleRate();
    }

    public int getBlockAlign() {
        return parsedData.getBlockAlign();
    }

    public int getBitsPerSample() {
        return parsedData.getBitsPerSample();
    }

    public int getValidBitsPerSample() {
        return parsedData.getValidBitsPerSample();
    }

    public int getChannelMask() {
        return parsedData.getChannelMask();
    }

    public int getByteRate() {
        return parsedData.getByteRate();
    }

    public AudioFormat getFormat() {
        return format;
    }

    public byte[] getRawBytes() {
        return parsedData.getBytes();
    }

    public byte[] getRawBytesUnsafe() {
        return parsedData.getBytesUnsafe();
    }

    public double getDurationSeconds() {
        return parsedData.getDurationSeconds();
    }
}
