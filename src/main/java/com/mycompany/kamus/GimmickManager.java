package com.mycompany.kamus;

import javax.swing.JFrame;

public class GimmickManager {

    public void trigger(JFrame owner, SlangEntry entry) {
        if (entry == null || !entry.hasGimmick()) {
            return;
        }

        String type = entry.getGimmickType() != null
                ? entry.getGimmickType().trim().toUpperCase()
                : entry.getSlang().trim().toUpperCase();

        switch (type) {
            case "NGEHANG":
            case "BLUESCREEN":
                new NgehangBluescreenDialog(owner).setVisible(true);
                break;

            case "GARING":
            case "LAUGH":
                new GaringLaughDialog(owner).setVisible(true);
                break;

            case "MABAR":
            case "LOBBY":
                new MabarLobbyDialog(owner).setVisible(true);
                break;

            case "YNTKTS":
            case "OVERLAY":
                new YntktsOverlayDialog(owner, entry).setVisible(true);
                break;

            default:
                break;
        }
    }
}