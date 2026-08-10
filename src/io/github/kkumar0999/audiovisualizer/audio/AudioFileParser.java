package io.github.kkumar0999.audiovisualizer.audio;

//aug 4
public interface AudioFileParser<T extends AudioFile> {
    AudioFileInfo getInfo(T file);
}
