# LaundryPro — Sistem Manajemen Laundry

Aplikasi desktop **Java Swing** berbasis **PostgreSQL (JDBC murni)** untuk pengelolaan operasional laundry, mulai dari pencatatan pelanggan, layanan reguler/express, transaksi pesanan, pemantauan status berurutan, pembayaran, hingga laporan pendapatan dan ekspor `.csv`/`.txt`.

---

## Fitur Utama (F01–F12)

- **F01** Login/logout & pembatasan hak akses role (`ADMIN` akses penuh; `KASIR` akses Dashboard, Transaksi, Pembayaran, dan Riwayat; laporan pendapatan dan ekspor hanya untuk `ADMIN`).
- **F02** Dashboard ringkasan real-time langsung dari database (total pelanggan, pesanan aktif, pesanan selesai, total pendapatan).
- **F03** CRUD + pencarian data Pelanggan.
- **F04** CRUD + pencarian data Layanan (`REGULER` & `EXPRESS`, khusus `ADMIN`).
- **F05** CRUD + pencarian data Karyawan (khusus `ADMIN`).
- **F06** Pembuatan pesanan baru dengan generator kode nota otomatis.
- **F07** Detail layanan & berat cucian dengan perhitungan subtotal dan estimasi selesai otomatis.
- **F08** Perubahan status pesanan berurutan (`DITERIMA -> DICUCI -> SELESAI -> DIAMBIL`).
- **F09** Pencatatan pembayaran dengan validasi nominal & pelunasan.
- **F10** Riwayat transaksi dengan filter rentang tanggal, status, dan jenis layanan.
- **F11** Laporan pendapatan terfilter dalam format Rupiah.
- **F12** Ekspor laporan ke format `.csv` dan `.txt` melalui interface `Exportable`.

---

## Tim Pengembang (Kelompok 6) & Task Board

- **Task Board:** [LaundryPro — Task Board](https://github.com/users/Williamfs0409/projects/2) (GitHub Projects, publik, dan ditautkan ke repositori ini). Status: **To Do**, **In Progress**, **Review**, **Done**.

| No | Anggota | Role |
| :---: | :--- | :--- |
| 1 | William Fransisco Sihotang | Project Manager + Backend Developer |
| 2 | Yabesh Day Siahaan | Database Engineer + System Analyst |
| 3 | Ray Nathan | Frontend Developer |
| 4 | Chyntia Rachel Anandita Hutabarat | Backend Developer + Frontend Developer |
| 5 | Naufal Dzaki | Frontend Developer |
| 6 | Jona Vebrian Gultom | Frontend Developer + UI/UX Designer |

---

## Struktur Repository

```text
PBOL_Kelompok6_LaundryPro/
├── src/com/laundrypro/
│   ├── Main.java
│   ├── config/          # DatabaseConnection (koneksi JDBC via db.properties)
│   ├── model/           # User, Pelanggan, Karyawan, LayananLaundry (abstract),
│   │                    # LayananReguler, LayananExpress, Pesanan, DetailPesanan, Pembayaran
│   ├── exception/       # BeratTidakValidException, TransisiStatusException, PembayaranTidakValidException
│   ├── dao/             # UserDao, PelangganDao, LayananDao, KaryawanDao, PesananDao, DetailPesananDao, PembayaranDao
│   ├── service/         # AuthService, PelangganService, LayananService, KaryawanService,
│   │                    # PesananService, PembayaranService, LaporanService
│   ├── util/            # AppConstants, FormatUtil, UIStyle, PasswordUtil, PasswordSetup, Exportable, CsvExporter, TxtExporter
│   └── view/            # LoginFrame, MainFrame, DashboardPanel, PelangganPanel, LayananPanel,
│                        # KaryawanPanel, TransaksiPanel, RiwayatPanel (KASIR), LaporanPanel (ADMIN)
├── database/
│   ├── schema.sql       # DDL 7 tabel, 6 foreign key, dan CHECK constraint
│   └── seed.sql         # Data awal user, pelanggan, layanan, karyawan, pesanan, pembayaran
├── lib/                 # Driver PostgreSQL JDBC
│   └── postgresql-42.7.15.jar
├── db.properties.example
├── .gitignore
└── README.md
```

---

## Cara Setup Database (PostgreSQL)

LaundryPro memakai **PostgreSQL**, bukan MySQL/MariaDB. Jika menggunakan Laragon, pastikan paket PostgreSQL sudah terpasang. Bila belum ada, pasang melalui **Menu → Tools → Quick add → PostgreSQL**, lalu jalankan servicenya dari Laragon. Laragon menyediakan PostgreSQL sebagai paket Quick add. [Dokumentasi Laragon](https://laragon.org/docs/quick-add)

1. Pastikan PostgreSQL berjalan dan catat port, nama pengguna, serta password PostgreSQL lokal. Konfigurasi contoh memakai `localhost:5432`; gunakan port aktual jika Laragon menampilkan nilai berbeda.
2. Buat database baru bernama `laundrypro` di PostgreSQL (misalnya melalui pgAdmin atau `psql`):
   ```sql
   CREATE DATABASE laundrypro;
   ```
3. Buka database `laundrypro`, lalu jalankan DDL dan data awal secara berurutan:
   - `database/schema.sql`
   - `database/seed.sql`
4. Salin `db.properties.example` menjadi `db.properties` di root folder proyek, lalu isi kredensial PostgreSQL lokal:
   ```properties
   db.url=jdbc:postgresql://localhost:5432/laundrypro
   db.user=postgres
   db.password=password_postgresql_lokal_anda
   ```

Jika port PostgreSQL Laragon bukan `5432`, sesuaikan bagian `:5432` pada `db.url`. Jangan isi password MySQL/MariaDB Laragon di sini; aplikasi menghubungkan diri ke server PostgreSQL.

---

## Cara Menjalankan Aplikasi

1. Pasang JDK 17 atau lebih baru. Pastikan PostgreSQL aktif, database `laundrypro` sudah berisi `schema.sql` dan `seed.sql`, serta `db.properties` sudah dibuat dari template.
2. Driver PostgreSQL JDBC sudah disertakan di folder `lib/`. Jika file JAR terhapus, unduh ulang dari [situs resmi pgJDBC](https://jdbc.postgresql.org/download/) dan letakkan di folder itu.
3. Buka PowerShell di folder utama repo lalu jalankan:
   ```powershell
   .\run-demo.ps1
   ```
   Script akan memeriksa konfigurasi lokal dan JAR driver, mengompilasi source ke `out/`, lalu membuka aplikasi.

---

## Akun Demo

Seed menyediakan akun berikut untuk demonstrasi. Kredensial ini memang dipublikasikan bersama repo publik dan hanya untuk penggunaan demo:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Kasir | `kasir` | `kasir123` |

Password disimpan sebagai PBKDF2-HMAC-SHA256 hash. Menjalankan ulang `database/seed.sql` mengatur ulang password kedua akun ke kredensial demo di atas. Untuk mengganti password secara lokal, dari PowerShell di folder proyek jalankan:

```powershell
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/*" -d out $sources
java -cp "out;lib/*" com.laundrypro.util.PasswordSetup admin
```

Ganti `admin` dengan username yang ingin diubah. Password dimasukkan tersembunyi di terminal.

---

## 6 Skenario Uji QA

| ID | Skenario Uji | Langkah Uji | Hasil yang Diharapkan |
| :---: | :--- | :--- | :--- |
| **QA-01** | **Pembatasan Hak Akses Role (`KASIR` vs `ADMIN`)** | Login menggunakan akun `kasir`, lalu periksa menu sidebar. | Menu **Data Pelanggan**, **Master Layanan**, **Data Karyawan**, dan **Laporan Pendapatan/Ekspor** disembunyikan untuk `KASIR`; `KASIR` hanya melihat Dashboard, Transaksi, Pembayaran, dan Riwayat. |
| **QA-02** | **Kasus Gagal: Berat Cucian Tidak Valid (`BeratTidakValidException`)** | Di tab **Buat Pesanan Baru**, atur `JSpinner` berat ke `0` atau nilai negatif, lalu klik **Tambah Item**. | Sistem menolak input, melempar `BeratTidakValidException`, dan menampilkan pesan error lewat `JOptionPane`. |
| **QA-03** | **Pembuatan Pesanan & Perhitungan Otomatis** | Pilih pelanggan, karyawan, layanan Reguler/Express, isi berat `> 0`, klik **Tambah Item**, lalu klik **Simpan Pesanan**. | Estimasi selesai dan total biaya terformat Rupiah (`Rp...`) tampil otomatis, pesanan tersimpan ke DB dengan status awal `DITERIMA` dan kode nota unik. |
| **QA-04** | **Kasus Gagal: Transisi Status Belum Lunas (`TransisiStatusException`)** | Di tab **Daftar Pesanan Aktif**, klik kanan pesanan berstatus `SELESAI` yang sisa tagihannya belum `Rp0`, lalu pilih **Naikkan Status** ke `DIAMBIL`. | Sistem menolak transisi ke `DIAMBIL` karena pesanan belum lunas dan menampilkan pesan `TransisiStatusException` lewat `JOptionPane`. |
| **QA-05** | **Kasus Gagal: Pembayaran Negatif / Melebihi Tagihan (`PembayaranTidakValidException`)** | Klik kanan baris pesanan -> **Catat Pembayaran**, masukkan nominal negatif atau nominal lebih besar dari sisa tagihan, lalu konfirmasi. | Sistem menolak pembayaran, melempar `PembayaranTidakValidException`, dan menampilkan pesan error via `JOptionPane`. |
| **QA-06** | **Filter Riwayat & Ekspor CSV/TXT** | Login sebagai `ADMIN`, buka **Laporan Pendapatan**, filter rentang tanggal/status/jenis layanan, lalu ekspor CSV/TXT. Login sebagai `KASIR` untuk mencoba filter **Riwayat Pesanan** yang read-only. | Tabel menampilkan data terfilter, Total Pendapatan terupdate dalam Rupiah, dan file `.csv`/`.txt` berhasil dibuat di lokasi pilihan `JFileChooser`. |
