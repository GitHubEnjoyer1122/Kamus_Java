package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class MabarLobbyDialog extends JDialog {

    private final JTextField nicknameField = new JTextField("Player_Indo_01");
    private final JPasswordField roomPassField = new JPasswordField("123456");

    public MabarLobbyDialog(Frame owner) {
        super(owner, "MABAR ARENA — GAME LOGIN", true);
        setSize(440, 300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(15, 23, 42));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("🎮 ARENA MABAR PORTAL", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 20));
        title.setForeground(new Color(56, 189, 248));

        JLabel subtitle = new JLabel("SERVER: ASIA-SEA | PING: 18ms | STATUS: READY", SwingConstants.CENTER);
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 11));
        subtitle.setForeground(new Color(74, 222, 128));

        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBackground(new Color(30, 41, 59));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        JLabel nickLbl = new JLabel("Nickname Player:");
        nickLbl.setForeground(Color.WHITE);
        nickLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel passLbl = new JLabel("Kode Lobby / PIN:");
        passLbl.setForeground(Color.WHITE);
        passLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        nicknameField.setBackground(new Color(15, 23, 42));
        nicknameField.setForeground(Color.WHITE);
        nicknameField.setCaretColor(Color.WHITE);

        roomPassField.setBackground(new Color(15, 23, 42));
        roomPassField.setForeground(Color.WHITE);
        roomPassField.setCaretColor(Color.WHITE);

        formPanel.add(nickLbl);
        formPanel.add(nicknameField);
        formPanel.add(passLbl);
        formPanel.add(roomPassField);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(15, 23, 42));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));

        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginBtn.setBackground(new Color(37, 99, 235));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setPreferredSize(new Dimension(140, 38));
        loginBtn.addActionListener(e -> {
            String nick = nicknameField.getText().trim();
            if (nick.isEmpty()) {
                nick = "Guest_Mabar";
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Login berhasil!\nSelamat datang di lobby mabar, " + nick + "!\nMenunggu rekan satu tim...",
                    "Lobby Masuk",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        });

        bottomPanel.add(loginBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}