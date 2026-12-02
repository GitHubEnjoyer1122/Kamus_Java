package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class YntktsOverlayDialog extends JDialog {

    private Clip sfxClip;

    public YntktsOverlayDialog(JFrame owner, SlangEntry entry) {
        super(owner, "YNTKTS", true);
        setSize(480, 420);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(17, 24, 39));

        JLabel lblHeader = new JLabel("YNTKTS", SwingConstants.CENTER);
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        add(lblHeader, BorderLayout.NORTH);

        JLabel lblImage = new JLabel("", SwingConstants.CENTER);
        lblImage.setPreferredSize(new Dimension(420, 250));
        loadImage(lblImage);
        add(lblImage, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(new Color(17, 24, 39));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 14));

        String captionText = entry != null && entry.getArti() != null && !entry.getArti().isBlank()
                ? entry.getArti()
                : "Yo ndak tahu kok tanya saya";
        JLabel lblCaption = new JLabel("<html><center>" + captionText + "</center></html>", SwingConstants.CENTER);
        lblCaption.setForeground(new Color(229, 231, 235));
        lblCaption.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bottomPanel.add(lblCaption, BorderLayout.CENTER);

        JButton btnClose = new JButton("Tutup");
        btnClose.addActionListener(e -> closeDialog());
        bottomPanel.add(btnClose, BorderLayout.SOUTH);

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

    private void loadImage(JLabel targetLabel) {
        URL imgUrl = getClass().getResource("/images/YNTNKTS.png");
        if (imgUrl != null) {
            ImageIcon rawIcon = new ImageIcon(imgUrl);
            Image scaled = rawIcon.getImage().getScaledInstance(400, 230, Image.SCALE_SMOOTH);
            targetLabel.setIcon(new ImageIcon(scaled));
        } else {
            targetLabel.setForeground(Color.YELLOW);
            targetLabel.setText("Gambar /images/YNTNKTS.png tidak ditemukan");
        }
    }

    private void playSound() {
        stopSound();
        URL soundUrl = getClass().getResource("/sounds/SFX_YNTNKTS.wav");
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