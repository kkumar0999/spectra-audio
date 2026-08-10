package io.github.kkumar0999.audiovisualizer.audio.wav;

import io.github.kkumar0999.audiovisualizer.audio.AudioFileInfo;
import io.github.kkumar0999.audiovisualizer.audio.AudioFileParser;
import io.github.kkumar0999.audiovisualizer.audio.wav.FormatChunk;
import io.github.kkumar0999.audiovisualizer.audio.wav.WavAudioEncoding;
import io.github.kkumar0999.audiovisualizer.audio.wav.WavChunk;
import io.github.kkumar0999.audiovisualizer.audio.wav.WavFile;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt8;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readInt16;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readInt24;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readInt32;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readFloat32;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readFloat64;

//aug 4
public class WavFileParser implements AudioFileParser<WavFile> {
    public AudioFileInfo getInfo(WavFile file) {
        FormatChunk fmt = (FormatChunk) file.getChunk("fmt");
        WavChunk data = file.getChunk("data");

        int numChannels = fmt.getNumChannels();
        int sampleRate = (int) fmt.getSampleRate();
        int byteRate = (int) fmt.getByteRate();
        int blockAlign = fmt.getBlockAlign();
        int bitsPerSample = fmt.getBitsPerSample();
        int validBitsPerSample = fmt.getValidBitsPerSample();
        int channelMask = (int) fmt.getChannelMask();
        WavAudioEncoding encoding = fmt.getEncoding();
        byte[] bytes = data.getPayload();

        double durationSeconds = calculateDuration(bytes, numChannels, bitsPerSample, sampleRate);
        float[][] channels = decodeChannels(bytes, numChannels, encoding, bitsPerSample);
        return AudioFileInfo.start()
                .numChannels(numChannels)
                .sampleRate(sampleRate)
                .byteRate(byteRate)
                .blockAlign(blockAlign)
                .bitsPerSample(bitsPerSample)
                .validBitsPerSample(validBitsPerSample)
                .channelMask(channelMask)
                .bytes(bytes)
                .channels(channels)
                .durationSeconds(durationSeconds)
                .build();
    }

    private double calculateDuration(byte[] bytes, int numChannels, int bitsPerSample, int sampleRate) {
        int bytesPerSample = bitsPerSample / 8;
        int frameSize = numChannels * bytesPerSample;
        int totalFrames = bytes.length / frameSize;

        return (double) totalFrames / sampleRate;
    }

    private float[][] decodeChannels(byte[] bytes, int numChannels, WavAudioEncoding encoding, int bitsPerSample) {
        int bytesPerSample = bitsPerSample / 8;
        int frameSize = numChannels * bytesPerSample;   //Bytes required for one frame
        int totalFrames = bytes.length / frameSize;  //Total frames

        float[][] channels = new float[numChannels][totalFrames];

        int byteIndex = 0;
        for(int frame = 0; frame < totalFrames; frame++) {
            for(int ch = 0; ch < numChannels; ch++) {
                float normalizedSample = convertBytesToFloat(bytes, byteIndex, bitsPerSample, encoding);
                channels[ch][frame] = normalizedSample;

                byteIndex += bytesPerSample;
            }
        }

        return channels;
    }

    private float convertBytesToFloat(byte[] rawBytes, int byteIndex, int bitsPerSample, WavAudioEncoding encoding) {
        float result;

        //Uncompressed PCM Integer Audio
        if(encoding == WavAudioEncoding.PCM) {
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
        else if(encoding == WavAudioEncoding.IEEE_FLOAT) {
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
}
