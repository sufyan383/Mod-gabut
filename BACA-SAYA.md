# Gabut Mod (Fabric, Minecraft Java 1.21.11)

## Build jadi .jar
1. Install JDK 25.
2. Extract zip ini, buka terminal di folder `gabut`.
3. Windows: `gradlew.bat build` | Linux/Mac: `bash gradlew build`
4. Ambil `build/libs/gabut-1.4.0.jar` (bukan yang `-sources`).

## Pasang
Install Fabric Loader 1.21.11, taruh `gabut-1.4.0.jar` dan Fabric API di folder `mods`.

## Cara main
- Guling: tahan klik kanan = peluk (heal, lemot, 15 detik ketiduran); jongkok + klik kanan = lempar; pukul = mental.
  Resep: bulu, wool, bulu (diagonal).
- Tongkat TNT: klik kanan = tembak TNT lurus, meledak + kupu-kupu.
  Resep: TNT, stick, stick (vertikal).

Kalau build error, kirim teks errornya.

## Versi 1.2
- Pedang Kupu-Kupu, Jam Weker, Kaos Kaki Bau, dan bangunan Kamar Mimpi (`/locate structure gabut:kamar_mimpi`).
- Tongkat TNT sekarang cuma dari chest (langka).

## Versi 1.3
- Jam Weker menghentikan waktu 2 detik (versi + jadi 3 detik).
- Toko Mimpi: tukar senjata + diamond jadi versi upgrade. Cari pakai `/toko`.
- Blok Mimpi (ada di Kamar Mimpi): hancurkan untuk masuk dunia mimpi. Buka pintu rumah dari dalam untuk pulang. Darurat: `/bangun`.

## Versi 1.4
- Rumah mimpi baru, pintu menutup, waktu keluar 90 detik, kalau habis terjebak sehari (20 menit).
