package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.util.Random;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class GaringLaughDialog extends JDialog {

    private static final String[] LAUGH_EMOJIS = {
        "😂 🤣 😆 😅 😂 🤣 😆 😅",
        "🤣 😂 😅 😆 🤣 😂 😅 😆",
        "😆 😂 🤣 😅 😆 😂 🤣 😅",
        "KRIK... KRIK... 😂 🤣 😆 😅"
    };

    private final JLabel emojiBanner = new JLabel(LAUGH_EMOJIS[0], SwingConstants.CENTER);
    private final Timer bounceTimer;

    public GaringLaughDialog(Frame owner) {
        super(owner, "Alarm Suasana Garing", true);
        setSize(460, 260);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(new Color(254, 249, 195));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("SFX KETAWA AKTIF — SUASANA TERDETEKSI GARING!", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(new Color(133, 77, 14));

        emojiBanner.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        emojiBanner.setForeground(new Color(17, 24, 39));

        JButton stopBtn = new JButton("Stop Ketawa");
        stopBtn.addActionListener(e -> dispose());

        content.add(title, BorderLayout.NORTH);
        content.add(emojiBanner, BorderLayout.CENTER);
        content.add(stopBtn, BorderLayout.SOUTH);
        add(content);

        Random random = new Random();
        bounceTimer = new Timer(220, e -> emojiBanner.setText(LAUGH_EMOJIS[random.nextInt(LAUGH_EMOJIS.length)]));
        bounceTimer.start();

        playLaughSoundEffectAsync();
    }

    private void playLaughSoundEffectAsync() {
        Thread soundThread = new Thread(() -> {
            try {
                float sampleRate = 22050f;
                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();

                    double[] syllableFreqs = {420, 490, 560, 620, 460, 530, 600, 390};
                    for (double baseFreq : syllableFreqs) {
                        int samples = (int) (sampleRate * 0.11);
                        byte[] buf = new byte[samples];
                        for (int i = 0; i < samples; i++) {
                            double t = i / sampleRate;
                            double envelope = Math.sin(Math.PI * i / samples);
                            double modFreq = baseFreq + 45 * Math.sin(2 * Math.PI * 18 * t);
                            double wave = Math.sin(2 * Math.PI * modFreq * t) * envelope;
                            buf[i] = (byte) (wave * 95);
                        }
                        line.write(buf, 0, buf.length);
                        Thread.sleep(45);
                    }
                    line.drain();
                }
            } catch (Exception ignored) {
            }
        }, "Garing-Laugh-SFX");
        soundThread.setDaemon(true);
        soundThread.start();
    }

    @Override
    public void dispose() {
        if (bounceTimer != null) {
            bounceTimer.stop();
        }
        super.dispose();
    }
}