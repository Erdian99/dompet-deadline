package com.dompetdeadline.repository;

import com.dompetdeadline.model.Kategori;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriRepository {

    public void tambah(Kategori kategori) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, kategori.getNama().trim());
            pstmt.setString(2, kategori.getJenis());
            pstmt.executeUpdate();
        }
    }

    public List<Kategori> getAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis DESC, nama ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("jenis")
                ));
            }
        }
        return list;
    }
}