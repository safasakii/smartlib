package com.smartlib.smartlib;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    // Alamat database smartlib kita di XAMPP
    private static final String URL = "jdbc:mysql://localhost:3306/smartlib";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Biasanya kosong jika pakai XAMPP bawaan

    // Fungsi untuk memanggil koneksi
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Gagal terhubung ke database: " + e.getMessage());
            return null;
        }
    }
}