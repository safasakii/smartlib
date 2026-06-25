package com.smartlib.smartlib;

import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.HBox;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.geometry.Pos;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Objects;

public class HelloController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML private TableView<Buku> tabelBuku;
    @FXML private TableColumn<Buku, Integer> colNo;
    @FXML private TableColumn<Buku, String> colJudul;
    @FXML private TableColumn<Buku, String> colPenulis;
    @FXML private TableColumn<Buku, String> colKategori;
    @FXML private TableColumn<Buku, Integer> colTahun;
    @FXML private TableColumn<Buku, Integer> colStok;

    // PERUBAHAN: Tipe diubah dari Void menjadi Buku
    @FXML private TableColumn<Buku, Buku> colCover;
    @FXML private TableColumn<Buku, Buku> colAksi;

    @FXML
    public void initialize() {
        if (tabelBuku != null) {
            tampilDataBuku();
        }
    }

    private void tampilDataBuku() {
        colNo.setCellValueFactory(new PropertyValueFactory<>("buku_id"));
        colJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colPenulis.setCellValueFactory(new PropertyValueFactory<>("penulis"));
        colKategori.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        colTahun.setCellValueFactory(new PropertyValueFactory<>("tahun"));
        colStok.setCellValueFactory(new PropertyValueFactory<>("stok"));

        // PERUBAHAN: Wajib diisi agar tabel tahu kolom ini memegang wujud asli Buku
        colCover.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));
        colAksi.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue()));

        // ==========================================
        // SIHIR KOLOM COVER (ANTI DAUR ULANG)
        // ==========================================
        colCover.setCellFactory(param -> new TableCell<Buku, Buku>() {
            @Override
            protected void updateItem(Buku buku, boolean empty) {
                super.updateItem(buku, empty);

                // Kalau barisnya kosong, bersihkan!
                if (empty || buku == null) {
                    setGraphic(null);
                    return;
                }

                String namaFileFoto = buku.getBuku_id() + ".png";
                java.io.InputStream stream = getClass().getResourceAsStream("/com/smartlib/smartlib/" + "1.png");

                if (stream != null) {
                    ImageView imageView = new ImageView(new Image(stream));
                    imageView.setFitWidth(45);
                    imageView.setFitHeight(65);
                    setAlignment(Pos.CENTER);
                    setGraphic(imageView);
                } else {
                    Label noCover = new Label("No Cover");
                    noCover.setStyle("-fx-text-fill: gray; -fx-font-size: 11px; -fx-font-weight: bold;");
                    setAlignment(Pos.CENTER);
                    setGraphic(noCover);
                }
            }
        });

        // ==========================================
        // SIHIR KOLOM AKSI (TOMBOL PROFESIONAL)
        // ==========================================
        colAksi.setCellFactory(param -> new TableCell<Buku, Buku>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");
            private final HBox pane = new HBox(10, btnEdit, btnHapus);

            {
                btnEdit.setStyle("-fx-background-color: #5a3dff; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 12; -fx-font-weight: bold;");
                btnHapus.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 10; -fx-font-weight: bold;");
                pane.setAlignment(Pos.CENTER);

                btnEdit.setOnAction(event -> {
                    Buku buku = getItem(); // Langsung ambil wujud bukunya!
                    if (buku != null) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Edit Buku");
                        alert.setHeaderText(null);
                        alert.setContentText("Membuka form edit untuk buku:\n" + buku.getJudul());
                        alert.showAndWait();
                    }
                });

                btnHapus.setOnAction(event -> {
                    Buku buku = getItem();
                    if (buku != null) {
                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                        alert.setTitle("Hapus Buku");
                        alert.setHeaderText(null);
                        alert.setContentText("Yakin ingin menghapus buku:\n" + buku.getJudul() + "?");
                        alert.showAndWait();
                    }
                });
            }

            @Override
            protected void updateItem(Buku buku, boolean empty) {
                super.updateItem(buku, empty);
                if (empty || buku == null) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });

        // Load Data dari Database
        ObservableList<Buku> daftarBuku = FXCollections.observableArrayList();
        String query = "SELECT * FROM buku";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarBuku.add(new Buku(
                        rs.getInt("buku_id"),
                        rs.getString("judul"),
                        rs.getString("penulis"),
                        rs.getString("kategori"),
                        rs.getInt("tahun_terbit"),
                        rs.getInt("stok")
                ));
            }
            tabelBuku.setItems(daftarBuku);

        } catch (Exception e) {
            System.out.println("Gagal memuat data buku: " + e.getMessage());
        }
    }

    // --- FUNGSI LOGIN ---
    public void handleLogin(ActionEvent event) {
        String email = usernameField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email dan Password tidak boleh kosong!");
            return;
        }

        String query = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                errorLabel.setText("");
                changePage(event, "dashboard-view.fxml", "SmartLib - Dashboard");
            } else {
                errorLabel.setText("Email atau Password salah!");
            }
        } catch (Exception e) {
            errorLabel.setText("Error koneksi ke database!");
        }
    }

    // --- NAVIGASI HALAMAN ---
    private void changePage(ActionEvent event, String fxmlFileName, String pageTitle) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlFileName)));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene currentScene = stage.getScene();
        currentScene.setRoot(root);
        stage.setTitle(pageTitle);
    }

    public void goToDashboard(ActionEvent event) throws IOException { changePage(event, "dashboard-view.fxml", "SmartLib - Dashboard"); }
    public void goToDataBuku(ActionEvent event) throws IOException { changePage(event, "data-buku-view.fxml", "SmartLib - Data Buku"); }
    public void goToDataAnggota(ActionEvent event) throws IOException { changePage(event, "data-anggota-view.fxml", "SmartLib - Data Anggota"); }
    public void goToPeminjaman(ActionEvent event) throws IOException { changePage(event, "peminjaman-view.fxml", "SmartLib - Peminjaman"); }
    public void goToPengembalian(ActionEvent event) throws IOException { changePage(event, "pengembalian-view.fxml", "SmartLib - Pengembalian"); }
    public void goToDenda(ActionEvent event) throws IOException { changePage(event, "denda-view.fxml", "SmartLib - Data Denda"); }
    public void goToPembayaranDenda(ActionEvent event) throws IOException { changePage(event, "pembayaran-denda-view.fxml", "SmartLib - Pembayaran Denda"); }
    public void goToLogin(ActionEvent event) throws IOException { changePage(event, "hello-view.fxml", "SmartLib - Login"); }
    public void goToSignUp(ActionEvent event) throws IOException { changePage(event, "signup-view.fxml", "SmartLib - Sign Up"); }
}