package com.example.tif_dimas.BibitAfkir

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tif_dimas.R
import com.example.tif_dimas.data.DataBibit
import com.example.tif_dimas.data.api.SupabaseClient
import com.example.tif_dimas.data.model.BibitAfkirModel
import com.example.tif_dimas.databinding.FragmentBibitAfkirBinding
import com.example.tif_dimas.ui.AnimasiUi
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Pertemuan 12: CRUD tabel bibit_afkir lewat REST API Supabase */
class BibitAfkirFragment : Fragment() {
    private var _binding: FragmentBibitAfkirBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BibitAfkirAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBibitAfkirBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fragment harus memakai (requireActivity() as AppCompatActivity) untuk Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Bibit Afkir"
        }

        // Animasi tampilan: header bergerak dan hiasan melayang
        AnimasiUi.mulaiGradien(binding.headerAfkir)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 10f, durasi = 3000L)

        adapter = BibitAfkirAdapter(
            onEdit = { afkir -> bukaForm(afkir) },
            onHapus = { afkir -> konfirmasiHapus(afkir) }
        )
        binding.rvAfkir.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAfkir.adapter = adapter

        // CREATE
        binding.fabTambah.setOnClickListener { bukaForm(null) }

        // READ
        loadAfkir()
    }

    /** READ: GET /bibit_afkir */
    private fun loadAfkir() {
        binding.progressAfkir.visibility = View.VISIBLE
        binding.tvKosong.visibility = View.GONE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = SupabaseClient.api.getBibitAfkir()
                adapter.updateData(data)
                binding.tvRingkasan.text =
                    "Total ${DataBibit.formatAngka(data.sumOf { it.jumlah })} bibit tidak lolos seleksi"
                binding.tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
                // Grafik ikut diperbarui dari data Supabase
                setupBarChart(data)
            } catch (e: Exception) {
                binding.tvRingkasan.text = "Gagal memuat data"
                tampilkanPesan(SupabaseClient.pesanError(e))
            } finally {
                binding.progressAfkir.visibility = View.GONE
            }
        }
    }

    /** Form CREATE (afkir == null) atau UPDATE (afkir != null) */
    private fun bukaForm(afkir: BibitAfkirModel?) {
        FormBibitAfkirDialog(requireContext(), childFragmentManager, afkir) { dataForm, dialog ->
            if (afkir == null) tambahAfkir(dataForm, dialog) else updateAfkir(afkir.id!!, dataForm, dialog)
        }.show()
    }

    /** CREATE: POST /bibit_afkir */
    private fun tambahAfkir(data: BibitAfkirModel, dialog: BottomSheetDialog) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                SupabaseClient.api.tambahBibitAfkir(data)
                tampilkanPesan("Catatan afkir \"${data.penyebab}\" berhasil ditambahkan")
                loadAfkir()
            } catch (e: Exception) {
                tampilkanPesan(SupabaseClient.pesanError(e))
            } finally {
                dialog.dismiss()
            }
        }
    }

    /** UPDATE: PATCH /bibit_afkir?id=eq.<id> */
    private fun updateAfkir(id: Long, data: BibitAfkirModel, dialog: BottomSheetDialog) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                SupabaseClient.api.updateBibitAfkir("eq.$id", data)
                tampilkanPesan("Catatan afkir \"${data.penyebab}\" berhasil diperbarui")
                loadAfkir()
            } catch (e: Exception) {
                tampilkanPesan(SupabaseClient.pesanError(e))
            } finally {
                dialog.dismiss()
            }
        }
    }

    /** DELETE: konfirmasi dulu, lalu DELETE /bibit_afkir?id=eq.<id> */
    private fun konfirmasiHapus(afkir: BibitAfkirModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Catatan Afkir?")
            .setMessage("Catatan \"${afkir.penyebab}\" (${afkir.jumlah} bibit, ${afkir.lokasi}) akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val respon = SupabaseClient.api.hapusBibitAfkir("eq.${afkir.id}")
                        if (respon.isSuccessful) {
                            tampilkanPesan("Catatan \"${afkir.penyebab}\" berhasil dihapus")
                            loadAfkir()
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

    /** Bar chart jumlah bibit afkir per penyebab (MPAndroidChart) */
    private fun setupBarChart(daftarAfkir: List<BibitAfkirModel>) {
        if (daftarAfkir.isEmpty()) {
            binding.barChartAfkir.clear()
            return
        }

        // 1. Satu BarEntry per penyebab: x = urutan (0, 1, 2, 3), y = jumlah bibit
        val entries = daftarAfkir.mapIndexed { index, afkir ->
            BarEntry(index.toFloat(), afkir.jumlah.toFloat())
        }

        // 2. DataSet + gaya batang
        val dataSet = BarDataSet(entries, "Jumlah bibit afkir").apply {
            color = ContextCompat.getColor(requireContext(), R.color.status_danger)
            valueTextSize = 12f
            // angka di atas batang tanpa desimal: 45 bukan 45.0
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String = value.toInt().toString()
            }
        }

        // 3. Pasang data ke chart dan atur sumbu
        val barChart = binding.barChartAfkir
        barChart.data = BarData(dataSet).apply { barWidth = 0.6f }
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.setFitBars(true)
        barChart.setTouchEnabled(false)

        // Sumbu X: label penyebab di bawah tiap batang
        barChart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f
            setDrawGridLines(false)
            valueFormatter = IndexAxisValueFormatter(daftarAfkir.map { labelPendek(it.penyebab) })
        }
        // Sumbu Y kiri mulai dari 0, sumbu kanan disembunyikan
        barChart.axisLeft.axisMinimum = 0f
        barChart.axisLeft.granularity = 1f
        barChart.axisRight.isEnabled = false

        barChart.animateY(800)
        barChart.invalidate()
    }
    /** Label sumbu X dipendekkan: "Busuk Pangkal Batang" -> "Busuk Pa…" */
    private fun labelPendek(teks: String): String =
        if (teks.length <= 9) teks else teks.take(8) + "…"

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}