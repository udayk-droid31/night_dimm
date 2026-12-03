package com.nightdim.app

import android.content.Context

/** Tiny wrapper around SharedPreferences. */
object Prefs {
    /** Dimness is how much of the screen's light gets blocked, in percent. */
    const val MIN_DIM = 5
    const val MAX_DIM = 85   // cap so you can never black out the screen completely
    const val DEFAULT_DIM = 50

    private fun sp(ctx: Context) =
        ctx.getSharedPreferences("nightdim", Context.MODE_PRIVATE)

    fun enabled(ctx: Context): Boolean = sp(ctx).getBoolean("enabled", true)

    fun setEnabled(ctx: Context, value: Boolean) {
        sp(ctx).edit().putBoolean("enabled", value).apply()
    }

    fun dim(ctx: Context): Int =
        sp(ctx).getInt("dim", DEFAULT_DIM).coerceIn(MIN_DIM, MAX_DIM)

    fun setDim(ctx: Context, value: Int) {
        sp(ctx).edit().putInt("dim", value.coerceIn(MIN_DIM, MAX_DIM)).apply()
    }
}
