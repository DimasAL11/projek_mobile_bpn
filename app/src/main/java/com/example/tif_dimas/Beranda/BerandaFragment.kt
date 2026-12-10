package com.example.tif_dimas.Beranda

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.tif_dimas.data.api.SupabaseClient
import com.example.tif_dimas.data.model.StokBibitModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import com.example.tif_dimas.BaseActivity
import com.example.tif_dimas.Beranda.Activity1
import com.example.tif_dimas.R
import com.example.tif_dimas.Beranda.Pertemuan7.SeventhActivity
import com.example.tif_dimas.databinding.FragmentBerandaBinding
import android.graphics.Color
import androidx.core.content.ContextCompat
import com.example.tif_dimas.data.DataBibit
import com.example.tif_dimas.katalog.KatalogActivity
import com.example.tif_dimas.onboarding.OnboardingActivity
import com.example.tif_dimas.ui.AnimasiUi
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter

class BerandaFragment : Fragment() {
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fragment harus memakai (requireActivity() as AppCompatActivity) untuk Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Beranda"
        }
        // Tampilkan option menu (tombol Info) di Toolbar
        setHasOptionsMenu(true)

        // Animasi tampilan: header bergerak, hiasan melayang, konten muncul bergantian
        AnimasiUi.mulaiGradien(binding.headerBeranda)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 12f, durasi = 3200L)
        AnimasiUi.mengambang(binding.dekor2, jarakDp = 8f, durasi = 2600L, jeda = 300L)
        AnimasiUi.mengambang(binding.frameBanner, jarakDp = 5f, durasi = 2200L)
        AnimasiUi.pop(binding.kartuLogo)
        AnimasiUi.muncul(binding.tvWelcome, binding.tvSubWelcome, binding.cardBanner, binding.tvJudulMenu)

        // Tampilkan username yang tersimpan saat login
        // (requireContext() karena sedang berada di Fragment)
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "Guest")
        binding.tvWelcome.text = "Halo, $username!"
        // Pertemuan 12: angka ringkasan & grafik dihitung dari data Supabase
        binding.tvTotalJenis.text = DataBibit.daftarJenis.size.toString()
        loadRingkasan()
        // Banner Bibit Unggul -> buka Katalog
        binding.cardBanner.setOnClickListener { bukaKatalog() }
        binding.btnLihatKatalog.setOnClickListener { bukaKatalog() }

        // Menu grid: kotak ringkasan -> pindah ke menu bottom navigation yang sesuai
        binding.cardStok.setOnClickListener {
            (requireActivity() as BaseActivity).bukaMenu(R.id.nav_stok)
        }
        binding.cardJenis.setOnClickListener {
            (requireActivity() as BaseActivity).bukaMenu(R.id.nav_jenis)
        }
        binding.cardAfkir.setOnClickListener {
            (requireActivity() as BaseActivity).bukaMenu(R.id.nav_afkir)
        }

        // Menu grid: tutorial dan praktikum sebelumnya (this -> requireContext())
        binding.cardTutorial.setOnClickListener {
            bukaTutorial()
        }
        binding.cardSeventh.setOnClickListener {
            startActivity(Intent(requireContext(), SeventhActivity::class.java))
        }
        binding.cardKripik.setOnClickListener {
            startActivity(Intent(requireContext(), Activity1::class.java))
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.beranda_toolbar_menu, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_tutorial -> {
                bukaTutorial()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun bukaKatalog() {
        startActivity(Intent(requireContext(), KatalogActivity::class.java))
    }

    /** Buka Onboarding dari Beranda: tombol Mulai hanya menutup tutorial, tidak ke login */
    private fun bukaTutorial() {
        val intent = Intent(requireContext(), OnboardingActivity::class.java)
        intent.putExtra(OnboardingActivity.EXTRA_DARI_BERANDA, true)
        startActivity(intent)
    }
    /** Ambil stok_bibit dan bibit_afkir dari Supabase secara bersamaan */
    private fun loadRingkasan() {
        binding.tvTotalStok.text = "..."
        binding.tvTotalAfkir.text = "..."
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // coroutineScope: error dari async ikut tertangkap catch (tidak crash)
                val (daftarStok, daftarAfkir) = coroutineScope {
                    val stok = async { SupabaseClient.api.getStokBibit() }
                    val afkir = async { SupabaseClient.api.getBibitAfkir() }
                    stok.await() to afkir.await()
                }
                binding.tvTotalStok.text = DataBibit.formatAngka(daftarStok.sumOf { it.jumlah })
                binding.tvTotalAfkir.text = DataBibit.formatAngka(daftarAfkir.sumOf { it.jumlah })
                setupPieChart(daftarStok)
            } catch (e: Exception) {
                binding.tvTotalStok.text = "-"
                binding.tvTotalAfkir.text = "-"
            }
        }
    }

    /** Pie chart komposisi stok per fase (MPAndroidChart) */
    private fun setupPieChart(daftarStok: List<StokBibitModel>) {
        // 1. Kelompokkan per fase (urutan tetap), lalu jadikan PieEntry
        val perFase = DataBibit.pilihanFase.associateWith { fase ->
            daftarStok.filter { it.fase == fase }.sumOf { it.jumlah }
        }.filterValues { it > 0 }
        val entries = perFase.map { (fase, jumlah) -> PieEntry(jumlah.toFloat(), fase) }
        val totalStok = daftarStok.sumOf { it.jumlah }

        // 2. DataSet = kumpulan entry + pengaturan tampilan potongan pie
        val dataSet = PieDataSet(entries, "").apply {
            // urutan warna = urutan fase: Pre-Nursery, Main-Nursery, Siap Tanam
            colors = perFase.keys.map { fase ->
                val warna = when (fase) {
                    "Pre-Nursery" -> R.color.status_info
                    "Main-Nursery" -> R.color.status_warning
                    else -> R.color.status_ok
                }
                ContextCompat.getColor(requireContext(), warna)
            }
            sliceSpace = 2f
            valueTextColor = Color.WHITE
            valueTextSize = 13f
        }

        // 3. Pasang data ke chart dan atur tampilannya
        val pieChart = binding.pieChartStok
        pieChart.data = PieData(dataSet).apply {
            setValueFormatter(PercentFormatter(pieChart)) // tampilkan dalam persen
        }
        pieChart.setUsePercentValues(true)
        pieChart.description.isEnabled = false
        pieChart.setDrawEntryLabels(false) // nama fase cukup di legenda
        pieChart.centerText = "Total\n${DataBibit.formatAngka(totalStok)} bibit"
        pieChart.setCenterTextSize(14f)
        pieChart.holeRadius = 52f
        pieChart.transparentCircleRadius = 56f
        pieChart.legend.isWordWrapEnabled = true
        pieChart.animateY(800)
        pieChart.invalidate() // gambar ulang chart
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}