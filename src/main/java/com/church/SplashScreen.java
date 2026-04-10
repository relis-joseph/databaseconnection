package com.church;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class SplashScreen extends JWindow {

    private JProgressBar progressBar;
    private JLabel loadingLabel;

    public SplashScreen() {
        initUI();

        setVisible(true);
        setLocationRelativeTo(null); // center AFTER visible

        animate();
    }

    private void initUI() {
        setSize(500, 300);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(45, 62, 80));
        getContentPane().add(panel);

        // Title and subtitle
        JLabel title = new JLabel("Church of God of Prophecy", SwingConstants.CENTER);
        JLabel subtitle = new JLabel("Member Management System App", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 24));
        subtitle.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        subtitle.setForeground(Color.LIGHT_GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setBackground(new Color(45, 62, 80));
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(45, 62, 80));
        mainPanel.add(textPanel);
        panel.add(mainPanel);

        loadingLabel = new JLabel("Loading...", SwingConstants.CENTER);
        loadingLabel.setForeground(Color.WHITE);
        loadingLabel.setFont(new Font("Serif", Font.ITALIC, 18));
        panel.add(loadingLabel, BorderLayout.NORTH);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 255, 50));
        panel.add(progressBar, BorderLayout.SOUTH);

        // Optional: fade-in for JWindow
        try {
            setOpacity(0f);
        } catch (Exception ignored) {}
    }

    private void animate() {
        // Fade-in
        Timer fadeTimer = new Timer(30, new AbstractAction() {
            float opacity = 0f;
            @Override
            public void actionPerformed(ActionEvent e) {
                opacity += 0.05f;
                try {
                    setOpacity(Math.min(opacity, 1f));
                } catch (Exception ignored) {}
                if (opacity >= 1f) ((Timer)e.getSource()).stop();
            }
        });
        fadeTimer.start();

        // Loading text
        Timer textTimer = new Timer(300, new AbstractAction() {
            int dots = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                dots = (dots + 1) % 4;
                loadingLabel.setText("Loading" + ".".repeat(dots));
            }
        });
        textTimer.start();

        // Progress bar
        Timer progressTimer = new Timer(40, new AbstractAction() {
            int value = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                value++;
                progressBar.setValue(value);
                if (value >= 100) {
                    ((Timer)e.getSource()).stop();
                    dispose(); // close splash
                    SwingUtilities.invokeLater(() -> new MainAppGUI().setVisible(true));
                }
            }
        });
        progressTimer.start();
    }
}