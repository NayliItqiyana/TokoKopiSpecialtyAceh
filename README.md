# Toko Kopi Specialty Aceh

Sistem perbelanjaan online berbasis **Java Swing (GUI)** untuk Projek UAS PBO.
Menjual kopi Gayo, Ulee Kareng, dan alat seduh dari Aceh.

## Anggota Kelompok

| No | Nama                     | NPM                |
|----|-----------------         |--------------------|
| 1  | Rahadatul Qudsi          |250810701100026     |
| 2  | Nayli Itqiyana           |250810701100025     |
| 3  | Farisha Tara Ushna D     |250810701100105     |
| 4  | Najla Putri Syahnuza     |250810701100115     |


## Cara menjalankan di VS Code

1. Install **JDK 17 atau lebih baru** (`java -version` untuk cek).
2. Install extension **Extension Pack for Java** di VS Code.
3. Ekstrak zip, lalu **File > Open Folder** dan pilih folder `toko-kopi-aceh`
   (harus folder ini, supaya folder `data` terbaca).
4. Buka `src/tokokopi/Main.java`, klik **Run** di atas `main`, atau tekan **F5**.

Atau lewat terminal dari folder project:

```
javac -d bin src/tokokopi/*.java
java -cp bin tokokopi.Main
```

## Akun untuk login

| Peran     | Username | Password   |
|-----------|----------|------------|
| Admin     | rahada   | rahada123  |
| Pelanggan | nayli    | nayli123   |
| Pelanggan | najla    | najla123   |
| Pelanggan | tara     | tara123    |

## Alur demo

1. Login sebagai **nayli / customers**, buka tab Katalog, pilih barang, atur jumlah, klik *Tambah ke Keranjang*.
2. Tab Keranjang: pilih metode pembayaran (QRIS / Transfer Bank / COD), klik *Checkout*.
3. Logout, login sebagai **rahada** (admin), tab *Transaksi Masuk*, pilih transaksi, klik *Terima*.
4. Logout, login lagi sebagai **nayli / customers**, tab *Riwayat Belanja* berisi invoice.
5. Admin juga bisa tambah, edit, dan hapus barang di tab *Kelola Barang*.

## Data

| File                  | Isi                                                        |
|-----------------------|------------------------------------------------------------|
| `data/barang.txt`     | Daftar barang. Berubah otomatis saat admin edit atau stok berkurang |
| `data/akun.txt`       | Akun admin dan pelanggan                                    |
| `data/transaksi.txt`  | Dibuat otomatis saat ada checkout                           |

Format `barang.txt`: `id|nama|kategori|harga|stok|atribut1|atribut2`
(kategori: `BIJI`, `BUBUK`, `ALAT`).

## Struktur class (sesuai class diagram)

| Class diagram              | Implementasi |
|----------------------------|--------------|
| `Main`                     | `Main` (login, pilih driver) + `LoginFrame` |
| `<<abstract>> Driver`      | `Driver` -> `AdminDriver`, `CustomerDriver` |
| `Akun`                     | `Akun` (abstract) -> `Admin`, `Customer` |
| `Barang`, `ListBarang`     | `Barang` (abstract) -> `KopiBiji`, `KopiBubuk`, `AlatSeduh`; `ListBarang` |
| `Keranjang`                | `Keranjang` + `ItemKeranjang` |
| `Transaksi`, `Invoice`     | `Transaksi`, `Invoice` |
| `<<abstract>> Pembayaran`  | `Pembayaran` -> `QRIS`, `Bank`, `COD` |
| (tambahan)                 | `Database`, `Cetakable` (interface), `Format`, 4 class exception |
| (tampilan)                 | `Tema` (warna kopi Gayo, motif latar, tombol, tabel, tab). Hanya mengurus tampilan |

## Pemetaan ke kriteria penilaian

- **Abstraction**: `Akun`, `Barang`, `Pembayaran`, `Driver` (abstract class) dan interface `Cetakable`.
- **Inheritance**: `Admin`/`Customer`, tiga jenis barang, tiga metode pembayaran, dua driver.
- **Polymorphism**: `hitungBiaya()`, `getInstruksi()`, `getDetail()`, `getRole()`, `cetak()`.
- **Encapsulation**: atribut `private`, akses lewat getter dan setter yang memvalidasi.
- **Collection**: `ArrayList`, `List`, `Map` (`LinkedHashMap` akun) di `ListBarang`, `Keranjang`, `Database`.
- **Exception**: `TokoException`, `LoginGagalException`, `StokTidakCukupException`,
  `BarangTidakDitemukanException`, ditambah penanganan `IOException`.
- **Javadoc**: semua class dan method publik. Buat HTML dengan
  `javadoc -d docs -encoding UTF-8 src/tokokopi/*.java`.

