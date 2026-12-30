package com.example.game

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.Fighter
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

object PosterSharer {
    fun shareMatchPoster(
        context: Context,
        winner: Fighter,
        loser: Fighter,
        winnerRounds: Int,
        loserRounds: Int
    ) {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bangers = runCatching { ResourcesCompat.getFont(context, R.font.bangers) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
        val rubik = runCatching { ResourcesCompat.getFont(context, R.font.rubik) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#101228"), Color.parseColor("#2E1042"), Color.parseColor("#101228")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Comic starburst behind winner
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#33FFD23F") }
        val cx = width / 2f
        val cy = 540f
        for (i in 0 until 16) {
            val a1 = (i * 22.5) * Math.PI / 180.0
            val a2 = ((i * 22.5) + 11.0) * Math.PI / 180.0
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo((cx + cos(a1) * 900).toFloat(), (cy + sin(a1) * 900).toFloat())
                lineTo((cx + cos(a2) * 900).toFloat(), (cy + sin(a2) * 900).toFloat())
                close()
            }
            canvas.drawPath(path, rayPaint)
        }

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#070812")
            strokeWidth = 18f
            strokeJoin = Paint.Join.ROUND
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bangers
            textSize = 112f
            color = Color.parseColor("#FFD23F")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("PAROBÉ KOMBAT", cx, 145f, strokePaint.apply { textSize = 104f; typeface = bangers; textAlign = Paint.Align.CENTER })
        canvas.drawText("PAROBÉ KOMBAT", cx, 145f, titlePaint.apply { textSize = 104f })

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF3B30")
        }
        canvas.drawRoundRect(RectF(250f, 185f, 830f, 275f), 28f, 28f, badgePaint)
        canvas.drawRoundRect(RectF(250f, 185f, 830f, 275f), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 10f; color = Color.parseColor("#070812")
        })
        val koPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bangers
            textSize = 64f
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("K.O.! $winnerRounds x $loserRounds", cx, 252f, koPaint)

        // Winner circular portrait
        drawPosterHead(canvas, winner, cx, 520f, 200f, Color.parseColor("#FFD23F"))

        // Loser small tilted badge
        canvas.save()
        canvas.rotate(12f, 845f, 700f)
        drawPosterHead(canvas, loser, 845f, 700f, 92f, Color.parseColor("#FF3B30"))
        canvas.restore()

        val loserTag = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bangers; textSize = 42f; color = Color.parseColor("#FF8A80"); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("AMASSADO!", 845f, 840f, loserTag)

        // Winner name
        val winnerNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bangers
            textSize = 92f
            color = Color.parseColor("#00E5FF")
            textAlign = Paint.Align.CENTER
        }
        val strokeName = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 16f
            color = Color.parseColor("#070812")
            typeface = bangers
            textSize = 92f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(winner.name.uppercase(), cx, 940f, strokeName)
        canvas.drawText(winner.name.uppercase(), cx, 940f, winnerNamePaint)

        // Quote bubble
        val bubble = RectF(100f, 995f, 980f, 1175f)
        canvas.drawRoundRect(bubble, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF8EB") })
        canvas.drawRoundRect(bubble, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 10f; color = Color.parseColor("#070812")
        })
        val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = rubik
            textSize = 40f
            color = Color.parseColor("#101228")
            textAlign = Paint.Align.CENTER
        }
        val quoteText = "\"${winner.victoryQuote}\""
        val lines = wrapText(quoteText, 30)
        lines.take(2).forEachIndexed { idx, line ->
            canvas.drawText(line, cx, 1072f + idx * 54f, quotePaint)
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = rubik
            textSize = 32f
            color = Color.parseColor("#FFD23F")
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Especial: ${winner.specialName}", cx, 1255f, footPaint)

        val dir = File(context.cacheDir, "posters").apply { mkdirs() }
        val file = File(dir, "parobe_kombat_resultado.jpg")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "${winner.name} amassou ${loser.name} por $winnerRounds x $loserRounds no Parobé Kombat! \"${winner.victoryQuote}\""
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartilhar card da luta"))
    }

    private fun drawPosterHead(
        canvas: Canvas,
        fighter: Fighter,
        cx: Float,
        cy: Float,
        radius: Float,
        ringColor: Int
    ) {
        canvas.drawCircle(cx, cy, radius + 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#070812") })
        canvas.drawCircle(cx, cy, radius + 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ringColor })

        val clip = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)

        val photo = PhotoStorage.loadCachedBitmap(fighter.photoPath)
        if (photo != null) {
            val scale = (radius * 2f / minOf(photo.width, photo.height)) * fighter.headScale
            val drawW = photo.width * scale
            val drawH = photo.height * scale
            val left = cx - drawW / 2f + fighter.headOffsetX * radius
            val top = cy - drawH / 2f + fighter.headOffsetY * radius
            canvas.drawBitmap(photo, null, RectF(left, top, left + drawW, top + drawH), Paint(Paint.FILTER_BITMAP_FLAG))
        } else {
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (fighter.defaultAvatarIndex % 4) {
                    0 -> Color.parseColor("#FF8A65")
                    1 -> Color.parseColor("#F06292")
                    2 -> Color.parseColor("#4FC3F7")
                    else -> Color.parseColor("#81C784")
                }
            }
            canvas.drawCircle(cx, cy, radius, bg)
            val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD3A8") }
            canvas.drawCircle(cx, cy + radius * 0.1f, radius * 0.72f, facePaint)
            val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#070812") }
            canvas.drawCircle(cx - radius * 0.25f, cy - radius * 0.05f, radius * 0.11f, ink)
            canvas.drawCircle(cx + radius * 0.25f, cy - radius * 0.05f, radius * 0.11f, ink)
            val smile = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#070812"); style = Paint.Style.STROKE; strokeWidth = radius * 0.09f; strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(RectF(cx - radius * 0.3f, cy + radius * 0.05f, cx + radius * 0.3f, cy + radius * 0.45f), 15f, 150f, false, smile)
        }
        canvas.restore()
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val next = if (current.isEmpty()) word else "$current $word"
            if (next.length > maxChars && current.isNotEmpty()) {
                lines += current
                current = word
            } else {
                current = next
            }
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }
}
