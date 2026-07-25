package io.github.kkumar0999.audiovisualizer.util;

import io.github.kkumar0999.audiovisualizer.audio.AudioEncoding;

/**
 * @author  Krish Kumar
 * @since   July 24, 2026
 */
public class WavUtils {
    private WavUtils() {}

    public static AudioEncoding parseEncoding(int formatTag, byte[] data, int cbSize) {
        return switch(formatTag) {
            case 0x0001 -> AudioEncoding.PCM;
            case 0x0003 -> AudioEncoding.IEEE_FLOAT;
            case 0x0006 -> AudioEncoding.ALAW;
            case 0x0007 -> AudioEncoding.MULAW;
            case 0xFFFE -> parseExtensibleEncoding(data, cbSize);
            default ->     AudioEncoding.UNSUPPORTED;
        };
    }

    private static AudioEncoding parseExtensibleEncoding(byte[] data, int cbSize) {
        if(cbSize < 22 || data.length < 40) {
            return AudioEncoding.UNSUPPORTED;
        }

        return null; //TODO add the rest
    }
}
