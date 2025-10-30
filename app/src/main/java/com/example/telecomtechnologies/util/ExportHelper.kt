package com.example.telecomtechnologies.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.telecomtechnologies.data.model.ExpenseType
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.data.model.User
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

object ExportHelper {
    
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val fileDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    /**
     * Exporta transacciones a formato CSV
     */
    fun exportToCSV(
        context: Context,
        worker: User,
        transactions: List<Transaction>
    ): File? {
        return try {
            val fileName = "Reporte_${worker.name.replace(" ", "_")}_${fileDateFormat.format(Date())}.csv"
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            
            FileOutputStream(file).use { fos ->
                // Header
                val header = "Fecha,Tipo,Categoría,Monto,No. Transferencia/Factura,Descripción,Balance Después\n"
                fos.write(header.toByteArray())
                
                // Calcular balance progresivo
                var runningBalance = 0.0
                val sortedTransactions = transactions.sortedBy { it.timestamp }
                
                sortedTransactions.forEach { transaction ->
                    runningBalance += if (transaction.type == TransactionType.DEPOSIT) {
                        transaction.amount
                    } else {
                        -transaction.amount
                    }
                    
                    val row = buildString {
                        append("\"${dateFormat.format(Date(transaction.timestamp))}\",")
                        append("\"${if (transaction.type == TransactionType.DEPOSIT) "Depósito" else "Gasto"}\",")
                        append("\"${transaction.expenseType?.displayName ?: "N/A"}\",")
                        append("\"${transaction.amount}\",")
                        append("\"${transaction.invoiceNumber.ifBlank { "N/A" }}\",")
                        append("\"${transaction.description.ifBlank { "N/A" }}\",")
                        append("\"${runningBalance}\"")
                        append("\n")
                    }
                    fos.write(row.toByteArray())
                }
                
                // Resumen
                val totalDeposits = transactions.filter { it.type == TransactionType.DEPOSIT }.sumOf { it.amount }
                val totalExpenses = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                
                fos.write("\n".toByteArray())
                fos.write("RESUMEN\n".toByteArray())
                fos.write("\"Total Depositado\",\"${totalDeposits}\"\n".toByteArray())
                fos.write("\"Total Gastado\",\"${totalExpenses}\"\n".toByteArray())
                fos.write("\"Balance Actual\",\"${worker.balance}\"\n".toByteArray())
            }
            
            println("✅ CSV exportado: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            println("❌ Error al exportar CSV: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    /**
     * Exporta transacciones a formato PDF con gráficos y análisis por categoría
     */
    fun exportToPDF(
        context: Context,
        worker: User,
        transactions: List<Transaction>
    ): File? {
        return try {
            val fileName = "Reporte_${worker.name.replace(" ", "_")}_${fileDateFormat.format(Date())}.pdf"
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            var pageNumber = 1
            
            // Calcular datos
            val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
            val totalExpenses = expenses.sumOf { it.amount }
            val totalDeposits = transactions.filter { it.type == TransactionType.DEPOSIT }.sumOf { it.amount }
            
            // Agrupar por categoría
            val expensesByCategory = expenses.groupBy { it.expenseType }
            val categoryTotals = expensesByCategory.mapValues { it.value.sumOf { tx -> tx.amount } }
            
            // ========== PÁGINA 1: Resumen y Gráfico ==========
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var yPos = drawHeader(canvas, worker, pageNumber)
            
            // Resumen General
            yPos = drawGeneralSummary(canvas, yPos, totalDeposits, totalExpenses, worker.balance)
            
            // Gráfico de Pastel
            if (categoryTotals.isNotEmpty()) {
                yPos += 20f
                yPos = drawPieChart(canvas, yPos, categoryTotals, totalExpenses)
            }
            
            // Resumen por Categorías (tabla)
            yPos += 30f
            yPos = drawCategorySummary(canvas, yPos, categoryTotals, totalExpenses)
            
            canvas.drawText("Página $pageNumber", 500f, 820f, createPaint(10f))
            pdfDocument.finishPage(page)
            
            // ========== PÁGINAS 2+: Tablas por Categoría ==========
            for ((category, categoryTransactions) in expensesByCategory) {
                pageNumber++
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPos = 50f
                
                yPos = drawCategoryDetail(
                    canvas,
                    yPos,
                    category,
                    categoryTransactions,
                    categoryTotals[category] ?: 0.0
                )
                
                canvas.drawText("Página $pageNumber", 500f, 820f, createPaint(10f))
                pdfDocument.finishPage(page)
            }
            
            // ========== ÚLTIMA PÁGINA: Todas las Transacciones ==========
            pageNumber++
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPos = 50f
            
            canvas.drawText("LISTADO COMPLETO DE TRANSACCIONES", 50f, yPos, createPaint(16f, true))
            yPos += 25f
            
            // Encabezados
            canvas.drawText("Fecha", 50f, yPos, createPaint(10f, true))
            canvas.drawText("Tipo", 130f, yPos, createPaint(10f, true))
            canvas.drawText("Categoría", 220f, yPos, createPaint(10f, true))
            canvas.drawText("Monto", 350f, yPos, createPaint(10f, true))
            canvas.drawText("No. Factura", 450f, yPos, createPaint(10f, true))
            yPos += 15f
            canvas.drawLine(50f, yPos, 545f, yPos, createPaint(1f))
            yPos += 15f
            
            val sortedTx = transactions.sortedByDescending { it.timestamp }
            for (tx in sortedTx) {
                if (yPos > 780f) {
                    canvas.drawText("Página $pageNumber", 500f, 820f, createPaint(10f))
                    pdfDocument.finishPage(page)
                    pageNumber++
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPos = 50f
                    
                    // Re-dibujar encabezados
                    canvas.drawText("Fecha", 50f, yPos, createPaint(10f, true))
                    canvas.drawText("Tipo", 130f, yPos, createPaint(10f, true))
                    canvas.drawText("Categoría", 220f, yPos, createPaint(10f, true))
                    canvas.drawText("Monto", 350f, yPos, createPaint(10f, true))
                    canvas.drawText("No. Factura", 450f, yPos, createPaint(10f, true))
                    yPos += 15f
                    canvas.drawLine(50f, yPos, 545f, yPos, createPaint(1f))
                    yPos += 15f
                }
                
                val date = dateFormat.format(Date(tx.timestamp)).substring(0, 10)
                val type = when (tx.type) {
                    TransactionType.DEPOSIT -> "Depósito"
                    TransactionType.EXPENSE -> "Gasto"
                    TransactionType.BALANCE_FORWARD -> "Balance"
                }
                val category = tx.expenseType?.displayName?.substring(0, minOf(10, tx.expenseType?.displayName?.length ?: 0)) ?: "-"
                val amount = "${if (tx.type == TransactionType.DEPOSIT) "+" else if (tx.type == TransactionType.EXPENSE) "-" else ""}${currencyFormat.format(tx.amount)}"
                val invoice = tx.invoiceNumber.take(10).ifBlank { "-" }
                
                canvas.drawText(date, 50f, yPos, createPaint(9f))
                canvas.drawText(type, 130f, yPos, createPaint(9f))
                canvas.drawText(category, 220f, yPos, createPaint(9f))
                canvas.drawText(amount, 350f, yPos, createPaint(9f))
                canvas.drawText(invoice, 450f, yPos, createPaint(9f))
                yPos += 16f
            }
            
            canvas.drawText("Página $pageNumber", 500f, 820f, createPaint(10f))
            pdfDocument.finishPage(page)
            
            // Guardar el PDF
            FileOutputStream(file).use { fos ->
                pdfDocument.writeTo(fos)
            }
            
            pdfDocument.close()
            
            println("✅ PDF exportado: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            println("❌ Error al exportar PDF: ${e.message}")
            e.printStackTrace()
            null
        }
    }
    
    // ========== FUNCIONES AUXILIARES PARA PDF ==========
    
    private fun createPaint(size: Float, bold: Boolean = false): Paint {
        return Paint().apply {
            textSize = size
            isFakeBoldText = bold
            isAntiAlias = true
        }
    }
    
    private fun drawHeader(canvas: Canvas, worker: User, pageNumber: Int): Float {
        var y = 50f
        
        // Título
        canvas.drawText("REPORTE DE GASTOS", 50f, y, createPaint(20f, true))
        y += 30f
        
        // Información del trabajador
        canvas.drawText("Trabajador: ${worker.name}", 50f, y, createPaint(12f))
        y += 18f
        canvas.drawText("Email: ${worker.email}", 50f, y, createPaint(10f))
        y += 18f
        canvas.drawText("Fecha de Reporte: ${dateFormat.format(Date())}", 50f, y, createPaint(10f))
        y += 25f
        
        // Línea separadora
        canvas.drawLine(50f, y, 545f, y, createPaint(1f))
        y += 20f
        
        return y
    }
    
    private fun drawGeneralSummary(
        canvas: Canvas,
        startY: Float,
        totalDeposits: Double,
        totalExpenses: Double,
        balance: Double
    ): Float {
        var y = startY
        
        canvas.drawText("RESUMEN GENERAL", 50f, y, createPaint(16f, true))
        y += 25f
        
        // Cuadros de resumen
        val boxWidth = 160f
        val boxHeight = 60f
        val spacing = 10f
        
        // Box 1: Depositado
        val paint1 = Paint().apply {
            color = Color.parseColor("#4CAF50")
            style = Paint.Style.FILL
        }
        canvas.drawRect(50f, y, 50f + boxWidth, y + boxHeight, paint1)
        canvas.drawText("Total Depositado", 60f, y + 20f, createPaint(10f))
        canvas.drawText(currencyFormat.format(totalDeposits), 60f, y + 45f, createPaint(14f, true))
        
        // Box 2: Gastado
        val paint2 = Paint().apply {
            color = Color.parseColor("#F44336")
            style = Paint.Style.FILL
        }
        canvas.drawRect(50f + boxWidth + spacing, y, 50f + 2*boxWidth + spacing, y + boxHeight, paint2)
        canvas.drawText("Total Gastado", 60f + boxWidth + spacing, y + 20f, createPaint(10f))
        canvas.drawText(currencyFormat.format(totalExpenses), 60f + boxWidth + spacing, y + 45f, createPaint(14f, true))
        
        // Box 3: Balance
        val paint3 = Paint().apply {
            color = if (balance >= 0) Color.parseColor("#2196F3") else Color.parseColor("#FF9800")
            style = Paint.Style.FILL
        }
        canvas.drawRect(50f + 2*(boxWidth + spacing), y, 50f + 3*boxWidth + 2*spacing, y + boxHeight, paint3)
        canvas.drawText("Balance Actual", 60f + 2*(boxWidth + spacing), y + 20f, createPaint(10f))
        canvas.drawText(currencyFormat.format(balance), 60f + 2*(boxWidth + spacing), y + 45f, createPaint(14f, true))
        
        y += boxHeight + 10f
        
        return y
    }
    
    private fun drawPieChart(
        canvas: Canvas,
        startY: Float,
        categoryTotals: Map<ExpenseType?, Double>,
        totalExpenses: Double
    ): Float {
        var y = startY
        
        canvas.drawText("DISTRIBUCIÓN POR CATEGORÍA", 50f, y, createPaint(16f, true))
        y += 25f
        
        // Dibujar gráfico de pastel
        val centerX = 200f
        val centerY = y + 100f
        val radius = 80f
        
        val colors = listOf(
            Color.parseColor("#FF6384"),
            Color.parseColor("#36A2EB"),
            Color.parseColor("#FFCE56"),
            Color.parseColor("#4BC0C0"),
            Color.parseColor("#9966FF"),
            Color.parseColor("#FF9F40"),
            Color.parseColor("#FF6384"),
            Color.parseColor("#C9CBCF")
        )
        
        var startAngle = -90f
        
        val rectF = RectF(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )
        
        // Dibujar secciones del gráfico
        val categoryList = categoryTotals.toList()
        for (i in categoryList.indices) {
            val (category, amount) = categoryList[i]
            val percentage = (amount / totalExpenses) * 100.0
            val angle = (percentage / 100.0 * 360.0).toFloat()
            
            val arcPaint = Paint().apply {
                color = colors[i % colors.size]
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            
            canvas.drawArc(rectF, startAngle, angle, true, arcPaint)
            startAngle += angle
        }
        
        // Leyenda
        var legendY = y + 20f
        val legendX = 320f
        
        for (i in categoryList.indices) {
            val (category, amount) = categoryList[i]
            val percentage = (amount / totalExpenses) * 100
            
            // Cuadro de color
            val colorPaint = Paint().apply {
                color = colors[i % colors.size]
                style = Paint.Style.FILL
            }
            canvas.drawRect(legendX, legendY, legendX + 15f, legendY + 15f, colorPaint)
            
            // Texto
            val categoryName = category?.displayName ?: "Otros"
            val text = "$categoryName: ${"%.1f".format(percentage)}%"
            canvas.drawText(text, legendX + 20f, legendY + 12f, createPaint(10f))
            canvas.drawText(currencyFormat.format(amount), legendX + 20f, legendY + 25f, createPaint(9f))
            
            legendY += 35f
        }
        
        y += 220f
        
        return y
    }
    
    private fun drawCategorySummary(
        canvas: Canvas,
        startY: Float,
        categoryTotals: Map<ExpenseType?, Double>,
        totalExpenses: Double
    ): Float {
        var y = startY
        
        canvas.drawText("RESUMEN POR CATEGORÍA", 50f, y, createPaint(14f, true))
        y += 20f
        
        // Encabezados
        canvas.drawText("Categoría", 50f, y, createPaint(10f, true))
        canvas.drawText("Monto", 250f, y, createPaint(10f, true))
        canvas.drawText("Porcentaje", 400f, y, createPaint(10f, true))
        y += 15f
        canvas.drawLine(50f, y, 545f, y, createPaint(1f))
        y += 15f
        
        categoryTotals.toList().sortedByDescending { it.second }.forEach { (category, amount) ->
            val percentage = (amount / totalExpenses) * 100
            val categoryName = category?.displayName ?: "Otros"
            
            canvas.drawText(categoryName, 50f, y, createPaint(11f))
            canvas.drawText(currencyFormat.format(amount), 250f, y, createPaint(11f))
            canvas.drawText("${"%.1f".format(percentage)}%", 400f, y, createPaint(11f))
            y += 18f
        }
        
        y += 10f
        canvas.drawLine(50f, y, 545f, y, createPaint(1f))
        
        return y
    }
    
    private fun drawCategoryDetail(
        canvas: Canvas,
        startY: Float,
        category: ExpenseType?,
        categoryTransactions: List<Transaction>,
        total: Double
    ): Float {
        var y = startY
        
        val categoryName = category?.displayName ?: "Otros"
        
        // Título de la categoría
        canvas.drawText("DETALLE: $categoryName".uppercase(), 50f, y, createPaint(16f, true))
        y += 20f
        canvas.drawText("Total: ${currencyFormat.format(total)}", 50f, y, createPaint(12f))
        y += 20f
        canvas.drawText("Transacciones: ${categoryTransactions.size}", 50f, y, createPaint(12f))
        y += 30f
        
        canvas.drawLine(50f, y, 545f, y, createPaint(1f))
        y += 15f
        
        // Encabezados
        canvas.drawText("Fecha", 50f, y, createPaint(10f, true))
        canvas.drawText("Factura", 150f, y, createPaint(10f, true))
        canvas.drawText("Descripción", 250f, y, createPaint(10f, true))
        canvas.drawText("Monto", 450f, y, createPaint(10f, true))
        y += 15f
        canvas.drawLine(50f, y, 545f, y, createPaint(1f))
        y += 15f
        
        // Transacciones ordenadas por fecha
        categoryTransactions.sortedByDescending { it.timestamp }.forEach { tx ->
            if (y > 780f) return y // Evitar overflow
            
            val date = dateFormat.format(Date(tx.timestamp)).substring(0, 10)
            val invoice = tx.invoiceNumber.ifBlank { "-" }
            val desc = if (tx.description.length > 20) 
                tx.description.substring(0, 17) + "..." 
            else 
                tx.description.ifBlank { "-" }
            
            canvas.drawText(date, 50f, y, createPaint(10f))
            canvas.drawText(invoice, 150f, y, createPaint(10f))
            canvas.drawText(desc, 250f, y, createPaint(10f))
            canvas.drawText(currencyFormat.format(tx.amount), 450f, y, createPaint(10f))
            y += 18f
        }
        
        return y
    }
    
    /**
     * Comparte el archivo exportado
     */
    fun shareFile(context: Context, file: File, mimeType: String = "*/*") {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Compartir reporte"))
        } catch (e: Exception) {
            println("❌ Error al compartir archivo: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * Abre el archivo con una aplicación externa
     */
    fun openFile(context: Context, file: File, mimeType: String = "*/*") {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Abrir con"))
        } catch (e: Exception) {
            println("❌ Error al abrir archivo: ${e.message}")
            e.printStackTrace()
        }
    }
}

