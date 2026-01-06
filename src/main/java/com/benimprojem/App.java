package com.benimprojem;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.URI;
import java.util.HashMap;
import java.util.Random;

public class App extends JFrame {

    private HashMap<String, String> urlMap = new HashMap<>();
    private final String FILE_NAME = "veritabani.json";
    private final Gson gson = new Gson();

    // --- RENK PALETİ (OTANTİK MODERN / NORDIC) ---
    Color colorBg = new Color(46, 52, 64);       // Koyu Mat Gri (Arka Plan)
    Color colorPanel = new Color(59, 66, 82);    // Açik Gri (Kutular)
    Color colorText = new Color(236, 239, 244);  // Kirik Beyaz (Yazilar)
    Color colorAccent = new Color(136, 192, 208); // Buz Mavisi (Vurgular)
    Color colorBtnText = new Color(46, 52, 64);  // Buton Yazi Rengi

    private JTextField txtLongUrl;
    private JTextField txtShortCode;
    private JTextArea txtLog;

    public App() {
        loadData(); // Eski verileri yükle

        // Pencere Temel Ayarlari
        setTitle("Link Kisaltici Pro");
        setSize(420, 550); // Modern, ince uzun pencere
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Ortada aç
        setLayout(new BorderLayout());
        
        // Ana arka plan rengini ayarla
        getContentPane().setBackground(colorBg);

        // --- ÜST KISIM (GİRİŞ FORMU) ---
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS)); // Alt alta dizilim
        panelTop.setBackground(colorBg);
        panelTop.setBorder(new EmptyBorder(30, 40, 30, 40)); // Kenar boşluklari

        // Başlik
        JLabel lblTitle = new JLabel("LINK SHORTENER");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(colorAccent);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form Elemanlari
        JLabel lblUrl = createLabel("Hedef URL:");
        txtLongUrl = createTextField();

        JLabel lblCode = createLabel("Özel Kod (İsteğe bağli):");
        txtShortCode = createTextField();

        // Butonlar
        JButton btnShorten = createButton("KISALT VE KAYDET", colorAccent, colorBtnText);
        JButton btnGo = createButton("LİNKE GİT ->", colorPanel, colorText);

        // Ekrana Yerleştirme (Aralara boşluk koyarak)
        panelTop.add(lblTitle);
        panelTop.add(Box.createRigidArea(new Dimension(0, 30))); // Boşluk
        panelTop.add(lblUrl);
        panelTop.add(Box.createRigidArea(new Dimension(0, 5)));
        panelTop.add(txtLongUrl);
        panelTop.add(Box.createRigidArea(new Dimension(0, 15)));
        panelTop.add(lblCode);
        panelTop.add(Box.createRigidArea(new Dimension(0, 5)));
        panelTop.add(txtShortCode);
        panelTop.add(Box.createRigidArea(new Dimension(0, 25)));
        panelTop.add(btnShorten);
        panelTop.add(Box.createRigidArea(new Dimension(0, 10)));
        panelTop.add(btnGo);

        // --- ALT KISIM (LOG GEÇMİŞİ) ---
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setBackground(new Color(40, 44, 52)); // Log için daha koyu bir ton
        txtLog.setForeground(new Color(163, 190, 140)); // Mat Yeşil Yazi
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtLog.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(txtLog);
        scrollPane.setBorder(null); // Çerçeveyi kaldir
        scrollPane.setPreferredSize(new Dimension(0, 120)); // Yüksekliği sabitle

        // Parçalari Birleştir
        add(panelTop, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        updateLog("Sistem aktif...");
        updateLog("Kayitli link sayisi: " + urlMap.size());

        // --- BUTON OLAYLARI ---
        
        // 1. Kisaltma Butonu
        btnShorten.addActionListener(e -> {
            String longUrl = txtLongUrl.getText().trim();
            if (longUrl.isEmpty()) return;
            if (!longUrl.startsWith("http")) longUrl = "https://" + longUrl;

            String code = txtShortCode.getText().trim();
            if (code.isEmpty()) code = generateCode();

            urlMap.put(code, longUrl);
            saveData();

            txtLongUrl.setText("");
            txtShortCode.setText("");
            updateLog("✔ Eklendi: " + code);
            JOptionPane.showMessageDialog(this, "Kisa Kodun: " + code);
        });

        // 2. Git Butonu
        btnGo.addActionListener(e -> {
            String code = JOptionPane.showInputDialog("Gitmek istediğin kisa kodu yaz:");
            if (code != null && urlMap.containsKey(code)) {
                openWebpage(urlMap.get(code));
            } else if (code != null) {
                JOptionPane.showMessageDialog(this, "Hata: Böyle bir kod yok.");
            }
        });
    }

    // --- YARDIMCI TASARIM METODLARI ---
    
    // Etiket oluşturucu
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(colorText);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // Yazi kutusu oluşturucu
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        txt.setBackground(colorPanel);
        txt.setForeground(colorText);
        txt.setCaretColor(colorAccent);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBg, 1), 
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        txt.setAlignmentX(Component.LEFT_ALIGNMENT);
        return txt;
    }

    // Buton oluşturucu
    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    // --- ARKA PLAN İŞLERİ (MANTIK) ---

    private String generateCode() {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        while (true) {
            sb.setLength(0);
            for (int i = 0; i < 5; i++) {
                sb.append(chars.charAt(rnd.nextInt(chars.length())));
            }
            if (!urlMap.containsKey(sb.toString())) break;
        }
        return sb.toString();
    }

    private void openWebpage(String urlString) {
        try { Desktop.getDesktop().browse(new URI(urlString)); } catch (Exception e) {}
    }

    private void saveData() {
        try (Writer writer = new FileWriter(FILE_NAME)) { gson.toJson(urlMap, writer); } catch (IOException e) {}
    }

    private void loadData() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (Reader reader = new FileReader(file)) {
                java.lang.reflect.Type type = new TypeToken<HashMap<String, String>>(){}.getType();
                urlMap = gson.fromJson(reader, type);
                if (urlMap == null) urlMap = new HashMap<>();
            } catch (IOException e) {}
        }
    }

    private void updateLog(String msg) { txtLog.append(msg + "\n"); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}