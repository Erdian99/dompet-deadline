package com.dompetdeadline.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {
    private static String dbUrl;

    static {
        try {
            String userHome = System.getProperty("user.home");
            Path appDir = Paths.get(userHome, ".dompet-deadline");
            
            if (!Files.exists(appDir)) {
                Files.createDirectories(appDir);
            }
            
            dbUrl = "jdbc:sqlite:" + appDir.resolve("dompet_deadline.db").toString();
        } catch (Exception e) {
            throw new RuntimeException("Gagal menyiapkan direktori database di folder pengguna", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initDatabase() {
        String sqlKategori = """
            CREATE TABLE IF NOT EXISTS kategori (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL UNIQUE,
                jenis TEXT NOT NULL CHECK(jenis IN ('PEMASUKAN', 'PENGELUARAN'))
            );
            """;

        String sqlTugas = """
            CREATE TABLE IF NOT EXISTS tugas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                judul TEXT NOT NULL,
                mata_kuliah TEXT NOT NULL,
                tenggat TEXT NOT NULL,
                prioritas TEXT NOT NULL CHECK(prioritas IN ('TINGGI', 'SEDANG', 'RENDAH')),
                selesai INTEGER NOT NULL DEFAULT 0
            );
            """;

        String sqlTransaksi = """
            CREATE TABLE IF NOT EXISTS transaksi (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tanggal TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                kategori_id INTEGER NOT NULL,
                tugas_id INTEGER,
                catatan TEXT,
                FOREIGN KEY (kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT,
                FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE SET NULL
            );
            """;

        String seedKategori = """
            INSERT OR IGNORE INTO kategori (nama, jenis) VALUES
            ('Uang Saku', 'PEMASUKAN'),
            ('Gaji / Freelance', 'PEMASUKAN'),
            ('Print & Fotokopi', 'PENGELUARAN'),
            ('Kuota & Internet', 'PENGELUARAN'),
            ('Alat Tulis & Buku', 'PENGELUARAN'),
            ('Konsumsi & Kopi', 'PENGELUARAN');
            """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlKategori);
            stmt.execute(sqlTugas);
            stmt.execute(sqlTransaksi);
            stmt.execute(seedKategori);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menginisialisasi tabel database", e);
        }
    }
}