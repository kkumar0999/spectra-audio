package io.github.kkumar0999.audiovisualizer;

import io.github.kkumar0999.audiovisualizer.gui.MainPanel;

import javax.swing.*;
import java.awt.*;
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