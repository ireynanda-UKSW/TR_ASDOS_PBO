-- Schema Database db_marketplace sesuai ERD
CREATE DATABASE IF NOT EXISTS db_marketplace;
USE db_marketplace;

-- Tabel admin
CREATE TABLE IF NOT EXISTS admin (
    id_admin INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_admin),
    UNIQUE KEY uk_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabel pelanggan
CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_pelanggan),
    UNIQUE KEY uk_pelanggan_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabel barang
CREATE TABLE IF NOT EXISTS barang (
    id_barang INT NOT NULL AUTO_INCREMENT,
    nama_barang VARCHAR(100) NOT NULL,
    harga INT NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    deskripsi TEXT,
    PRIMARY KEY (id_barang),
    INDEX idx_barang_nama (nama_barang)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabel keranjang
CREATE TABLE IF NOT EXISTS keranjang (
    id_keranjang INT NOT NULL AUTO_INCREMENT,
    id_pelanggan INT NOT NULL,
    id_barang INT NOT NULL,
    jumlah INT NOT NULL,
    PRIMARY KEY (id_keranjang),
    INDEX idx_keranjang_pelanggan (id_pelanggan),
    INDEX idx_keranjang_barang (id_barang),
    CONSTRAINT fk_keranjang_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_keranjang_barang
        FOREIGN KEY (id_barang) REFERENCES barang (id_barang)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabel detail_pembelian
CREATE TABLE IF NOT EXISTS detail_pembelian (
    id_detail INT NOT NULL AUTO_INCREMENT,
    id_pelanggan INT NOT NULL,
    id_barang INT NOT NULL,
    jumlah INT NOT NULL,
    total_harga INT NOT NULL,
    PRIMARY KEY (id_detail),
    INDEX idx_detail_pelanggan (id_pelanggan),
    INDEX idx_detail_barang (id_barang),
    CONSTRAINT fk_detail_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detail_barang
        FOREIGN KEY (id_barang) REFERENCES barang (id_barang)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
