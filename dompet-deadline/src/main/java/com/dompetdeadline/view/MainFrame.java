package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.prefs.Preferences;

public class MainFrame extends JFrame {
    private final KategoriRepository kategoriRepo = new KategoriRepository();
    private final TugasRepository tugasRepo = new TugasRepository();
    private final TransaksiRepository transaksiRepo = new TransaksiRepository();
    private final KeuanganService keuanganService = new KeuanganService();
    private final TugasService tugasService = new TugasService();

    private List<Kategori> daftarKategori = new ArrayList<>();
    private List<Tugas> daftarTugas = new ArrayList<>();
    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private final Set<Integer> tugasSudahDinotif = new HashSet<>();

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final DateTimeFormatter dtfTenggat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JLabel lblSisaUang;
    private JLabel lblTotalBiayaAktif;
    private DefaultTableModel modelTenggatTerdekat;
    private JComboBox<YearMonth> cbBulanGrafik;
    private GrafikPanel grafikPanel;

    private JTextField txtTanggalTr, txtJumlahTr, txtCatatanTr, txtCariTr;
    private JComboBox<Kategori> cbKategoriTr;
    private JComboBox<Object> cbTugasTr;
    private DefaultTableModel modelTabelTr;
    private JTable tabelTr;
    private TableRowSorter<DefaultTableModel> sorterTr;
    private Integer selectedTransaksiId = null;

    private JTextField txtJudulTugas, txtMatkulTugas, txtTenggatTugas, txtCariTugas;
    private JComboBox<String> cbPrioritasTugas;
    private DefaultTableModel modelTabelTugas;
    private JTable tabelTugas;
    private TableRowSorter<DefaultTableModel> sorterTugas;
    private Integer selectedTugasId = null;

    private TrayIcon trayIcon;

    public MainFrame() {
        setTitle("Dompet Deadline — Pengelola Keuangan & Tenggat Tugas Kuliah");
        setSize(1020, 680);
        setMinimumSize(new Dimension(880, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initMenuBar();
        initUI();
        initSystemTray();
        initTimerPengingat();
        muatSemuaDataAsync();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuBerkas = new JMenu("Berkas");
        JMenuItem itemEkspor = new JMenuItem("Ekspor Transaksi ke CSV...");
        itemEkspor.addActionListener(e -> eksporCsv());
        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.addActionListener(e -> System.exit(0));
        menuBerkas.add(itemEkspor);
        menuBerkas.addSeparator();
        menuBerkas.add(itemKeluar);

        JMenu menuTampilan = new JMenu("Tampilan");
        JMenuItem itemTerang = new JMenuItem("Tema Terang (Light)");
        itemTerang.addActionListener(e -> gantiTema(false));
        JMenuItem itemGelap = new JMenuItem("Tema Gelap (Dark)");
        itemGelap.addActionListener(e -> gantiTema(true));
        menuTampilan.add(itemTerang);
        menuTampilan.add(itemGelap);

        menuBar.add(menuBerkas);
        menuBar.add(menuTampilan);
        setJMenuBar(menuBar);
    }

    private void gantiTema(boolean dark) {
        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            FlatLaf.updateUI();
            Preferences.userNodeForPackage(MainFrame.class).putBoolean("darkTheme", dark);
        } catch (Exception ex) {
            tampilkanError("Gagal mengganti tema: " + ex.getMessage());
        }
    }

    private void initUI() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", buatPanelDashboard());
        tabbedPane.addTab("Transaksi Keuangan", buatPanelTransaksi());
        tabbedPane.addTab("Daftar Tugas Kuliah", buatPanelTugas());

        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buatPanelDashboard() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel panelKartu = new JPanel(new GridLayout(1, 2, 14, 0));

        JPanel kartuSaldo = new JPanel(new BorderLayout());
        kartuSaldo.setBorder(BorderFactory.createTitledBorder("Sisa Uang Bulan Berjalan"));
        lblSisaUang = new JLabel("Rp 0", SwingConstants.CENTER);
        lblSisaUang.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblSisaUang.setForeground(new Color(46, 204, 113));
        lblSisaUang.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        kartuSaldo.add(lblSisaUang, BorderLayout.CENTER);

        JPanel kartuBiayaTugas = new JPanel(new BorderLayout());
        kartuBiayaTugas.setBorder(BorderFactory.createTitledBorder("Total Biaya dari Tugas Aktif"));
        lblTotalBiayaAktif = new JLabel("Rp 0", SwingConstants.CENTER);
        lblTotalBiayaAktif.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTotalBiayaAktif.setForeground(new Color(231, 76, 60));
        lblTotalBiayaAktif.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        kartuBiayaTugas.add(lblTotalBiayaAktif, BorderLayout.CENTER);

        panelKartu.add(kartuSaldo);
        panelKartu.add(kartuBiayaTugas);
        panel.add(panelKartu, BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new GridLayout(1, 2, 14, 0));

        JPanel panelDeadline = new JPanel(new BorderLayout(6, 6));
        panelDeadline.setBorder(BorderFactory.createTitledBorder("3 Tenggat Terdekat (Belum Selesai)"));
        modelTenggatTerdekat = new DefaultTableModel(new String[]{"Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabelTerdekat = new JTable(modelTenggatTerdekat);
        tabelTerdekat.setRowHeight(26);
        panelDeadline.add(new JScrollPane(tabelTerdekat), BorderLayout.CENTER);

        JPanel panelKananGrafik = new JPanel(new BorderLayout(6, 6));
        JPanel panelFilterBulan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFilterBulan.add(new JLabel("Pilih Bulan Grafik:"));
        cbBulanGrafik = new JComboBox<>();
        YearMonth sekarang = YearMonth.now();
        for (int i = -6; i <= 2; i++) {
            cbBulanGrafik.addItem(sekarang.plusMonths(i));
        }
        cbBulanGrafik.setSelectedItem(sekarang);
        cbBulanGrafik.addActionListener(e -> perbaruiGrafik());
        panelFilterBulan.add(cbBulanGrafik);

        grafikPanel = new GrafikPanel();
        panelKananGrafik.add(panelFilterBulan, BorderLayout.NORTH);
        panelKananGrafik.add(grafikPanel, BorderLayout.CENTER);

        panelTengah.add(panelDeadline);
        panelTengah.add(panelKananGrafik);
        panel.add(panelTengah, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Catat / Ubah Transaksi"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTanggalTr = new JTextField(LocalDate.now().toString(), 12);
        txtJumlahTr = new JTextField(12);
        cbKategoriTr = new JComboBox<>();
        JButton btnTambahKat = new JButton("+ Kategori");
        btnTambahKat.setToolTipText("Tambah kategori pemasukan/pengeluaran baru");
        btnTambahKat.addActionListener(e -> dialogTambahKategori());

        cbTugasTr = new JComboBox<>();
        txtCatatanTr = new JTextField(18);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Tanggal (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3; formPanel.add(txtTanggalTr, gbc);

        gbc.gridx = 2; gbc.weightx = 0; formPanel.add(new JLabel("Kategori:"), gbc);
        JPanel panelKat = new JPanel(new BorderLayout(4, 0));
        panelKat.add(cbKategoriTr, BorderLayout.CENTER);
        panelKat.add(btnTambahKat, BorderLayout.EAST);
        gbc.gridx = 3; gbc.weightx = 0.4; formPanel.add(panelKat, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Jumlah (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3; formPanel.add(txtJumlahTr, gbc);

        gbc.gridx = 2; gbc.weightx = 0; formPanel.add(new JLabel("Tugas Terkait (Opsional):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4; formPanel.add(cbTugasTr, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; formPanel.add(new JLabel("Catatan:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0; formPanel.add(txtCatatanTr, gbc);
        gbc.gridwidth = 1;

        JPanel panelTombolTr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton btnSimpanTr = new JButton("Simpan Transaksi");
        JButton btnResetTr = new JButton("Batal / Bersihkan");
        JButton btnHapusTr = new JButton("Hapus Terpilih");
        JButton btnEksporCsv = new JButton("Ekspor CSV");

        btnSimpanTr.addActionListener(e -> simpanTransaksi());
        btnResetTr.addActionListener(e -> resetFormTransaksi());
        btnHapusTr.addActionListener(e -> hapusTransaksi());
        btnEksporCsv.addActionListener(e -> eksporCsv());

        txtCatatanTr.addActionListener(e -> simpanTransaksi());
        txtJumlahTr.addActionListener(e -> simpanTransaksi());

        panelTombolTr.add(btnEksporCsv);
        panelTombolTr.add(btnResetTr);
        panelTombolTr.add(btnHapusTr);
        panelTombolTr.add(btnSimpanTr);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(panelTombolTr, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        JPanel panelTabel = new JPanel(new BorderLayout(6, 6));
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari Transaksi (Kategori / Tugas / Catatan):"));
        txtCariTr = new JTextField(25);
        panelCari.add(txtCariTr);
        panelTabel.add(panelCari, BorderLayout.NORTH);

        String[] kolomTr = {"ID", "Tanggal", "Kategori", "Jenis", "Jumlah (Rp)", "Tugas Terkait", "Catatan"};
        modelTabelTr = new DefaultTableModel(kolomTr, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return Long.class;
                return String.class;
            }
        };

        tabelTr = new JTable(modelTabelTr);
        tabelTr.setRowHeight(25);
        tabelTr.setAutoCreateRowSorter(true); 
        sorterTr = new TableRowSorter<>(modelTabelTr);
        tabelTr.setRowSorter(sorterTr);

        txtCariTr.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterTabel(sorterTr, txtCariTr.getText()); }
            public void removeUpdate(DocumentEvent e) { filterTabel(sorterTr, txtCariTr.getText()); }
            public void changedUpdate(DocumentEvent e) { filterTabel(sorterTr, txtCariTr.getText()); }
        });

        tabelTr.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelTr.getSelectedRow() != -1) {
                isiFormDariTabelTransaksi();
            }
        });

        panelTabel.add(new JScrollPane(tabelTr), BorderLayout.CENTER);
        panel.add(panelTabel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelTugas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Tambah / Ubah Tugas Kuliah"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtJudulTugas = new JTextField(16);
        txtMatkulTugas = new JTextField(14);
        txtTenggatTugas = new JTextField(LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).format(dtfTenggat), 14);
        cbPrioritasTugas = new JComboBox<>(new String[]{"TINGGI", "SEDANG", "RENDAH"});

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Judul Tugas:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5; formPanel.add(txtJudulTugas, gbc);

        gbc.gridx = 2; gbc.weightx = 0; formPanel.add(new JLabel("Mata Kuliah:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; formPanel.add(txtMatkulTugas, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formPanel.add(new JLabel("Tenggat (YYYY-MM-DD HH:mm):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5; formPanel.add(txtTenggatTugas, gbc);

        gbc.gridx = 2; gbc.weightx = 0; formPanel.add(new JLabel("Prioritas:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; formPanel.add(cbPrioritasTugas, gbc);

        JPanel panelTombolTugas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton btnSimpanTugas = new JButton("Simpan Tugas");
        JButton btnTandaiSelesai = new JButton("Tandai Selesai / Belum");
        JButton btnResetTugas = new JButton("Batal / Bersihkan");
        JButton btnHapusTugas = new JButton("Hapus Tugas");

        btnSimpanTugas.addActionListener(e -> simpanTugas());
        btnTandaiSelesai.addActionListener(e -> toggleSelesaiTugas());
        btnResetTugas.addActionListener(e -> resetFormTugas());
        btnHapusTugas.addActionListener(e -> hapusTugas());
        txtTenggatTugas.addActionListener(e -> simpanTugas());

        panelTombolTugas.add(btnTandaiSelesai);
        panelTombolTugas.add(btnResetTugas);
        panelTombolTugas.add(btnHapusTugas);
        panelTombolTugas.add(btnSimpanTugas);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        formPanel.add(panelTombolTugas, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        JPanel panelTabel = new JPanel(new BorderLayout(6, 6));
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari Tugas (Judul / Mata Kuliah / Prioritas):"));
        txtCariTugas = new JTextField(25);
        panelCari.add(txtCariTugas);
        panelTabel.add(panelCari, BorderLayout.NORTH);

        String[] kolomTugas = {"ID", "Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya (Rp)"};
        modelTabelTugas = new DefaultTableModel(kolomTugas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 6) return Long.class;
                return String.class;
            }
        };

        tabelTugas = new JTable(modelTabelTugas);
        tabelTugas.setRowHeight(25);
        tabelTugas.setAutoCreateRowSorter(true);
        sorterTugas = new TableRowSorter<>(modelTabelTugas);
        tabelTugas.setRowSorter(sorterTugas);

        txtCariTugas.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterTabel(sorterTugas, txtCariTugas.getText()); }
            public void removeUpdate(DocumentEvent e) { filterTabel(sorterTugas, txtCariTugas.getText()); }
            public void changedUpdate(DocumentEvent e) { filterTabel(sorterTugas, txtCariTugas.getText()); }
        });

        tabelTugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelTugas.getSelectedRow() != -1) {
                isiFormDariTabelTugas();
            }
        });

        panelTabel.add(new JScrollPane(tabelTugas), BorderLayout.CENTER);
        panel.add(panelTabel, BorderLayout.CENTER);

        return panel;
    }

    private void muatSemuaDataAsync() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<Kategori> tempKat;
            List<Tugas> tempTugas;
            List<Transaksi> tempTr;

            @Override
            protected Void doInBackground() throws Exception {
                tempKat = kategoriRepo.getAll();
                tempTugas = tugasRepo.getAllDenganTotalBiaya();
                tempTr = transaksiRepo.getAll();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    daftarKategori = tempKat;
                    daftarTugas = tempTugas;
                    daftarTransaksi = tempTr;
                    perbaruiSeluruhTampilan();
                    cekTenggatMendesak();
                } catch (Exception ex) {
                    tampilkanError("Gagal memuat data dari database: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void perbaruiSeluruhTampilan() {
        cbKategoriTr.removeAllItems();
        for (Kategori k : daftarKategori) {
            cbKategoriTr.addItem(k);
        }

        cbTugasTr.removeAllItems();
        cbTugasTr.addItem("-- Tidak terkait tugas --");
        for (Tugas t : daftarTugas) {
            cbTugasTr.addItem(t);
        }

        modelTabelTr.setRowCount(0);
        for (Transaksi tr : daftarTransaksi) {
            modelTabelTr.addRow(new Object[]{
                tr.getId(),
                tr.getTanggal().toString(),
                tr.getNamaKategori(),
                tr.getJenisKategori(),
                tr.getJumlah(),
                tr.getJudulTugas() != null ? tr.getJudulTugas() : "-",
                tr.getCatatan()
            });
        }

        modelTabelTugas.setRowCount(0);
        for (Tugas t : daftarTugas) {
            modelTabelTugas.addRow(new Object[]{
                t.getId(),
                t.getJudul(),
                t.getMataKuliah(),
                t.getTenggat().format(dtfTenggat),
                t.getPrioritas(),
                t.isSelesai() ? "Selesai" : "Aktif",
                t.getTotalBiaya()
            });
        }

        YearMonth bulanIni = YearMonth.now();
        long sisaUang = keuanganService.hitungSisaUangBulan(daftarTransaksi, bulanIni);
        lblSisaUang.setText(rupiahFormat.format(sisaUang));
        lblSisaUang.setForeground(sisaUang >= 0 ? new Color(46, 204, 113) : new Color(231, 76, 60));

        long biayaAktif = tugasService.hitungTotalBiayaTugasAktif(daftarTugas);
        lblTotalBiayaAktif.setText(rupiahFormat.format(biayaAktif));

        modelTenggatTerdekat.setRowCount(0);
        for (Tugas t : tugasService.getTigaTenggatTerdekat(daftarTugas)) {
            modelTenggatTerdekat.addRow(new Object[]{
                t.getJudul(),
                t.getMataKuliah(),
                t.getTenggat().format(dtfTenggat),
                t.getPrioritas()
            });
        }

        perbaruiGrafik();
    }

    private void perbaruiGrafik() {
        YearMonth bulanTerpilih = (YearMonth) cbBulanGrafik.getSelectedItem();
        if (bulanTerpilih != null) {
            Map<String, Long> dataGrafik = keuanganService.getPengeluaranPerKategori(daftarTransaksi, bulanTerpilih);
            grafikPanel.setData(dataGrafik);
        }
    }

    private void dialogTambahKategori() {
        JTextField txtNamaKat = new JTextField();
        JComboBox<String> cbJenisKat = new JComboBox<>(new String[]{"PENGELUARAN", "PEMASUKAN"});
        Object[] pesan = {
            "Nama Kategori Baru:", txtNamaKat,
            "Jenis Transaksi:", cbJenisKat
        };

        int opsi = JOptionPane.showConfirmDialog(this, pesan, "Tambah Kategori Baru", JOptionPane.OK_CANCEL_OPTION);
        if (opsi == JOptionPane.OK_OPTION) {
            String nama = txtNamaKat.getText().trim();
            if (nama.isEmpty()) {
                tampilkanError("Nama kategori tidak boleh kosong. Silakan isi nama kategori.");
                return;
            }
            try {
                kategoriRepo.tambah(new Kategori(0, nama, (String) cbJenisKat.getSelectedItem()));
                JOptionPane.showMessageDialog(this, "Kategori berhasil ditambahkan!");
                muatSemuaDataAsync();
            } catch (Exception ex) {
                tampilkanError("Gagal menambah kategori (pastikan nama belum ada): " + ex.getMessage());
            }
        }
    }

    private void simpanTransaksi() {
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggalTr.getText().trim());
        } catch (DateTimeParseException ex) {
            tampilkanError("Format tanggal salah. Gunakan format YYYY-MM-DD, contoh: 2026-12-01.");
            txtTanggalTr.requestFocus();
            return;
        }

        long jumlah;
        try {
            jumlah = Long.parseLong(txtJumlahTr.getText().trim().replace(".", "").replace(",", ""));
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            tampilkanError("Jumlah uang harus berupa angka bulat positif (lebih dari 0), contoh: 25000.");
            txtJumlahTr.requestFocus();
            return;
        }

        Kategori kat = (Kategori) cbKategoriTr.getSelectedItem();
        if (kat == null) {
            tampilkanError("Silakan pilih atau buat kategori terlebih dahulu.");
            return;
        }

        Integer tugasId = null;
        Object tugasObj = cbTugasTr.getSelectedItem();
        if (tugasObj instanceof Tugas t) {
            tugasId = t.getId();
        }

        Transaksi tr = new Transaksi();
        tr.setTanggal(tanggal);
        tr.setJumlah(jumlah);
        tr.setKategoriId(kat.getId());
        tr.setTugasId(tugasId);
        tr.setCatatan(txtCatatanTr.getText());

        try {
            if (selectedTransaksiId == null) {
                transaksiRepo.tambah(tr);
                JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!");
            } else {
                tr.setId(selectedTransaksiId);
                transaksiRepo.ubah(tr);
                JOptionPane.showMessageDialog(this, "Transaksi berhasil diperbarui!");
            }
            resetFormTransaksi();
            muatSemuaDataAsync();
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan transaksi: " + ex.getMessage());
        }
    }

    private void isiFormDariTabelTransaksi() {
        int viewRow = tabelTr.getSelectedRow();
        if (viewRow == -1) return;
        int modelRow = tabelTr.convertRowIndexToModel(viewRow);
        int id = (int) modelTabelTr.getValueAt(modelRow, 0);

        for (Transaksi tr : daftarTransaksi) {
            if (tr.getId() == id) {
                selectedTransaksiId = tr.getId();
                txtTanggalTr.setText(tr.getTanggal().toString());
                txtJumlahTr.setText(String.valueOf(tr.getJumlah()));
                txtCatatanTr.setText(tr.getCatatan());

                for (int i = 0; i < cbKategoriTr.getItemCount(); i++) {
                    if (cbKategoriTr.getItemAt(i).getId() == tr.getKategoriId()) {
                        cbKategoriTr.setSelectedIndex(i);
                        break;
                    }
                }

                cbTugasTr.setSelectedIndex(0);
                if (tr.getTugasId() != null) {
                    for (int i = 1; i < cbTugasTr.getItemCount(); i++) {
                        Tugas t = (Tugas) cbTugasTr.getItemAt(i);
                        if (t.getId() == tr.getTugasId()) {
                            cbTugasTr.setSelectedIndex(i);
                            break;
                        }
                    }
                }
                break;
            }
        }
    }

    private void hapusTransaksi() {
        if (selectedTransaksiId == null) {
            tampilkanError("Pilih baris transaksi pada tabel yang ingin dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus transaksi terpilih?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                transaksiRepo.hapus(selectedTransaksiId);
                resetFormTransaksi();
                muatSemuaDataAsync();
                JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus.");
            } catch (Exception ex) {
                tampilkanError("Gagal menghapus transaksi: " + ex.getMessage());
            }
        }
    }

    private void resetFormTransaksi() {
        selectedTransaksiId = null;
        txtTanggalTr.setText(LocalDate.now().toString());
        txtJumlahTr.setText("");
        txtCatatanTr.setText("");
        if (cbKategoriTr.getItemCount() > 0) cbKategoriTr.setSelectedIndex(0);
        if (cbTugasTr.getItemCount() > 0) cbTugasTr.setSelectedIndex(0);
        tabelTr.clearSelection();
    }

    private void simpanTugas() {
        String judul = txtJudulTugas.getText().trim();
        String matkul = txtMatkulTugas.getText().trim();
        if (judul.isEmpty() || matkul.isEmpty()) {
            tampilkanError("Judul tugas dan mata kuliah wajib diisi.");
            return;
        }

        LocalDateTime tenggat;
        try {
            tenggat = LocalDateTime.parse(txtTenggatTugas.getText().trim(), dtfTenggat);
        } catch (DateTimeParseException ex) {
            tampilkanError("Format tenggat salah. Gunakan format YYYY-MM-DD HH:mm, contoh: 2026-12-02 23:59.");
            txtTenggatTugas.requestFocus();
            return;
        }

        String prioritas = (String) cbPrioritasTugas.getSelectedItem();

        try {
            if (selectedTugasId == null) {
                Tugas baru = new Tugas(0, judul, matkul, tenggat, prioritas, false);
                tugasRepo.tambah(baru);
                JOptionPane.showMessageDialog(this, "Tugas berhasil ditambahkan!");
            } else {
                boolean statusLama = daftarTugas.stream()
                        .filter(t -> t.getId() == selectedTugasId)
                        .map(Tugas::isSelesai)
                        .findFirst().orElse(false);
                Tugas edit = new Tugas(selectedTugasId, judul, matkul, tenggat, prioritas, statusLama);
                tugasRepo.ubah(edit);
                JOptionPane.showMessageDialog(this, "Tugas berhasil diperbarui!");
            }
            resetFormTugas();
            muatSemuaDataAsync();
        } catch (Exception ex) {
            tampilkanError("Gagal menyimpan tugas: " + ex.getMessage());
        }
    }

    private void isiFormDariTabelTugas() {
        int viewRow = tabelTugas.getSelectedRow();
        if (viewRow == -1) return;
        int modelRow = tabelTugas.convertRowIndexToModel(viewRow);
        int id = (int) modelTabelTugas.getValueAt(modelRow, 0);

        for (Tugas t : daftarTugas) {
            if (t.getId() == id) {
                selectedTugasId = t.getId();
                txtJudulTugas.setText(t.getJudul());
                txtMatkulTugas.setText(t.getMataKuliah());
                txtTenggatTugas.setText(t.getTenggat().format(dtfTenggat));
                cbPrioritasTugas.setSelectedItem(t.getPrioritas());
                break;
            }
        }
    }

    private void toggleSelesaiTugas() {
        if (selectedTugasId == null) {
            tampilkanError("Pilih tugas di tabel yang ingin diubah status selesainya.");
            return;
        }
        for (Tugas t : daftarTugas) {
            if (t.getId() == selectedTugasId) {
                try {
                    tugasRepo.tandaiSelesai(t.getId(), !t.isSelesai());
                    resetFormTugas();
                    muatSemuaDataAsync();
                } catch (Exception ex) {
                    tampilkanError("Gagal mengubah status tugas: " + ex.getMessage());
                }
                break;
            }
        }
    }

    private void hapusTugas() {
        if (selectedTugasId == null) {
            tampilkanError("Pilih tugas di tabel yang ingin dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus tugas ini? (Transaksi terkait tidak akan terhapus)",
                "Konfirmasi Hapus Tugas", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                tugasRepo.hapus(selectedTugasId);
                resetFormTugas();
                muatSemuaDataAsync();
                JOptionPane.showMessageDialog(this, "Tugas berhasil dihapus.");
            } catch (Exception ex) {
                tampilkanError("Gagal menghapus tugas: " + ex.getMessage());
            }
        }
    }

    private void resetFormTugas() {
        selectedTugasId = null;
        txtJudulTugas.setText("");
        txtMatkulTugas.setText("");
        txtTenggatTugas.setText(LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).format(dtfTenggat));
        cbPrioritasTugas.setSelectedIndex(0);
        tabelTugas.clearSelection();
    }

    private void eksporCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Transaksi CSV");
        chooser.setSelectedFile(new File("laporan_dompet_deadline.csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }

            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                pw.println("tanggal,kategori,jenis,jumlah,tugas_terkait,catatan");
                for (Transaksi tr : daftarTransaksi) {
                    String tugas = tr.getJudulTugas() != null ? escapeCsv(tr.getJudulTugas()) : "";
                    String catatan = tr.getCatatan() != null ? escapeCsv(tr.getCatatan()) : "";
                    pw.printf("%s,%s,%s,%d,%s,%s%n",
                            tr.getTanggal(),
                            escapeCsv(tr.getNamaKategori()),
                            tr.getJenisKategori(),
                            tr.getJumlah(),
                            tugas,
                            catatan);
                }
                JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                tampilkanError("Gagal mengekspor CSV: " + ex.getMessage());
            }
        }
    }

    private String escapeCsv(String teks) {
        if (teks == null) return "";
        if (teks.contains(",") || teks.contains("\"") || teks.contains("\n")) {
            return "\"" + teks.replace("\"", "\"\"") + "\"";
        }
        return teks;
    }

    private void initSystemTray() {
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = img.createGraphics();
                g2.setColor(new Color(52, 152, 219));
                g2.fillOval(1, 1, 14, 14);
                g2.dispose();

                trayIcon = new TrayIcon(img, "Dompet Deadline");
                trayIcon.setImageAutoSize(true);
                tray.add(trayIcon);
            } catch (Exception ignored) {
                trayIcon = null;
            }
        }
    }

    private void initTimerPengingat() {
        javax.swing.Timer timer = new javax.swing.Timer(60_000, e -> cekTenggatMendesak());
        timer.setInitialDelay(3_000);
        timer.start();
    }

    private void cekTenggatMendesak() {
        LocalDateTime sekarang = LocalDateTime.now();
        for (Tugas t : daftarTugas) {
            if (!tugasSudahDinotif.contains(t.getId()) && tugasService.isTugasMendesak(t, sekarang)) {
                tugasSudahDinotif.add(t.getId());
                String pesan = "Tugas \"" + t.getJudul() + "\" (" + t.getMataKuliah() + ") jatuh tempo pada "
                        + t.getTenggat().format(dtfTenggat) + "!";

                if (trayIcon != null) {
                    trayIcon.displayMessage("Pengingat Tenggat Tugas (< 24 Jam)", pesan, TrayIcon.MessageType.WARNING);
                } else {
                    JOptionPane.showMessageDialog(this, pesan, "Pengingat Tenggat Tugas", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    private void filterTabel(TableRowSorter<DefaultTableModel> sorter, String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.<DefaultTableModel, Integer>regexFilter("(?i)" + java.util.regex.Pattern.quote(kataKunci.trim())));
        }
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan / Kesalahan Input", JOptionPane.ERROR_MESSAGE);
    }
}