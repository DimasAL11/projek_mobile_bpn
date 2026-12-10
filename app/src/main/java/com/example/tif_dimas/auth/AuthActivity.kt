package com.example.tif_dimas.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tif_dimas.data.api.SupabaseClient
import com.example.tif_dimas.BaseActivity
import com.example.tif_dimas.databinding.ActivityAuthBinding
import com.example.tif_dimas.ui.AnimasiUi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding
    private lateinit var biometricHelper: BiometricHelper

    // Login lama (P6) dengan akun hardcode dimas / 123456 sudah diganti aturan Quiz P8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animasi tampilan: header bergerak, hiasan melayang, logo & form muncul
        AnimasiUi.mulaiGradien(binding.headerAuth)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 12f, durasi = 3200L)
        AnimasiUi.mengambang(binding.dekor2, jarakDp = 8f, durasi = 2600L, jeda = 300L)
        AnimasiUi.pop(binding.kartuLogo)
        AnimasiUi.muncul(binding.tvTitle, binding.tvSubtitle, binding.kartuForm, binding.tvFooter)

        // Fitur baru: dibuat di onCreate karena BiometricPrompt harus dibuat sebelum dipakai
        biometricHelper = BiometricHelper(this)

        // Soal 1: tombol Register With Gmail -> halaman input email
        binding.btnRegisterGmail.setOnClickListener {
            startActivity(Intent(this, GmailEmailActivity::class.java))
        }

        // Fitur baru: login dengan sidik jari
        binding.btnBiometric.setOnClickListener {
            val username = biometricHelper.getSavedUsername() ?: return@setOnClickListener
            biometricHelper.authenticate(
                title = "Login Sidik Jari",
                subtitle = "Masuk sebagai $username",
                onSuccess = { bukaHome(username) },
                onError = { pesan -> showErrorDialog("Login Sidik Jari Gagal", pesan) }
            )
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            when {
                // Cek 1: kolom kosong
                username.isEmpty() || password.isEmpty() -> {
                    showErrorDialog("Login Gagal", "Username dan password wajib diisi.")
                }
                // Kondisi 1: username sama dengan password (aturan Quiz P8)
                username == password -> tawarkanSidikJari(username)
                // Kondisi 2: cocok dengan akun di tabel users Supabase (Pertemuan 12)
                else -> loginKeSupabase(username, password)
            }
        }
    }

    /** Pertemuan 12: GET /users?username=eq.<username>, lalu cocokkan password */
    private fun loginKeSupabase(username: String, password: String) {
        binding.btnLogin.isEnabled = false
        lifecycleScope.launch {
            try {
                val user = SupabaseClient.api.getUsers(username = "eq.$username").firstOrNull()
                if (user != null && user.password == password) {
                    tawarkanSidikJari(username)
                } else {
                    showErrorDialog("Login Gagal", "Username atau password salah.")
                }
            } catch (e: Exception) {
                showErrorDialog("Login Gagal", SupabaseClient.pesanError(e))
            } finally {
                binding.btnLogin.isEnabled = true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateTombolSidikJari()
    }

    /** Tombol sidik jari hanya tampil jika HP mendukung DAN fitur sudah diaktifkan */
    private fun updateTombolSidikJari() {
        val savedUsername = biometricHelper.getSavedUsername()
        val bisaDipakai = biometricHelper.isAvailable() && savedUsername != null

        binding.btnBiometric.visibility = if (bisaDipakai) View.VISIBLE else View.GONE
        if (bisaDipakai) {
            binding.btnBiometric.text = "Masuk dengan Sidik Jari ($savedUsername)"
        }
    }

    /** Setelah login biasa berhasil: tawarkan aktivasi sidik jari (sekali saja) */
    private fun tawarkanSidikJari(username: String) {
        // Tidak ditawarkan jika HP tidak mendukung atau akun ini sudah aktif
        if (!biometricHelper.isAvailable() || biometricHelper.isEnabledFor(username)) {
            bukaHome(username)
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Aktifkan Login Sidik Jari?")
            .setMessage("Lain kali kamu bisa masuk sebagai \"$username\" cukup dengan sidik jari, tanpa mengetik password.")
            .setCancelable(false)
            .setPositiveButton("Aktifkan") { _, _ ->
                // Verifikasi dulu bahwa pemilik sidik jari yang mengaktifkan
                biometricHelper.authenticate(
                    title = "Konfirmasi Sidik Jari",
                    subtitle = "Aktifkan login sidik jari untuk $username",
                    onSuccess = {
                        biometricHelper.enable(username)
                        Toast.makeText(this, "Login sidik jari aktif", Toast.LENGTH_SHORT).show()
                        bukaHome(username)
                    },
                    onError = { bukaHomeTanpaSidikJari(username) },
                    onCancel = { bukaHomeTanpaSidikJari(username) }
                )
            }
            .setNegativeButton("Nanti") { _, _ -> bukaHome(username) }
            .show()
    }

    private fun bukaHomeTanpaSidikJari(username: String) {
        Toast.makeText(this, "Login sidik jari bisa diaktifkan di menu Profil", Toast.LENGTH_SHORT).show()
        bukaHome(username)
    }

    /** Simpan sesi (user_pref) lalu masuk ke BaseActivity (Home) */
    private fun bukaHome(username: String) {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putBoolean("isLogin", true)
        editor.putString("username", username)
        editor.apply()

        startActivity(Intent(this, BaseActivity::class.java))
        finish()
    }
}