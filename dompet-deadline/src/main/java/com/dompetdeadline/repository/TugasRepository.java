package com.dompetdeadline.repository;

import com.dompetdeadline.model.Tugas;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TugasRepository {

    public void tambah(Tugas tugas) throws SQLException {
        String sql = "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tugas.getJudul().trim());
            pstmt.setString(2, tugas.getMataKuliah().trim());
            pstmt.setString(3, tugas.getTenggat().toString());
            pstmt.setString(4, tugas.getPrioritas());
            pstmt.setInt(5, tugas.isSelesai() ? 1 : 0);
            pstmt.executeUpdate();
        }
    }

    public void ubah(Tugas tugas) throws SQLException {
        String sql = "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tugas.getJudul().trim());
            pstmt.setString(2, tugas.getMataKuliah().trim());
            pstmt.setString(3, tugas.getTenggat().toString());
            pstmt.setString(4, tugas.getPrioritas());
            pstmt.setInt(5, tugas.isSelesai() ? 1 : 0);
            pstmt.setInt(6, tugas.getId());
            pstmt.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM tugas WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public void tandaiSelesai(int id, boolean selesai) throws SQLException {
        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, selesai ? 1 : 0);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    public List<Tugas> getAllDenganTotalBiaya() throws SQLException {
        List<Tugas> list = new ArrayList<>();
        String sql = """
            SELECT t.id, t.judul, t.mata_kuliah, t.tenggat, t.prioritas, t.selesai,
                   COALESCE(SUM(CASE WHEN k.jenis = 'PENGELUARAN' THEN tr.jumlah ELSE 0 END), 0) AS total_biaya
            FROM tugas t
            LEFT JOIN transaksi tr ON t.id = tr.tugas_id
            LEFT JOIN kategori k ON tr.kategori_id = k.id
            GROUP BY t.id
            ORDER BY t.selesai ASC, t.tenggat ASC
            """;

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Tugas t = new Tugas(
                    rs.getInt("id"),
                    rs.getString("judul"),
                    rs.getString("mata_kuliah"),
                    LocalDateTime.parse(rs.getString("tenggat")),
                    rs.getString("prioritas"),
                    rs.getInt("selesai") == 1
                );
                t.setTotalBiaya(rs.getLong("total_biaya"));
                list.add(t);
            }
        }
        return list;
    }
}