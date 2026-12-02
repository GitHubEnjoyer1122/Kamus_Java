package com.mycompany.kamus;

import java.awt.Frame;

public class GimmickManager {

    public void trigger(Frame parent, SlangEntry entry) {
        if (entry == null || !entry.hasGimmick()) {
            return;
        }
        switch (entry.getGimmickType().toUpperCase()) {
            case "NGEHANG":
                new NgehangBluescreenDialog(parent).setVisible(true);
                break;
            case "GARING":
                new GaringLaughDialog(parent).setVisible(true);
                break;
            case "MABAR":
                new MabarLobbyDialog(parent).setVisible(true);
                break;
            case "YNTKTS":
                new YntktsOverlayDialog(parent).setVisible(true);
                break;
            default:
                break;
        }
    }
}