package com.mycompany.kamus;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SlangRepository {

    // Registry untuk memetakan string JSON menjadi objek GimmickAction (Polymorphism)
    // Ini hanya dijalankan SATU KALI saat parsing database awal, BUKAN saat pencarian!
    private static final Map<String, GimmickAction> GIMMICK_REGISTRY = Map.of(
        "GARING",  (parent, entry) -> new GaringLaughDialog(parent).setVisible(true),
        "YNTKTS",  (parent, entry) -> new YntktsOverlayDialog(parent, entry).setVisible(true),
        "MABAR",   (parent, entry) -> new MabarLobbyDialog(parent).setVisible(true),
        "NGEHANG", (parent, entry) -> new NgehangBluescreenDialog(parent).setVisible(true)
    );

    public List<SlangEntry> loadFromResource(String resourcePath) {
        List<SlangEntry> list = new ArrayList<>();
        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalStateException("File JSON tidak ditemukan di classpath: " + resourcePath);
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (Exception ex) {
            throw new RuntimeException("Gagal membaca database JSON: " + ex.getMessage(), ex);
        }

        String json = sb.toString().trim();
        Pattern objPattern = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
        Matcher objMatcher = objPattern.matcher(json);

        while (objMatcher.find()) {
            String objBody = objMatcher.group(1);
            String no = extractString(objBody, "no");
            String slang = extractString(objBody, "slang");
            String arti = extractString(objBody, "arti");
            String asal = extractString(objBody, "asal");
            String contoh = extractString(objBody, "contoh");
            String gimmickType = extractString(objBody, "gimmickType");

            if (slang != null && !slang.isBlank()) {
                // Ambil objek GimmickAction berdasarkan gimmickType dari JSON (null jika "NONE" atau kosong)
                GimmickAction action = (gimmickType != null && !gimmickType.isBlank())
                        ? GIMMICK_REGISTRY.get(gimmickType.trim().toUpperCase())
                        : null;

                // Masukkan objek GimmickAction langsung ke dalam SlangEntry (yang akan disimpan di Node RBT)
                list.add(new SlangEntry(no, slang, arti, asal, contoh, action));
            }
        }
        return list;
    }

    private String extractString(String source, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(source);
        if (!m.find()) {
            return "";
        }
        return unescapeJson(m.group(1));
    }

    private String unescapeJson(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                switch (next) {
                    case '"': out.append('"'); break;
                    case '\\': out.append('\\'); break;
                    case '/': out.append('/'); break;
                    case 'b': out.append('\b'); break;
                    case 'f': out.append('\f'); break;
                    case 'n': out.append('\n'); break;
                    case 'r': out.append('\r'); break;
                    case 't': out.append('\t'); break;
                    case 'u':
                        if (i + 4 < raw.length()) {
                            String hex = raw.substring(i + 1, i + 5);
                            out.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                        break;
                    default: out.append(next); break;
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}