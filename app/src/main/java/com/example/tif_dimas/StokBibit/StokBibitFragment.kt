package com.example.tif_dimas.stokbibit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tif_dimas.data.DataBibit
import com.example.tif_dimas.data.api.SupabaseClient
import com.example.tif_dimas.data.model.StokBibitModel
import com.example.tif_dimas.databinding.FragmentStokBibitBinding
import com.example.tif_dimas.ui.AnimasiUi
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Pertemuan 12: CRUD tabel stok_bibit lewat REST API Supabase */
class StokBibitFragment : Fragment() {
    private var _binding: FragmentStokBibitBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: StokBibitAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStokBibitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fragment harus memakai (requireActivity() as AppCompatActivity) untuk Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Stok Bibit"
        }

        // Animasi tampilan: header bergerak dan hiasan melayang
        AnimasiUi.mulaiGradien(binding.headerStok)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 10f, durasi = 3000L)

        // RecyclerView: inisialisasi Adapter dan LayoutManager
        adapter = StokBibitAdapter(
            onEdit = { stok -> bukaForm(stok) },
            onHapus = { stok -> konfirmasiHapus(stok) }
        )
        binding.rvStok.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStok.adapter = adapter

        // CREATE
        binding.fabTambah.setOnClickListener { bukaForm(null) }

        // READ
        loadStok()
    }

    /** READ: GET /stok_bibit */
    private fun loadStok() {
        binding.progressStok.visibility = View.VISIBLE
        binding.tvKosong.visibility = View.GONE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = SupabaseClient.api.getStokBibit()
                adapter.updateData(data)
                binding.rvStok.scheduleLayoutAnimation()

                // Ringkasan dihitung dari data Supabase
                val total = data.sumOf { it.jumlah }
                binding.tvRingkasan.text =
                    "Total ${DataBibit.formatAngka(total)} bibit di ${data.size} lokasi pembibitan"
                binding.tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                binding.tvRingkasan.text = "Gagal memuat data"
                tampilkanPesan(SupabaseClient.pesanError(e))
            } finally {
                binding.progressStok.visibility = View.GONE
            }
        }
    }

    /** Form CREATE (stok == null) atau UPDATE (stok != null) */
    private fun bukaForm(stok: StokBibitModel?) {
        FormStokBibitDialog(requireContext(), stok) { dataForm, dialog ->
            if (stok == null) tambahStok(dataForm, dialog) else updateStok(stok.id!!, dataForm, dialog)
        }.show()
    }

    /** CREATE: POST /stok_bibit */
    private fun tambahStok(data: StokBibitModel, dialog: BottomSheetDialog) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                SupabaseClient.api.tambahStokBibit(data)
                dialog.dismiss()
                tampilkanPesan("Stok ${data.lokasi} berhasil ditambahkan")
                loadStok()
            } catch (e: Exception) {
                dialog.dismiss()
                tampilkanPesan(SupabaseClient.pesanError(e))
            }
        }
    }

    /** UPDATE: PATCH /stok_bibit?id=eq.<id> */
    private fun updateStok(id: Long, data: StokBibitModel, dialog: BottomSheetDialog) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                SupabaseClient.api.updateStokBibit("eq.$id", data)
                dialog.dismiss()
                tampilkanPesan("Stok ${data.lokasi} berhasil diperbarui")
                loadStok()
            } catch (e: Exception) {
                dialog.dismiss()
                tampilkanPesan(SupabaseClient.pesanError(e))
            }
        }
    }

    /** DELETE: konfirmasi dulu, lalu DELETE /stok_bibit?id=eq.<id> */
    private fun konfirmasiHapus(stok: StokBibitModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Stok?")
            .setMessage("Data stok ${stok.jenis} di ${stok.lokasi} (${DataBibit.formatAngka(stok.jumlah)} bibit) akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val respon = SupabaseClient.api.hapusStokBibit("eq.${stok.id}")
                        if (respon.isSuccessful) {
                            tampilkanPesan("Stok ${stok.lokasi} berhasil dihapus")
                            loadStok()
                        } else {
                            tampilkanPesan("Gagal menghapus (${respon.code()})")
                        }
                    } catch (e: Exception) {
                        tampilkanPesan(SupabaseClient.pesanError(e))
                    }
                }
            }
            .show()
    }

    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
