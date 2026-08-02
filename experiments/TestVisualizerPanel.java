import javax.swing.*;
import java.awt.*;
import io.github.kkumar0999.audiovisualizer.gui.VisualizerPanel;

//began jul 30
public class TestVisualizerPanel {
    public static void main(String[] args) {
        JFrame f = new JFrame("Testing visualizer");
        VisualizerPanel p = new VisualizerPanel();
        f.add(p);

        p.startVisualizer();

        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(800, 500);
        f.setLocationRelativeTo(null);
        f.setResizable(true);
        f.setVisible(true);
    }
}
