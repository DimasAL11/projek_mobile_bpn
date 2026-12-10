package com.example.tif_dimas.data

import com.example.tif_dimas.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Satu jenis bibit (item ListView di menu Jenis Bibit) */
data class JenisBibit(
    val nama: String,
    val label: String,       // teks badge, contoh: "Unggul"
    val warnaLabel: Int,     // warna badge (resource color)
    val deskripsi: List<String>
)

/** Satu produk bibit yang dijual (item Katalog dan halaman Detail Bibit) */
data class ProdukBibit(
    val id: Int,
    val nama: String,
    val varietas: String,   // dipakai untuk filter chip: DxP, Tenera, Dura
    val harga: Int,         // harga per bibit (Rupiah)
    val stok: Int,
    val umurBulan: Int,
    val deskripsi: String
)

/**
 * Data statis Jenis Bibit & Katalog, plus fungsi format angka/tanggal.
 */
object DataBibit {

    // Data stok & afkir sudah pindah ke Supabase (lihat supabase/schema.sql)

    val daftarJenis = listOf(
        JenisBibit(
            "Tenera (DxP)", "Unggul", R.color.status_ok,
            listOf(
                "Hasil persilangan Dura x Pisifera.",
                "Cangkang tipis, rendemen minyak tinggi.",
                "Dipakai untuk bibit komersial."
            )
        ),
        JenisBibit(
            "Dura", "Induk Betina", R.color.status_info,
            listOf(
                "Cangkang tebal, daging buah tipis.",
                "Dipakai sebagai induk betina persilangan."
            )
        ),
        JenisBibit(
            "Pisifera", "Induk Jantan", R.color.status_warning,
            listOf(
                "Buah tanpa cangkang, umumnya steril betina.",
                "Dipakai sebagai sumber serbuk sari."
            )
        )
    )

    val daftarProduk = listOf(
        ProdukBibit(
            1, "DxP Sriwijaya", "DxP", 15000, 250, 8,
            "Bibit hasil persilangan Dura x Pisifera dengan produktivitas tinggi. " +
                "Cocok untuk lahan mineral dan tahan terhadap kekeringan ringan."
        ),
        ProdukBibit(
            2, "DxP PPKS", "DxP", 13500, 200, 6,
            "Benih bersertifikat dari Pusat Penelitian Kelapa Sawit. " +
                "Pertumbuhan seragam dan rendemen minyak tinggi."
        ),
        ProdukBibit(
            3, "Tenera Unggul", "Tenera", 12500, 300, 8,
            "Bibit Tenera dengan cangkang tipis dan daging buah tebal. " +
                "Pilihan utama untuk perkebunan komersial."
        ),
        ProdukBibit(
            4, "Tenera Siap Tanam", "Tenera", 25000, 120, 12,
            "Bibit Tenera umur 12 bulan yang sudah lolos seleksi dan siap dipindah ke lahan."
        ),
        ProdukBibit(
            5, "Dura Lokal", "Dura", 10000, 150, 6,
            "Bibit Dura bercangkang tebal. Umumnya dipakai sebagai induk betina persilangan."
        ),
        ProdukBibit(
            6, "Dura Pre-Nursery", "Dura", 7500, 180, 3,
            "Bibit Dura fase pre-nursery dalam polybag kecil, harga lebih terjangkau."
        )
    )

    /** Cari produk berdasarkan id (dipakai halaman Detail Bibit) */
    fun cariProduk(id: Int): ProdukBibit? = daftarProduk.find { it.id == id }

    /** Format angka gaya Indonesia: 2800 -> "2.800" */
    fun formatAngka(angka: Int): String =
        String.format(Locale.forLanguageTag("id-ID"), "%,d", angka)

    /** Pilihan isian form (dipakai dropdown form Stok & Afkir) */
    val pilihanJenis = listOf("Tenera (DxP)", "Dura", "Pisifera")
    val pilihanFase = listOf("Pre-Nursery", "Main-Nursery", "Siap Tanam")

    /** Format tanggal dari Supabase: "2026-10-14" -> "14 Okt 2026" */
    fun formatTanggal(iso: String): String = try {
        LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID")))
    } catch (e: Exception) {
        iso
    }

    /** Format harga: 15000 -> "Rp15.000" */
    fun formatRupiah(harga: Int): String = "Rp" + formatAngka(harga)
}