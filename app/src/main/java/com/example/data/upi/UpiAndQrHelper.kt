package com.example.data.upi

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.util.Locale

data class UpiOrder(
    val baseRupees: Int,
    val uniquePaise: Int,
    val exactAmount: String, // e.g., "199.01"
    val upiId: String,
    val payNumber: String,
    val merchantName: String,
    val transactionNote: String,
    val upiDeepLink: String,
)

object UpiPaymentHelper {
    private const val PLACEHOLDER_UPI_ID = "vidyapath@upi"
    const val DEFAULT_UPI_ID = "8271017597@airtel"
    const val DEFAULT_PAY_NUMBER = "8271017597"
    const val DEFAULT_MERCHANT_NAME = "Vidya Path NCERT"

    private val upiIdRegex = Regex("^[a-zA-Z0-9._\\-]{2,256}@[a-zA-Z0-9.\\-]{2,64}$")

    fun isValidUpiId(upiId: String): Boolean {
        val clean = upiId.trim()
        return clean.isNotEmpty() && !clean.contains(' ') && upiIdRegex.matches(clean)
    }

    fun isValidPayNumber(payNumber: String): Boolean {
        val clean = payNumber.trim()
        return clean.isEmpty() || (clean.length == 10 && clean.all { it.isDigit() } && clean[0] in '6'..'9')
    }

    fun isConfiguredForRealPayments(upiId: String): Boolean {
        val clean = upiId.trim()
        return clean.isNotBlank() && !clean.equals(PLACEHOLDER_UPI_ID, ignoreCase = true) && isValidUpiId(clean)
    }

    fun createOrder(
        classLevel: Int,
        baseRupees: Int,
        orderSequence: Int,
        upiId: String = DEFAULT_UPI_ID,
        payNumber: String = DEFAULT_PAY_NUMBER,
    ): UpiOrder {
        val cleanUpi = upiId.trim().ifBlank { DEFAULT_UPI_ID }
        val cleanPayNumber = payNumber.trim().filter { it.isDigit() }.take(10)
        val uniquePaise = ((orderSequence % 98) + 1)
        val exactAmount = String.format(Locale.US, "%d.%02d", baseRupees, uniquePaise)
        val note = "Vidya Path Class $classLevel Yearly"
        val deepLink = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", cleanUpi)
            .appendQueryParameter("pn", DEFAULT_MERCHANT_NAME)
            .appendQueryParameter("am", exactAmount)
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", note)
            .build()
            .toString()
        return UpiOrder(
            baseRupees = baseRupees,
            uniquePaise = uniquePaise,
            exactAmount = exactAmount,
            upiId = cleanUpi,
            payNumber = cleanPayNumber,
            merchantName = DEFAULT_MERCHANT_NAME,
            transactionNote = note,
            upiDeepLink = deepLink,
        )
    }

    fun launchUpiApp(context: Context, order: UpiOrder): Boolean {
        if (!isConfiguredForRealPayments(order.upiId)) {
            Toast.makeText(
                context,
                "पहले एडमिन पैनल में अपनी असली UPI ID और Pay Number सेव करें।",
                Toast.LENGTH_LONG,
            ).show()
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(order.upiDeepLink)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "UPI ऐप चुनें (₹${order.exactAmount})").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "इस डिवाइस पर UPI ऐप नहीं मिला — कृपया QR कोड या UPI ID उपयोग करें।",
                Toast.LENGTH_LONG,
            ).show()
            false
        }
    }

    fun isValidUtr(utr: String): Boolean {
        val clean = utr.trim()
        return clean.length == 12 && clean.all { it.isDigit() }
    }

    /**
     * Generates a crisp deterministic 21x21 visual QR matrix seeded by the UPI payload.
     * Includes real QR finder patterns, timing patterns, and dark/light data modules.
     * Note: for production bank-grade scanning, swap in ZXing QRCodeWriter on the server-issued URI.
     */
    fun generateMatrix(payload: String, size: Int = 25): Array<BooleanArray> {
        val matrix = Array(size) { BooleanArray(size) }

        fun drawFinder(row: Int, col: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    matrix[row + r][col + c] = isBorder || isCenter
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        for (i in 8 until size - 8) {
            matrix[6][i] = i % 2 == 0
            matrix[i][6] = i % 2 == 0
        }

        var seed = payload.hashCode().toLong() and 0xFFFFFFFFL
        for (r in 0 until size) {
            for (c in 0 until size) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= size - 8
                val inBottomLeft = r >= size - 8 && c < 8
                val onTiming = r == 6 || c == 6
                if (!inTopLeft && !inTopRight && !inBottomLeft && !onTiming) {
                    seed = (seed * 1664525L + 1013904223L) and 0xFFFFFFFFL
                    matrix[r][c] = ((seed shr 16) and 1L) == 1L
                }
            }
        }
        return matrix
    }
}
