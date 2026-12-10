package com.example.tif_dimas.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.tif_dimas.databinding.FragmentOnboarding1Binding
import com.example.tif_dimas.ui.AnimasiUi

/** Halaman 1 Onboarding: Kenali Jenis Bibit */
class Onboarding1Fragment : Fragment() {
    private var _binding: FragmentOnboarding1Binding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboarding1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Animasi tampilan: ilustrasi dan hiasan melayang pelan
        AnimasiUi.mengambang(binding.frameIlustrasi, jarakDp = 10f, durasi = 2600L)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 12f, durasi = 3400L)
        AnimasiUi.mengambang(binding.dekor2, jarakDp = 8f, durasi = 3000L, jeda = 300L)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
