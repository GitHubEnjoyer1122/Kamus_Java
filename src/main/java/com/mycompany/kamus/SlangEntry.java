package com.mycompany.kamus;

import javax.swing.JFrame;

public class SlangEntry {
    private final String no;
    private final String slang;
    private final String arti;
    private final String asal;
    private final String contoh;
    private final GimmickAction gimmickAction; // Menggantikan String gimmickType

    // Constructor 1: Untuk kata normal (tanpa gimmick)
    public SlangEntry(String no, String slang, String arti, String asal, String contoh) {
        this(no, slang, arti, asal, contoh, null);
    }

    // Constructor 2: Lengkap dengan GimmickAction yang langsung menempel di Node
    public SlangEntry(String no, String slang, String arti, String asal, String contoh, GimmickAction gimmickAction) {
        this.no = no;
        this.slang = slang;
        this.arti = arti;
        this.asal = asal;
        this.contoh = contoh;
        this.gimmickAction = gimmickAction;
    }

    public String getNo() { return no; }
    public String getSlang() { return slang; }
    public String getArti() { return arti; }
    public String getAsal() { return asal; }
    public String getContoh() { return contoh; }

    public boolean hasGimmick() {
        return gimmickAction != null;
    }

    // Method ini dipanggil langsung setelah Node ketemu di Red-Black Tree
    public void executeGimmick(JFrame parentFrame) {
        if (gimmickAction != null) {
            gimmickAction.execute(parentFrame, this);
        }
    }

    @Override
    public String toString() {
        return slang;
    }
}