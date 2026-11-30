-- Akun demo publik: admin/admin123 dan kasir/kasir123.
-- Password disimpan sebagai PBKDF2-HMAC-SHA256 hash, bukan teks biasa.
-- Jalankan ulang seed untuk mengatur ulang password akun demo.

INSERT INTO users (id_user, username, password, nama_lengkap, role) VALUES
    (1, 'admin', 'pbkdf2-sha256$600000$WFdh85m1uCfYlBNG7aicdg==$FmBwvpUkhg8OQE40rhGQkZLWBcN1K99pXpLtxD04J10=', 'Ayu Pratama', 'ADMIN'),
    (2, 'kasir', 'pbkdf2-sha256$600000$JCBNuoDZTX/nVj7b+kNhwA==$OLA4lADY3/9OPVrr6G/b+Vz1Ik+yQXk39z8ksc+ka1E=', 'Bima Saputra', 'KASIR')
ON CONFLICT (id_user) DO UPDATE SET password = EXCLUDED.password;

INSERT INTO pelanggan (id_pelanggan, nama, no_hp, alamat) VALUES
    (1, 'Andi Wijaya', '081234560101', 'Jl. Melati No. 12, Bandung'),
    (2, 'Siti Rahma', '081234560102', 'Jl. Mawar No. 8, Bandung'),
    (3, 'Dewi Anggraini', '081234560103', 'Jl. Cempaka No. 21, Bandung'),
    (4, 'Rizky Firmansyah', '081234560104', 'Jl. Kenanga No. 5, Cimahi'),
    (5, 'Nadia Putri', '081234560105', 'Jl. Sukajadi No. 17, Bandung'),
    (6, 'Fajar Hidayat', '081234560106', 'Jl. Gegerkalong No. 30, Bandung'),
    (7, 'Lina Marlina', '081234560107', 'Jl. Pasteur No. 4, Bandung'),
    (8, 'Dimas Prakoso', '081234560108', 'Jl. Setiabudi No. 45, Bandung'),
    (9, 'Rani Oktaviani', '081234560109', 'Jl. Dago No. 19, Bandung'),
    (10, 'Agus Salim', '081234560110', 'Jl. Kopo No. 10, Bandung')
ON CONFLICT (id_pelanggan) DO NOTHING;

INSERT INTO layanan (id_layanan, nama_layanan, jenis_layanan, tarif_per_kg, estimasi_jam) VALUES
    (1, 'Cuci Kering Reguler', 'REGULER', 7000, 48),
    (2, 'Cuci Setrika Reguler', 'REGULER', 9000, 48),
    (3, 'Cuci Selimut Reguler', 'REGULER', 11000, 72),
    (4, 'Cuci Sprei Reguler', 'REGULER', 10000, 48),
    (5, 'Cuci Bedcover Reguler', 'REGULER', 15000, 72),
    (6, 'Cuci Kering Express', 'EXPRESS', 12000, 12),
    (7, 'Cuci Setrika Express', 'EXPRESS', 15000, 12),
    (8, 'Cuci Selimut Express', 'EXPRESS', 18000, 24),
    (9, 'Cuci Sprei Express', 'EXPRESS', 16000, 12),
    (10, 'Cuci Bedcover Express', 'EXPRESS', 22000, 24)
ON CONFLICT (id_layanan) DO NOTHING;

INSERT INTO karyawan (id_karyawan, nama, no_hp, posisi) VALUES
    (1, 'Rudi Hartono', '082100000101', 'Operator Cuci'),
    (2, 'Maya Lestari', '082100000102', 'Setrika'),
    (3, 'Tono Saputra', '082100000103', 'Operator Cuci'),
    (4, 'Fitri Handayani', '082100000104', 'Kasir'),
    (5, 'Yusuf Maulana', '082100000105', 'Penyortir'),
    (6, 'Nina Kurnia', '082100000106', 'Setrika'),
    (7, 'Agung Permana', '082100000107', 'Operator Cuci'),
    (8, 'Salsa Amelia', '082100000108', 'Penyortir'),
    (9, 'Dedi Kurniawan', '082100000109', 'Kurir'),
    (10, 'Intan Puspita', '082100000110', 'Kasir')
ON CONFLICT (id_karyawan) DO NOTHING;

INSERT INTO pesanan
    (id_pesanan, kode_nota, id_user, id_pelanggan, id_karyawan, tanggal_masuk, estimasi_selesai, status, total_biaya)
VALUES
    (1, 'LP-20261120-0001', 2, 1, 1, CURRENT_DATE - INTERVAL '5 days', CURRENT_DATE - INTERVAL '3 days', 'DITERIMA', 28000),
    (2, 'LP-20261121-0002', 2, 2, 2, CURRENT_DATE - INTERVAL '4 days', CURRENT_DATE - INTERVAL '2 days', 'DICUCI', 27000),
    (3, 'LP-20261122-0003', 2, 3, 3, CURRENT_DATE - INTERVAL '3 days', CURRENT_DATE - INTERVAL '2 days', 'SELESAI', 30000),
    (4, 'LP-20261123-0004', 2, 4, 4, CURRENT_DATE - INTERVAL '2 days', CURRENT_DATE - INTERVAL '1 day', 'DIAMBIL', 60000),
    (5, 'LP-20261124-0005', 2, 5, 5, CURRENT_DATE - INTERVAL '1 day', CURRENT_DATE + INTERVAL '1 day', 'SELESAI', 21000),
    (6, 'LP-20261125-0006', 2, 6, 6, CURRENT_DATE, CURRENT_DATE + INTERVAL '2 days', 'DITERIMA', 45000)
ON CONFLICT (id_pesanan) DO NOTHING;

INSERT INTO detail_pesanan (id_detail, id_pesanan, id_layanan, berat_kg, subtotal) VALUES
    (1, 1, 1, 4.00, 28000),
    (2, 2, 2, 3.00, 27000),
    (3, 3, 7, 2.00, 30000),
    (4, 4, 6, 5.00, 60000),
    (5, 5, 1, 3.00, 21000),
    (6, 6, 7, 3.00, 45000)
ON CONFLICT (id_detail) DO NOTHING;

INSERT INTO pembayaran (id_pembayaran, id_pesanan, tanggal_bayar, jumlah_bayar, metode_bayar) VALUES
    (1, 2, CURRENT_DATE - INTERVAL '3 days', 10000, 'TUNAI'),
    (2, 3, CURRENT_DATE - INTERVAL '2 days', 30000, 'QRIS'),
    (3, 4, CURRENT_DATE - INTERVAL '1 day', 60000, 'TRANSFER'),
    (4, 5, CURRENT_DATE, 5000, 'TUNAI'),
    (5, 6, CURRENT_DATE, 15000, 'QRIS')
ON CONFLICT (id_pembayaran) DO NOTHING;

-- Sinkronkan identity sequence setelah memakai ID eksplisit agar insert berikutnya aman.
SELECT setval(pg_get_serial_sequence('users', 'id_user'), COALESCE(MAX(id_user), 1), MAX(id_user) IS NOT NULL) FROM users;
SELECT setval(pg_get_serial_sequence('pelanggan', 'id_pelanggan'), COALESCE(MAX(id_pelanggan), 1), MAX(id_pelanggan) IS NOT NULL) FROM pelanggan;
SELECT setval(pg_get_serial_sequence('layanan', 'id_layanan'), COALESCE(MAX(id_layanan), 1), MAX(id_layanan) IS NOT NULL) FROM layanan;
SELECT setval(pg_get_serial_sequence('karyawan', 'id_karyawan'), COALESCE(MAX(id_karyawan), 1), MAX(id_karyawan) IS NOT NULL) FROM karyawan;
SELECT setval(pg_get_serial_sequence('pesanan', 'id_pesanan'), COALESCE(MAX(id_pesanan), 1), MAX(id_pesanan) IS NOT NULL) FROM pesanan;
SELECT setval(pg_get_serial_sequence('detail_pesanan', 'id_detail'), COALESCE(MAX(id_detail), 1), MAX(id_detail) IS NOT NULL) FROM detail_pesanan;
SELECT setval(pg_get_serial_sequence('pembayaran', 'id_pembayaran'), COALESCE(MAX(id_pembayaran), 1), MAX(id_pembayaran) IS NOT NULL) FROM pembayaran;

