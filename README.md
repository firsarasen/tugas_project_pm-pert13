# Tugas Pertemuan 12 — Aplikasi Manajemen Penjualan & Pre-Order (`tugas_pert_13`)

Aplikasi Android berbasis **Kotlin** dan **Jetpack Compose** untuk mengelola data **produk**, **pelanggan**, dan **pesanan / pre-order** (produk rajut) yang terhubung ke database cloud **Supabase (PostgreSQL)** melalui backend REST API **Cloudflare Workers**.

## Arsitektur Sistem

    Android App (tugas_pert_13)
           │  (HTTP REST API via HttpURLConnection & org.json)
           ▼
    Cloudflare Workers (tugas-pert-12-api)
           │  (SUPABASE_URL & SUPABASE_SERVICE_KEY disimpan sebagai Secret)
           ▼
    Supabase (PostgreSQL)

Kredensial database (`SUPABASE_URL` dan `SUPABASE_SERVICE_KEY`) disimpan di sisi server Cloudflare Workers sebagai *Secret*, sehingga tidak ditanam di dalam kode aplikasi Android.

## Fitur Utama

- **Produk (`ProductScreen.kt`)**: Menampilkan daftar produk (ready stock & pre-order), menambah produk baru, dan menghapus produk.
- **Pelanggan (`CostumerScreen.kt`)**: Menampilkan daftar pelanggan, menambah pelanggan baru, dan menghapus pelanggan.
- **Pesanan / PO (`OrderScreen.kt`)**: Membuat pesanan berdasarkan pelanggan & produk, menghitung total otomatis, mengurangi stok produk non-PO, menandai status **Selesai**, dan menghapus pesanan.
- **Integrasi REST API (`data/RemoteApi.kt`)**: Menggunakan `HttpURLConnection` dan `org.json` bawaan Android SDK dengan Kotlin Coroutines (`Dispatchers.IO`).

## Bukti Penggunaan Supabase & Cloudflare Workers

### 1. Live Backend API (Cloudflare Workers)
- **Base URL:** `https://tugas-pert-12-api.radenmochammadrf.workers.dev`
- **Cek endpoint langsung di browser:**
  - `GET` Produk: https://tugas-pert-12-api.radenmochammadrf.workers.dev/products
  - `GET` Pelanggan: https://tugas-pert-12-api.radenmochammadrf.workers.dev/customers
  - `GET` Pesanan: https://tugas-pert-12-api.radenmochammadrf.workers.dev/orders

| Method | Endpoint | Keterangan |
| :--- | :--- | :--- |
| `GET` | `/products` | Mengambil seluruh daftar produk |
| `POST` | `/products` | Menambahkan produk baru |
| `DELETE` | `/products/:id` | Menghapus produk berdasarkan `id` |
| `GET` | `/customers` | Mengambil seluruh daftar pelanggan |
| `POST` | `/customers` | Menambahkan pelanggan baru |
| `DELETE` | `/customers/:id` | Menghapus pelanggan berdasarkan `id` |
| `GET` | `/orders` | Mengambil daftar pesanan (join `customers`, `order_items`, `products`) |
| `POST` | `/orders` | Membuat pesanan baru & otomatis mengurangi stok (non-PO) |
| `PATCH` | `/orders/:id` | Memperbarui status pesanan menjadi `Selesai` |
| `DELETE` | `/orders/:id` | Menghapus pesanan berdasarkan `id` |

### 2. Skema Database (Supabase PostgreSQL)
- `customers` (`id`, `name`, `phone`, `address`)
- `products` (`id`, `name`, `category`, `price`, `stock`, `is_preorder`)
- `orders` (`id`, `customer_id`, `order_date`, `status`, `total_amount`)
- `order_items` (`id`, `order_id`, `product_id`, `quantity`, `subtotal`)

Izin akses diberikan kepada role `service_role` melalui `GRANT ALL PRIVILEGES`.

### 3. Screenshot Bukti
*(Tempel / drag-and-drop gambar screenshot langsung di bawah masing-masing poin saat mengedit di GitHub)*

1. **Dashboard Cloudflare Workers (Deploy & Secrets):**

2. **Respon JSON Endpoint `/products` atau `/customers`:**

3. **Table Editor Supabase (`customers`, `products`, `orders`, `order_items`):**

4. **Tampilan Aplikasi Android (`tugas_pert_13`):**

## Verifikasi Cepat via Terminal

    curl https://tugas-pert-12-api.radenmochammadrf.workers.dev/products
    curl https://tugas-pert-12-api.radenmochammadrf.workers.dev/customers
    curl https://tugas-pert-12-api.radenmochammadrf.workers.dev/orders

## Struktur File Utama (Android)

    app/src/main/java/com/example/tugas_pert_13/
    ├── data/
    │   ├── DatabaseHelper.kt
    │   └── RemoteApi.kt
    ├── model/
    │   └── Models.kt
    ├── ui/
    │   ├── navigation/
    │   │   └── Screen.kt
    │   └── screens/
    │       ├── CostumerScreen.kt
    │       ├── OrderScreen.kt
    │       └── ProductScreen.kt
    └── MainActivity.kt

## Teknologi

- **Mobile:** Kotlin, Jetpack Compose, Material 3, Android Studio
- **Networking:** `HttpURLConnection`, `org.json`, Kotlin Coroutines
- **Backend API:** Cloudflare Workers (`cf` / Wrangler)
- **Database:** Supabase (PostgreSQL)

## Author
- **Raden Mochammad Rasendryanarendra Firzhatullah** (`@firsarasen`)
- **241080200066 / 5B1**
