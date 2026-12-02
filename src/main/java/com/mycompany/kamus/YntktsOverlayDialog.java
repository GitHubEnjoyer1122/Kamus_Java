package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class YntktsOverlayDialog extends JDialog {

    public YntktsOverlayDialog(Frame owner) {
        super(owner, "Respons YNTKTS", true);
        setSize(440, 210);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(24, 24, 27));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel quote = new JLabel(
                "<html><div style='text-align:center;color:#F4F4F5;font-size:20px;font-weight:bold;'>"
                        + "Yo ndatau tanya kok tanya saya"
                        + "</div></html>",
                SwingConstants.CENTER
        );

        JButton closeBtn = new JButton("Oke deh");
        closeBtn.addActionListener(e -> dispose());

        panel.add(quote, BorderLayout.CENTER);
        panel.add(closeBtn, BorderLayout.SOUTH);
        add(panel);
    }
}