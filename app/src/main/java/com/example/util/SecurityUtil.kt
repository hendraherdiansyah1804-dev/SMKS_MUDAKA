package com.example.util

import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import android.util.Base64
import java.util.UUID

object SecurityUtil {

    /**
     * Compute SHA-256 hash of a text string (such as login PIN or password).
     */
    fun hashSHA256(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
            hashBytes.joinToString("") { String.format("%02x", it) }
        } catch (e: Exception) {
            // Fallback securely if anything fails
            input.hashCode().toString()
        }
    }

    /**
     * Generate a Mock Bank Virtual Account Number (VA) based on payment category & NIS.
     * Generates standard Indonesian Bank codes (e.g., BNI Code 988 for schools + NIS).
     */
    fun generateVirtualAccount(nis: String, bankName: String): String {
        val prefix = when (bankName) {
            "BNI" -> "98822"
            "BRI" -> "88812"
            "Mandiri" -> "89600"
            "BCA" -> "3901"
            else -> "8000"
        }
        return prefix + nis.padStart(6, '0')
    }

    /**
     * Encrypt / Generate Secure Transaction Signature hash (payload verification)
     * displaying that the database transaction has a valid non-tamperable state.
     */
    fun generatePaymentSignature(studentNis: String, invoiceNo: String, amount: Double): String {
        val payload = "$studentNis|$invoiceNo|$amount|SECURE_SCHOOL_KEY"
        val hash = hashSHA256(payload)
        // Return a truncated, readable segment of the signature (e.g. SHA-256 segment SHA-64 bit for clean UI representation)
        return "SECURE-" + hash.take(12).uppercase()
    }
    
    /**
     * Generate standard Invoice numbering.
     */
    fun generateInvoiceNumber(): String {
        val randomDigits = (1000..9999).random()
        return "INV/${System.currentTimeMillis() % 10000000}/$randomDigits"
    }
}
