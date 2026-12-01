package com.dompetdeadline.repository;

import com.dompetdeadline.model.Transaksi;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiRepository {

    public void tambah(Transaksi tr) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tr.getTanggal().toString());
            pstmt.setLong(2, tr.getJumlah());
            pstmt.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() != null) {
                pstmt.setInt(4, tr.getTugasId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            pstmt.setString(5, tr.getCatatan() == null ? "" : tr.getCatatan().trim());
            pstmt.executeUpdate();
        }
    }

    public void ubah(Transaksi tr) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tr.getTanggal().toString());
            pstmt.setLong(2, tr.getJumlah());
            pstmt.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() != null) {
                pstmt.setInt(4, tr.getTugasId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            pstmt.setString(5, tr.getCatatan() == null ? "" : tr.getCatatan().trim());
            pstmt.setInt(6, tr.getId());
            pstmt.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public List<Transaksi> getAll() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = """
            SELECT tr.id, tr.tanggal, tr.jumlah, tr.kategori_id, tr.tugas_id, tr.catatan,
                   k.nama AS nama_kategori, k.jenis AS jenis_kategori,
                   t.judul AS judul_tugas
            FROM transaksi tr
            JOIN kategori k ON tr.kategori_id = k.id
            LEFT JOIN tugas t ON tr.tugas_id = t.id
            ORDER BY tr.tanggal DESC, tr.id DESC
            """;

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Transaksi tr = new Transaksi();
                tr.setId(rs.getInt("id"));
                tr.setTanggal(LocalDate.parse(rs.getString("tanggal")));
                tr.setJumlah(rs.getLong("jumlah"));
                tr.setKategoriId(rs.getInt("kategori_id"));
                
                int tugasId = rs.getInt("tugas_id");
                tr.setTugasId(rs.wasNull() ? null : tugasId);
                
                tr.setCatatan(rs.getString("catatan"));
                tr.setNamaKategori(rs.getString("nama_kategori"));
                tr.setJenisKategori(rs.getString("jenis_kategori"));
                tr.setJudulTugas(rs.getString("judul_tugas"));
                list.add(tr);
            }
        }
        return list;
    }
}