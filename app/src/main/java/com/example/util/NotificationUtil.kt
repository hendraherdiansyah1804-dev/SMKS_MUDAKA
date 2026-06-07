package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.text.NumberFormat
import java.util.Locale

object NotificationUtil {

    private fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        return format.format(amount).replace("Rp", "Rp ").replace(",00", "")
    }

    /**
     * Formats SPP Billing Message in Professional Indonesian language.
     */
    fun createBillingMessage(
        parentName: String,
        studentName: String,
        nis: String,
        month: String,
        amount: Double,
        invoiceNo: String,
        vaNumber: String
    ): String {
        return """
                    Yth. Ibu/Bapak $parentName
                    Orang Tua/Wali dari siswa:
                    Siswa: $studentName ($nis)
                    
                    Diberitahukan bahwa terdapat tagihan pembayaran SPP bulanan sekolah untuk periode $month sebesar *${formatRupiah(amount)}*.
                    
                    No. Invoice: $invoiceNo
                    Metode Pembayaran (Virtual Account Bank):
                    *Bank BNI Virtual Account:* $vaNumber
                    
                    Mohon segera melakukan pelunasan sebelum akhir bulan berjalan. Abaikan pesan ini apabila Ibu/Bapak telah melakukan pembayaran.
                    
                    Jika membutuhkan bantuan, silakan hubungi Staff TU Keuangan Sekolah.
                    Terima kasih atas perhatian dan kerja sama Ibu/Bapak sekalian.
                    
                    Regard,
                    *Tata Usaha (TU) Keuangan Sekolah*
               """.trimIndent()
    }

    /**
     * Formats SPP Payment Receipt Confirmation Message.
     */
    fun createReceiptMessage(
        parentName: String,
        studentName: String,
        nis: String,
        month: String,
        amount: Double,
        invoiceNo: String,
        dateString: String,
        secCode: String
    ): String {
        return """
                    Yth. Ibu/Bapak $parentName
                    
                    Terima kasih atas pembayaran SPP untuk periode $month sebesar *${formatRupiah(amount)}* atas nama putra-putri Ibu/Bapak:
                    Siswa: $studentName ($nis)
                    
                    Pembayaran Berhasil Diverifikasi!
                    No. Invoice: $invoiceNo
                    Tanggal Bayar: $dateString
                    Kode Keamanan Transaksi: *$secCode* (Digital Encrypted Checksum)
                    
                    Kuitansi pembayaran digital (PDF) telah dicetak secara otomatis dan disimpan di dokumen tata usaha sekolah.
                    
                    Terima kasih atas kerja samanya demi kelancaran administrasi sekolah kita.
                    
                    Salam Hangat,
                    *Tata Usaha Keuangan Sekolah*
               """.trimIndent()
    }

    /**
     * Launcher function to directly dispatch Intent to WhatsApp on behalf of parents.
     */
    fun launchWhatsApp(context: Context, phone: String, message: String) {
        try {
            // Clean phone format: ensure international layout
            var cleanPhone = phone.replace("+", "").replace("-", "").replace(" ", "")
            if (cleanPhone.startsWith("0")) {
                cleanPhone = "62" + cleanPhone.substring(1)
            }
            if (cleanPhone.isEmpty()) {
                Toast.makeText(context, "No. HP Orang Tua tidak valid!", Toast.LENGTH_SHORT).show()
                return
            }

            val encodedMsg = Uri.encode(message)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=$encodedMsg")
                // Make sure it opens in a new task from outside activity context
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membuka WhatsApp. Silakan cek koneksi atau aplikasi WhatsApp anda.", Toast.LENGTH_LONG).show()
        }
    }
}
