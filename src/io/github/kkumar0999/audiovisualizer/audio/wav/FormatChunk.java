package io.github.kkumar0999.audiovisualizer.audio.wav;

import java.util.UUID;
import static io.github.kkumar0999.audiovisualizer.util.GuidUtils.readGuid;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt16;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt32;

/**
 * @author  Krish Kumar
 * @since   July 2, 2026
 */
public class FormatChunk extends WavChunk {
    private final WavAudioEncoding encoding;
    private final int formatTag;
    private final int numChannels;
    private final long sampleRate;
    private final long byteRate;
    private final int blockAlign;
    private final int bitsPerSample;

    private final int validBitsPerSample;
    private final long channelMask;
    private final UUID subFormatGuid;

    public FormatChunk(byte[] payload) {
        super("fmt ", payload);

        int size = payload.length;

        formatTag = readUInt16(payload, 0);
        numChannels = readUInt16(payload, 2);
        sampleRate = readUInt32(payload, 4);
        byteRate = readUInt32(payload, 8);
        blockAlign = readUInt16(payload, 12);
        bitsPerSample = (size >= 16) ? readUInt16(payload, 14) : 8;

        int cbSize = (size >= 18) ? readUInt16(payload, 16) : 0;

        if(formatTag == 0xFFFE && cbSize >= 22 && payload.length >= 40) {
            validBitsPerSample = readUInt16(payload, 18);
            channelMask = readUInt32(payload, 20);
            subFormatGuid = readGuid(payload, 24);
            encoding = WavAudioEncoding.fromGuid(subFormatGuid);
        }
        else {
            validBitsPerSample = bitsPerSample;
            channelMask = 0;
            subFormatGuid = null;
            encoding = parseStandardEncoding(payload, cbSize);
        }
    }

    private WavAudioEncoding parseStandardEncoding(byte[] arr, int cbSize) {
        return switch(formatTag) {
            case 0x0001 -> WavAudioEncoding.PCM;
            case 0x0003 -> WavAudioEncoding.IEEE_FLOAT;
            case 0x0006 -> WavAudioEncoding.ALAW;
            case 0x0007 -> WavAudioEncoding.MULAW;
            default ->     WavAudioEncoding.UNSUPPORTED;
        };
    }

    public boolean isExtensible() {
        return formatTag == 0xFFFE;
    }

    public WavAudioEncoding getEncoding() {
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

    public int getValidBitsPerSample() {
        return validBitsPerSample;
    }

    public long getChannelMask() {
        return channelMask;
    }

    public UUID getSubFormatGuid() {
        return subFormatGuid;
    }

    @Override
    public String toString() {
        String ret = "Format (fmt) chunk data:\n" +
                "\tID: \"" + getId() + "\"\n" +
                "\tSize: " + getSize() + " bytes\n" +
                "\tAudio encoding: " + encoding + "\n" +
                "\tFormat tag: " + formatTag + "\n" +
                "\tNumber of channels: " + numChannels + "\n" +
                "\tSample rate: " + sampleRate + " samples/sec\n" +
                "\tByte rate: " + byteRate + " bytes/sec\n" +
                "\tBlock align: " + blockAlign + " bytes\n" +
                "\tBits per sample: " + bitsPerSample + " bits/sample\n" +
                "\tExtensible: " + isExtensible() + "\n";

        if(isExtensible()) {
            ret += "\nExtensible subformat data:\n" +
                    "\tValid bits per sample: " + validBitsPerSample + " bits/sample\n" +
                    "\tChannel mask: " + channelMask + "\n" +
                    "\tGUID: " + subFormatGuid;
        }

        return ret;
    }
}
