package io.github.kkumar0999.audiovisualizer.audio;

import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt16;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt32;
import static io.github.kkumar0999.audiovisualizer.util.WavUtils.parseEncoding;

/**
 * @author  Krish Kumar
 * @since   July 2, 2026
 */
public class FormatChunk extends WavChunk {
    private final AudioEncoding encoding;
    private final int numChannels;
    private final long sampleRate;
    private final long byteRate;
    private final int blockAlign;
    private final int bitsPerSample;

    //TODO handle chunks bigger than 16 bytes
    public FormatChunk(byte[] payload) {
        super("fmt ", payload);

        int size = payload.length;

        int formatTag = readUInt16(payload, 0);
        numChannels = readUInt16(payload, 2);
        sampleRate = readUInt32(payload, 4);
        byteRate = readUInt32(payload, 8);
        blockAlign = readUInt16(payload, 12);
        bitsPerSample = (size >= 16) ? readUInt16(payload, 14) : 8;

        int cbSize = (size >= 18) ? readUInt16(payload, 16) : 0;
        encoding = parseEncoding(formatTag, payload, cbSize);
    }

    public AudioEncoding getEncoding() {
        return encoding;
    }

    public int getNumChannels() {
        return numChannels;
    }

    public long getSampleRate() {
        return sampleRate;
    }

    public long getByteRate() {
        return byteRate;
    }

    public int getBlockAlign() {
        return blockAlign;
    }

    public int getBitsPerSample() {
        return bitsPerSample;
    }
}
