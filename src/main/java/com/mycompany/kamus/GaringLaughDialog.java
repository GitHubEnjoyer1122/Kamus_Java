package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class GaringLaughDialog extends JDialog {

    private Clip sfxClip;

    public GaringLaughDialog(Frame owner) {
        super(owner, "GARING", true);
        setSize(440, 260);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(30, 41, 59));

        JLabel lblTitle = new JLabel("GARING...", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(new Color(250, 204, 21));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(18, 12, 0, 12));
        add(lblTitle, BorderLayout.NORTH);

        JLabel lblSubtitle = new JLabel(
                "<html><center>Jangkrik berbunyi... suasana mendadak hening.</center></html>",
                SwingConstants.CENTER
        );
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblSubtitle.setForeground(Color.WHITE);
        add(lblSubtitle, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(30, 41, 59));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 14, 12));

        JButton btnReplay = new JButton("Putar Lagi");
        btnReplay.addActionListener(e -> playSound());

        JButton btnClose = new JButton("Tutup");
        btnClose.addActionListener(e -> closeDialog());

        bottomPanel.add(btnReplay);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                playSound();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                stopSound();
            }
        });
    }

    private void playSound() {
        stopSound();
        URL soundUrl = getClass().getResource("/sounds/SFX_GARING.wav");
        if (soundUrl == null) {
            return;
        }
        try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundUrl)) {
            sfxClip = AudioSystem.getClip();
            sfxClip.open(audioIn);
            sfxClip.start();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void stopSound() {
        if (sfxClip != null) {
            if (sfxClip.isRunning()) {
                sfxClip.stop();
            }
            sfxClip.close();
            sfxClip = null;
        }
    }

    private void closeDialog() {
        stopSound();
        dispose();
    }
}