package com.example.tif_dimas.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.drawable.AnimationDrawable
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

/**
 * Kumpulan animasi tampilan yang dipakai di banyak halaman.
 * Hanya mengatur tampilan, tidak mengubah fitur.
 */
object AnimasiUi {

    /** Jalankan background gradasi bergerak (drawable animation-list) */
    fun mulaiGradien(view: View) {
        val gradien = view.background as? AnimationDrawable ?: return
        // start() dulu agar frame pertama langsung tampil (tidak memudar dari putih),
        // baru setelah itu perpindahan antar frame dibuat halus
        gradien.start()
        gradien.setEnterFadeDuration(2500)
        gradien.setExitFadeDuration(2500)
    }

    /** Buat view melayang naik-turun terus menerus (hiasan, ilustrasi) */
    fun mengambang(view: View, jarakDp: Float = 10f, durasi: Long = 3000L, jeda: Long = 0L) {
        val jarak = jarakDp * view.resources.displayMetrics.density
        val animator = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, -jarak, jarak).apply {
            duration = durasi
            startDelay = jeda
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        // Hentikan animasi saat view dilepas (misal pindah menu) agar tidak bocor memori
        view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {}
            override fun onViewDetachedFromWindow(v: View) {
                animator.cancel()
                v.removeOnAttachStateChangeListener(this)
            }
        })
    }

    /** View muncul bergantian dari bawah sambil memudar masuk */
    fun muncul(vararg views: View, jeda: Long = 90L) {
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 32f * view.resources.displayMetrics.density
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * jeda)
                .setDuration(450)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    /** View membesar memantul (logo, ikon sukses) */
    fun pop(view: View, jeda: Long = 0L) {
        view.alpha = 0f
        view.scaleX = 0.6f
        view.scaleY = 0.6f
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(jeda)
            .setDuration(600)
            .setInterpolator(OvershootInterpolator(1.6f))
            .start()
    }
}
