package com.example.tif_dimas.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tif_dimas.BaseActivity
import com.example.tif_dimas.R
import com.example.tif_dimas.onboarding.OnboardingActivity
import com.example.tif_dimas.ui.AnimasiUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // gradasi hijau ikut mengisi area status bar
        setContentView(R.layout.activity_splash_screen)

        // Animasi tampilan: background bergerak, hiasan melayang, logo memantul
        AnimasiUi.mulaiGradien(findViewById(R.id.rootSplash))
        AnimasiUi.mengambang(findViewById(R.id.dekor1), jarakDp = 14f, durasi = 3200L)
        AnimasiUi.mengambang(findViewById(R.id.dekor2), jarakDp = 12f, durasi = 2800L, jeda = 400L)
        AnimasiUi.mengambang(findViewById(R.id.dekor3), jarakDp = 8f, durasi = 2400L, jeda = 200L)
        AnimasiUi.pop(findViewById(R.id.kartuLogo))
        AnimasiUi.muncul(
            findViewById(R.id.tvNamaApp),
            findViewById(R.id.tvTagline),
            findViewById(R.id.progressSplash),
            jeda = 150L
        )

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        lifecycleScope.launch {
            delay(2000) // simulasi pengambilan data 2 detik

            // Pertama kali membuka aplikasi -> tampilkan Onboarding dulu
            val onboardingSelesai = getSharedPreferences(OnboardingActivity.PREF_NAME, MODE_PRIVATE)
                .getBoolean(OnboardingActivity.KEY_SELESAI, false)
            val isLogin = sharedPref.getBoolean("isLogin", false)
            val target = when {
                !onboardingSelesai -> OnboardingActivity::class.java
                isLogin -> BaseActivity::class.java
                else -> AuthActivity::class.java
            }

            startActivity(Intent(this@SplashScreenActivity, target))
            finish()
        }
    }
}