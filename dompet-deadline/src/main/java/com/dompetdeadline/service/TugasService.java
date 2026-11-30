package com.dompetdeadline.service;

import com.dompetdeadline.model.Tugas;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TugasService {

    public List<Tugas> getTigaTenggatTerdekat(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .collect(Collectors.toList());
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .mapToLong(Tugas::getTotalBiaya)
                .sum();
    }

    public boolean isTugasMendesak(Tugas tugas, LocalDateTime waktuSekarang) {
        if (tugas.isSelesai()) {
            return false;
        }
        long selisihMenit = Duration.between(waktuSekarang, tugas.getTenggat()).toMinutes();
        return selisihMenit >= 0 && selisihMenit <= 24 * 60;
    }
}