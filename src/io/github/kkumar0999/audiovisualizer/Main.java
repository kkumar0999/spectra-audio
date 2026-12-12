package io.github.kkumar0999.audiovisualizer;

import io.github.kkumar0999.audiovisualizer.audio.wav.WavFile;
import io.github.kkumar0999.audiovisualizer.audio.AudioData;
import io.github.kkumar0999.audiovisualizer.audio.wav.WavFileParser;
import io.github.kkumar0999.audiovisualizer.gui.VisualizerPanel;
import io.github.kkumar0999.audiovisualizer.gui.VisualizerMode;
import java.io.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;

import com.formdev.flatlaf.FlatDarkLaf;

//since jul 31
public class Main {
    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Spectra");

        URL dockUrl = Main.class.getResource("/icons/applogo.png");
        if (dockUrl != null && Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                taskbar.setIconImage(new ImageIcon(dockUrl).getImage());
            }
        }
        FlatDarkLaf.setup();


        Main m = new Main();
        m.run();
    }

    public void run() {
        JFrame f = new JFrame("Spectra");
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
    private AudioData<?> audioData;

    private File file;
    private String songName;

    private JLabel songTitle;

    private final JFrame f;
    private final VisualizerPanel visPan;

    public MainPanel(JFrame f) {
        this.f = f;
        audioFile = null;
        audioData = null;
        file = null;
        songName = null;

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

        songTitle = new JLabel("No song selected");
        songTitle.setForeground(Color.WHITE);
        songTitle.setFont(new Font("Trebuchet MS", Font.BOLD, 20));

        pan.add(songTitle);
        return pan;
    }

    private class ControlPanel extends JPanel {
        public ControlPanel() {
            setBackground(new Color(30, 30, 30));
            setPreferredSize(new Dimension(0, 100));

            JLabel timeStamp = new JLabel("0:00/0:00");
            timeStamp.setForeground(Color.WHITE);
            timeStamp.setFont(new Font("Trebuchet MS", Font.PLAIN, 25));

            JSlider songSlider = new JSlider(0, 100, 0);
            songSlider.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    if(!visPan.hasLoadedData()) {
                        return;
                    }

                    int targetMillis = songSlider.getValue();
                    visPan.seekTo((double) targetMillis / 1000);
                }
            });
            songSlider.addChangeListener(e -> {
                if(!visPan.hasLoadedData()) {
                    return;
                }
                int targetMillis = songSlider.getValue();
                int targetSeconds = (int) Math.round((double) targetMillis / 1000);
                double durationSeconds = visPan.getDurationSeconds();
                timeStamp.setText(formatTime(targetSeconds) + "/" + formatTime(durationSeconds));
            });

            visPan.addVisualizerListener(() -> {
                if(!visPan.hasLoadedData()) {
                    return;
                }

                double seconds = visPan.getCurrentSeconds();
                double durationSeconds = visPan.getDurationSeconds();
                int millis = (int) (Math.round(seconds * 1000));

                //Only update if not adjusting and the value isn't the same
                if(!songSlider.getValueIsAdjusting() && songSlider.getValue() != millis) {
                    songSlider.setValue(millis);
                    timeStamp.setText(formatTime(seconds) + "/" + formatTime(durationSeconds));
                }
            });

            JButton play = new JButton("Play");
            play.addActionListener(e -> {
                if(e.getActionCommand().equals("Play")) {
                    play.setText("Pause");
                    visPan.start();
                }
                else {
                    play.setText("Play");
                    visPan.stop();
                }
            });
            play.setEnabled(false);
            play.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));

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
                            audioData = new AudioData<>(audioFile, new WavFileParser());
                            //TODO add song name from metadata

                            play.setEnabled(true);

                            visPan.initializeData(audioData);

                            songTitle.setText("Selected: " + selectedFile.getName());

                            double durationSeconds = audioData.getDurationSeconds();
                            int durationMillis = (int) Math.round(durationSeconds * 1000);
                            songSlider.setMaximum(durationMillis);
                            songSlider.setValue(0);

                            if(file != null) {
                                play.setText("Play");
                                visPan.stop();
                            }
                            timeStamp.setText("0:00/" + formatTime(durationSeconds));

                            file = selectedFile;
                        }
                        catch(IOException ex) {
                            System.err.println("failed to parse");
                        }
                    }
                }
            });
            selectFile.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));

            JMenuBar modes = new JMenuBar();
            JMenu modeMenu = new JMenu("Visualizer Mode");
            modeMenu.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            JMenuItem bar = new JMenuItem("Bars");
            bar.addActionListener(e -> {
                visPan.setMode(VisualizerMode.BAR);
            });
            bar.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            JMenuItem wave = new JMenuItem("Waveform");
            wave.addActionListener(e -> {
                visPan.setMode(VisualizerMode.WAVE);
            });
            wave.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            JMenuItem circle = new JMenuItem("Circular Waveform");
            circle.addActionListener(e -> {
                visPan.setMode(VisualizerMode.CIRCLE_WAVE);
            });
            circle.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            JMenuItem barReflected = new JMenuItem("Reflected Bars");
            barReflected.addActionListener(e -> {
                visPan.setMode(VisualizerMode.BAR_REFLECTED);
            });
            barReflected.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            JMenuItem waveReflected = new JMenuItem("Reflected Waveform");
            waveReflected.addActionListener(e -> {
                visPan.setMode(VisualizerMode.WAVE_REFLECTED);
            });
            waveReflected.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            JMenuItem waveFilled = new JMenuItem("Filled Reflected Waveform");
            waveFilled.addActionListener(e -> {
                visPan.setMode(VisualizerMode.WAVE_FILLED);
            });
            waveFilled.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));
            modeMenu.add(bar);
            modeMenu.add(wave);
            modeMenu.add(circle);
            modeMenu.add(barReflected);
            modeMenu.add(waveReflected);
            modeMenu.add(waveFilled);
            modes.add(modeMenu);

            JButton rainbowToggle = new JButton("Rainbow: OFF");
            rainbowToggle.addActionListener(e -> {
                if(rainbowToggle.getText().equals("Rainbow: OFF")) {
                    visPan.setRainbow(true);
                    rainbowToggle.setText("Rainbow: ON");
                }
                else {
                    visPan.setRainbow(false);
                    rainbowToggle.setText("Rainbow: OFF");
                }
            });
            rainbowToggle.setFont(new Font("Trebuchet MS", Font.PLAIN, 12));

            add(selectFile);
            add(play);
            add(modes);
            add(rainbowToggle);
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