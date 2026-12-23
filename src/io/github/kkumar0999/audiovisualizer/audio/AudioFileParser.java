package io.github.kkumar0999.audiovisualizer.audio;

/**
 * @author      Krish Kumar
 * @since       August 4, 2026
 * @param <T>
 */
public interface AudioFileParser<T extends AudioFile> {
    ParsedData getParsedData(T file);
}
