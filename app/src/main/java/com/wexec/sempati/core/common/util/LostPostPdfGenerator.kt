package com.wexec.sempati.core.common.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.wexec.sempati.core.common.model.PetDto
import com.wexec.sempati.feature.main.discovery.component.data.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LostPostPdfGenerator {

    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    suspend fun createAndSavePdf(
        context: Context,
        title: String,
        postType: String,
        themeColor: Int,
        pets: List<PetDto>,
        description: String,
        petImageBitmap: Bitmap?,
        petProfileBitmaps: List<Bitmap>,
        postLink: String,
        downloadLink: String
    ) {
        withContext(Dispatchers.IO) {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)

            drawPdfContent(
                canvas = page.canvas,
                width = PAGE_WIDTH,
                height = PAGE_HEIGHT,
                title = title,
                postType = postType,
                themeColor = themeColor,
                pets = pets,
                description = description,
                petImageBitmap = petImageBitmap,
                petProfileBitmaps = petProfileBitmaps,
                postLink = postLink,
                downloadLink = downloadLink
            )

            pdfDocument.finishPage(page)
            savePdfToStorage(
                context,
                pdfDocument,
                if (pets.isNotEmpty()) pets.first().name ?: "Adsiz" else "Adsiz"
            )
        }
    }

    fun drawPdfContent(
        canvas: Canvas,
        width: Int,
        height: Int,
        title: String,
        postType: String,
        themeColor: Int,
        pets: List<PetDto>,
        description: String,
        petImageBitmap: Bitmap?,
        petProfileBitmaps: List<Bitmap>,
        postLink: String,
        downloadLink: String
    ) {
        canvas.drawColor(Color.WHITE)

        val paint = Paint()

        paint.color = themeColor
        canvas.drawRect(0f, 0f, width.toFloat(), 120f, paint)

        paint.color = Color.WHITE
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("Sempati", 30f, 40f, paint)

        paint.textSize = 12f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Kayıp & Sahiplendirme Ağı", 30f, 60f, paint)

        val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(date, width - 30f, 40f, paint)

        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 36f
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
        canvas.drawText(title, width / 2f, 95f, paint)

        // --- 2. FOTOĞRAF IZGARASI (GRID - Daha Küçük Kareler) ---
        var currentY = 150f
        val pageMargin = 80f
        val availableWidth = width - (pageMargin * 2)
        val gap = 15f

        val imagesToDraw = if (petProfileBitmaps.isNotEmpty()) {
            petProfileBitmaps
        } else if (petImageBitmap != null) {
            listOf(petImageBitmap)
        } else {
            emptyList()
        }

        if (imagesToDraw.isNotEmpty()) {
            val count = imagesToDraw.size

            when (count) {
                1 -> {
                    val bmp = imagesToDraw[0]
                    val targetWidth = 320
                    val scaledBitmap = scaleBitmapKeepAspect(bmp, targetWidth)
                    val xPos = (width - scaledBitmap.width) / 2f
                    drawBitmapWithBorder(canvas, scaledBitmap, xPos, currentY)
                    currentY += scaledBitmap.height + 25f
                }

                2, 3 -> {
                    val itemWidth = (availableWidth - (gap * (count - 1))) / count
                    val itemHeight = itemWidth
                    var xPos = pageMargin

                    imagesToDraw.forEach { bmp ->
                        val squareBmp =
                            centerCropAndScale(bmp, itemWidth.toInt(), itemHeight.toInt())
                        drawBitmapWithBorder(canvas, squareBmp, xPos, currentY)
                        xPos += itemWidth + gap
                    }
                    currentY += itemHeight + 25f
                }

                else -> {
                    val gridImages = imagesToDraw.take(4)
                    val itemWidth = (availableWidth - gap) / 2
                    val itemHeight = itemWidth

                    var xPos = pageMargin
                    gridImages.take(2).forEach { bmp ->
                        val squareBmp =
                            centerCropAndScale(bmp, itemWidth.toInt(), itemHeight.toInt())
                        drawBitmapWithBorder(canvas, squareBmp, xPos, currentY)
                        xPos += itemWidth + gap
                    }

                    currentY += itemHeight + gap
                    xPos = pageMargin
                    if (gridImages.size > 2) {
                        gridImages.subList(2, gridImages.size).forEach { bmp ->
                            val squareBmp =
                                centerCropAndScale(bmp, itemWidth.toInt(), itemHeight.toInt())
                            drawBitmapWithBorder(canvas, squareBmp, xPos, currentY)
                            xPos += itemWidth + gap
                        }
                    }
                    currentY += itemHeight + 25f
                }
            }
        } else {

            paint.color = Color.LTGRAY
            paint.style = Paint.Style.FILL
            val rect = RectF(100f, currentY, width - 100f, currentY + 150f)
            canvas.drawRect(rect, paint)

            paint.color = Color.BLACK
            paint.textSize = 16f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Görsel Bulunamadı", width / 2f, currentY + 80f, paint)
            currentY += 180f
        }

        // --- 3. DETAYLAR ---
        paint.color = Color.BLACK
        paint.textAlign = Paint.Align.CENTER

        val nameText = if (pets.isNotEmpty()) {
            pets.joinToString(" & ") { it.name?.uppercase() ?: "" }
        } else {
            "SEVİMLİ DOSTUMUZ"
        }

        paint.textSize = 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(nameText, width / 2f, currentY, paint)
        currentY += 30f

        val detailText = when {
            pets.isEmpty() -> ""
            pets.size == 1 -> {
                val p = pets.first()
                val breed = p.breed ?: "Belirsiz"
                val age = if (p.age != null) "${p.age} Yaş" else ""
                val gender = p.genus ?: ""
                listOf(breed, age, gender).filter { it.isNotEmpty() }.joinToString(" • ")
            }

            else -> {
                if (pets.all { it.breed == pets.first().breed }) {
                    "${pets.first().breed ?: ""} (Hepsi)"
                } else {
                    "Karma Cinsler"
                }
            }
        }

        if (detailText.isNotEmpty()) {
            paint.textSize = 16f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.DKGRAY
            canvas.drawText(detailText, width / 2f, currentY, paint)
            currentY += 40f
        } else {
            currentY += 10f
        }

        val footerStartY = height - 160f
        val maxDescY = footerStartY - 40f

        if (description.isNotEmpty()) {
            paint.color = Color.BLACK
            paint.textSize = 14f
            paint.typeface = Typeface.DEFAULT
            val textBounds = Rect()
            paint.getTextBounds("A", 0, 1, textBounds)
            val lineHeight = textBounds.height() + 10f

            val words = description.split(" ")
            var line = ""
            val maxLineWidth = 450f

            for (word in words) {
                if (currentY > maxDescY) {
                    canvas.drawText("...", width / 2f, currentY, paint)
                    break
                }
                val testLine = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(testLine) < maxLineWidth) {
                    line = testLine
                } else {
                    canvas.drawText(line, width / 2f, currentY, paint)
                    currentY += lineHeight
                    line = word
                }
            }
            if (line.isNotEmpty() && currentY <= maxDescY) {
                canvas.drawText(line, width / 2f, currentY, paint)
            }
        }

        val sloganY = footerStartY - 20f
        paint.color = themeColor
        paint.textSize = 18f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)

        val slogan = when (postType) {
            Post.PostType.LOST_POST.type -> "\"Görenler Lütfen İletişime Geçsin\""
            Post.PostType.ADOPTION_POST.type -> "\"Ömürlük Bir Yuva Arıyor\""
            Post.PostType.CARETAKER_REQUEST.type -> "\"Sevgi Dolu Bir Bakıcı Arıyor\""
            else -> "\"Sempati ile Paylaşıldı\""
        }
        canvas.drawText(slogan, width / 2f, sloganY, paint)

        paint.color = Color.LTGRAY
        paint.strokeWidth = 2f
        canvas.drawLine(50f, footerStartY, width - 50f, footerStartY, paint)

        val qrSize = 90
        val centerGap = 20f
        val centerX = width / 2f
        val qrY = footerStartY + 15f

        val leftQrX = centerX - centerGap - qrSize
        val qrPost = generateQrCode(postLink)
        if (qrPost != null) {
            val scaled = Bitmap.createScaledBitmap(qrPost, qrSize, qrSize, false)
            canvas.drawBitmap(scaled, leftQrX, qrY, null)
            paint.textAlign = Paint.Align.RIGHT
            paint.color = Color.BLACK
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = 12f
            canvas.drawText("İLAN DETAYI", leftQrX - 10f, qrY + 30f, paint)
            paint.typeface = Typeface.DEFAULT; paint.textSize = 10f; paint.color = Color.DKGRAY
            canvas.drawText("Detayları görmek için", leftQrX - 10f, qrY + 45f, paint)
            canvas.drawText("QR kodu okutun.", leftQrX - 10f, qrY + 60f, paint)
        }

        val rightQrX = centerX + centerGap
        val qrDownload = generateQrCode(downloadLink)
        if (qrDownload != null) {
            val scaled = Bitmap.createScaledBitmap(qrDownload, qrSize, qrSize, false)
            canvas.drawBitmap(scaled, rightQrX, qrY, null)
            paint.textAlign = Paint.Align.LEFT
            paint.color = themeColor
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = 12f
            canvas.drawText("UYGULAMAYI İNDİR", rightQrX + qrSize + 10f, qrY + 30f, paint)
            paint.typeface = Typeface.DEFAULT; paint.textSize = 10f; paint.color = Color.DKGRAY
            canvas.drawText("Sempati Ailesine", rightQrX + qrSize + 10f, qrY + 45f, paint)
            canvas.drawText("Katılmak için tıklayın.", rightQrX + qrSize + 10f, qrY + 60f, paint)
        }

        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.LTGRAY
        paint.textSize = 10f
        canvas.drawText("Sempati App © 2026", width / 2f, height - 10f, paint)
    }

    private fun drawBitmapWithBorder(canvas: Canvas, bitmap: Bitmap, x: Float, y: Float) {
        val paint = Paint()
        canvas.drawBitmap(bitmap, x, y, null)
        paint.style = Paint.Style.STROKE; paint.color = Color.DKGRAY; paint.strokeWidth = 2f
        canvas.drawRect(x, y, x + bitmap.width, y + bitmap.height, paint)
    }

    private fun scaleBitmapKeepAspect(bitmap: Bitmap, targetWidth: Int): Bitmap {
        val aspectRatio = bitmap.height.toFloat() / bitmap.width.toFloat()
        val targetHeight = (targetWidth * aspectRatio).toInt()
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private fun centerCropAndScale(bitmap: Bitmap, reqWidth: Int, reqHeight: Int): Bitmap {
        val scale: Float;
        val width = bitmap.width;
        val height = bitmap.height
        if (width * reqHeight > height * reqWidth) {
            scale = reqHeight.toFloat() / height.toFloat()
        } else {
            scale = reqWidth.toFloat() / width.toFloat()
        }
        val scaledWidth = (width * scale).toInt();
        val scaledHeight = (height * scale).toInt()
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        val x = (scaledWidth - reqWidth) / 2;
        val y = (scaledHeight - reqHeight) / 2
        val safeX = if (x >= 0) x else 0;
        val safeY = if (y >= 0) y else 0
        val safeWidth = if (safeX + reqWidth <= scaledWidth) reqWidth else scaledWidth - safeX
        val safeHeight = if (safeY + reqHeight <= scaledHeight) reqHeight else scaledHeight - safeY
        return Bitmap.createBitmap(scaledBitmap, safeX, safeY, safeWidth, safeHeight)
    }

    private fun generateQrCode(text: String): Bitmap? {
        try {
            val bitMatrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 512, 512);
            val w = bitMatrix.width;
            val h = bitMatrix.height;
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565); for (x in 0 until w) {
                for (y in 0 until h) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }; return bmp
        } catch (e: Exception) {
            return null
        }
    }

    private suspend fun savePdfToStorage(
        context: Context,
        pdfDocument: PdfDocument,
        petName: String
    ) {
        val fileName = "Sempati_Ilan_${
            petName.replace(
                Regex("[^a-zA-Z0-9]"),
                ""
            )
        }_${System.currentTimeMillis()}.pdf"
        withContext(Dispatchers.IO) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(
                            MediaStore.MediaColumns.DISPLAY_NAME,
                            fileName
                        ); put(
                        MediaStore.MediaColumns.MIME_TYPE,
                        "application/pdf"
                    ); put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    };
                    val uri = context.contentResolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        values
                    ); uri?.let {
                        context.contentResolver.openOutputStream(it)
                            ?.use { pdfDocument.writeTo(it) }
                    }
                } else {
                    val file = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        fileName
                    ); FileOutputStream(file).use { pdfDocument.writeTo(it) }
                }; pdfDocument.close(); withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "PDF Kaydedildi ✅",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                pdfDocument.close()
            }
        }
    }
}