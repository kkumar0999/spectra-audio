package io.github.kkumar0999.audiovisualizer.audio.wav;

import java.io.File;
import java.io.FileInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;
import io.github.kkumar0999.audiovisualizer.audio.AudioFile;
import static io.github.kkumar0999.audiovisualizer.util.LittleEndian.readUInt32;

//TODO cleanup, add docs, add custom exception messaging
/**
 * @author Krish Kumar
 * @since July 2, 2026
 */
public class WavFile implements AudioFile {
    /**
     * The file path of the WAV file.
     */
    private final String filePath;

    /**
     * The size of the WAV file in bytes.
     */
    private final long fileSize;

    /**
     * A map storing all the different chunks in the WAV file.
     */
    private final Map<String, WavChunk> chunks;

    /**
     * Creates a WavFile instance that links itself to the file with the provided file path.
     * @param   filePath        the file path of the file
     * @param   parsers         TODO
     * @throws  IOException     if the file isn't a valid WAV file or if it couldn't be read
     */
    private WavFile(String filePath, Map<String, WavChunkParser<?>> parsers) throws IOException {
        if(!filePath.endsWith(".wav")) {
            throw new IOException("Invalid audio format: Not a valid WAV file!");
        }

        this.filePath = filePath;
        chunks = new HashMap<>();

        File f = new File(filePath);
        fileSize = f.length();

        parseData(f, parsers);
    }

    public static Builder parse(String filePath) {
        return new Builder(filePath);
    }

    public static class Builder {
        private final String filePath;
        private final Map<String, WavChunkParser<?>> parsers;

        public Builder(String filePath) {
            this.filePath = filePath;

            parsers = new HashMap<>();
            parsers.put("fmt ", (id, payload) -> new FormatChunk(payload));
        }

        //TODO fix trimming
        public Builder registerChunk(String chunkId, WavChunkParser<?> parser) {
            if(chunkId == null) {
                throw new IllegalArgumentException("Invalid chunk ID: Chunk ID cannot be null");
            }

            String key = chunkId.trim();
            if(key.length() > 4 || key.isEmpty()) {
                throw new IllegalArgumentException("Invalid chunk ID: Must be 1 to 4 characters, but got " +
                        chunkId + " (raw length: " + chunkId.length() + ", trimmed length: " + key.length() + ")");
            }

            parsers.put(chunkId.substring(0, 4), parser); //Substring to keep the actual ID
            return this;
        }

        public WavFile finish() throws IOException {
            return new WavFile(filePath, parsers);
        }
    }

    private void parseData(File f, Map<String, WavChunkParser<?>> chunkParsers) throws IOException {
        try(FileInputStream fis = new FileInputStream(f);
            DataInputStream dis = new DataInputStream(fis)) {

            //Reads in RIFF and WAVE markers
            byte[] riffBytes = new byte[4];
            byte[] waveBytes = new byte[4];
            dis.readFully(riffBytes);
            dis.skipBytes(4);
            dis.readFully(waveBytes);

            //Checks that the markers are valid
            String riffMarker = new String(riffBytes, StandardCharsets.US_ASCII);
            String waveMarker = new String(waveBytes, StandardCharsets.US_ASCII);
            if(!riffMarker.equals("RIFF") || !waveMarker.equals("WAVE")) {
                throw new IOException("Invalid audio format: Expected RIFF/WAVE " +
                        "container, found " + riffMarker + "/" + waveMarker);
            }

            boolean foundFmt = false;
            boolean foundData = false;

            while(dis.available() >= 8) {
                byte[] chunkHeader = new byte[8];
                dis.readFully(chunkHeader);

                String chunkId = new String(chunkHeader, 0, 4, StandardCharsets.US_ASCII);
                long chunkSize = readUInt32(chunkHeader, 4);

                if(chunkId.equals("fmt ")) {
                    foundFmt = true;
                }
                else if(chunkId.equals("data")) {
                    if(!foundFmt) {
                        throw new IOException("Malformed WAV file: Found 'data' chunk before 'fmt ' chunk.");
                    }
                    foundData = true;
                }

                byte[] payload;
                if(chunkId.equals("data") && chunkSize == 4294967295L) {
                    ByteArrayOutputStream audioBuf = new ByteArrayOutputStream();
                    byte[] tempBlock = new byte[4096];
                    int bytesRead;

                    while((bytesRead = dis.read(tempBlock)) != -1) {
                        audioBuf.write(tempBlock, 0, bytesRead);
                    }

                    payload = audioBuf.toByteArray();
                }
                else {
                    payload = new byte[(int) chunkSize];
                    dis.readFully(payload);
                }

                if(chunkSize % 2 == 1) {
                    dis.skipBytes(1);
                }

                WavChunkParser<?> parser = chunkParsers.getOrDefault(
                        chunkId,
                        WavChunk::new
                );

                String key = chunkId.trim();
                chunks.put(key, parser.parse(chunkId, payload));
            }

            if(!foundFmt) {
                throw new IOException("Corrupt WAV file: Missing mandatory 'fmt ' chunk before audio data. " +
                        "Unable to parse sample format.");
            }

            if(!foundData) {
                throw new IOException("Corrupt WAV file: Missing 'data' chunk. File contains format headers " +
                        "but no audio samples.");
            }
        }
    }

    /**
     *
     * @return
     */
    public long getFileSize() {
        return fileSize;
    }

    public String getFilePath() {
        return filePath;
    }

    //TODO finish
    public WavChunk getChunk(String id) {
        return chunks.getOrDefault(id, null);
    }
}
