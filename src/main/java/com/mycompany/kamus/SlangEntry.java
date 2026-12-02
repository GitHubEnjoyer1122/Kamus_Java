package com.mycompany.kamus;

public class SlangEntry {
    private final String no;
    private final String slang;
    private final String arti;
    private final String asal;
    private final String contoh;
    private final String gimmickType;

    public SlangEntry(String no, String slang, String arti, String asal, String contoh, String gimmickType) {
        this.no = no;
        this.slang = slang;
        this.arti = arti;
        this.asal = asal;
        this.contoh = contoh;
        this.gimmickType = gimmickType == null ? "NONE" : gimmickType;
    }

    public String getNo() { return no; }
    public String getSlang() { return slang; }
    public String getArti() { return arti; }
    public String getAsal() { return asal; }
    public String getContoh() { return contoh; }
    public String getGimmickType() { return gimmickType; }

    public boolean hasGimmick() {
        return gimmickType != null && !"NONE".equalsIgnoreCase(gimmickType);
    }

    @Override
    public String toString() {
        return slang + (hasGimmick() ? " ★" : "");
    }
}