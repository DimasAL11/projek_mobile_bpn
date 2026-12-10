package com.example.tif_dimas.katalog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tif_dimas.data.DataBibit
import com.example.tif_dimas.data.ProdukBibit
import com.example.tif_dimas.databinding.ItemKatalogBinding

/** Adapter RecyclerView Katalog: menampilkan produk bibit beserta harga */
class KatalogAdapter(
    private var produkList: List<ProdukBibit>,
    private val onItemClick: (ProdukBibit) -> Unit
) : RecyclerView.Adapter<KatalogAdapter.KatalogViewHolder>() {

    inner class KatalogViewHolder(val binding: ItemKatalogBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KatalogViewHolder {
        val binding = ItemKatalogBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KatalogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KatalogViewHolder, position: Int) {
        val item = produkList[position]
        with(holder.binding) {
            tvNama.text = item.nama
            tvVarietas.text = item.varietas
            tvHarga.text = DataBibit.formatRupiah(item.harga)
            tvStok.text = "Stok ${DataBibit.formatAngka(item.stok)}"

            // Klik kartu atau tombol "+" -> buka Detail Bibit
            root.setOnClickListener { onItemClick(item) }
            btnTambah.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = produkList.size

    /** Ganti isi list saat pencarian / filter berubah */
    fun updateData(listBaru: List<ProdukBibit>) {
        produkList = listBaru
        notifyDataSetChanged()
    }
}
