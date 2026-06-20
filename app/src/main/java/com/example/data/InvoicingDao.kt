package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoicingDao {

    // --- Products ---
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): Product?


    // --- Customer Debts ---
    @Query("SELECT * FROM customer_debts ORDER BY date DESC")
    fun getAllDebts(): Flow<List<CustomerDebt>>

    @Query("SELECT SUM(amount) FROM customer_debts")
    fun getTotalDebtFlow(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: CustomerDebt)

    @Update
    suspend fun updateDebt(debt: CustomerDebt)

    @Delete
    suspend fun deleteDebt(debt: CustomerDebt)

    @Query("DELETE FROM customer_debts WHERE id = :id")
    suspend fun deleteDebtById(id: Int)


    // --- Invoices & Items ---
    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice): Long

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    fun getItemsForInvoice(invoiceId: Int): Flow<List<InvoiceItem>>

    @Query("SELECT * FROM invoice_items")
    fun getAllInvoiceItems(): Flow<List<InvoiceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItem(item: InvoiceItem)

    @Query("DELETE FROM invoices WHERE id = :invoiceId")
    suspend fun deleteInvoice(invoiceId: Int)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteInvoiceItems(invoiceId: Int)

    @Transaction
    suspend fun insertInvoiceWithItems(invoice: Invoice, items: List<InvoiceItem>) {
        val invoiceId = insertInvoice(invoice).toInt()
        items.forEach { item ->
            insertInvoiceItem(item.copy(invoiceId = invoiceId))
        }
    }

    @Transaction
    suspend fun deleteInvoiceWithItems(invoiceId: Int) {
        deleteInvoiceItems(invoiceId)
        deleteInvoice(invoiceId)
    }
}
