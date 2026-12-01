# Dompet Deadline

**Dompet Deadline** adalah aplikasi desktop berbasis Java Swing untuk membantu mahasiswa mengelola keuangan bulanan sekaligus memantau tenggat tugas kuliah dalam satu layar terpadu. Aplikasi ini menghubungkan pencatatan pemasukan dan pengeluaran langsung ke setiap tugas kuliah sehingga pengguna dapat mengetahui total biaya yang dihabiskan untuk masing-masing mata kuliah maupun tugas yang sedang berjalan.

## Tangkapan Layar Aplikasi

![Dashboard Dompet Deadline](docs/dashboard.png)

## Fitur Utama

* **Dashboard Terpadu:** Menampilkan sisa uang bulan berjalan, total akumulasi biaya dari tugas yang masih aktif, daftar 3 tenggat tugas terdekat yang belum selesai, serta grafik batang pengeluaran per kategori yang dapat difilter berdasarkan bulan.
* **Manajemen Transaksi Keuangan (CRUD):** Mencatat, mengubah, menghapus, mencari, dan mengurutkan transaksi pemasukan maupun pengeluaran, lengkap dengan fitur penambahan kategori baru secara dinamis dan opsi mengaitkan pengeluaran ke tugas tertentu.
* **Manajemen Tugas Kuliah (CRUD):** Mengelola judul tugas, mata kuliah, tenggat waktu (`YYYY-MM-DD HH:mm`), tingkat prioritas (`TINGGI`, `SEDANG`, `RENDAH`), penandaan status selesai, serta perhitungan otomatis total biaya per tugas.
* **Grafik Batang Kustom (`Graphics2D`):** Visualisasi pengeluaran per kategori yang digambar langsung melalui `paintComponent` dengan penyesuaian skala otomatis dan warna adaptif terhadap tema aktif.
* **Pengingat Tenggat Otomatis (`SystemTray`):** Memeriksa tugas aktif yang memiliki tenggat kurang dari 24 jam secara berkala dan menampilkan notifikasi desktop tanpa mengulang notifikasi untuk tugas yang sama.
* **Ekspor Laporan CSV:** Mengekspor seluruh riwayat transaksi beserta kategori dan tugas terkait ke berkas `.csv` melalui `JFileChooser`.
* **Penyimpanan Lokal SQLite:** Basis data disimpan otomatis pada direktori pengguna (`~/.dompet-deadline/dompet_deadline.db`) menggunakan `PreparedStatement` dan pemuatan data asinkron via `SwingWorker`.
* **Tema Terang & Gelap (`FlatLaf`):** Mendukung pergantian tampilan *Light Mode* dan *Dark Mode* yang preferensinya tersimpan otomatis menggunakan Java `Preferences`.

## Struktur Proyek

```text
├── docs/                  # Dokumentasi tangkapan layar aplikasi
├── src/
│   ├── main/java/com/dompetdeadline/
│   │   ├── model/         # Entitas data (Kategori, Tugas, Transaksi)
│   │   ├── repository/    # Koneksi SQLite & operasi CRUD (PreparedStatement)
│   │   ├── service/       # Logika bisnis perhitungan saldo, biaya aktif, & tenggat
│   │   ├── view/          # Antarmuka Swing (MainFrame & GrafikPanel)
│   │   └── Main.java      # Titik masuk aplikasi & inisialisasi tema
│   └── test/java/com/dompetdeadline/
│       └── ServiceLogicTest.java  # Pengujian unit JUnit 5
├── LICENSE                # Lisensi MIT
├── pom.xml                # Konfigurasi dependensi & build Maven Shade
└── README.md              # Dokumentasi proyek
```

## Prasyarat & Cara Menjalankan
1. Menjalankan Langsung via File JAR (Rilis)
Pastikan Java Runtime Environment (JRE) / JDK versi 17 atau lebih baru sudah terpasang di sistem Anda.

Unduh berkas dompet-deadline-1.0.0.jar dari halaman [suspicious link removed].

Jalankan melalui terminal atau klik ganda berkas tersebut:

```Bash
java -jar dompet-deadline-1.0.0.jar
```
2. Membangun dari Kode Sumber (Maven)
```Bash
# Menjalankan unit test JUnit 5
./mvnw.cmd test

# Membangun executable Fat JAR di folder target/
./mvnw.cmd package
```
## Lisensi
Proyek ini dirilis di bawah lisensi [MIT](LICENSE).