package com.wexec.sempati.core.common.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.wexec.sempati.core.common.model.PetDto

@Preview(name = "PDF Design Preview", device = Devices.PIXEL_4, showSystemUi = true)
@Composable
fun PdfDesignPreview() {

    val dummyPets = listOf(
        PetDto(1, "Pamuk", "Kedi", "Tekir", 2, null, true),
        PetDto(2, "Boncuk", "Kedi", "British", 3, null, true),
        PetDto(3, "Limon", "Kuş", "Muhabbet", 1, null, false),
        PetDto(4, "Zeytin", "Kedi", "Siyah", 4, null, true)
    )

    val allColors = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW)

    val dynamicBitmaps = dummyPets.mapIndexed { index, _ ->
        val color = allColors[index % allColors.size]
        createDummyBitmap(color)
    }

    val pdfWidth = 595
    val pdfHeight = 842
    val resultBitmap = Bitmap.createBitmap(pdfWidth, pdfHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(resultBitmap)

    LostPostPdfGenerator.drawPdfContent(
        canvas = canvas,
        width = pdfWidth,
        height = pdfHeight,
        title = "KAYIP ARANIYOR",
        postType = "LOST_POST",
        themeColor = android.graphics.Color.RED,
        pets = dummyPets,
        description = "Merhaba, kedim Pamuk kayboldu. Görenlerin acilen haber vermesini rica ediyorum. Çok uysaldır ama korkabilir.",
        petImageBitmap = null,
        petProfileBitmaps = dynamicBitmaps, // 🔥 Artık pet sayısıyla eşit sayıda resim gidiyor
        postLink = "sempati://test",
        downloadLink = "https://test.com"
    )

    Image(
        bitmap = resultBitmap.asImageBitmap(),
        contentDescription = "PDF Preview",
        modifier = Modifier.fillMaxSize()
    )
}

fun createDummyBitmap(color: Int): Bitmap {
    val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888) // Biraz büyüttüm kalite için
    val canvas = Canvas(bmp)
    canvas.drawColor(color)
    return bmp
}