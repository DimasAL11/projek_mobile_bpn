package com.example.tif_dimas.katalog

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tif_dimas.data.DataBibit
import com.example.tif_dimas.data.ProdukBibit
import com.example.tif_dimas.databinding.ActivityDetailBibitBinding
import com.example.tif_dimas.ui.AnimasiUi

class DetailBibitActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBibitBinding
    private lateinit var produk: ProdukBibit
    private var jumlah = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBibitBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Toolbar beserta tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Bibit"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Animasi tampilan: latar bergerak, gambar melayang, panel muncul dari bawah
        AnimasiUi.mulaiGradien(binding.headerDetail)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 12f, durasi = 3200L)
        AnimasiUi.mengambang(binding.dekor2, jarakDp = 8f, durasi = 2600L, jeda = 300L)
        AnimasiUi.mengambang(binding.frameGambar, jarakDp = 8f, durasi = 2400L)
        AnimasiUi.muncul(binding.panelInfo, binding.panelPesan)

        // Ambil produk dari id yang dikirim KatalogActivity
        val dataProduk = DataBibit.cariProduk(intent.getIntExtra(EXTRA_ID, -1))
        if (dataProduk == null) {
            Toast.makeText(this, "Data bibit tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        produk = dataProduk
        jumlah = savedInstanceState?.getInt(KEY_JUMLAH) ?: 1

        // Tampilkan data produk
        binding.tvNama.text = produk.nama
        binding.tvHarga.text = DataBibit.formatRupiah(produk.harga)
        binding.tvVarietas.text = produk.varietas
        binding.tvStok.text = "Stok ${DataBibit.formatAngka(produk.stok)}"
        binding.tvUmur.text = "Umur ${produk.umurBulan} bulan"
        binding.tvDeskripsi.text = produk.deskripsi
        tampilkanJumlah()

        // Jumlah minimal 1, maksimal sesuai stok
        binding.btnKurang.setOnClickListener {
            if (jumlah > 1) {
                jumlah--
                tampilkanJumlah()
            }
        }
        binding.btnTambah.setOnClickListener {
            if (jumlah < produk.stok) {
                jumlah++
                tampilkanJumlah()
            } else {
                Toast.makeText(this, "Jumlah melebihi stok", Toast.LENGTH_SHORT).show()
            }
        }

        // Form pesanan belum dibuat -> tampilkan Toast dulu
        binding.btnPesan.setOnClickListener {
            Toast.makeText(
                this,
                "Fitur pemesanan segera hadir ($jumlah bibit ${produk.nama})",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /** Perbarui angka jumlah dan total harga */
    private fun tampilkanJumlah() {
        binding.tvJumlah.text = jumlah.toString()
        binding.tvTotal.text = DataBibit.formatRupiah(produk.harga * jumlah)
    }

    // Simpan jumlah agar tidak kembali ke 1 saat layar diputar
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_JUMLAH, jumlah)
    }

    companion object {
        const val EXTRA_ID = "produk_id"
        private const val KEY_JUMLAH = "jumlah"
    }
}
