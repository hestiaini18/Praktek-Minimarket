/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author pmngl
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {
    public static Connection getConnection() {
        Connection koneksi = null;

        try {
            String url = "jdbc:mysql://localhost:3306/db_minimarket";
            String user = "root";
            String password = "";

            koneksi = DriverManager.getConnection(
                url, user, password
            );

            System.out.println("Koneksi database berhasil!");

        } catch (SQLException e) {
            System.out.println("Koneksi database gagal!");
            System.out.println(e.getMessage());
        }

        return koneksi;
    }
}

