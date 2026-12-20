package com.ashu.pocketplanner.fx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import androidx.core.content.res.ResourcesCompat
import com.ashu.pocketplanner.R
import com.ashu.pocketplanner.data.FontChoice
import kotlin.math.ceil

/**
 * Draws your motivation text into a picture using the app's own fonts, because home-screen
 * widgets can only use the phone's built-in fonts for normal text.
 */
object TextArt {

    fun fontRes(f: FontChoice): Int = when (f) {
        FontChoice.CLEAN -> R.font.bricolage
        FontChoice.ROUNDED -> R.font.nunito
        FontChoice.HAND -> R.font.caveat
        FontChoice.DOT -> R.font.doto
        FontChoice.RETRO -> R.font.special_elite
    }

    /** Handwriting runs small for its size, so it gets a little boost to look the same size as the others. */
    fun sizeBoost(f: FontChoice): Float = if (f == FontChoice.HAND) 1.25f else 1f

    fun render(
        ctx: Context,
        text: String,
        font: FontChoice,
        sizeSp: Float,
        color: Int,
        center: Boolean,
        bold: Boolean,
        widthPx: Int,
        maxLines: Int,
    ): Bitmap? {
        if (text.isBlank() || widthPx < 40) return null
        return try {
            val base = runCatching { ResourcesCompat.getFont(ctx, fontRes(font)) }.getOrNull() ?: Typeface.DEFAULT
            val face = if (Build.VERSION.SDK_INT >= 28) Typeface.create(base, if (bold) 700 else 500, false)
            else Typeface.create(base, if (bold) Typeface.BOLD else Typeface.NORMAL)
            val paint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply {
                typeface = face
                this.color = color
                textSize = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, sizeSp * sizeBoost(font), ctx.resources.displayMetrics,
                )
                setShadowLayer(textSize * 0.08f, 0f, textSize * 0.04f, 0x66000000)
            }
            val layout = StaticLayout.Builder.obtain(text.trim(), 0, text.trim().length, paint, widthPx)
                .setAlignment(if (center) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .setIncludePad(true)
                .build()
            val h = ceil(layout.height.toDouble()).toInt().coerceAtLeast(1)
            val bmp = Bitmap.createBitmap(widthPx, h, Bitmap.Config.ARGB_8888)
            layout.draw(Canvas(bmp))
            bmp
        } catch (_: Throwable) {
            null
        }
    }
}
