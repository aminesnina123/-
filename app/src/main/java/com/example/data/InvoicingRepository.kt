package com.example.data

import kotlinx.coroutines.flow.Flow

class InvoicingRepository(private val invoicingDao: InvoicingDao) {

    val allProducts: Flow<List<Product>> = invoicingDao.getAllProducts()
    val allDebts: Flow<List<CustomerDebt>> = invoicingDao.getAllDebts()
    val totalDebt: Flow<Double?> = invoicingDao.getTotalDebtFlow()
    val allInvoices: Flow<List<Invoice>> = invoicingDao.getAllInvoices()
    val allInvoiceItems: Flow<List<InvoiceItem>> = invoicingDao.getAllInvoiceItems()

    suspend fun insertProduct(product: Product) = invoicingDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = invoicingDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = invoicingDao.deleteProduct(product)
    suspend fun getProductById(id: Int) = invoicingDao.getProductById(id)

    suspend fun insertDebt(debt: CustomerDebt) = invoicingDao.insertDebt(debt)
    suspend fun updateDebt(debt: CustomerDebt) = invoicingDao.updateDebt(debt)
    suspend fun deleteDebt(debt: CustomerDebt) = invoicingDao.deleteDebt(debt)
    suspend fun deleteDebtById(id: Int) = invoicingDao.deleteDebtById(id)

    suspend fun insertInvoiceWithItems(invoice: Invoice, items: List<InvoiceItem>) =
        invoicingDao.insertInvoiceWithItems(invoice, items)

    suspend fun deleteInvoiceWithItems(invoiceId: Int) =
        invoicingDao.deleteInvoiceWithItems(invoiceId)

    fun getItemsForInvoice(invoiceId: Int): Flow<List<InvoiceItem>> =
        invoicingDao.getItemsForInvoice(invoiceId)
}
