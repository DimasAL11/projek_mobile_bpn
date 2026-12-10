package com.example.tif_dimas.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.tif_dimas.data.api.SupabaseClient
import com.example.tif_dimas.data.model.UserModel
import kotlinx.coroutines.launch
import com.example.tif_dimas.databinding.ActivityRegisterBinding
import com.example.tif_dimas.ui.AnimasiUi

/** Soal 2 - halaman Registrasi: Nama, Email (terkunci), Username, Password
 *  Pertemuan 12: data akun disimpan ke tabel users di Supabase */
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Animasi tampilan: header bergerak dan form muncul
        AnimasiUi.mulaiGradien(binding.headerReg)
        AnimasiUi.mengambang(binding.dekor1, jarakDp = 10f, durasi = 3000L)
        AnimasiUi.muncul(binding.tvJudulReg, binding.tvSubReg, binding.kartuForm)

        // Email otomatis terbawa dari GmailEmailActivity
        val email = intent.getStringExtra(EXTRA_EMAIL)
        if (email.isNullOrBlank()) {
            // Halaman ini hanya boleh dibuka lewat Register With Gmail
            finish()
            return
        }
        binding.etEmail.setText(email)
        binding.etEmail.isEnabled = false // email tidak boleh diubah

        binding.btnRegister.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            when {
                // Validasi 1: semua field wajib diisi
                nama.isEmpty() || username.isBlank() || password.isEmpty() -> {
                    showErrorDialog("Registrasi Gagal", "Semua field wajib diisi.")
                }
                // Validasi 2: username tidak boleh mengandung spasi
                username.any { it.isWhitespace() } -> {
                    showErrorDialog("Registrasi Gagal", "Username tidak boleh mengandung spasi.")
                }
                // Validasi 3: password minimal 6 karakter
                password.length < 6 -> {
                    showErrorDialog("Registrasi Gagal", "Password minimal 6 karakter.")
                }
                // Lolos validasi lokal: cek username ke Supabase lalu INSERT ke tabel users
                else -> registerKeSupabase(UserModel(nama = nama, email = email, username = username, password = password))
            }
        }
    }

    /** Pertemuan 12: Register -> POST /rest/v1/users (tabel mobile.users) */
    private fun registerKeSupabase(user: UserModel) {
        binding.btnRegister.isEnabled = false
        binding.btnRegister.text = "Menyimpan..."
        lifecycleScope.launch {
            try {
                // Validasi tambahan: username harus unik (cek dulu ke tabel users)
                val sudahAda = SupabaseClient.api.getUsers(username = "eq.${user.username}")
                if (sudahAda.isNotEmpty()) {
                    showErrorDialog("Registrasi Gagal", "Username \"${user.username}\" sudah dipakai akun lain.")
                    return@launch
                }

                val hasil = SupabaseClient.api.registerUser(user).first()

                val intent = Intent(this@RegisterActivity, RegisterSuccessActivity::class.java)
                intent.putExtra(RegisterSuccessActivity.EXTRA_NAMA, hasil.nama)
                intent.putExtra(RegisterSuccessActivity.EXTRA_EMAIL, hasil.email)
                intent.putExtra(RegisterSuccessActivity.EXTRA_USERNAME, hasil.username)
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                showErrorDialog("Registrasi Gagal", SupabaseClient.pesanError(e))
            } finally {
                binding.btnRegister.isEnabled = true
                binding.btnRegister.text = "Registrasi"
            }
        }
    }

    companion object {
        const val EXTRA_EMAIL = "EXTRA_EMAIL"
    }
}