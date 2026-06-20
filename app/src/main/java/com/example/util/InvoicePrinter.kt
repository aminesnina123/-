package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.Invoice
import com.example.data.InvoiceItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoicePrinter {

    fun printInvoice(context: Context, invoice: Invoice, items: List<InvoiceItem>, lang: AppLanguage = AppLanguage.ENGLISH) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            return
        }

        val jobName = "Invoice_#${invoice.id}"
        val webView = WebView(context)
        
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
            }
        }

        val htmlContent = generateHtml(invoice, items, lang)
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
    }

    private fun generateHtml(invoice: Invoice, items: List<InvoiceItem>, lang: AppLanguage): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val dateString = sdf.format(Date(invoice.timestamp))
        val currencySymbol = "$"

        // Setup translation fields for localized printout
        val isRtl = lang.isRtl
        val titleText = when (lang) {
            AppLanguage.ARABIC -> "فاتورة بيع"
            AppLanguage.FRENCH -> "FACTURE DE VENTE"
            AppLanguage.ENGLISH -> "SALES INVOICE"
        }
        val subtextApp = when (lang) {
            AppLanguage.ARABIC -> "تطبيق المبيعات والفواتير"
            AppLanguage.FRENCH -> "Application de Vente & Facturation"
            AppLanguage.ENGLISH -> "Sales & Invoicing Application"
        }
        val invoiceNoLabel = when (lang) {
            AppLanguage.ARABIC -> "رقم الفاتورة"
            AppLanguage.FRENCH -> "N° de facture"
            AppLanguage.ENGLISH -> "Invoice No"
        }
        val invoicedToLabel = when (lang) {
            AppLanguage.ARABIC -> "فاتورة إلى:"
            AppLanguage.FRENCH -> "Facturé à :"
            AppLanguage.ENGLISH -> "Invoiced To:"
        }
        val walkInText = when (lang) {
            AppLanguage.ARABIC -> "عميل عابر"
            AppLanguage.FRENCH -> "Client occasionnel"
            AppLanguage.ENGLISH -> "Walk-in Customer"
        }
        val dateLabel = when (lang) {
            AppLanguage.ARABIC -> "التاريخ:"
            AppLanguage.FRENCH -> "Date :"
            AppLanguage.ENGLISH -> "Date:"
        }
        val statusLabel = when (lang) {
            AppLanguage.ARABIC -> "الحالة: مدفوعة"
            AppLanguage.FRENCH -> "Statut : PAYÉ"
            AppLanguage.ENGLISH -> "Status: PAID"
        }
        // Table Columns
        val colNo = when (lang) {
            AppLanguage.ARABIC -> "الرقم"
            AppLanguage.FRENCH -> "N°"
            AppLanguage.ENGLISH -> "S.No"
        }
        val colName = when (lang) {
            AppLanguage.ARABIC -> "اسم المنتج"
            AppLanguage.FRENCH -> "Nom du produit"
            AppLanguage.ENGLISH -> "Product Name"
        }
        val colPrice = when (lang) {
            AppLanguage.ARABIC -> "سعر الوحدة"
            AppLanguage.FRENCH -> "Prix unitaire"
            AppLanguage.ENGLISH -> "Unit Price"
        }
        val colQty = when (lang) {
            AppLanguage.ARABIC -> "الكمية"
            AppLanguage.FRENCH -> "Qté"
            AppLanguage.ENGLISH -> "Qty"
        }
        val colSubtotal = when (lang) {
            AppLanguage.ARABIC -> "المجموع الفرعي"
            AppLanguage.FRENCH -> "Sous-total"
            AppLanguage.ENGLISH -> "Subtotal"
        }
        val grandTotalLabel = when (lang) {
            AppLanguage.ARABIC -> "المجموع الإجمالي:"
            AppLanguage.FRENCH -> "Total général :"
            AppLanguage.ENGLISH -> "Grand Total:"
        }
        val locationStampLabel = when (lang) {
            AppLanguage.ARABIC -> "طابع المعاملة الجغرافي (GPS):"
            AppLanguage.FRENCH -> "Localisation géographique de la vente (GPS) :"
            AppLanguage.ENGLISH -> "Transaction Location Stamp (GPS):"
        }
        val thankYouMsg = when (lang) {
            AppLanguage.ARABIC -> "شكرًا لتعاملكم معنا ولسرقة ثقتكم الدائمة!"
            AppLanguage.FRENCH -> "Merci pour votre confiance !"
            AppLanguage.ENGLISH -> "Thank you for your business!"
        }

        val itemsRows = StringBuilder()
        var grandTotal = 0.0
        items.forEachIndexed { index, item ->
            val subtotal = item.sellingPrice * item.quantity
            grandTotal += subtotal
            itemsRows.append("""
                <tr>
                    <td>${index + 1}</td>
                    <td>${item.productName}</td>
                    <td class="text-right">$currencySymbol${String.format(Locale.US, "%.2f", item.sellingPrice)}</td>
                    <td class="text-center">${item.quantity}</td>
                    <td class="text-right">$currencySymbol${String.format(Locale.US, "%.2f", subtotal)}</td>
                </tr>
            """.trimIndent())
        }

        val locationText = if (invoice.latitude != null && invoice.longitude != null) {
            "Lat: ${String.format(Locale.US, "%.5f", invoice.latitude)}, Lng: ${String.format(Locale.US, "%.5f", invoice.longitude)}"
        } else {
            "N/A"
        }

        val isRtlClass = if (isRtl) "rtl" else ""

        return """
            <!DOCTYPE html>
            <html lang="${lang.code}">
            <head>
                <meta charset="utf-8">
                <title>Invoice #${invoice.id}</title>
                <style>
                    body {
                        font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
                        color: #333;
                        margin: 20px;
                        font-size: 14px;
                        line-height: 1.4;
                    }
                    .rtl {
                        direction: rtl;
                        text-align: right;
                    }
                    .header {
                        border-bottom: 2px solid #2C3E50;
                        padding-bottom: 15px;
                        margin-bottom: 20px;
                    }
                    .header-title {
                        font-size: 24px;
                        margin: 0;
                        color: #2C3E50;
                        font-weight: bold;
                    }
                    .info-table {
                        width: 100%;
                        margin-bottom: 30px;
                        border-collapse: collapse;
                    }
                    .info-table td {
                        padding: 4px 0;
                        vertical-align: top;
                    }
                    .product-table {
                        width: 100%;
                        border-collapse: collapse;
                        margin-bottom: 300px;
                        margin-bottom: 40px;
                    }
                    .product-table th {
                        background-color: #2C3E50;
                        color: white;
                        text-align: left;
                        padding: 10px;
                        font-size: 13px;
                    }
                    .rtl .product-table th {
                        text-align: right;
                    }
                    .product-table td {
                        padding: 10px;
                        border-bottom: 1px solid #ddd;
                        font-size: 13px;
                    }
                    .text-right {
                        text-align: right;
                    }
                    .rtl .text-right {
                        text-align: left;
                    }
                    .text-center {
                        text-align: center;
                    }
                    .total-box {
                        width: 100%;
                        border-top: 2px solid #2C3E50;
                        padding-top: 15px;
                        text-align: right;
                        font-size: 18px;
                        font-weight: bold;
                        color: #2C3E50;
                    }
                    .rtl .total-box {
                        text-align: left;
                    }
                    .location-section {
                        margin-top: 40px;
                        padding: 10px;
                        background-color: #F8F9F9;
                        border-left: 4px solid #BDC3C7;
                        border-right: ${if (isRtl) "4px solid #BDC3C7" else "none"};
                        border-left: ${if (isRtl) "none" else "4px solid #BDC3C7"};
                        font-size: 11px;
                        color: #7F8C8D;
                    }
                    .footer {
                        margin-top: 50px;
                        text-align: center;
                        font-size: 12px;
                        color: #7F8C8D;
                    }
                </style>
            </head>
            <body class="$isRtlClass">
                <div class="header">
                    <table style="width: 100%;">
                        <tr>
                            <td class="${if (isRtl) "text-right" else ""}">
                                <h1 class="header-title">$titleText</h1>
                                <span style="font-size: 12px; color: #7F8C8D;">$subtextApp</span>
                            </td>
                            <td class="${if (isRtl) "" else "text-right"}" style="vertical-align: bottom;">
                                <strong style="font-size: 14px;">$invoiceNoLabel: #${String.format(Locale.US, "%06d", invoice.id)}</strong>
                            </td>
                        </tr>
                    </table>
                </div>

                <table class="info-table">
                    <tr>
                        <td style="width: 50%;">
                            <strong>$invoicedToLabel</strong><br>
                            ${if (invoice.customerName.isNotBlank()) invoice.customerName else walkInText}<br>
                        </td>
                        <td class="${if (isRtl) "" else "text-right"}" style="width: 50%;">
                            <strong>$dateLabel</strong> $dateString<br>
                            <strong>$statusLabel</strong><br>
                        </td>
                    </tr>
                </table>

                <table class="product-table">
                    <thead>
                        <tr>
                            <th style="width: 8%;">${colNo}</th>
                            <th style="width: 52%;">${colName}</th>
                            <th style="width: 15%;" class="text-right">${colPrice}</th>
                            <th style="width: 10%;" class="text-center">${colQty}</th>
                            <th style="width: 15%;" class="text-right">${colSubtotal}</th>
                        </tr>
                    </thead>
                    <tbody>
                        $itemsRows
                    </tbody>
                </table>

                <div class="total-box">
                    $grandTotalLabel $currencySymbol${String.format(Locale.US, "%.2f", grandTotal)}
                </div>

                <div class="location-section">
                    <strong>$locationStampLabel</strong> $locationText
                </div>

                <div class="footer">
                    $thankYouMsg
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}
