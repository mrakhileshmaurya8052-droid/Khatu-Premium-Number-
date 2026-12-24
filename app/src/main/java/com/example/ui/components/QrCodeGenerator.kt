package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QrCodeGenerator {
    fun buildUpiUri(
        upiId: String,
        merchantName: String,
        amountInr: Int,
        note: String,
    ): String {
        val pa = Uri.encode(upiId.trim().ifBlank { "khatupremium@upi" })
        val pn = Uri.encode(merchantName.trim().ifBlank { "Khatu Premium Number" })
        val tn = Uri.encode(note.trim().ifBlank { "Virtual Number" })
        val am = if (amountInr > 0) "&am=$amountInr" else ""
        return "upi://pay?pa=$pa&pn=$pn$am&cu=INR&tn=$tn"
    }

    fun generateQrBitmap(content: String, sizePx: Int = 640): ImageBitmap? {
        return runCatching {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2,
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix.get(x, y)) {
                        Color.rgb(7, 9, 15) // Crisp obsidian dark modules
                    } else {
                        Color.WHITE
                    }
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }.asImageBitmap()
        }.getOrNull()
    }
}
