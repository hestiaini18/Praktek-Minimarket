
package minimarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.UUID;

public class Minimarket {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("=== TRANSAKSI PENJUALAN ===");

        System.out.print("Kode Member (kosong jika non-member): ");
        String kodeMember = input.nextLine();

        if (kodeMember.isEmpty()) {
            System.out.println("Untuk latihan ini, gunakan transaksi member.");
            input.close();
            return;
        }

        System.out.print("Pilih Paket Bundling? (Y/T): ");
        String pilihan = input.nextLine();

        if (!pilihan.equalsIgnoreCase("Y")) {
            System.out.println("Transaksi reguler belum dibuat.");
            input.close();
            return;
        }

        System.out.println("Pilih Paket:");
        System.out.println("1. Hemat Sehat (Aqua + Roti)");
        System.out.print("Pilihan Paket: ");
        int paket = input.nextInt();
        input.nextLine();

        if (paket != 1) {
            System.out.println("Paket tidak tersedia!");
            input.close();
            return;
        }

        System.out.print("Metode Bayar: ");
        String metodeBayar = input.nextLine();

        Connection koneksi = KoneksiDB.getConnection();

        if (koneksi == null) {
            input.close();
            return;
        }

        try {
            koneksi.setAutoCommit(false);

            String sqlBarang =
                "SELECT id_barang, nama_barang, harga, stok "
                + "FROM barang WHERE nama_barang = ?";

            String idAqua = "";
            String idRoti = "";
            double hargaAqua = 0;
            double hargaRoti = 0;
            int stokAqua = 0;
            int stokRoti = 0;

            try (PreparedStatement ps =
                    koneksi.prepareStatement(sqlBarang)) {

                ps.setString(1, "Aqua 600ml");
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    idAqua = rs.getString("id_barang");
                    hargaAqua = rs.getDouble("harga");
                    stokAqua = rs.getInt("stok");
                } else {
                    throw new SQLException("Aqua tidak ditemukan!");
                }

                rs.close();

                ps.setString(1, "Roti");
                rs = ps.executeQuery();

                if (rs.next()) {
                    idRoti = rs.getString("id_barang");
                    hargaRoti = rs.getDouble("harga");
                    stokRoti = rs.getInt("stok");
                } else {
                    throw new SQLException("Roti tidak ditemukan!");
                }

                rs.close();
            }

            if (stokAqua < 1 || stokRoti < 1) {
                throw new SQLException("Stok barang tidak mencukupi!");
            }

            double total = hargaAqua + hargaRoti;
            double diskon = total * 0.10;
            double totalBayar = total - diskon;

            String kodeTransaksi = "TRX"
                + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 7)
                    .toUpperCase();

            String sqlTransaksi =
                "INSERT INTO transaksi "
                + "(kode_transaksi, total, diskon, total_bayar, "
                + "metode_pembayaran, status_member) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

            int idTransaksi;

            try (PreparedStatement ps = koneksi.prepareStatement(
                    sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, kodeTransaksi);
                ps.setDouble(2, total);
                ps.setDouble(3, diskon);
                ps.setDouble(4, totalBayar);
                ps.setString(5, metodeBayar);
                ps.setString(6, "Member");

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idTransaksi = rs.getInt(1);
                }
            }

            String sqlDetail =
                "INSERT INTO detail_transaksi "
                + "(id_transaksi, id_barang, jumlah, harga, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps =
                    koneksi.prepareStatement(sqlDetail)) {

                ps.setInt(1, idTransaksi);
                ps.setString(2, idAqua);
                ps.setInt(3, 1);
                ps.setDouble(4, hargaAqua);
                ps.setDouble(5, hargaAqua);
                ps.executeUpdate();

                ps.setInt(1, idTransaksi);
                ps.setString(2, idRoti);
                ps.setInt(3, 1);
                ps.setDouble(4, hargaRoti);
                ps.setDouble(5, hargaRoti);
                ps.executeUpdate();
            }

            String sqlStok =
                "UPDATE barang SET stok = stok - 1 "
                + "WHERE id_barang = ? AND stok >= 1";

            try (PreparedStatement ps =
                    koneksi.prepareStatement(sqlStok)) {

                ps.setString(1, idAqua);
                ps.executeUpdate();

                ps.setString(1, idRoti);
                ps.executeUpdate();
            }

            koneksi.commit();

            System.out.println("\n=== STRUK TRANSAKSI ===");
            System.out.println("No. Transaksi : " + kodeTransaksi);
            System.out.println("Kode Member   : " + kodeMember);
            System.out.println("Paket         : Hemat Sehat");
            System.out.println("Aqua 600ml x1 : Rp" + hargaAqua);
            System.out.println("Roti x1       : Rp" + hargaRoti);
            System.out.println("-----------------------------");
            System.out.println("Total         : Rp" + total);
            System.out.println("Diskon        : Rp" + diskon);
            System.out.println("Bayar         : Rp" + totalBayar);
            System.out.println("Metode Bayar  : " + metodeBayar);
            System.out.println("-----------------------------");
            System.out.println("Terima kasih!");

        } catch (SQLException e) {

            try {
                koneksi.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            System.out.println("Transaksi gagal: " + e.getMessage());

        } finally {

            try {
                koneksi.setAutoCommit(true);
                koneksi.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }

            input.close();
        }
    }
}

