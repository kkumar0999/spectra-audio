package io.github.kkumar0999.audiovisualizer;

import io.github.kkumar0999.audiovisualizer.audio.WavFile;
import io.github.kkumar0999.audiovisualizer.audio.AudioData;
import io.github.kkumar0999.audiovisualizer.audio.WavChunk;
import io.github.kkumar0999.audiovisualizer.audio.FormatChunk;
import io.github.kkumar0999.audiovisualizer.gui.VisualizerPanel;
import java.io.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import javax.sound.sampled.*;

//since jul 31
public class Main {
    public static void main(String[] args) {
        Main m = new Main();
        m.run();
    }

    public void run() {
        JFrame f = new JFrame("Audio Visualizer");
        MainPanel p = new MainPanel(f);
        f.add(p);

        f.setSize(1200, 500);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }
}
class MainPanel extends JPanel {
    private WavFile audioFile;
    private AudioData audioData;

    private double durationSeconds;

    private File file;
    private String songName;

    private Clip clip;
    private Timer playbackTimer;

    private final JFrame f;
    private final VisualizerPanel visPan;

    public MainPanel(JFrame f) {
        this.f = f;
        audioFile = null;
        audioData = null;
        durationSeconds = 0.0;
        file = null;
        songName = null;

        try {
            clip = AudioSystem.getClip();
        }
        catch(Exception e) {
            System.err.println("could not load audio clip");
        }

        setLayout(new BorderLayout());

        JPanel topPan = getTopPanel();
        visPan = new VisualizerPanel();
        ControlPanel controlPan = new ControlPanel();

        add(topPan, BorderLayout.NORTH);
        add(visPan, BorderLayout.CENTER);
        add(controlPan, BorderLayout.SOUTH);
    }

    private JPanel getTopPanel() {
        JPanel pan = new JPanel();
        pan.setBackground(new Color(30, 30, 30));

        JLabel songTitle = new JLabel("No song selected");
        songTitle.setForeground(Color.WHITE);
        songTitle.setFont(new Font("Andale Mono", Font.PLAIN, 20));

        Timer refresh = new Timer(33, e -> {
            if(file == null) {
                return;
            }

            songTitle.setText("Selected: " + file.getName() + " (" + file.getAbsolutePath() + ")");
        });

        pan.add(songTitle);
        refresh.start();
        return pan;
    }

    private void loadWavData(FormatChunk fmt) {
        WavChunk data = audioFile.getChunk("data");
        long sampleRate = fmt.getSampleRate();
        int bitsPerSample = fmt.getBitsPerSample();
        int numChannels = audioData.getNumChannels();

        //TODO make work for non-signed PCM
        AudioFormat format = new AudioFormat(
                sampleRate,
                bitsPerSample,
                numChannels,
                true,
                false
        );

        byte[] rawBytes = data.getPayload();
        ByteArrayInputStream bais = new ByteArrayInputStream(rawBytes);
        AudioInputStream audioStream = new AudioInputStream(bais, format, rawBytes.length);

        if(clip.isOpen()) {
            clip.close();
        }

        try {
            clip.open(audioStream);
        }
        catch(Exception e) {
            System.err.println("could not open clip");
        }
    }

    private class ControlPanel extends JPanel {
        public ControlPanel() {
            setBackground(new Color(30, 30, 30));
            setPreferredSize(new Dimension(0, 100));

            JLabel timeStamp = new JLabel("0:00/0:00");
            timeStamp.setForeground(Color.WHITE);
            timeStamp.setFont(new Font("Andale Mono", Font.PLAIN, 25));

            JSlider songSlider = new JSlider(0, 100, 0);
            songSlider.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    int targetMillis = songSlider.getValue();
                    clip.setMicrosecondPosition((long) targetMillis * 1000);
                    playbackTimer.restart();
                }
            });
            songSlider.addChangeListener(e -> {
                int targetMillis = songSlider.getValue();
                int targetSeconds = (int) Math.round((double) targetMillis / 1000);
                timeStamp.setText(formatTime(targetSeconds) + "/" + formatTime(durationSeconds));
            });

            playbackTimer = new Timer(33, e -> {
                if(!songSlider.getValueIsAdjusting()) {
                    long pos = clip.getMicrosecondPosition();
                    long totalLen = clip.getMicrosecondLength();
                    long wrappedPos = (totalLen > 0) ? pos % totalLen : pos;

                    int millis = (int) Math.round((double) wrappedPos / 1000);
                    double seconds = (double) wrappedPos / 1000000;
                    songSlider.setValue(millis);
                    timeStamp.setText(formatTime(seconds) + "/" + formatTime(durationSeconds));
                    visPan.update(seconds);
                }
            });

            JButton play = new JButton("Play");
            play.addActionListener(e -> {
                if(e.getActionCommand().equals("Play")) {
                    play.setText("Pause");
                    clip.start();
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                    playbackTimer.start();
                }
                else {
                    play.setText("Play");
                    clip.stop();
                    playbackTimer.stop();
                }
            });
            play.setEnabled(false);
            play.setFont(new Font("Menlo", Font.PLAIN, 12));

            JButton selectFile = new JButton("Choose a file");
            selectFile.addActionListener(e -> {
                JFileChooser fileChooser = new JFileChooser();
                FileNameExtensionFilter filter = new FileNameExtensionFilter("WAV Audio Files", "wav");
                fileChooser.setFileFilter(filter);
                fileChooser.setAcceptAllFileFilterUsed(false);

                int result = fileChooser.showOpenDialog(f);
                if(result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    if(file == null || !selectedFile.getAbsolutePath().equals(file.getAbsolutePath())) {
                        try {
                            audioFile = WavFile.parse(selectedFile.getAbsolutePath())
                                    .finish();
                            audioData = new AudioData(audioFile);
                            //TODO add song name from metadata

                            play.setEnabled(true);

                            FormatChunk fmt = (FormatChunk) audioFile.getChunk("fmt");
                            visPan.initializeData(fmt, audioData);

                            durationSeconds = audioData.getDurationSeconds();
                            int durationMillis = (int) Math.round(durationSeconds * 1000);
                            songSlider.setMaximum(durationMillis);
                            songSlider.setValue(0);

                            if(file != null) {
                                play.setText("Play");
                                clip.stop();
                                playbackTimer.stop();
                            }
                            timeStamp.setText("0:00/" + formatTime(durationSeconds));

                            loadWavData(fmt);
                            file = selectedFile;
                        }
                        catch(IOException ex) {
                            System.err.println("failed to parse");
                        }
                    }
                }
            });
            selectFile.setFont(new Font("Menlo", Font.PLAIN, 12));

            add(selectFile);
            add(play);
            add(songSlider);
            add(timeStamp);
        }

        private String formatTime(double durationSeconds) {
            int totalSeconds = (int) Math.round(durationSeconds);
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;

            return String.format("%d:%02d", minutes, seconds);
        }
    }
}