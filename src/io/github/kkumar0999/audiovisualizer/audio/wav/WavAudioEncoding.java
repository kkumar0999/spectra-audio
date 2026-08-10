package io.github.kkumar0999.audiovisualizer.audio.wav;

import java.util.UUID;

/**
 * @author  Krish Kumar
 * @since   July 24, 2026
 */
public enum WavAudioEncoding {
    PCM("00000001-0000-0010-8000-00aa00389b71"),
    IEEE_FLOAT("00000003-0000-0010-8000-00aa00389b71"),
    ALAW("00000006-0000-0010-8000-00aa00389b71"),
    MULAW("00000007-0000-0010-8000-00aa00389b71"),
    UNSUPPORTED(null);

    private final UUID guid;

    WavAudioEncoding(String guidString) {
        guid = (guidString != null) ? UUID.fromString(guidString) : null;
    }

    public UUID getGuid() {
        return guid;
    }

    public static WavAudioEncoding fromGuid(UUID targetGuid) {
        if(targetGuid == null) {
            return UNSUPPORTED;
        }

        for(WavAudioEncoding encoding : values()) {
            if(targetGuid.equals(encoding.guid)) {
                return encoding;
            }
        }

        return UNSUPPORTED;
    }
}
