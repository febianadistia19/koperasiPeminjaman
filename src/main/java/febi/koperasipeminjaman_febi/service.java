/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package febi.koperasipeminjaman_febi;

/**
 *
 * @author febian adistia
 */
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class service {

    private final PeminjamanRepository repository;

    public service() {
        this.repository = new PeminjamanRepository();
    }

    public BigDecimal[] hitungAngsuran(BigDecimal pokok, BigDecimal persenBunga, int lamaBulan) {
        if (pokok == null || persenBunga == null) {
            throw new IllegalArgumentException("Pokok dan bunga wajib diisi.");
        }
        if (lamaBulan <= 0) {
            throw new IllegalArgumentException("Lama pinjaman harus lebih dari 0 bulan.");
        }

        BigDecimal lama = BigDecimal.valueOf(lamaBulan);
        BigDecimal seratus = BigDecimal.valueOf(100);

        BigDecimal angsurPokok = pokok.divide(lama, 0, RoundingMode.HALF_UP);
        BigDecimal angsurBunga = pokok.multiply(persenBunga).divide(seratus, 0, RoundingMode.HALF_UP);

        return new BigDecimal[]{angsurPokok, angsurBunga};
    }

    public List<String[]> cariAnggota(String keyword) throws SQLException {
        return repository.cariAnggota(keyword);
    }

    public List<Object[]> ambilDaftarPinjaman(String keyword) throws SQLException {
        return repository.cariPinjaman(keyword);
    }

    public boolean simpanPinjaman(Peminjaman p) throws SQLException {
        BigDecimal[] hasil = hitungAngsuran(p.getPokokpinjaman(), p.getBungapinjaman(), p.getLamapinjaman());
        p.setAngsurpokok(hasil[0]);
        p.setAngsurbunga(hasil[1]);
        return repository.insert(p) > 0;
    }

    public boolean editPinjaman(Peminjaman p) throws SQLException {
        BigDecimal[] hasil = hitungAngsuran(p.getPokokpinjaman(), p.getBungapinjaman(), p.getLamapinjaman());
        p.setAngsurpokok(hasil[0]);
        p.setAngsurbunga(hasil[1]);
        return repository.update(p) > 0;
    }

    public boolean hapusPinjaman(String noPinjam) throws SQLException {
        return repository.deleteByNoPinjaman(noPinjam) > 0;
    }
}
