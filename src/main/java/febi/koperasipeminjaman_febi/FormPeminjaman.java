/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package febi.koperasipeminjaman_febi;

import java.awt.EventQueue;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 *
 * @author febian adistia
 */
@SpringBootApplication
public class FormPeminjaman extends javax.swing.JFrame {
    private String noAnggotaTerpilih = "";
    private String idPetugasTerpilih = "";
    private DefaultTableModel tableModel;

    /**
     * Creates new form FormPeminjaman
     */
    public FormPeminjaman() {
        initComponents();
        siapkanForm();
    }
    
    private void siapkanForm() {
        tableModel = (DefaultTableModel) jTable1.getModel();
        txtAngPokok.setEditable(false);
        txtAngBunga.setEditable(false);
        bersihkanForm();
        muatDataTabel("");

        btnCari.addActionListener(e -> cariAnggota());
        btnACC.addActionListener(e -> cariPetugas());
        btnTambah.addActionListener(e -> tambahDataBaru());
        btnSimpan.addActionListener(e -> simpanData());
        btnEdit.addActionListener(e -> editData());
        btnHapus.addActionListener(e -> hapusData());

        java.awt.event.FocusAdapter hitungOtomatis = new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (!txtPokPinjam.getText().trim().isEmpty()
                        && !txtBunga.getText().trim().isEmpty()
                        && !txtLamaPinjam.getText().trim().isEmpty()) {
                    hitungAngsuran();
                }
            }
        };
        txtPokPinjam.addFocusListener(hitungOtomatis);
        txtBunga.addFocusListener(hitungOtomatis);
        txtLamaPinjam.addFocusListener(hitungOtomatis);

        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                muatDataTabel(txtSearch.getText().trim());
            }
        });

        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pilihBarisTabel();
            }
        });
    }

    private void tambahDataBaru() {
        bersihkanForm();
        jTable1.clearSelection();
        txtNoPinjam.requestFocusInWindow();
    }

    private void cariAnggota() {
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Pilih Data Anggota / Karyawan", true);
        dialog.setSize(540, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new java.awt.BorderLayout(8, 8));

        javax.swing.JPanel panelAtas = new javax.swing.JPanel(new java.awt.BorderLayout(6, 6));
        panelAtas.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10));
        javax.swing.JTextField txtCariDialog = new javax.swing.JTextField();
        panelAtas.add(new javax.swing.JLabel("Cari No / Nama: "), java.awt.BorderLayout.WEST);
        panelAtas.add(txtCariDialog, java.awt.BorderLayout.CENTER);

        DefaultTableModel modelDialog = new DefaultTableModel(
                new Object[]{"No. Anggota", "Nama"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        javax.swing.JTable tabelDialog = new javax.swing.JTable(modelDialog);
        tabelDialog.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabelDialog.setRowHeight(24);
        tabelDialog.getTableHeader().setReorderingAllowed(false);

        dialog.add(panelAtas, java.awt.BorderLayout.NORTH);
        dialog.add(new javax.swing.JScrollPane(tabelDialog), java.awt.BorderLayout.CENTER);

        javax.swing.JButton btnBatal = new javax.swing.JButton("Batal");
        javax.swing.JButton btnPilih = new javax.swing.JButton("Pilih Data");
        javax.swing.JPanel panelBawah = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 8));
        panelBawah.add(btnBatal);
        panelBawah.add(btnPilih);
        dialog.add(panelBawah, java.awt.BorderLayout.SOUTH);

        Runnable muatUlang = () -> {
            modelDialog.setRowCount(0);
            String pola = "%" + txtCariDialog.getText().trim() + "%";
            String sql = "SELECT noanggota, nama FROM anggota "
                       + "WHERE noanggota LIKE ? OR nama LIKE ? "
                       + "ORDER BY noanggota ASC";

            try (java.sql.Connection conn = bukaKoneksi();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pola);
                ps.setString(2, pola);

                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelDialog.addRow(new Object[]{
                            rs.getString("noanggota"),
                            rs.getString("nama")
                        });
                    }
                }

                if (modelDialog.getRowCount() > 0) {
                    tabelDialog.setRowSelectionInterval(0, 0);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Gagal memuat data anggota: " + ex.getMessage());
            }
        };

        java.awt.event.ActionListener aksiPilih = e -> {
            int row = tabelDialog.getSelectedRow();
            if (row >= 0) {
                Object valNo = modelDialog.getValueAt(row, 0);
                Object valNama = modelDialog.getValueAt(row, 1);
                noAnggotaTerpilih = valNo != null ? valNo.toString().trim() : "";
                String namaAnggota = valNama != null ? valNama.toString().trim() : "";
                if (noAnggotaTerpilih.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "No. Anggota pada baris yang dipilih kosong.");
                    return;
                }
                btnCari.setText("ANGGOTA: " + noAnggotaTerpilih + (namaAnggota.isEmpty() ? "" : " - " + namaAnggota));
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Pilih salah satu baris data terlebih dahulu.");
            }
        };

        txtCariDialog.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                muatUlang.run();
            }
        });
        txtCariDialog.addActionListener(aksiPilih);

        btnBatal.addActionListener(e -> dialog.dispose());
        btnPilih.addActionListener(aksiPilih);

        tabelDialog.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && tabelDialog.getSelectedRow() >= 0) {
                    aksiPilih.actionPerformed(null);
                }
            }
        });

        muatUlang.run();
        dialog.setVisible(true);
    }

    private void hitungAngsuran() {
        String strPokok = txtPokPinjam.getText().trim();
        String strBunga = txtBunga.getText().trim();
        String strLama = txtLamaPinjam.getText().trim();

        if (strPokok.isEmpty() || strBunga.isEmpty() || strLama.isEmpty()) {
            txtAngPokok.setText("");
            txtAngBunga.setText("");
            return;
        }

        try {
            BigDecimal pokok = new BigDecimal(strPokok);
            BigDecimal persenBunga = new BigDecimal(strBunga);
            int lamaBulan = Integer.parseInt(strLama);

            if (pokok.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Pokok pinjaman harus lebih dari 0.");
                return;
            }
            if (persenBunga.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Bunga pinjaman tidak boleh negatif.");
                return;
            }
            if (lamaBulan <= 0) {
                JOptionPane.showMessageDialog(this, "Lama pinjaman harus lebih dari 0 bulan.");
                return;
            }

            BigDecimal lama = BigDecimal.valueOf(lamaBulan);
            BigDecimal seratus = BigDecimal.valueOf(100);

            BigDecimal angsurPokok = pokok.divide(lama, 0, RoundingMode.HALF_UP);
            BigDecimal angsurBunga = pokok
                    .multiply(persenBunga)
                    .divide(seratus, 0, RoundingMode.HALF_UP);

            txtAngPokok.setText(angsurPokok.toPlainString());
            txtAngBunga.setText(angsurBunga.toPlainString());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan pokok pinjaman, bunga, dan lama pinjaman berupa angka yang valid.");
        }
    }

    private LocalDate ambilTanggalDariKalender() {
        Date tanggal = Kalender.getDate();
        if (tanggal == null) {
            return LocalDate.now();
        }
        return tanggal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void simpanData() {
        String noPinjam = txtNoPinjam.getText().trim();
        String strPokok = txtPokPinjam.getText().trim();
        String strBunga = txtBunga.getText().trim();
        String strLama = txtLamaPinjam.getText().trim();
        String accPetugas = idPetugasTerpilih != null ? idPetugasTerpilih.trim() : "";

        if (noPinjam.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No. Peminjaman wajib diisi.");
            txtNoPinjam.requestFocusInWindow();
            return;
        }
        if (noAnggotaTerpilih == null || noAnggotaTerpilih.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Klik tombol CARI untuk memilih No. Anggota dulu.");
            return;
        }
        if (accPetugas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Klik tombol CARI pada ACC Petugas untuk memilih petugas dulu.");
            return;
        }
        if (strPokok.isEmpty() || strBunga.isEmpty() || strLama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pokok pinjaman, bunga, dan lama pinjaman wajib diisi.");
            return;
        }

        BigDecimal pokok;
        BigDecimal persenBunga;
        int lamaBulan;
        try {
            pokok = new BigDecimal(strPokok);
            persenBunga = new BigDecimal(strBunga);
            lamaBulan = Integer.parseInt(strLama);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan pokok pinjaman, bunga, dan lama pinjaman berupa angka yang valid.");
            return;
        }

        if (pokok.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this, "Pokok pinjaman harus lebih dari 0.");
            return;
        }
        if (persenBunga.compareTo(BigDecimal.ZERO) < 0) {
            JOptionPane.showMessageDialog(this, "Bunga pinjaman tidak boleh negatif.");
            return;
        }
        if (lamaBulan <= 0) {
            JOptionPane.showMessageDialog(this, "Lama pinjaman harus lebih dari 0 bulan.");
            return;
        }

        BigDecimal lama = BigDecimal.valueOf(lamaBulan);
        BigDecimal seratus = BigDecimal.valueOf(100);
        BigDecimal angsurPokok = pokok.divide(lama, 0, RoundingMode.HALF_UP);
        BigDecimal angsurBunga = pokok.multiply(persenBunga).divide(seratus, 0, RoundingMode.HALF_UP);

        txtAngPokok.setText(angsurPokok.toPlainString());
        txtAngBunga.setText(angsurBunga.toPlainString());

        Peminjaman p = new Peminjaman();
        p.setNopinjaman(noPinjam);
        p.setNoanggota(noAnggotaTerpilih.trim());
        p.setTglpinjaman(ambilTanggalDariKalender());
        p.setPokokpinjaman(pokok);
        p.setBungapinjaman(persenBunga);
        p.setLamapinjaman(lamaBulan);
        p.setAngsurpokok(angsurPokok);
        p.setAngsurbunga(angsurBunga);
        p.setAccpetugas(accPetugas);

        String sql = "INSERT INTO pinjaman (nopinjaman, noanggota, tglpinjaman, pokokpinjaman, bungapinjaman, lamapinjaman, angsurpokok, angsurbunga, accpetugas) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (java.sql.Connection conn = bukaKoneksi();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNopinjaman());
            ps.setString(2, p.getNoanggota());
            ps.setDate(3, p.getTglpinjaman() != null ? java.sql.Date.valueOf(p.getTglpinjaman()) : null);
            ps.setBigDecimal(4, p.getPokokpinjaman());
            ps.setBigDecimal(5, p.getBungapinjaman());
            ps.setInt(6, p.getLamapinjaman());
            ps.setBigDecimal(7, p.getAngsurpokok());
            ps.setBigDecimal(8, p.getAngsurbunga());
            ps.setString(9, p.getAccpetugas());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Data pinjaman berhasil disimpan!");
                bersihkanForm();
                muatDataTabel("");
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak tersimpan.");
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "No. Peminjaman '" + noPinjam + "' sudah terdaftar. Gunakan tombol EDIT untuk mengubah data.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void editData() {
        try {
            String noPinjam = txtNoPinjam.getText().trim();
            if (noPinjam.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih baris di tabel atau isi No. Peminjaman yang ingin diedit.");
                return;
            }
            if (noAnggotaTerpilih == null || noAnggotaTerpilih.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Klik tombol CARI untuk memilih No. Anggota dulu.");
                return;
            }

            hitungAngsuran();
            if (txtAngPokok.getText().trim().isEmpty() || txtAngBunga.getText().trim().isEmpty()) {
                return;
            }

            String sql = "UPDATE pinjaman SET noanggota = ?, tglpinjaman = ?, pokokpinjaman = ?, "
                       + "bungapinjaman = ?, lamapinjaman = ?, angsurpokok = ?, angsurbunga = ?, accpetugas = ? "
                       + "WHERE nopinjaman = ?";

            try (java.sql.Connection conn = bukaKoneksi();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, noAnggotaTerpilih.trim());
                LocalDate tgl = ambilTanggalDariKalender();
                ps.setDate(2, tgl != null ? java.sql.Date.valueOf(tgl) : null);
                ps.setBigDecimal(3, new BigDecimal(txtPokPinjam.getText().trim()));
                ps.setBigDecimal(4, new BigDecimal(txtBunga.getText().trim()));
                ps.setInt(5, Integer.parseInt(txtLamaPinjam.getText().trim()));
                ps.setBigDecimal(6, new BigDecimal(txtAngPokok.getText().trim()));
                ps.setBigDecimal(7, new BigDecimal(txtAngBunga.getText().trim()));
                ps.setString(8, btnACC.getText().trim());
                ps.setString(9, noPinjam);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Data pinjaman berhasil diupdate!");
                    bersihkanForm();
                    muatDataTabel("");
                } else {
                    JOptionPane.showMessageDialog(this, "Data dengan No. Peminjaman tersebut tidak ditemukan.");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengupdate data: " + ex.getMessage());
        }
    }

    private void hapusData() {
        String noPinjam = txtNoPinjam.getText().trim();
        if (noPinjam.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih baris di tabel atau isi No. Peminjaman yang ingin dihapus.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin hapus data pinjaman " + noPinjam + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM pinjaman WHERE nopinjaman = ?";
            try (java.sql.Connection conn = bukaKoneksi();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, noPinjam);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                bersihkanForm();
                muatDataTabel("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage());
            }
        }
    }
    
    private void cariPetugas() {
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Pilih Petugas ACC", true);
        dialog.setSize(520, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new java.awt.BorderLayout(8, 8));

        javax.swing.JPanel panelAtas = new javax.swing.JPanel(new java.awt.BorderLayout(6, 6));
        panelAtas.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10));
        javax.swing.JTextField txtCariDialog = new javax.swing.JTextField();
        panelAtas.add(new javax.swing.JLabel("Cari NIK / Nama Karyawan: "), java.awt.BorderLayout.WEST);
        panelAtas.add(txtCariDialog, java.awt.BorderLayout.CENTER);

        DefaultTableModel modelDialog = new DefaultTableModel(
                new Object[]{"NIK", "Nama"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        javax.swing.JTable tabelDialog = new javax.swing.JTable(modelDialog);
        tabelDialog.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabelDialog.setRowHeight(24);
        tabelDialog.getTableHeader().setReorderingAllowed(false);

        dialog.add(panelAtas, java.awt.BorderLayout.NORTH);
        dialog.add(new javax.swing.JScrollPane(tabelDialog), java.awt.BorderLayout.CENTER);

        javax.swing.JButton btnBatal = new javax.swing.JButton("Batal");
        javax.swing.JButton btnPilih = new javax.swing.JButton("Pilih Petugas");
        javax.swing.JPanel panelBawah = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 8));
        panelBawah.add(btnBatal);
        panelBawah.add(btnPilih);
        dialog.add(panelBawah, java.awt.BorderLayout.SOUTH);

        Runnable muatPetugas = () -> {
            modelDialog.setRowCount(0);
            String pola = "%" + txtCariDialog.getText().trim() + "%";
            String sql = "SELECT nik, nama FROM karyawan "
                       + "WHERE nik LIKE ? OR nama LIKE ? "
                       + "ORDER BY nik ASC";

            try (java.sql.Connection conn = bukaKoneksi();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pola);
                ps.setString(2, pola);

                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelDialog.addRow(new Object[]{
                            rs.getString("nik"),
                            rs.getString("nama")
                        });
                    }
                }

                if (modelDialog.getRowCount() > 0) {
                    tabelDialog.setRowSelectionInterval(0, 0);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Gagal memuat data karyawan: " + ex.getMessage());
            }
        };

        java.awt.event.ActionListener aksiPilih = e -> {
            int row = tabelDialog.getSelectedRow();
            if (row >= 0) {
                Object valNik = modelDialog.getValueAt(row, 0);
                Object valNama = modelDialog.getValueAt(row, 1);
                idPetugasTerpilih = valNik != null ? valNik.toString().trim() : "";
                String namaKaryawan = valNama != null ? valNama.toString().trim() : "";

                if (idPetugasTerpilih.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "NIK pada baris terpilih kosong.");
                    return;
                }

                btnACC.setText("ACC: " + idPetugasTerpilih + (namaKaryawan.isEmpty() ? "" : " - " + namaKaryawan));
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Pilih salah satu baris data terlebih dahulu.");
            }
        };

        txtCariDialog.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                muatPetugas.run();
            }
        });
        txtCariDialog.addActionListener(aksiPilih);

        btnBatal.addActionListener(e -> dialog.dispose());
        btnPilih.addActionListener(aksiPilih);

        tabelDialog.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && tabelDialog.getSelectedRow() >= 0) {
                    aksiPilih.actionPerformed(null);
                }
            }
        });

        muatPetugas.run();
        dialog.setVisible(true);
    }

    private void pilihBarisTabel() {
        int baris = jTable1.getSelectedRow();
        if (baris >= 0) {
            txtNoPinjam.setText(String.valueOf(tableModel.getValueAt(baris, 0)));
            noAnggotaTerpilih = String.valueOf(tableModel.getValueAt(baris, 1));
            btnCari.setText("ANGGOTA: " + noAnggotaTerpilih);

            Object tglObj = tableModel.getValueAt(baris, 2);
            if (tglObj instanceof LocalDate ld) {
                Kalender.setDate(Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            } else if (tglObj instanceof Date d) {
                Kalender.setDate(new Date(d.getTime()));
            }

            txtPokPinjam.setText(String.valueOf(tableModel.getValueAt(baris, 3)));
            txtBunga.setText(String.valueOf(tableModel.getValueAt(baris, 4)));
            txtLamaPinjam.setText(String.valueOf(tableModel.getValueAt(baris, 5)));
            txtAngPokok.setText(String.valueOf(tableModel.getValueAt(baris, 6)));
            txtAngBunga.setText(String.valueOf(tableModel.getValueAt(baris, 7)));

            Object accObj = tableModel.getColumnCount() > 8 ? tableModel.getValueAt(baris, 8) : "";
            idPetugasTerpilih = accObj != null ? String.valueOf(accObj).trim() : "";
            if ("null".equalsIgnoreCase(idPetugasTerpilih)) {
                idPetugasTerpilih = "";
            }
            btnACC.setText(idPetugasTerpilih.isEmpty() ? "CARI" : idPetugasTerpilih);
        }
    }
    
    private java.sql.Connection bukaKoneksi() throws java.sql.SQLException {
        String url = "jdbc:mysql://localhost:3307/koperasi?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
        String user = "root";
        String password = "";
        return java.sql.DriverManager.getConnection(url, user, password);
    }

    private void muatDataTabel(String keyword) {
        tableModel.setRowCount(0);
        String filter = keyword != null ? keyword.trim() : "";

        String sql = "SELECT nopinjaman, noanggota, tglpinjaman, pokokpinjaman, bungapinjaman, lamapinjaman, angsurpokok, angsurbunga, accpetugas "
                   + "FROM pinjaman "
                   + "WHERE nopinjaman LIKE ? OR noanggota LIKE ?";
        int jumlah = 0;

        try (java.sql.Connection conn = bukaKoneksi();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            String pola = "%" + filter + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getString("nopinjaman"),
                        rs.getString("noanggota"),
                        rs.getDate("tglpinjaman"),
                        rs.getBigDecimal("pokokpinjaman"),
                        rs.getBigDecimal("bungapinjaman"),
                        rs.getInt("lamapinjaman"),
                        rs.getBigDecimal("angsurpokok"),
                        rs.getBigDecimal("angsurbunga"),
                        rs.getString("accpetugas")
                    });
                    jumlah++;
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data tabel: " + ex.getMessage());
        }

        txtJumlah.setText(String.valueOf(jumlah));
    }

    private void bersihkanForm() {
        txtNoPinjam.setText("");
        noAnggotaTerpilih = "";
        idPetugasTerpilih = "";
        btnCari.setText("CARI");
        Kalender.setDate(null);
        txtPokPinjam.setText("");
        txtBunga.setText("2");
        txtLamaPinjam.setText("");
        txtAngPokok.setText("");
        txtAngBunga.setText("");
        btnACC.setText("CARI");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblDataInput = new javax.swing.JLabel();
        lblNoPinjam = new javax.swing.JLabel();
        lblNoAnggota = new javax.swing.JLabel();
        lblTglPinjam = new javax.swing.JLabel();
        lblPokPinjam = new javax.swing.JLabel();
        lblBunga = new javax.swing.JLabel();
        lblLamaPinjam = new javax.swing.JLabel();
        txtNoPinjam = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        Kalender = new com.toedter.calendar.JDateChooser();
        txtPokPinjam = new javax.swing.JTextField();
        txtBunga = new javax.swing.JTextField();
        txtLamaPinjam = new javax.swing.JTextField();
        lblACC = new javax.swing.JLabel();
        lblAngPokok = new javax.swing.JLabel();
        lblAngBunga = new javax.swing.JLabel();
        txtAngPokok = new javax.swing.JTextField();
        txtAngBunga = new javax.swing.JTextField();
        btnACC = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        lblJumlah = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 0, 0));

        jLabel1.setFont(new java.awt.Font("Vivaldi", 0, 40)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 204));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Form Transaksi Pinjaman Koperasi");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 204));

        lblDataInput.setFont(new java.awt.Font("Felix Titling", 1, 18)); // NOI18N
        lblDataInput.setForeground(new java.awt.Color(102, 0, 0));
        lblDataInput.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDataInput.setText("DATA INPUT");

        lblNoPinjam.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblNoPinjam.setForeground(new java.awt.Color(102, 0, 0));
        lblNoPinjam.setText("No.Peminjaman:");

        lblNoAnggota.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblNoAnggota.setForeground(new java.awt.Color(102, 0, 0));
        lblNoAnggota.setText("No. Anggota");

        lblTglPinjam.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblTglPinjam.setForeground(new java.awt.Color(102, 0, 0));
        lblTglPinjam.setText("Tanggal Peminjaman:");

        lblPokPinjam.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblPokPinjam.setForeground(new java.awt.Color(102, 0, 0));
        lblPokPinjam.setText("Pokok Peminjaman:");

        lblBunga.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblBunga.setForeground(new java.awt.Color(102, 0, 0));
        lblBunga.setText("Bunga Peminjaman (%):");

        lblLamaPinjam.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblLamaPinjam.setForeground(new java.awt.Color(102, 0, 0));
        lblLamaPinjam.setText("Lama Peminjaman (BULAN):");

        txtNoPinjam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNoPinjamActionPerformed(evt);
            }
        });

        btnCari.setFont(new java.awt.Font("Cascadia Code", 1, 12)); // NOI18N
        btnCari.setText("CARI");

        txtPokPinjam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPokPinjamActionPerformed(evt);
            }
        });

        txtBunga.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBungaActionPerformed(evt);
            }
        });

        txtLamaPinjam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtLamaPinjamActionPerformed(evt);
            }
        });

        lblACC.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblACC.setForeground(new java.awt.Color(102, 0, 0));
        lblACC.setText("ACC Petugas:");

        lblAngPokok.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblAngPokok.setForeground(new java.awt.Color(102, 0, 0));
        lblAngPokok.setText("Angsuran Pokok:");

        lblAngBunga.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblAngBunga.setForeground(new java.awt.Color(102, 0, 0));
        lblAngBunga.setText("Angsuran Bunga:");

        txtAngPokok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAngPokokActionPerformed(evt);
            }
        });

        txtAngBunga.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAngBungaActionPerformed(evt);
            }
        });

        btnACC.setFont(new java.awt.Font("Cascadia Code", 1, 12)); // NOI18N
        btnACC.setText("CARI");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDataInput, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(5, 5, 5)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblAngBunga)
                            .addComponent(lblTglPinjam)
                            .addComponent(lblBunga)
                            .addComponent(lblNoAnggota)
                            .addComponent(lblNoPinjam)
                            .addComponent(lblLamaPinjam)
                            .addComponent(lblPokPinjam)
                            .addComponent(lblACC)
                            .addComponent(lblAngPokok))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 66, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNoPinjam)
                            .addComponent(txtPokPinjam)
                            .addComponent(txtBunga)
                            .addComponent(txtLamaPinjam)
                            .addComponent(Kalender, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                            .addComponent(btnCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtAngPokok)
                            .addComponent(txtAngBunga)
                            .addComponent(btnACC, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDataInput, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNoPinjam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNoPinjam, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addComponent(lblNoAnggota))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCari)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblTglPinjam)
                    .addComponent(Kalender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPokPinjam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPokPinjam))
                .addGap(6, 6, 6)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBunga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBunga))
                .addGap(6, 6, 6)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtLamaPinjam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLamaPinjam))
                .addGap(6, 6, 6)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAngPokok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAngPokok))
                .addGap(6, 6, 6)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAngBunga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAngBunga))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblACC)
                    .addComponent(btnACC))
                .addGap(9, 9, 9))
        );

        btnSimpan.setBackground(new java.awt.Color(153, 0, 0));
        btnSimpan.setFont(new java.awt.Font("Cascadia Code", 0, 12)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 204));
        btnSimpan.setText("SIMPAN");

        btnTambah.setBackground(new java.awt.Color(255, 255, 204));
        btnTambah.setFont(new java.awt.Font("Cascadia Code", 0, 12)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(153, 0, 0));
        btnTambah.setText("TAMBAH");

        btnEdit.setBackground(new java.awt.Color(153, 0, 0));
        btnEdit.setFont(new java.awt.Font("Cascadia Code", 0, 12)); // NOI18N
        btnEdit.setForeground(new java.awt.Color(255, 255, 204));
        btnEdit.setText("EDIT");

        btnHapus.setBackground(new java.awt.Color(255, 255, 204));
        btnHapus.setFont(new java.awt.Font("Cascadia Code", 0, 12)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(153, 0, 0));
        btnHapus.setText("HAPUS");

        jTable1.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "No. Peminjam", "No. Anggota", "Tgl Peminjaman", "Pokok Peminjaman", "Bunga (%)", "Lama (BULAN)", "Angsuran Pokok", "Angsuran Bunga", "ACC Petugas"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        lblJumlah.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblJumlah.setForeground(new java.awt.Color(102, 0, 0));
        lblJumlah.setText("Jumlah");

        lblSearch.setFont(new java.awt.Font("Cascadia Code", 1, 14)); // NOI18N
        lblSearch.setForeground(new java.awt.Color(102, 0, 0));
        lblSearch.setText("Search");

        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(btnHapus)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnEdit)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnTambah)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnSimpan))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblJumlah)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblSearch)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 872, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(7, 7, 7)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus))
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJumlah)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSearch)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtPokPinjamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPokPinjamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPokPinjamActionPerformed

    private void txtBungaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBungaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBungaActionPerformed

    private void txtLamaPinjamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtLamaPinjamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtLamaPinjamActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtNoPinjamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNoPinjamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNoPinjamActionPerformed

    private void txtAngPokokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAngPokokActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAngPokokActionPerformed

    private void txtAngBungaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAngBungaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAngBungaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        ConfigurableApplicationContext context = new SpringApplicationBuilder(FormPeminjaman.class)
                .headless(false)
                .run(args);

        EventQueue.invokeLater(() -> {
            FormPeminjaman form = context.getBean(FormPeminjaman.class);
            form.setLocationRelativeTo(null);
            form.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser Kalender;
    private javax.swing.JButton btnACC;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblACC;
    private javax.swing.JLabel lblAngBunga;
    private javax.swing.JLabel lblAngPokok;
    private javax.swing.JLabel lblBunga;
    private javax.swing.JLabel lblDataInput;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblLamaPinjam;
    private javax.swing.JLabel lblNoAnggota;
    private javax.swing.JLabel lblNoPinjam;
    private javax.swing.JLabel lblPokPinjam;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblTglPinjam;
    private javax.swing.JTextField txtAngBunga;
    private javax.swing.JTextField txtAngPokok;
    private javax.swing.JTextField txtBunga;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextField txtLamaPinjam;
    private javax.swing.JTextField txtNoPinjam;
    private javax.swing.JTextField txtPokPinjam;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
