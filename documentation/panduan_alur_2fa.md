# Panduan Lengkap Alur 2FA — E-Hadith API

Berikut gambaran visual dan urutan lengkap proses **Two-Factor Authentication (2FA)** dari awal aktivasi, login dengan verifikasi 2FA, hingga menonaktifkan 2FA.

![Alur Lengkap 2FA — E-Hadith API](C:/Users/O2509052/.gemini/antigravity-cli/brain/7588d82c-d567-4a2e-a3c8-2336b87c4513/alur_2fa_ehadith_1798000861567.jpg)

---

## Ringkasan Perbedaan Token

| Jenis Token | Diperoleh dari | Masa Berlaku | Dipakai untuk |
| :--- | :--- | :--- | :--- |
| **`accessToken`** | `POST /api/v1/auth/login` (saat 2FA belum aktif) atau `POST /api/v1/auth/2fa/verify` | 15 menit | Semua endpoint terproteksi (`/api/v1/2fa/setup`, `/enable`, `/disable`, dll.) lewat header `Authorization: Bearer <accessToken>` |
| **`mfaToken`** | `POST /api/v1/auth/login` (saat 2FA sudah aktif, `mfaRequired: true`) | 5 menit | **Hanya** untuk `POST /api/v1/auth/2fa/verify` (dikirim di JSON body, bukan header Bearer) |
| **`refreshToken`** | Sama dengan `accessToken` | 14 hari | `POST /api/v1/auth/refresh` dan `POST /api/v1/auth/logout` |

> [!IMPORTANT]
> Endpoint `/api/v1/2fa/*` (`/setup`, `/enable`, `/disable`) **wajib menggunakan `accessToken`**, bukan `mfaToken`. Jika mengirim `mfaToken` di header `Authorization`, server akan mengabaikannya dan mengembalikan **401 Unauthorized**.

---

## 1. Aktivasi 2FA (Setup & Enable)

Dilakukan ketika akun **belum** mengaktifkan 2FA.

### Langkah 1.1 — Login untuk dapat `accessToken`
- **Method & URL:** `POST http://localhost:5000/api/v1/auth/login`
- **Header:** `Content-Type: application/json`
- **Body:**
  ```json
  {
    "email": "user@example.com",
    "password": "password123"
  }
  ```
- **Hasil:** Simpan `data.accessToken` dari response.

### Langkah 1.2 — Generate Secret 2FA (`setup`)
- **Method & URL:** `POST http://localhost:5000/api/v1/2fa/setup`
- **Header:** `Authorization: Bearer <accessToken>`
- **Body:** *(kosong)*
- **Hasil:** Response berisi:
  - `secret` (kode Base32 untuk input manual)
  - `otpauthUri` (URI untuk dibuat QR Code)

### Langkah 1.3 — Daftarkan ke Aplikasi Authenticator
- Buka **Google Authenticator / Authy / Microsoft Authenticator**.
- Scan QR dari `otpauthUri` atau masukkan `secret` secara manual.
- Aplikasi akan menampilkan **kode TOTP 6 digit** yang berubah tiap 30 detik.

### Langkah 1.4 — Aktifkan 2FA (`enable`)
- **Method & URL:** `POST http://localhost:5000/api/v1/2fa/enable`
- **Header:**
  - `Authorization: Bearer <accessToken>`
  - `Content-Type: application/json`
- **Body:**
  ```json
  {
    "code": "123456"
  }
  ```
- **Hasil:** 2FA resmi aktif dan server mengembalikan **8 `recoveryCodes`** (format `XXXXX-XXXXX`).
  > [!TIP]
  > Simpan `recoveryCodes` di tempat aman. Kode ini hanya ditampilkan satu kali dan bisa dipakai sebagai pengganti kode 6 digit jika kehilangan akses ke aplikasi Authenticator.

---

## 2. Login dengan 2FA (Verify)

Dilakukan setiap kali login setelah 2FA aktif.

### Langkah 2.1 — Login tahap 1 (Email & Password)
- **Method & URL:** `POST http://localhost:5000/api/v1/auth/login`
- **Header:** `Content-Type: application/json`
- **Body:**
  ```json
  {
    "email": "user@example.com",
    "password": "password123"
  }
  ```
- **Hasil:** Response mengembalikan `mfaRequired: true` dan `mfaToken` (berlaku **5 menit**).

### Langkah 2.2 — Login tahap 2 (Verifikasi 2FA)
- **Method & URL:** `POST http://localhost:5000/api/v1/auth/2fa/verify`
- **Header:** `Content-Type: application/json` *(tidak perlu header `Authorization`)*
- **Body:**
  ```json
  {
    "mfaToken": "<mfaToken dari Langkah 2.1>",
    "code": "123456"
  }
  ```
  *(Bisa juga menggunakan salah satu `recoveryCode`, misalnya `"ABCDE-12345"`.)*
- **Hasil:** Response mengembalikan **`accessToken`** dan **`refreshToken`** asli.

---

## 3. Menonaktifkan 2FA (Disable)

Dilakukan saat ingin mematikan 2FA pada akun.

### Langkah 3.1 — Pastikan sudah punya `accessToken`
- Jika baru login, selesaikan dulu **Tahap 2 (Verify)** sampai dapat `accessToken`. Jangan pakai `mfaToken`.

### Langkah 3.2 — Siapkan kode TOTP baru (atau Recovery Code)
- Jika baru saja memanggil `/api/v1/auth/2fa/verify`, **tunggu 30 detik** sampai kode 6 digit di Authenticator berubah, karena kode yang sama tidak bisa dipakai dua kali.

### Langkah 3.3 — Panggil endpoint `disable`
- **Method & URL:** `POST http://localhost:5000/api/v1/2fa/disable`
- **Header:**
  - `Authorization: Bearer <accessToken>`
  - `Content-Type: application/json`
- **Body:**
  ```json
  {
    "code": "654321"
  }
  ```
- **Hasil:** 2FA nonaktif, secret dan seluruh `recoveryCodes` dihapus dari database.

---

## Diagram Urutan (Sequence Diagram)

```mermaid
sequenceDiagram
    actor User as Client / Postman
    participant Auth as /api/v1/auth
    participant TFA as /api/v1/2fa
    participant App as Authenticator App

    Note over User,App: 1. Aktivasi 2FA (Setup & Enable)
    User->>Auth: POST /login (email, password)
    Auth-->>User: accessToken
    User->>TFA: POST /setup (Bearer accessToken)
    TFA-->>User: secret & otpauthUri
    User->>App: Input secret / Scan QR
    App-->>User: Kode 6 digit (TOTP)
    User->>TFA: POST /enable (Bearer accessToken + code)
    TFA-->>User: 2FA Aktif + 8 recoveryCodes

    Note over User,App: 2. Login dengan 2FA (Verify)
    User->>Auth: POST /login (email, password)
    Auth-->>User: mfaRequired: true, mfaToken (5 menit)
    User->>Auth: POST /2fa/verify (mfaToken + code)
    Auth-->>User: accessToken & refreshToken

    Note over User,App: 3. Nonaktifkan 2FA (Disable)
    User->>TFA: POST /disable (Bearer accessToken + kode baru)
    TFA-->>User: 2FA Nonaktif
```

---

## Kesalahan Umum yang Sering Terjadi

> [!WARNING]
> - **401 Unauthorized di `/api/v1/2fa/*`**: Token yang dipakai masih `mfaToken` atau `accessToken` sudah expired (> 15 menit).
> - **400 `"Kode tidak valid"`**: Kode 6 digit salah, sudah kedaluwarsa, atau baru saja dipakai di request sebelumnya (tunggu 30 detik untuk kode baru).
> - **429 `"Terlalu banyak percobaan"`**: Salah memasukkan kode 5 kali berturut-turut -> akun terkunci sementara selama 5 menit.
> - **Duplikat header di Postman**: Mengisi tab **Authorization -> Bearer Token** sekaligus menambah header manual `Authorization`. Gunakan salah satu saja.
