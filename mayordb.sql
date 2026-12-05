-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 19 Des 2025 pada 13.16
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `mayordb`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `permintaan`
--

CREATE TABLE `permintaan` (
  `id` int(20) NOT NULL,
  `produk` varchar(255) NOT NULL,
  `kategori` enum('pertanian','perikanan','peternakan','perkebunan','pertambangan') NOT NULL,
  `jumlah` int(20) NOT NULL,
  `harga` int(20) NOT NULL,
  `tanggal` timestamp NOT NULL DEFAULT current_timestamp(),
  `batas_akhir` timestamp NOT NULL DEFAULT current_timestamp(),
  `id_user` int(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `permintaan`
--

INSERT INTO `permintaan` (`id`, `produk`, `kategori`, `jumlah`, `harga`, `tanggal`, `batas_akhir`, `id_user`) VALUES
(1, 'padi', 'pertanian', 200, 5000, '2025-12-13 12:28:51', '2025-12-20 12:28:12', 1),
(5, 'jagung', 'pertanian', 100, 8000, '2025-12-13 13:51:46', '2025-12-20 13:47:24', 1),
(6, 'ikan', 'perikanan', 100, 10000, '2025-12-14 12:02:41', '2025-12-21 12:01:59', 3),
(8, 'ikana', 'perikanan', 100, 10000, '2025-12-15 03:03:59', '2025-12-22 03:02:37', 4),
(9, 'ikan', 'perikanan', 100, 10000, '2025-12-15 03:10:54', '2025-12-22 03:02:37', 4);

-- --------------------------------------------------------

--
-- Struktur dari tabel `produk`
--

CREATE TABLE `produk` (
  `barang` varchar(100) NOT NULL,
  `kategori` enum('pertanian','perikanan','peternakan','perkebunan','pertambangan') NOT NULL,
  `jumlah` int(11) NOT NULL,
  `tanggal` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `user`
--

CREATE TABLE `user` (
  `id` int(11) NOT NULL,
  `name` varchar(100) DEFAULT NULL,
  `nomorKK` int(30) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL,
  `pekerjaan` enum('petani','nelayan','peternak','penambang','pedagang','pengepul') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `user`
--

INSERT INTO `user` (`id`, `name`, `nomorKK`, `email`, `password`, `pekerjaan`) VALUES
(1, 'iksan', 112233, 'wokwi', '123', 'petani'),
(3, 'dadang', 123123, 'wissz', '123', 'petani'),
(4, 'tester1', 123456, 'tester1@gmail.com', '123', 'petani');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `permintaan`
--
ALTER TABLE `permintaan`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `nomorKK` (`nomorKK`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `permintaan`
--
ALTER TABLE `permintaan`
  MODIFY `id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT untuk tabel `user`
--
ALTER TABLE `user`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
