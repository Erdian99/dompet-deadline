package com.dompetdeadline;

import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceLogicTest {

    private final KeuanganService keuanganService = new KeuanganService();
    private final TugasService tugasService = new TugasService();

    @Test
    void testHitungSisaUangBulanBerjalan() {
        Transaksi masuk = new Transaksi();
        masuk.setTanggal(LocalDate.of(2026, 12, 1));
        masuk.setJumlah(1_000_000);
        masuk.setJenisKategori("PEMASUKAN");

        Transaksi keluar = new Transaksi();
        keluar.setTanggal(LocalDate.of(2026, 12, 5));
        keluar.setJumlah(250_000);
        keluar.setJenisKategori("PENGELUARAN");

        Transaksi bulanLalu = new Transaksi();
        bulanLalu.setTanggal(LocalDate.of(2026, 11, 20));
        bulanLalu.setJumlah(500_000);
        bulanLalu.setJenisKategori("PENGELUARAN");

        long sisa = keuanganService.hitungSisaUangBulan(
                List.of(masuk, keluar, bulanLalu),
                YearMonth.of(2026, 12)
        );

        assertEquals(750_000, sisa);
    }

    @Test
    void testTigaTenggatTerdekatDanBiayaAktif() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);

        Tugas t1 = new Tugas(1, "Tugas Selesai", "PBO", now.plusHours(1), "TINGGI", true);
        t1.setTotalBiaya(50_000);

        Tugas t2 = new Tugas(2, "Laporan Basis Data", "Basdat", now.plusHours(12), "TINGGI", false);
        t2.setTotalBiaya(30_000);

        Tugas t3 = new Tugas(3, "Makalah Jarkom", "Jarkom", now.plusDays(2), "SEDANG", false);
        t3.setTotalBiaya(20_000);

        Tugas t4 = new Tugas(4, "Proyek SO", "SO", now.plusDays(5), "RENDAH", false);
        t4.setTotalBiaya(15_000);

        Tugas t5 = new Tugas(5, "Tugas Paling Akhir", "Alpro", now.plusDays(10), "RENDAH", false);
        t5.setTotalBiaya(10_000);

        List<Tugas> semua = List.of(t1, t2, t3, t4, t5);

        List<Tugas> terdekat = tugasService.getTigaTenggatTerdekat(semua);
        assertEquals(3, terdekat.size());
        assertEquals("Laporan Basis Data", terdekat.get(0).getJudul());
        assertEquals("Proyek SO", terdekat.get(2).getJudul());

        assertEquals(75_000, tugasService.hitungTotalBiayaTugasAktif(semua));
    }

    @Test
    void testPenentuanTugasMendesak24Jam() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);

        Tugas mendesak = new Tugas(1, "Tugas Mendesak", "PBO", now.plusHours(5), "TINGGI", false);
        Tugas belumMendesak = new Tugas(2, "Tugas Santai", "PBO", now.plusHours(30), "SEDANG", false);
        Tugas sudahSelesai = new Tugas(3, "Tugas Beres", "PBO", now.plusHours(2), "TINGGI", true);

        assertTrue(tugasService.isTugasMendesak(mendesak, now));
        assertFalse(tugasService.isTugasMendesak(belumMendesak, now));
        assertFalse(tugasService.isTugasMendesak(sudahSelesai, now));
    }
}