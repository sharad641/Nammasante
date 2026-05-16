package com.example.nammasantheledger11.utils

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.nammasantheledger11.R
import com.example.nammasantheledger11.data.Transaction
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    fun generateCustomerReport(
        context: Context,
        customerName: String,
        customerMobile: String,
        transactions: List<Transaction>
    ): Uri? {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()

        // Page info (A4 size: 595 x 842 points)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Header
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = 24f
        titlePaint.color = context.getColor(R.color.colorPrimary)
        canvas.drawText(context.getString(R.string.app_name), 40f, 60f, titlePaint)

        paint.textSize = 14f
        paint.color = Color.BLACK
        canvas.drawText("Customer Report: $customerName", 40f, 90f, paint)
        canvas.drawText("Mobile: $customerMobile", 40f, 110f, paint)
        canvas.drawText("Date: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}", 40f, 130f, paint)

        // Horizontal Line
        paint.strokeWidth = 2f
        canvas.drawLine(40f, 150f, 555f, 150f, paint)

        // Table Header
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Date", 40f, 180f, paint)
        canvas.drawText("Type", 150f, 180f, paint)
        canvas.drawText("Details", 250f, 180f, paint)
        canvas.drawText("Amount", 480f, 180f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var yPos = 210f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        var totalCredit = 0.0
        var totalPayment = 0.0

        for (transaction in transactions) {
            if (yPos > 780f) {
                pdfDocument.finishPage(page)
                // In a real app, you'd handle multiple pages here. 
                // For simplicity, we'll stick to one page or stop.
                break 
            }

            canvas.drawText(dateFormat.format(Date(transaction.date)), 40f, yPos, paint)
            
            val typeStr = if (transaction.type == "CREDIT") "GAVE" else "GOT"
            canvas.drawText(typeStr, 150f, yPos, paint)
            
            val notes = transaction.notes ?: "-"
            val displayNotes = if (notes.length > 20) notes.substring(0, 17) + "..." else notes
            canvas.drawText(displayNotes, 250f, yPos, paint)
            
            val amountStr = String.format(Locale.getDefault(), "₹%.2f", transaction.amount)
            canvas.drawText(amountStr, 480f, yPos, paint)

            if (transaction.type == "CREDIT") totalCredit += transaction.amount else totalPayment += transaction.amount
            yPos += 30f
        }

        // Summary at the bottom
        yPos += 20f
        canvas.drawLine(40f, yPos, 555f, yPos, paint)
        yPos += 30f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Total Credit: ₹${String.format(Locale.getDefault(), "%.2f", totalCredit)}", 40f, yPos, paint)
        yPos += 25f
        canvas.drawText("Total Received: ₹${String.format(Locale.getDefault(), "%.2f", totalPayment)}", 40f, yPos, paint)
        yPos += 25f
        paint.color = context.getColor(if (totalCredit >= totalPayment) R.color.credit_red else R.color.payment_green)
        canvas.drawText("Net Balance: ₹${String.format(Locale.getDefault(), "%.2f", totalCredit - totalPayment)}", 40f, yPos, paint)

        pdfDocument.finishPage(page)

        val fileName = "Statement_${customerName.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val file = File(context.cacheDir, fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            pdfDocument.close()
        }

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}
