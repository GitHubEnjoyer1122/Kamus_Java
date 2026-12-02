package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class NgehangBluescreenDialog extends JDialog {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(cardLayout);
    private boolean isBluescreenActive = false;

    public NgehangBluescreenDialog(Frame owner) {
        super(owner, "Notifikasi Sistem", true);
        setUndecorated(true);
        initComponents();
        showPromoPopup();
    }

    private void initComponents() {
        rootPanel.add(buildPromoPanel(), "PROMO");
        rootPanel.add(buildBluescreenPanel(), "BSOD");
        add(rootPanel);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (isBluescreenActive && e.getKeyCode() == KeyEvent.VK_ENTER) {
                    dispose();
                }
            }
        });
        setFocusable(true);
    }

    private JPanel buildPromoPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(22, 163, 74), 3),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        JLabel badge = new JLabel("🎉 UNDIAN SPESIAL NGEHANG 🎉", SwingConstants.CENTER);
        badge.setFont(new Font("SansSerif", Font.BOLD, 16));
        badge.setForeground(new Color(21, 128, 61));

        JLabel message = new JLabel(
                "<html><div style='text-align:center;'>"
                        + "<span style='font-size:18px;font-weight:bold;color:#111827;'>"
                        + "Selamat km dapat mobil listrik gratis"
                        + "</span><br><br>"
                        + "<span style='font-size:12px;color:#4B5563;'>"
                        + "Sistem mendeteksi lonjakan keberuntungan mendadak."
                        + "</span></div></html>",
                SwingConstants.CENTER
        );

        JButton claimButton = new JButton("Klaim");
        claimButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        claimButton.setBackground(new Color(22, 163, 74));
        claimButton.setForeground(Color.WHITE);
        claimButton.setFocusPainted(false);
        claimButton.setPreferredSize(new Dimension(130, 40));
        claimButton.addActionListener(e -> triggerBluescreen());

        JButton cancelButton = new JButton("Tutup");
        cancelButton.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(claimButton);
        btnPanel.add(cancelButton);

        panel.add(badge, BorderLayout.NORTH);
        panel.add(message, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBluescreenPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(0, 120, 215));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 24, 8, 24);

        JLabel sadFace = new JLabel(":(");
        sadFace.setFont(new Font("SansSerif", Font.PLAIN, 88));
        sadFace.setForeground(Color.WHITE);
        panel.add(sadFace, gbc);

        gbc.gridy++;
        JLabel title = new JLabel("<html>Your laptop ran into a problem due to <b>NGEHANG_OVERLOAD</b> and needs a quick recovery.</html>");
        title.setFont(new Font("SansSerif", Font.PLAIN, 22));
        title.setForeground(Color.WHITE);
        panel.add(title, gbc);

        gbc.gridy++;
        JLabel progress = new JLabel("100% complete — Mobil listrik gagal diunduh karena RAM ngehang.");
        progress.setFont(new Font("SansSerif", Font.PLAIN, 16));
        progress.setForeground(new Color(224, 242, 254));
        panel.add(progress, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(24, 24, 8, 24);
        JLabel hint = new JLabel("Tekan [ENTER] untuk menghilangkan bluescreen ini.");
        hint.setFont(new Font("Monospaced", Font.BOLD, 16));
        hint.setForeground(Color.YELLOW);
        panel.add(hint, gbc);

        return panel;
    }

    private void showPromoPopup() {
        isBluescreenActive = false;
        cardLayout.show(rootPanel, "PROMO");
        setSize(450, 240);
        setLocationRelativeTo(getOwner());
    }

    private void triggerBluescreen() {
        isBluescreenActive = true;
        cardLayout.show(rootPanel, "BSOD");

        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        Rectangle bounds = gd.getDefaultConfiguration().getBounds();
        setBounds(bounds);
        requestFocusInWindow();

        Timer flickerTimer = new Timer(90, null);
        final int[] ticks = {0};
        flickerTimer.addActionListener(e -> {
            ticks[0]++;
            if (ticks[0] <= 4) {
                rootPanel.setVisible(ticks[0] % 2 == 0);
            } else {
                rootPanel.setVisible(true);
                ((Timer) e.getSource()).stop();
                requestFocusInWindow();
            }
        });
        flickerTimer.start();
    }
}