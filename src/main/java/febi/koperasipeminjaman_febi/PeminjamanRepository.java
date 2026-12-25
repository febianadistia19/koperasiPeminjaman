/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package febi.koperasipeminjaman_febi;

/**
 *
 * @author febian adistia
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class PeminjamanRepository {

    private Connection bukaKoneksi() throws SQLException {
        String url = "jdbc:mysql://localhost:3307/koperasi?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
        String user = "root";
        String password = "";
        return DriverManager.getConnection(url, user, password);
    }

    public List<String[]> cariAnggota(String keyword) throws SQLException {
        List<String[]> hasil = new ArrayList<>();
        String key = keyword != null ? keyword.trim().toLowerCase() : "";
        String sql = "SELECT noanggota, nama FROM anggota";

        try (Connection conn = bukaKoneksi();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String no = rs.getString("noanggota");
                String nama = rs.getString("nama");
                boolean cocok = key.isEmpty()
                        || (no != null && no.toLowerCase().contains(key))
                        || (nama != null && nama.toLowerCase().contains(key));
                if (cocok) {
                    hasil.add(new String[]{no, nama});
                }
            }
        }
        return hasil;
    }

    public List<Object[]> cariPinjaman(String keyword) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String filter = keyword != null ? keyword.trim() : "";
        String sql = "SELECT nopinjaman, noanggota, tglpinjaman, pokokpinjaman, bungapinjaman, lamapinjaman, angsurpokok, angsurbunga, accpetugas "
                   + "FROM pinjaman "
                   + "WHERE nopinjaman LIKE ? OR noanggota LIKE ?";

        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pola = "%" + filter + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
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
                }
            }
        }
        return list;
    }

    public int insert(Peminjaman p) throws SQLException {
        String sql = "INSERT INTO pinjaman (nopinjaman, noanggota, tglpinjaman, pokokpinjaman, bungapinjaman, lamapinjaman, angsurpokok, angsurbunga, accpetugas) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNopinjaman());
            ps.setString(2, p.getNoanggota());
            ps.setDate(3, p.getTglpinjaman() != null ? Date.valueOf(p.getTglpinjaman()) : null);
            ps.setBigDecimal(4, p.getPokokpinjaman());
            ps.setBigDecimal(5, p.getBungapinjaman());
            ps.setInt(6, p.getLamapinjaman());
            ps.setBigDecimal(7, p.getAngsurpokok());
            ps.setBigDecimal(8, p.getAngsurbunga());
            ps.setString(9, p.getAccpetugas());
            return ps.executeUpdate();
        }
    }

    public int update(Peminjaman p) throws SQLException {
        String sql = "UPDATE pinjaman SET noanggota = ?, tglpinjaman = ?, pokokpinjaman = ?, "
                   + "bungapinjaman = ?, lamapinjaman = ?, angsurpokok = ?, angsurbunga = ?, accpetugas = ? "
                   + "WHERE nopinjaman = ?";

        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNoanggota());
            ps.setDate(2, p.getTglpinjaman() != null ? Date.valueOf(p.getTglpinjaman()) : null);
            ps.setBigDecimal(3, p.getPokokpinjaman());
            ps.setBigDecimal(4, p.getBungapinjaman());
            ps.setInt(5, p.getLamapinjaman());
            ps.setBigDecimal(6, p.getAngsurpokok());
            ps.setBigDecimal(7, p.getAngsurbunga());
            ps.setString(8, p.getAccpetugas());
            ps.setString(9, p.getNopinjaman());
            return ps.executeUpdate();
        }
    }

    public int deleteByNoPinjaman(String noPinjam) throws SQLException {
        String sql = "DELETE FROM pinjaman WHERE nopinjaman = ?";
        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noPinjam);
            return ps.executeUpdate();
        }
    }
}
