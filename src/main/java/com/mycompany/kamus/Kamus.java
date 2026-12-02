package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Kamus extends JFrame {

    private final SlangRepository repository = new SlangRepository();
    private final GimmickManager gimmickManager = new GimmickManager();

    // Struktur data utama: Red-Black Tree (RBT)
    private final RedBlackTree slangTree = new RedBlackTree();

    private final DefaultListModel<SlangEntry> listModel = new DefaultListModel<>();
    private final JList<SlangEntry> slangList = new JList<>(listModel);

    private final JTextField searchField = new JTextField();
    private final JLabel lblSlangTitle = new JLabel("Pilih kata slang");
    private final JLabel lblAsal = new JLabel("-");
    private final JTextArea txtArti = new JTextArea(3, 25);
    private final JTextArea txtContoh = new JTextArea(3, 25);
    private final JButton btnPlayGimmick = new JButton("Mainkan Gimmick");

    public Kamus() {
        super("Kamus Slang Indonesia (Red-Black Tree + JSON)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 520);
        setLocationRelativeTo(null);

        loadDatabase();
        initLayout();
        bindEvents();
        populateList("");
    }

    private void loadDatabase() {
        slangTree.clear();
        try {
            List<SlangEntry> loaded = repository.loadFromResource("/slang_db.json");
            for (SlangEntry entry : loaded) {
                slangTree.insert(entry);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat slang_db.json:\n" + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void initLayout() {
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        JLabel searchLabel = new JLabel("Cari Slang (RBT): ");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        topPanel.add(searchLabel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        slangList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        slangList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane listScroll = new JScrollPane(slangList);
        listScroll.setPreferredSize(new Dimension(260, 0));
        listScroll.setBorder(BorderFactory.createTitledBorder("Daftar Slang RBT"));
        add(listScroll, BorderLayout.WEST);

        JPanel detailPanel = new JPanel(new GridBagLayout());
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Detail Kata"),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        lblSlangTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblSlangTitle.setForeground(new Color(30, 64, 175));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        detailPanel.add(lblSlangTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lAsalTitle = new JLabel("Asal / Nuansa:");
        lAsalTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        detailPanel.add(lAsalTitle, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        detailPanel.add(lblAsal, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lArtiTitle = new JLabel("Arti / Makna:");
        lArtiTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        detailPanel.add(lArtiTitle, gbc);

        txtArti.setEditable(false);
        txtArti.setLineWrap(true);
        txtArti.setWrapStyleWord(true);
        txtArti.setBackground(new Color(248, 250, 252));
        txtArti.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        detailPanel.add(new JScrollPane(txtArti), gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel lContohTitle = new JLabel("Contoh Penggunaan:");
        lContohTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        detailPanel.add(lContohTitle, gbc);

        txtContoh.setEditable(false);
        txtContoh.setLineWrap(true);
        txtContoh.setWrapStyleWord(true);
        txtContoh.setBackground(new Color(248, 250, 252));
        txtContoh.setFont(new Font("SansSerif", Font.ITALIC, 13));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        detailPanel.add(new JScrollPane(txtContoh), gbc);

        btnPlayGimmick.setEnabled(false);
        btnPlayGimmick.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridy = 4;
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.NONE;
        detailPanel.add(btnPlayGimmick, gbc);

        add(detailPanel, BorderLayout.CENTER);
    }

    private void bindEvents() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { populateList(searchField.getText()); }
            @Override
            public void removeUpdate(DocumentEvent e) { populateList(searchField.getText()); }
            @Override
            public void changedUpdate(DocumentEvent e) { populateList(searchField.getText()); }
        });

        slangList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                SlangEntry selected = slangList.getSelectedValue();
                SlangEntry target = selected != null ? slangTree.search(selected.getSlang()) : null;
                showEntry(target);
                if (target != null && target.hasGimmick()) {
                    gimmickManager.trigger(this, target);
                }
            }
        });

        btnPlayGimmick.addActionListener(e -> {
            SlangEntry selected = slangList.getSelectedValue();
            if (selected != null) {
                SlangEntry byRbt = slangTree.search(selected.getSlang());
                if (byRbt != null && byRbt.hasGimmick()) {
                    gimmickManager.trigger(this, byRbt);
                }
            }
        });
    }

    private void populateList(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();

        List<SlangEntry> orderedFromRbt = slangTree.inOrderTraversal();
        List<SlangEntry> filtered = orderedFromRbt.stream()
                .filter(entry -> q.isEmpty()
                        || entry.getSlang().toLowerCase().contains(q)
                        || entry.getArti().toLowerCase().contains(q))
                .collect(Collectors.toList());

        listModel.clear();
        for (SlangEntry item : filtered) {
            listModel.addElement(item);
        }
        if (!listModel.isEmpty()) {
            slangList.setSelectedIndex(0);
        } else {
            showEntry(null);
        }
    }

    private void showEntry(SlangEntry entry) {
        if (entry == null) {
            lblSlangTitle.setText("Tidak ditemukan");
            lblAsal.setText("-");
            txtArti.setText("");
            txtContoh.setText("");
            btnPlayGimmick.setEnabled(false);
            return;
        }
        lblSlangTitle.setText(entry.getSlang());
        lblAsal.setText(entry.getAsal());
        txtArti.setText(entry.getArti());
        txtContoh.setText(entry.getContoh());
        btnPlayGimmick.setEnabled(entry.hasGimmick());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Kamus().setVisible(true));
    }
}