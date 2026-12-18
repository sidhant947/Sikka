package com.sidhant.sikka.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareCardGenerator {

    fun createCardBitmap(
        payeeName: String,
        upiId: String,
        amount: String?,
        note: String?,
        qrBitmap: Bitmap
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.parseColor("#FFFFFF"))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5E5E5")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val cardRect = RectF(36f, 36f, width - 36f, height - 36f)
        canvas.drawRoundRect(cardRect, 48f, 48f, borderPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF8744")
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.15f
        }
        canvas.drawText("UPI PAYMENT", width / 2f, 120f, headerPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D0D0D")
            textSize = 58f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(payeeName, width / 2f, 195f, namePaint)

        var qrTop = 380f

        val formattedAmount = UpiUriBuilder.formatAmount(amount)
        if (formattedAmount != null) {
            val amountText = "₹$formattedAmount"
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E6F9F0")
                style = Paint.Style.FILL
            }
            val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#06C270")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val amountTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#06C270")
                textSize = 48f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val badgeWidth = 380f
            val badgeHeight = 74f
            val badgeLeft = (width - badgeWidth) / 2f
            val badgeTop = 230f
            val badgeRect = RectF(badgeLeft, badgeTop, badgeLeft + badgeWidth, badgeTop + badgeHeight)
            canvas.drawRoundRect(badgeRect, 37f, 37f, badgePaint)
            canvas.drawRoundRect(badgeRect, 37f, 37f, badgeStrokePaint)
            canvas.drawText(amountText, width / 2f, badgeTop + 52f, amountTextPaint)

            qrTop = 330f + 90f
        }

        if (!note.isNullOrBlank()) {
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#52525B")
                textSize = 34f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }
            val noteY = if (formattedAmount != null) 360f else 270f
            canvas.drawText("\"$note\"", width / 2f, noteY, notePaint)
            qrTop = if (formattedAmount != null) 420f else 330f
        }

        val qrSize = 640
        val qrLeft = (width - qrSize) / 2f
        val qrRect = RectF(qrLeft - 24f, qrTop - 24f, qrLeft + qrSize + 24f, qrTop + qrSize + 24f)

        val qrBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFFFF")
            style = Paint.Style.FILL
        }
        val qrBoxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5E5E5")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(qrRect, 32f, 32f, qrBoxPaint)
        canvas.drawRoundRect(qrRect, 32f, 32f, qrBoxBorderPaint)

        val scaledQr = Bitmap.createScaledBitmap(qrBitmap, qrSize, qrSize, true)
        canvas.drawBitmap(scaledQr, qrLeft, qrTop, null)

        val upiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#71717A")
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("UPI ID", width / 2f, qrTop + qrSize + 70f, upiLabelPaint)

        val upiIdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D0D0D")
            textSize = 42f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(upiId, width / 2f, qrTop + qrSize + 120f, upiIdPaint)

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5E5E5")
            strokeWidth = 2f
        }
        canvas.drawLine(120f, 1230f, width - 120f, 1230f, dividerPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#71717A")
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText(
            "Scan with any UPI app • Generated with Sikka",
            width / 2f,
            1280f,
            footerPaint
        )

        return bitmap
    }

    fun shareCard(
        context: Context,
        payeeName: String,
        upiId: String,
        amount: String?,
        note: String?,
        qrBitmap: Bitmap
    ) {
        val cardBitmap = createCardBitmap(payeeName, upiId, amount, note, qrBitmap)
        val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val imageFile = File(shareDir, "sikka_payment_card.png")

        FileOutputStream(imageFile).use { out ->
            cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }

        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_TEXT, upiId)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Payment Card"))
    }

    fun saveCardToDevice(
        context: Context,
        payeeName: String,
        upiId: String,
        amount: String?,
        note: String?,
        qrBitmap: Bitmap
    ): Boolean {
        return try {
            val cardBitmap = createCardBitmap(payeeName, upiId, amount, note, qrBitmap)
            val filename = "Sikka_${System.currentTimeMillis()}.png"
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Sikka")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            } ?: return false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun saveCardAsPdf(
        context: Context,
        payeeName: String,
        upiId: String,
        amount: String?,
        note: String?,
        qrBitmap: Bitmap
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return try {
            val cardBitmap = createCardBitmap(payeeName, upiId, amount, note, qrBitmap)
            val filename = "Sikka_${System.currentTimeMillis()}.pdf"
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, filename)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                val pdfDocument = android.graphics.pdf.PdfDocument()
                val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(cardBitmap.width, cardBitmap.height, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                page.canvas.drawBitmap(cardBitmap, 0f, 0f, null)
                pdfDocument.finishPage(page)
                pdfDocument.writeTo(out)
                pdfDocument.close()
                out.flush()
            } ?: return false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
