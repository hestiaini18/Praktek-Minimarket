
package minimarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Barang {

    private String idBarang;
    private String namaBarang;
    private double harga;
    private int stok;

    // Constructor
    public Barang(String idBarang, String namaBarang,
                  double harga, int stok) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    // Getter dan Setter
    public String getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    // Mengurangi stok
    public void kurangiStok(int jumlah) {
        if (jumlah > 0 && stok >= jumlah) {
            stok -= jumlah;
        } else {
            throw new IllegalArgumentException(
                "Stok tidak mencukupi!"
            );
        }
    }

    // Menambah stok
    public void tambahStok(int jumlah) {
        if (jumlah > 0) {
            stok += jumlah;
        } else {
            throw new IllegalArgumentException(
                "Jumlah harus lebih dari 0!"
            );
        }
    }

    // Menyimpan barang ke database
    public void simpanBarang() {
        String sql = "INSERT INTO barang "
                + "(id_barang, nama_barang, harga, stok) "
                + "VALUES (?, ?, ?, ?)";

        try {
            Connection koneksi = KoneksiDB.getConnection();

            if (koneksi == null) {
                System.out.println("Koneksi database gagal!");
                return;
            }

            PreparedStatement ps = koneksi.prepareStatement(sql);

            ps.setString(1, idBarang);
            ps.setString(2, namaBarang);
            ps.setDouble(3, harga);
            ps.setInt(4, stok);

            ps.executeUpdate();

            System.out.println("Data barang berhasil disimpan!");

            ps.close();
            koneksi.close();

        } catch (SQLException e) {
            System.out.println(
                "Gagal menyimpan barang: " + e.getMessage()
            );
        }
    }
}
