package com.example.dairyfarm.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.dairyfarm.data.entities.ExpenseEntry
import com.example.dairyfarm.data.entities.IncomeEntry
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {
    
    fun exportToPdfAndShare(
        context: Context,
        totalIncome: Double,
        totalExpense: Double,
        netProfit: Double,
        incomeList: List<IncomeEntry>,
        expenseList: List<ExpenseEntry>
    ) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        
        val canvas: Canvas = page.canvas
        val paint = Paint()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        
        var yPosition = 50f
        
        // Header
        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("Dairy Farm Transaction Report", 50f, yPosition, paint)
        yPosition += 40f
        
        // Recommendation logic (same as UI)
        val recommendation = when {
            totalExpense > totalIncome -> "Warning: Expenses exceed income. Review labor and fodder costs."
            totalExpense > 0 && totalIncome / totalExpense < 1.5 -> "Tip: Consider optimizing feed costs to increase profit margin."
            totalIncome > 50000 -> "Stable income detected. Maybe it's time to invest in better quality breeds?"
            else -> "Keep monitoring your daily yields and expenses for better insights."
        }

        paint.textSize = 14f
        paint.isFakeBoldText = false
        paint.color = Color.DKGRAY
        canvas.drawText("Generated on: ${dateFormat.format(Date())}", 50f, yPosition, paint)
        yPosition += 30f

        paint.color = Color.rgb(0, 100, 0)
        paint.isFakeBoldText = true
        canvas.drawText("Recommendation: $recommendation", 50f, yPosition, paint)
        yPosition += 50f
        
        // Summary
        paint.color = Color.BLACK
        paint.textSize = 18f
        canvas.drawText("Financial Summary", 50f, yPosition, paint)
        yPosition += 30f
        
        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Total Income: Rs. %.2f".format(totalIncome), 50f, yPosition, paint)
        yPosition += 25f
        canvas.drawText("Total Expense: Rs. %.2f".format(totalExpense), 50f, yPosition, paint)
        yPosition += 25f
        paint.color = if (netProfit >= 0) Color.rgb(0, 128, 0) else Color.RED
        canvas.drawText("Net Profit/Loss: Rs. %.2f".format(netProfit), 50f, yPosition, paint)
        yPosition += 50f
        
        // Income List
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        paint.textSize = 16f
        canvas.drawText("Income Transactions", 50f, yPosition, paint)
        yPosition += 30f
        
        paint.textSize = 12f
        paint.isFakeBoldText = false
        incomeList.take(10).forEach { income ->
            canvas.drawText("${dateFormat.format(Date(income.date))}: ${income.liters}L @ Rs.${income.pricePerLiter} = Rs.${income.totalAmount}", 70f, yPosition, paint)
            yPosition += 20f
        }
        if (incomeList.size > 10) {
            canvas.drawText("... and ${incomeList.size - 10} more", 70f, yPosition, paint)
            yPosition += 20f
        }
        
        yPosition += 30f
        
        // Expenses List
        paint.isFakeBoldText = true
        paint.textSize = 16f
        canvas.drawText("Expense Transactions", 50f, yPosition, paint)
        yPosition += 30f
        
        paint.textSize = 12f
        paint.isFakeBoldText = false
        expenseList.take(10).forEach { expense ->
            canvas.drawText("${dateFormat.format(Date(expense.date))}: ${expense.category} - Rs.${expense.amount} (${expense.notes})", 70f, yPosition, paint)
            yPosition += 20f
        }
        if (expenseList.size > 10) {
            canvas.drawText("... and ${expenseList.size - 10} more", 70f, yPosition, paint)
            yPosition += 20f
        }
        
        document.finishPage(page)
        
        try {
            val fileDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val file = File(fileDir, "DairyFarm_Report_${System.currentTimeMillis()}.pdf")
            document.writeTo(FileOutputStream(file))
            document.close()
            Toast.makeText(context, "PDF Report Generated: ${file.name}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to generate report", Toast.LENGTH_SHORT).show()
        }
    }
}
