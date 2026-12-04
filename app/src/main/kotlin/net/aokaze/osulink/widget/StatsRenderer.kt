/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.appcompat.content.res.AppCompatResources
import kotlin.math.roundToInt
import net.aokaze.osulink.R

object StatsRenderer {

    const val VIEW_W = 300f
    const val VIEW_H = 96f
    const val SCALE = 2f
    const val OUT_W = (VIEW_W * SCALE).toInt()
    const val OUT_H = (VIEW_H * SCALE).toInt()

    private const val RADIUS = 6f
    private const val PADDING = 12f
    private const val CARD_COLOR = 0xFF22191C.toInt()
    private const val LABEL_COLOR = 0x99FFFFFF.toInt()
    private const val GLOBAL_COLOR = 0xFF82B1FF.toInt()
    private const val COUNTRY_COLOR = 0xFFFFAB91.toInt()
    private const val LEVEL_COLOR = 0xFFFFFFFF.toInt()
    private const val PERCENT_COLOR = 0xFFFFC107.toInt()

    @Volatile
    private var regular: Typeface? = null
    @Volatile
    private var bold: Typeface? = null

    data class Data(
        val globalRank: String,
        val countryRank: String,
        val level: String,
        val percent: String,
        val progress: Int,
    )

    fun render(context: Context, data: Data, cover: Bitmap?): Bitmap {
        ensureTypefaces(context)

        val out = Bitmap.createBitmap(OUT_W, OUT_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.scale(SCALE, SCALE)

        val card = RectF(0f, 0f, VIEW_W, VIEW_H)
        val cardPath = Path().apply {
            addRoundRect(card, RADIUS, RADIUS, Path.Direction.CW)
        }

        canvas.drawPath(cardPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = CARD_COLOR })

        canvas.save()
        canvas.clipPath(cardPath)
        cover?.let {
            canvas.drawBitmap(it, centerCropRect(it), card, Paint(Paint.FILTER_BITMAP_FLAG))
        }
        canvas.drawRect(
            card,
            Paint().apply {
                shader = LinearGradient(
                    0f, 0f, VIEW_W, 0f,
                    intArrayOf(0xD9140C0F.toInt(), 0xA6140C0F.toInt(), 0x8A140C0F.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
            },
        )
        canvas.restore()

        val reg = Typeface.create(regular!!, Typeface.NORMAL)
        val bld = Typeface.create(bold!!, Typeface.NORMAL)
        val right = VIEW_W - PADDING

        val row1 = PADDING + 11f
        drawIcon(context, canvas, R.drawable.widget_ic_rank_global, GLOBAL_COLOR, PADDING, row1)
        drawText(canvas, data.globalRank, PADDING + 20f, row1, 17f, bld, GLOBAL_COLOR, Paint.Align.LEFT)
        drawText(
            canvas,
            WidgetStrings.get(context, R.string.widget_global_rank_label),
            right, row1, 11f, reg, LABEL_COLOR, Paint.Align.RIGHT,
        )

        val row2 = row1 + 24f
        drawIcon(context, canvas, R.drawable.widget_ic_rank_country, COUNTRY_COLOR, PADDING, row2)
        drawText(canvas, data.countryRank, PADDING + 20f, row2, 17f, bld, COUNTRY_COLOR, Paint.Align.LEFT)
        drawText(
            canvas,
            WidgetStrings.get(context, R.string.widget_country_rank_label),
            right, row2, 11f, reg, LABEL_COLOR, Paint.Align.RIGHT,
        )

        val row3 = row2 + 20f
        drawText(canvas, data.level, PADDING, row3, 12f, bld, LEVEL_COLOR, Paint.Align.LEFT)
        drawText(canvas, data.percent, right, row3, 11f, bld, PERCENT_COLOR, Paint.Align.RIGHT)

        val barTop = VIEW_H - PADDING - 4f
        val bar = RectF(PADDING, barTop, right, barTop + 4f)
        canvas.drawRoundRect(bar, 2f, 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF514347.toInt() })
        val filled = PADDING + (right - PADDING) * (data.progress.coerceIn(0, 100) / 100f)
        if (filled > PADDING) {
            canvas.drawRoundRect(
                RectF(PADDING, barTop, filled, barTop + 4f),
                2f, 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PERCENT_COLOR },
            )
        }

        return out
    }

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        centerY: Float,
        size: Float,
        typeface: Typeface,
        color: Int,
        align: Paint.Align,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            this.typeface = typeface
            textAlign = align
        }
        val fm = paint.fontMetrics
        canvas.drawText(text, x, centerY - (fm.ascent + fm.descent) / 2f, paint)
    }

    private fun drawIcon(
        context: Context,
        canvas: Canvas,
        resId: Int,
        color: Int,
        x: Float,
        centerY: Float,
    ) {
        val drawable = AppCompatResources.getDrawable(context, resId) ?: return
        drawable.setTint(color)
        val size = 14
        val top = (centerY - size / 2f).roundToInt()
        drawable.setBounds(x.roundToInt(), top, x.roundToInt() + size, top + size)
        drawable.draw(canvas)
    }

    private fun centerCropRect(bitmap: Bitmap): Rect {
        val targetRatio = VIEW_W / VIEW_H
        val srcRatio = bitmap.width.toFloat() / bitmap.height
        return if (srcRatio > targetRatio) {
            val w = (bitmap.height * targetRatio).roundToInt()
            val left = (bitmap.width - w) / 2
            Rect(left, 0, left + w, bitmap.height)
        } else {
            val h = (bitmap.width / targetRatio).roundToInt()
            val top = (bitmap.height - h) / 2
            Rect(0, top, bitmap.width, top + h)
        }
    }

    private fun ensureTypefaces(context: Context) {
        if (regular != null && bold != null) return
        synchronized(this) {
            if (regular == null || bold == null) {
                val base = runCatching { context.resources.getFont(R.font.comfortaa) }
                    .getOrDefault(Typeface.DEFAULT)
                regular = Typeface.create(base, Typeface.NORMAL)
                bold = Typeface.create(base, Typeface.BOLD)
            }
        }
    }
}
