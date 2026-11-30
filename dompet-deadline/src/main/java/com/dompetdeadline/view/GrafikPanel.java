package com.dompetdeadline.view;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class GrafikPanel extends JPanel {
    private Map<String, Long> dataPengeluaran = new LinkedHashMap<>();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public GrafikPanel() {
        setPreferredSize(new Dimension(600, 260));
        setBorder(BorderFactory.createTitledBorder("Grafik Pengeluaran per Kategori (Bulan Ini)"));
    }

    public void setData(Map<String, Long> dataBaru) {
        this.dataPengeluaran = (dataBaru != null) ? dataBaru : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padKiri = 80;
        int padKanan = 30;
        int padAtas = 35;
        int padBawah = 50;

        int areaLebar = width - padKiri - padKanan;
        int areaTinggi = height - padAtas - padBawah;

        if (areaLebar <= 0 || areaTinggi <= 0) return;

        g2.setColor(UIManager.getColor("Label.foreground"));
        g2.drawLine(padKiri, padAtas, padKiri, height - padBawah); 
        g2.drawLine(padKiri, height - padBawah, width - padKanan, height - padBawah); 

        if (dataPengeluaran.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g2.drawString("Belum ada data pengeluaran pada bulan ini.", padKiri + 20, padAtas + areaTinggi / 2);
            return;
        }

        long maxNilai = 1;
        for (long val : dataPengeluaran.values()) {
            if (val > maxNilai) maxNilai = val;
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("Rp 0", 10, height - padBawah);
        g2.drawString(singkatRupiah(maxNilai), 10, padAtas + 10);

        int jumlahKategori = dataPengeluaran.size();
        int slotLebar = areaLebar / jumlahKategori;
        int barLebar = Math.min(65, Math.max(20, slotLebar - 24));

        Color[] paletWarna = {
            new Color(52, 152, 219),
            new Color(231, 76, 60),
            new Color(46, 204, 113),
            new Color(241, 196, 15),
            new Color(155, 89, 182),
            new Color(230, 126, 34)
        };

        int index = 0;
        for (Map.Entry<String, Long> entry : dataPengeluaran.entrySet()) {
            String kategori = entry.getKey();
            long nilai = entry.getValue();

            int barTinggi = (int) ((double) nilai / maxNilai * (areaTinggi - 15));
            int x = padKiri + (index * slotLebar) + (slotLebar - barLebar) / 2;
            int y = (height - padBawah) - barTinggi;

            // Gambar batang
            g2.setColor(paletWarna[index % paletWarna.length]);
            g2.fillRoundRect(x, y, barLebar, barTinggi, 8, 8);

            g2.setColor(UIManager.getColor("Label.foreground"));
            FontMetrics fm = g2.getFontMetrics();
            String labelNilai = singkatRupiah(nilai);
            int nilaiX = x + (barLebar - fm.stringWidth(labelNilai)) / 2;
            g2.drawString(labelNilai, nilaiX, Math.max(padAtas - 5, y - 5));

            String labelKat = kategori.length() > 11 ? kategori.substring(0, 10) + ".." : kategori;
            int katX = x + (barLebar - fm.stringWidth(labelKat)) / 2;
            g2.drawString(labelKat, katX, height - padBawah + 20);

            index++;
        }
    }

    private String singkatRupiah(long nilai) {
        if (nilai >= 1_000_000) {
            return String.format("Rp%.1fjt", nilai / 1_000_000.0);
        } else if (nilai >= 1_000) {
            return "Rp" + (nilai / 1_000) + "rb";
        }
        return "Rp" + nilai;
    }
}