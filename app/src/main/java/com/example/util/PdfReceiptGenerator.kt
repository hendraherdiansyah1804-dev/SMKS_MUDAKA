package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReceiptGenerator {

    private fun formatRupiah(amount: Double): String {
        return NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            .format(amount)
            .replace("Rp", "Rp ")
            .replace(",00", "")
    }

    /**
     * Generates a real PDF kuitansi for school SPP payment and triggers an open/share Intent.
     */
    fun createAndOpenReceiptPdf(
        context: Context,
        studentName: String,
        studentNis: String,
        grade: String,
        month: String,
        amount: Double,
        invoiceNo: String,
        dateMillis: Long,
        bankRef: String?,
        securityCode: String,
        operatorName: String
    ) {
        val pdfDocument = PdfDocument()
        
        // Define clean dimensions for standard transaction voucher (width/height in units/points, 1 inch = 72 points)
        // Let's use 380pt width, 550pt height (perfect receipt proportion)
        val pageInfo = PdfDocument.PageInfo.Builder(380, 550, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paintText = Paint()
        val paintLine = Paint()
        val paintStamp = Paint()

        // 1. Draw border background
        paintLine.color = Color.parseColor("#E0E0E0")
        paintLine.strokeWidth = 2f
        paintLine.style = Paint.Style.STROKE
        canvas.drawRect(8f, 8f, 372f, 542f, paintLine)

        // Draw primary header color bar
        paintLine.style = Paint.Style.FILL
        paintLine.color = Color.parseColor("#FF5722") // Orange color accent of the school
        canvas.drawRect(8f, 8f, 372f, 25f, paintLine)

        // 2. Header School Details
        paintText.isAntiAlias = true
        paintText.color = Color.BLACK
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paintText.textSize = 13f
        paintText.textAlign = Paint.Align.CENTER
        canvas.drawText("SMK MUHAMMADIYAH 2 KADUNGORA", 190f, 48f, paintText)

        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paintText.textSize = 8.5f
        paintText.color = Color.DKGRAY
        canvas.drawText("Bidang Teknologi & Kesehatan - Garut, Jawa Barat", 190f, 63f, paintText)
        canvas.drawText("Telp: (0262) 123456 | Email: info@smkmudaka.sch.id", 190f, 75f, paintText)

        // Decorative horizontal separator
        paintLine.color = Color.BLACK
        paintLine.strokeWidth = 1.2f
        canvas.drawLine(20f, 86f, 360f, 86f, paintLine)
        paintLine.strokeWidth = 0.5f
        canvas.drawLine(20f, 89f, 360f, 89f, paintLine)

        // 3. Document Title
        paintText.color = Color.parseColor("#2196F3") // Blue title
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paintText.textSize = 11f
        canvas.drawText("KUITANSI PEMBAYARAN RESMI (SPP)", 190f, 110f, paintText)

        // 4. Secure Transaction Indicators
        paintText.textAlign = Paint.Align.LEFT
        paintText.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        paintText.textSize = 7f
        paintText.color = Color.GRAY
        canvas.drawText("DIGITAL SECURITY CODE: $securityCode", 25f, 130f, paintText)
        
        val dateString = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale("id", "ID")).format(Date(dateMillis))
        canvas.drawText("TANGGAL CETAK: $dateString", 25f, 140f, paintText)

        // 5. Payment Attributes
        paintLine.color = Color.parseColor("#F5F5F5")
        paintLine.style = Paint.Style.FILL
        canvas.drawRect(20f, 150f, 360f, 370f, paintLine) // Gray card box

        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paintText.textSize = 9.5f
        paintText.color = Color.BLACK

        var currentY = 175f
        val lineSpacing = 22f

        // Draw fields helper
        val fields = listOf(
            "No. Invoice" to invoiceNo,
            "NIS Siswa" to studentNis,
            "Nama Siswa" to studentName,
            "Kelas / Jurusan" to grade,
            "Periode Bayar" to month,
            "Metode Bayar" to (bankRef ?: "Kas Tunai Sekolah"),
            "Status Kelulusan" to "LUNAS (VERIFIED)"
        )

        for ((label, valText) in fields) {
            paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(label, 30f, currentY, paintText)
            
            paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            if (label == "Status Kelulusan") {
                paintText.color = Color.parseColor("#4CAF50") // Green for Paid
                paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            } else {
                paintText.color = Color.BLACK
            }
            canvas.drawText(": $valText", 130f, currentY, paintText)
            currentY += lineSpacing
        }

        // Draw divider
        paintLine.color = Color.parseColor("#BDBDBD")
        canvas.drawLine(30f, 318f, 350f, 318f, paintLine)

        // Draw Big Nominal
        paintText.color = Color.parseColor("#E65100") // Deep Orange
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paintText.textSize = 14f
        canvas.drawText("NOMINAL", 30f, 345f, paintText)
        canvas.drawText(": " + formatRupiah(amount), 130f, 345f, paintText)

        // 6. Signatures and Stamp Block
        // "LUNAS" stamp graphic
        paintStamp.color = Color.argb(45, 76, 175, 80) // Translucent green (Alpha: 45)
        paintStamp.style = Paint.Style.FILL_AND_STROKE
        val stampRect = RectF(35f, 395f, 145f, 435f)
        canvas.drawRoundRect(stampRect, 8f, 8f, paintStamp)

        paintStamp.color = Color.parseColor("#4CAF50") // Solid theme green
        paintStamp.textSize = 13f
        paintStamp.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paintStamp.style = Paint.Style.FILL
        canvas.drawText("LUNAS", 90f, 420f, paintStamp) // Center of rounded rect

        // Admin signature details
        paintText.color = Color.BLACK
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paintText.textSize = 8.5f
        canvas.drawText("Penerima Staf TU,", 240f, 395f, paintText)
        
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paintText.isUnderlineText = true
        canvas.drawText(operatorName, 240f, 445f, paintText)
        paintText.isUnderlineText = false
        
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        paintText.color = Color.GRAY
        canvas.drawText("Staf Adkeu Sekolah", 240f, 457f, paintText)

        // Footer disclaimer
        paintText.textAlign = Paint.Align.CENTER
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paintText.textSize = 7.5f
        paintText.color = Color.DKGRAY
        canvas.drawText("Simpan kuitansi cetak ini secara baik sebagai bukti transaksi SPP sah.", 190f, 495f, paintText)
        canvas.drawText("Sistem Keuangan SMK Muhammadiyah 2 Kadungora - Sikeu TU Cloud", 190f, 508f, paintText)

        pdfDocument.finishPage(page)

        // 7. Save PDF File to cache so we can share it
        val pdfDir = File(context.cacheDir, "receipts")
        if (!pdfDir.exists()) {
            pdfDir.mkdirs()
        }
        val cleanInvoiceName = invoiceNo.replace("/", "_")
        val file = File(pdfDir, "Receipt_$cleanInvoiceName.pdf")

        try {
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            fos.close()
            pdfDocument.close()

            // 8. Open Intent and Share PDF via standard android chooser
            val fileUri: Uri = FileProvider.getUriForFile(
                context,
                "com.aistudio.keuangansekolah.fntu.fileprovider",
                file
            )

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            // Fallback to share intent if view intent can't be resolved cleanly
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "Kuitansi Pembayaran SPP - $studentName")
                putExtra(Intent.EXTRA_TEXT, "Kuitansi Pembayaran SPP Resmi No $invoiceNo atas nama $studentName.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Kuitansi Pembayaran SPP").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            Toast.makeText(context, "Kuitansi PDF Berhasil Dibuat: ${file.name}", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            pdfDocument.close()
            Toast.makeText(context, "Gagal mecetak kuitansi PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
}
