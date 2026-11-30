package com.dompetdeadline.service;

import com.dompetdeadline.model.Transaksi;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class KeuanganService {

    public long hitungSisaUangBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        long pemasukan = 0;
        long pengeluaran = 0;

        for (Transaksi tr : daftarTransaksi) {
            if (YearMonth.from(tr.getTanggal()).equals(bulan)) {
                if ("PEMASUKAN".equalsIgnoreCase(tr.getJenisKategori())) {
                    pemasukan += tr.getJumlah();
                } else if ("PENGELUARAN".equalsIgnoreCase(tr.getJenisKategori())) {
                    pengeluaran += tr.getJumlah();
                }
            }
        }
        return pemasukan - pengeluaran;
    }

    public Map<String, Long> getPengeluaranPerKategori(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Transaksi tr : daftarTransaksi) {
            if (YearMonth.from(tr.getTanggal()).equals(bulan)
                    && "PENGELUARAN".equalsIgnoreCase(tr.getJenisKategori())) {
                String kategori = tr.getNamaKategori() != null ? tr.getNamaKategori() : "Lainnya";
                hasil.put(kategori, hasil.getOrDefault(kategori, 0L) + tr.getJumlah());
            }
        }
        return hasil;
    }
}