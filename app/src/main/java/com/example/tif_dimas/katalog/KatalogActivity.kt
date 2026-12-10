package com.example.tif_dimas.katalog

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import com.example.tif_dimas.R
import com.example.tif_dimas.data.DataBibit
import com.example.tif_dimas.databinding.ActivityKatalogBinding
import com.example.tif_dimas.ui.AnimasiUi

class KatalogActivity : AppCompatActivity() {
    private lateinit var binding: ActivityKatalogBinding
    private lateinit var adapter: KatalogAdapter

    // Kondisi filter saat ini
    private var kataKunci = ""
    private var varietasDipilih: String? = null // null = Semua

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Toolbar beserta tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Katalog Bibit"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Animasi tampilan: header bergerak, hiasan melayang, kolom cari muncul
        AnimasiUi.mulaiGradien(binding.headerKatalog)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 10f, durasi = 3000L)
        AnimasiUi.muncul(binding.kartuCari, binding.scrollFilter)

        // RecyclerView: grid 2 kolom, klik item -> Detail Bibit
        adapter = KatalogAdapter(DataBibit.daftarProduk) { produk ->
            val intent = Intent(this, DetailBibitActivity::class.java)
            intent.putExtra(DetailBibitActivity.EXTRA_ID, produk.id)
            startActivity(intent)
        }
        binding.rvKatalog.layoutManager = GridLayoutManager(this, 2)
        binding.rvKatalog.adapter = adapter

        // Pencarian: list langsung tersaring setiap teks berubah
        binding.etCari.doAfterTextChanged { teks ->
            kataKunci = teks?.toString()?.trim().orEmpty()
            terapkanFilter()
        }

        // Filter chip varietas
        binding.chipGroupVarietas.setOnCheckedStateChangeListener { _, checkedIds ->
            varietasDipilih = when (checkedIds.firstOrNull()) {
                R.id.chipDxp -> "DxP"
                R.id.chipTenera -> "Tenera"
                R.id.chipDura -> "Dura"
                else -> null
            }
            terapkanFilter()
        }
    }

    /** Saring daftar produk berdasarkan kata kunci dan varietas */
    private fun terapkanFilter() {
        val hasil = DataBibit.daftarProduk.filter { produk ->
            val cocokNama = produk.nama.contains(kataKunci, ignoreCase = true)
            val cocokVarietas = varietasDipilih == null || produk.varietas == varietasDipilih
            cocokNama && cocokVarietas
        }
        adapter.updateData(hasil)
        binding.rvKatalog.scheduleLayoutAnimation() // item hasil filter muncul dengan animasi
        binding.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }
}
