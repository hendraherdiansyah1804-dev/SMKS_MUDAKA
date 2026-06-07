package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.CashTx
import com.example.data.Payment
import java.io.File
import java.io.FileWriter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExportUtil {

    private fun formatRupiah(amount: Double): String {
        return NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            .format(amount)
            .replace("Rp", "Rp ")
            .replace(",00", "")
    }

    private fun formatDate(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale("id", "ID")).format(Date(millis))
    }

    /**
     * Exports SPP Payment database items to a Microsoft Excel-compatible CSV file.
     */
    fun exportPaymentsToExcel(context: Context, payments: List<Payment>) {
        if (payments.isEmpty()) {
            Toast.makeText(context, "Tidak ada data untuk di-ekspor!", Toast.LENGTH_SHORT).show()
            return
        }

        val csvDir = File(context.cacheDir, "exports")
        if (!csvDir.exists()) {
            csvDir.mkdirs()
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(csvDir, "Laporan_Audit_SPP_$timestamp.csv")

        try {
            val writer = FileWriter(file)
            
            // Excel UTF-8 BOM so Indonesian characters and symbols display correctly
            writer.write('\ufeff'.code)

            // Header Row
            writer.write("ID Transaksi,No Invoice,NIS Siswa,Nama Siswa,Bulan Periode,Tipe Pembayaran,Nominal SPP,Tanggal Pembayaran,Status,Referensi Bank,Kode Keamanan Enkripsi\n")

            // Data Rows
            for (p in payments) {
                val bankRefText = p.bankRef ?: "Tunai Sekolah"
                val statusText = if (p.isPaid) "LUNAS (VERIFIED)" else "BELUM BAYAR"
                val secureCode = p.encryptPayload ?: "N/A"
                val line = "${p.id},\"${p.invoiceNumber}\",\"${p.studentNis}\",\"${p.studentName}\",\"${p.month}\",\"$bankRefText\",${p.amount},\"${formatDate(p.dateMillis)}\",\"$statusText\",\"$bankRefText\",\"$secureCode\"\n"
                writer.write(line)
            }

            writer.flush()
            writer.close()

            // Trigger Share Chooser
            shareReportFile(context, file, "Laporan_Audit_SPP_$timestamp.csv")

        } catch (e: Exception) {
            Toast.makeText(context, "Gagal ekspor excel: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    /**
     * Exports General Cash Flow transactions to a Microsoft Excel-compatible CSV file.
     */
    fun exportCashFlowToExcel(context: Context, transactions: List<CashTx>) {
        if (transactions.isEmpty()) {
            Toast.makeText(context, "Tidak ada data kas untuk di-ekspor!", Toast.LENGTH_SHORT).show()
            return
        }

        val csvDir = File(context.cacheDir, "exports")
        if (!csvDir.exists()) {
            csvDir.mkdirs()
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(csvDir, "Laporan_Audit_Kas_Sekolah_$timestamp.csv")

        try {
            val writer = FileWriter(file)
            writer.write('\ufeff'.code) // UTF-8 BOM

            // Header Row
            writer.write("ID Transaksi,Jenis Arus Kas,Kategori,Nominal Deskripsi,Tanggal Transaksi,Catatan Keterangan,Operator Staf\n")

            // Data Rows
            for (tx in transactions) {
                val flowType = if (tx.type == "INCOME") "PENDAPATAN (MASUK)" else "PENGELUARAN (KELUAR)"
                val line = "${tx.id},\"$flowType\",\"${tx.category}\",${tx.amount},\"${formatDate(tx.dateMillis)}\",\"${tx.description}\",\"${tx.operatorName}\"\n"
                writer.write(line)
            }

            writer.flush()
            writer.close()

            // Trigger Share Chooser
            shareReportFile(context, file, "Laporan_Audit_Kas_Sekolah_$timestamp.csv")

        } catch (e: Exception) {
            Toast.makeText(context, "Gagal ekspor: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun shareReportFile(context: Context, file: File, displayName: String) {
        try {
            val fileUri: Uri = FileProvider.getUriForFile(
                context,
                "com.aistudio.keuangansekolah.fntu.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/comma-separated-values"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Audit Finansial Sekolah: $displayName")
                putExtra(Intent.EXTRA_TEXT, "Laporan audit ekspor otomatis MS Excel untuk tata usaha sekolah.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Ekspor Laporan Audit Excel").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Toast.makeText(context, "Laporan audit excel berhasil dibuat: $displayName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membagikan berkas: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}
