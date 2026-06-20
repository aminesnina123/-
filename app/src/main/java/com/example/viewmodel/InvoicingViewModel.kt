package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.AppLanguage
import com.example.util.LocationTracker
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class DraftItem(
    val product: Product,
    val quantity: Int
)

data class DailyStats(
    val dateString: String,
    val timestamp: Long,
    val totalSales: Double,
    val totalCost: Double,
    val totalProfit: Double,
    val invoiceCount: Int
)

class InvoicingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: InvoicingRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = InvoicingRepository(database.invoicingDao())
    }

    // --- State Observables ---
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerDebts: StateFlow<List<CustomerDebt>> = repository.allDebts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDebt: StateFlow<Double> = repository.totalDebt
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val invoices: StateFlow<List<Invoice>> = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Language State
    private val _appLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    fun setAppLanguage(language: AppLanguage) {
        _appLanguage.value = language
    }

    // In-Memory Draft Invoice State
    private val _draftCustomerName = MutableStateFlow("")
    val draftCustomerName: StateFlow<String> = _draftCustomerName.asStateFlow()

    private val _draftItems = MutableStateFlow<List<DraftItem>>(emptyList())
    val draftItems: StateFlow<List<DraftItem>> = _draftItems.asStateFlow()

    fun updateDraftCustomerName(name: String) {
        _draftCustomerName.value = name
    }

    fun addProductToDraft(product: Product, quantity: Int) {
        val list = _draftItems.value.toMutableList()
        val index = list.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            val existing = list[index]
            list[index] = existing.copy(product = product, quantity = existing.quantity + quantity)
        } else {
            list.add(DraftItem(product, quantity))
        }
        _draftItems.value = list
    }

    fun updateDraftItemQuantity(product: Product, quantity: Int) {
        if (quantity <= 0) {
            _draftItems.value = _draftItems.value.filterNot { it.product.id == product.id }
        } else {
            _draftItems.value = _draftItems.value.map {
                if (it.product.id == product.id) it.copy(quantity = quantity) else it
            }
        }
    }

    fun clearDraft() {
        _draftCustomerName.value = ""
        _draftItems.value = emptyList()
    }

    // --- Database Operations ---
    fun saveProduct(name: String, sellingPrice: Double, costPrice: Double) {
        viewModelScope.launch {
            repository.insertProduct(Product(name = name, sellingPrice = sellingPrice, costPrice = costPrice))
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun recordDebt(customerName: String, amount: Double, notes: String) {
        viewModelScope.launch {
            repository.insertDebt(CustomerDebt(customerName = customerName, amount = amount, notes = notes))
        }
    }

    fun payDebt(debt: CustomerDebt, paymentAmount: Double) {
        viewModelScope.launch {
            if (paymentAmount >= debt.amount) {
                repository.deleteDebt(debt)
            } else {
                repository.updateDebt(debt.copy(amount = debt.amount - paymentAmount))
            }
        }
    }

    fun deleteDebt(debt: CustomerDebt) {
        viewModelScope.launch {
            repository.deleteDebt(debt)
        }
    }

    // --- Invoice Saving Block with Location Stamp ---
    fun submitInvoice(onSuccess: (Invoice, List<InvoiceItem>) -> Unit, onFailure: (String) -> Unit) {
        val currentItemsList = _draftItems.value
        if (currentItemsList.isEmpty()) {
            onFailure("No items in invoice")
            return
        }

        viewModelScope.launch {
            try {
                // Try to capture location GPS stamps safely
                val location = LocationTracker.getCurrentLocation(getApplication())
                val lat = location?.latitude
                val lng = location?.longitude
                val locName = if (lat != null && lng != null) "GPS Tagged" else null

                val totalSales = currentItemsList.sumOf { it.product.sellingPrice * it.quantity }
                val totalCost = currentItemsList.sumOf { it.product.costPrice * it.quantity }

                val invoice = Invoice(
                    customerName = _draftCustomerName.value.trim(),
                    totalAmount = totalSales,
                    totalCost = totalCost,
                    latitude = lat,
                    longitude = lng,
                    locationName = locName
                )

                val items = currentItemsList.map { draft ->
                    InvoiceItem(
                        invoiceId = 0, // Assigned by Dao Transaction
                        productId = draft.product.id,
                        productName = draft.product.name,
                        quantity = draft.quantity,
                        sellingPrice = draft.product.sellingPrice,
                        costPrice = draft.product.costPrice
                    )
                }

                repository.insertInvoiceWithItems(invoice, items)
                
                // Fetch the newly compiled invoices to get the actual auto-assigned database ID
                // We will quickly find the latest invoice matching this total amount and timestamp
                val allInvoiceSnap = repository.allInvoices.first()
                val savedInvoice = allInvoiceSnap.firstOrNull { 
                    it.customerName == invoice.customerName && 
                    Math.abs(it.totalAmount - invoice.totalAmount) < 0.01 
                } ?: invoice

                // Clear draft
                clearDraft()
                onSuccess(savedInvoice, items)
            } catch (e: Exception) {
                Log.e("ViewModel", "Invoice submission failed", e)
                onFailure(e.localizedMessage ?: "Unknown error saving invoice")
            }
        }
    }

    // Live Query for items of a completed invoice
    fun getItemsForInvoice(invoiceId: Int): Flow<List<InvoiceItem>> {
        return repository.getItemsForInvoice(invoiceId)
    }

    // --- Analytical Sales and Daily Profit Calculation Flow ---
    val dailyProfitStats: StateFlow<List<DailyStats>> = repository.allInvoices
        .map { invoiceList ->
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            // Group invoices by date string
            val grouped = invoiceList.groupBy { 
                sdf.format(Date(it.timestamp)) 
            }

            grouped.map { (dateString, invoicesForDay) ->
                val totalSales = invoicesForDay.sumOf { it.totalAmount }
                val totalCost = invoicesForDay.sumOf { it.totalCost }
                val totalProfit = totalSales - totalCost
                val count = invoicesForDay.size
                
                // Use the first invoice's timestamp to help with sorting
                val dateStamp = invoicesForDay.firstOrNull()?.timestamp ?: 0L

                DailyStats(
                    dateString = dateString,
                    timestamp = dateStamp,
                    totalSales = totalSales,
                    totalCost = totalCost,
                    totalProfit = totalProfit,
                    invoiceCount = count
                )
            }.sortedByDescending { it.dateString }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5005), emptyList())
}
