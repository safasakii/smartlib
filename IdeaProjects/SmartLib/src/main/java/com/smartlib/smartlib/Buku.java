package com.smartlib.smartlib;

public class Buku {
    private int buku_id;
    private String judul;
    private String penulis;
    private String kategori;
    private int tahun;
    private int stok;

    // Constructor (untuk mengisi data saat objek dibuat)
    public Buku(int buku_id, String judul, String penulis, String kategori, int tahun, int stok) {
        this.buku_id = buku_id;
        this.judul = judul;
        this.penulis = penulis;
        this.kategori = kategori;
        this.tahun = tahun;
        this.stok = stok;
    }

    // Getter (diperlukan agar TableView bisa membaca data ini)
    public int getBuku_id() { return buku_id; }
    public String getJudul() { return judul; }
    public String getPenulis() { return penulis; }
    public String getKategori() { return kategori; }
    public int getTahun() { return tahun; }
    public int getStok() { return stok; }
}