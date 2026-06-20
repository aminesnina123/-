package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CustomerDebt
import com.example.data.Invoice
import com.example.data.InvoiceItem
import com.example.data.Product
import com.example.util.InvoicePrinter
import com.example.util.LocationTracker
import com.example.util.AppLanguage
import com.example.util.Translations
import com.example.viewmodel.DailyStats
import com.example.viewmodel.DraftItem
import com.example.viewmodel.InvoicingViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: InvoicingViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    var langMenuExpanded by remember { mutableStateOf(false) }

    var currentTab by remember { mutableStateOf(0) }
    
    // Permission tracking state
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        hasLocationPermission = fineGranted || coarseGranted
    }

    // Launch location permission check dynamically on first load
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides (if (currentLang.isRtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr)
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = Translations.get("app_title", currentLang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(
                                onClick = { langMenuExpanded = true },
                                modifier = Modifier.testTag("lang_selector_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = Translations.get("select_language", currentLang)
                                )
                            }
                            DropdownMenu(
                                expanded = langMenuExpanded,
                                onDismissRequest = { langMenuExpanded = false }
                            ) {
                                AppLanguage.values().forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(text = lang.displayName) },
                                        onClick = {
                                            viewModel.setAppLanguage(lang)
                                            langMenuExpanded = false
                                        },
                                        modifier = Modifier.testTag("lang_option_${lang.code}")
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(Icons.Default.Receipt, contentDescription = "Invoices") },
                        label = { Text(Translations.get("tab_sales", currentLang)) },
                        modifier = Modifier.testTag("nav_sales_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(Icons.Default.ShoppingBag, contentDescription = "Products") },
                        label = { Text(Translations.get("tab_products", currentLang)) },
                        modifier = Modifier.testTag("nav_products_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        icon = { Icon(Icons.Default.People, contentDescription = "Debts") },
                        label = { Text(Translations.get("tab_debts", currentLang)) },
                        modifier = Modifier.testTag("nav_debts_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == 3,
                        onClick = { currentTab = 3 },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "Reports") },
                        label = { Text(Translations.get("tab_reports", currentLang)) },
                        modifier = Modifier.testTag("nav_reports_tab")
                    )
                }
            }
        ) { innerPadding ->
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
            },
            label = "tab_switch_animation",
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) { tabIndex ->
            when (tabIndex) {
                0 -> SalesTabScreen(viewModel, hasLocationPermission, requestPermission = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                })
                1 -> ProductsTabScreen(viewModel)
                2 -> DebtsTabScreen(viewModel)
                3 -> ReportsTabScreen(viewModel, hasLocationPermission)
            }
        }
    }
}
}

// ==========================================
// 1. SALES & INVOICES TAB
// ==========================================
@Composable
fun SalesTabScreen(
    viewModel: InvoicingViewModel,
    hasLocationPermission: Boolean,
    requestPermission: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val products by viewModel.products.collectAsStateWithLifecycle()
    val draftCustomerName by viewModel.draftCustomerName.collectAsStateWithLifecycle()
    val draftItems by viewModel.draftItems.collectAsStateWithLifecycle()
    val pastInvoices by viewModel.invoices.collectAsStateWithLifecycle()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()

    var isSubmitting by remember { mutableStateOf(false) }

    // Dynamic Draft Row Input States
    var inputItemName by remember { mutableStateOf("") }
    var inputItemPrice by remember { mutableStateOf("") }
    var inputItemQty by remember { mutableStateOf("1") }
    var autocompleteExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Level Save & Print Invoice Action Button (أول التطبيق)
        item {
            val invoiceTotal = draftItems.sumOf { it.product.sellingPrice * it.quantity }
            Button(
                onClick = {
                    if (isSubmitting) return@Button
                    if (draftItems.isEmpty()) {
                        Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "السلة فارغة! أضف منتجات أولاً" else "Draft is empty! Add products first", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isSubmitting = true
                    viewModel.submitInvoice(
                        onSuccess = { createdInvoice, savedItems ->
                            isSubmitting = false
                            Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "تم حفظ الفاتورة بنجاح!" else "Invoice saved successfully!", Toast.LENGTH_SHORT).show()
                            InvoicePrinter.printInvoice(context, createdInvoice, savedItems, currentLang)
                        },
                        onFailure = { error ->
                            isSubmitting = false
                            Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("button_submit_and_print_top"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = Translations.get("save_print_invoice", currentLang)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = Translations.get("save_print_invoice", currentLang) + " ($${String.format(Locale.US, "%.2f", invoiceTotal)})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // 2. Physical Style Invoice Card Container
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("invoice_builder_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Invoice Header with Receipt Icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = Translations.get("new_invoice_draft", currentLang),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "DRAFT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Customer Name Section (Top of Invoice Card - اسم الزبون من الأعلى)
                    Text(
                        text = if (currentLang == AppLanguage.ARABIC) "اسم الزبون" else "Customer Name",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftCustomerName,
                        onValueChange = { viewModel.updateDraftCustomerName(it) },
                        label = { Text(Translations.get("input_customer_name_opt", currentLang)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_customer_name"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, null) }
                    )

                    // Dashed perforation line separator
                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp).padding(vertical = 4.dp)) {
                        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                        drawLine(
                            color = Color.LightGray,
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                            strokeWidth = 2f,
                            pathEffect = pathEffect
                        )
                    }

                    // Draft Items Table
                    if (draftItems.isNotEmpty()) {
                        Text(
                            text = Translations.get("draft_cart_details", currentLang),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        draftItems.forEach { draft ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = draft.product.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${draft.quantity} x $${String.format(Locale.US, "%.2f", draft.product.sellingPrice)}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", draft.product.sellingPrice * draft.quantity)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )

                                    IconButton(
                                        onClick = { viewModel.updateDraftItemQuantity(draft.product, 0) },
                                        modifier = Modifier.testTag("delete_draft_item_${draft.product.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = Translations.get("remove_item", currentLang),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp).padding(vertical = 4.dp)) {
                            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                            drawLine(
                                color = Color.LightGray,
                                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                                strokeWidth = 2f,
                                pathEffect = pathEffect
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Translations.get("draft_empty", currentLang),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 3. Infinite product entry rows (عند إضافة سلعة تظهر خانة لإضافة سلعة أخرى)
                    Text(
                        text = if (currentLang == AppLanguage.ARABIC) "إضافة سلعة جديدة للفاتورة" else "Add Item to Invoice",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Autocomplete Product Field
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = inputItemName,
                            onValueChange = {
                                inputItemName = it
                                autocompleteExpanded = it.isNotBlank()
                            },
                            label = { Text(if (currentLang == AppLanguage.ARABIC) "اسم السلعة / المنتج" else "Product / Item Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_custom_item_name"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.ShoppingBag, null) },
                            trailingIcon = {
                                if (inputItemName.isNotEmpty()) {
                                    IconButton(onClick = {
                                        inputItemName = ""
                                        inputItemPrice = ""
                                        autocompleteExpanded = false
                                    }) {
                                        Icon(Icons.Default.Close, null)
                                    }
                                }
                            }
                        )

                        val filteredProducts = remember(inputItemName, products) {
                            if (inputItemName.isBlank()) emptyList()
                            else products.filter { it.name.contains(inputItemName, ignoreCase = true) }
                        }

                        DropdownMenu(
                            expanded = autocompleteExpanded && filteredProducts.isNotEmpty(),
                            onDismissRequest = { autocompleteExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            filteredProducts.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text("${item.name} - $${String.format(Locale.US, "%.2f", item.sellingPrice)}") },
                                    onClick = {
                                        inputItemName = item.name
                                        inputItemPrice = String.format(Locale.US, "%.2f", item.sellingPrice)
                                        autocompleteExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Price & Qty fields side by side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputItemPrice,
                            onValueChange = { inputItemPrice = it },
                            label = { Text(Translations.get("unit_price_label", currentLang)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_custom_item_price"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.AttachMoney, null) }
                        )

                        OutlinedTextField(
                            value = inputItemQty,
                            onValueChange = { inputItemQty = it.filter { char -> char.isDigit() } },
                            label = { Text(Translations.get("qty", currentLang)) },
                            modifier = Modifier
                                .weight(0.8f)
                                .testTag("input_custom_item_qty"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    // Button that adds item and clears fields ("تظهر خانة فارغة أخرى")
                    Button(
                        onClick = {
                            val nameTrim = inputItemName.trim()
                            val priceVal = inputItemPrice.toDoubleOrNull() ?: 0.0
                            val qtyVal = inputItemQty.toIntOrNull() ?: 1

                            if (nameTrim.isEmpty()) {
                                Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "يرجى إدخال اسم السلعة" else "Please enter product name", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (priceVal <= 0) {
                                Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "السعر غير صالح" else "Invalid price value", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (qtyVal <= 0) {
                                Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "الكمية غير صالحة" else "Invalid quantity value", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val matchedDbProduct = products.find { it.name.equals(nameTrim, ignoreCase = true) }
                            if (matchedDbProduct != null) {
                                if (Math.abs(matchedDbProduct.sellingPrice - priceVal) > 0.01) {
                                    val updatedProd = matchedDbProduct.copy(sellingPrice = priceVal)
                                    viewModel.updateProduct(updatedProd)
                                    viewModel.addProductToDraft(updatedProd, qtyVal)
                                } else {
                                    viewModel.addProductToDraft(matchedDbProduct, qtyVal)
                                }
                            } else {
                                val newProd = Product(
                                    name = nameTrim,
                                    sellingPrice = priceVal,
                                    costPrice = priceVal * 0.75
                                )
                                viewModel.saveProduct(newProd.name, newProd.sellingPrice, newProd.costPrice)
                                val tempProd = newProd.copy(id = nameTrim.lowercase().hashCode())
                                viewModel.addProductToDraft(tempProd, qtyVal)
                            }

                            // RESET inputs to empty to satisfy "تظهر خانة استطيع إضافة سلعة أخرى"
                            inputItemName = ""
                            inputItemPrice = ""
                            inputItemQty = "1"
                            autocompleteExpanded = false

                            Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "تمت إضافة السلعة!" else "Item added!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("button_invoice_add_item"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (currentLang == AppLanguage.ARABIC) "إضافة السلعة للفاتورة" else "Add Item to Receipt",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp).padding(vertical = 4.dp)) {
                        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                        drawLine(
                            color = Color.LightGray,
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                            strokeWidth = 2f,
                            pathEffect = pathEffect
                        )
                    }

                    // 4. Total Price at Bottom of the Invoice (السعر الكلي أسفل الفاتورة)
                    val totalSum = draftItems.sumOf { it.product.sellingPrice * it.quantity }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Translations.get("grand_total", currentLang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", totalSum)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Location Status
                    if (!hasLocationPermission) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = Translations.get("gps_untagged", currentLang),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = Translations.get("grant_tracker", currentLang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .clickable { requestPermission() }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                null,
                                tint = Color(0xFF34A853),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = Translations.get("geostamp_active", currentLang),
                                fontSize = 11.sp,
                                color = Color(0xFF34A853)
                            )
                        }
                    }

                    // Save / Print bottom duplicate shortcut
                    Button(
                        onClick = {
                            if (isSubmitting) return@Button
                            if (draftItems.isEmpty()) {
                                Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "السلة فارغة! أضف منتجات أولاً" else "Draft is empty! Add products first", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isSubmitting = true
                            viewModel.submitInvoice(
                                onSuccess = { createdInvoice, savedItems ->
                                    isSubmitting = false
                                    Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "تم حفظ الفاتورة بنجاح!" else "Invoice saved successfully!", Toast.LENGTH_SHORT).show()
                                    InvoicePrinter.printInvoice(context, createdInvoice, savedItems, currentLang)
                                },
                                onFailure = { error ->
                                    isSubmitting = false
                                    Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("button_submit_and_print_bottom"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Print, null)
                            Spacer(Modifier.width(8.dp))
                            Text(Translations.get("save_print_invoice", currentLang), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // Past Invoices List Header
        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Translations.get("invoice_records", currentLang),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${pastInvoices.size} " + Translations.get("invoices_count", currentLang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (pastInvoices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Receipt,
                                null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No invoices saved yet.",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(pastInvoices) { invoice ->
                InvoiceHistoryCard(invoice, viewModel)
            }
        }
    }
}

@Composable
fun InvoiceHistoryCard(invoice: Invoice, viewModel: InvoicingViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    var isExpanded by remember { mutableStateOf(false) }
    var invoiceItems by remember { mutableStateOf<List<InvoiceItem>>(emptyList()) }

    // Fetch items selectively on click to reduce system memory loads
    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            viewModel.getItemsForInvoice(invoice.id).collect {
                invoiceItems = it
            }
        }
    }

    val dateStr = remember(invoice.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(invoice.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("invoice_card_${invoice.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Translations.get("invoice_hash", currentLang) + " #${String.format(Locale.US, "%05d", invoice.id)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (invoice.customerName.isNotBlank()) Translations.get("client", currentLang) + ": ${invoice.customerName}" else Translations.get("walk_in_customer", currentLang),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = dateStr,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", invoice.totalAmount)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        // Print Trigger
                        IconButton(
                            onClick = {
                                scope.launch {
                                    viewModel.getItemsForInvoice(invoice.id).collect { currentItems ->
                                        InvoicePrinter.printInvoice(context, invoice, currentItems, currentLang)
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("print_invoice_${invoice.id}")
                        ) {
                            Icon(
                                Icons.Default.Print,
                                contentDescription = Translations.get("reprint", currentLang),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Map locator tag
                        if (invoice.latitude != null && invoice.longitude != null) {
                            IconButton(
                                onClick = {
                                    val geoUri = "geo:${invoice.latitude},${invoice.longitude}?q=${invoice.latitude},${invoice.longitude}(Invoice+No+${invoice.id})"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri)).apply {
                                        setPackage("com.google.android.apps.maps")
                                    }
                                    if (intent.resolveActivity(context.packageManager) != null) {
                                        context.startActivity(intent)
                                    } else {
                                        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${invoice.latitude},${invoice.longitude}"))
                                        context.startActivity(webIntent)
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = "Map Tag",
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFFEA4335)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Accordion detail view
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) {
                        Translations.get("hide_details", currentLang)
                    } else {
                        Translations.get("view_details", currentLang) + " (${invoiceItems.size} " + Translations.get("items", currentLang) + ")"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Divider(modifier = Modifier.padding(bottom = 8.dp))
                    invoiceItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.quantity}x ${item.productName}",
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", item.sellingPrice * item.quantity)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. PRODUCTS & COST PRICE MANAGEMENET TAB
// ==========================================
@Composable
fun ProductsTabScreen(viewModel: InvoicingViewModel) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsStateWithLifecycle()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()

    var prodName by remember { mutableStateOf("") }
    var prodSellingPrice by remember { mutableStateOf("") }
    var prodCostPrice by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Add Product Form Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_product_card"),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = Translations.get("register_new_product", currentLang),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = { Text(Translations.get("product_name", currentLang)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_product_name"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.ShoppingBag, null) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = prodSellingPrice,
                            onValueChange = { prodSellingPrice = it },
                            label = { Text(Translations.get("selling_price", currentLang)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_selling_price"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.AttachMoney, null) }
                        )

                        // COST PRICE FORM INPUT
                        OutlinedTextField(
                            value = prodCostPrice,
                            onValueChange = { prodCostPrice = it },
                            label = { Text(Translations.get("cost_price", currentLang)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_cost_price"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.MoneyOff, null) }
                        )
                    }

                    Button(
                        onClick = {
                            val name = prodName.trim()
                            val sell = prodSellingPrice.toDoubleOrNull()
                            val cost = prodCostPrice.toDoubleOrNull()

                            if (name.isNotBlank() && sell != null && cost != null) {
                                viewModel.saveProduct(name, sell, cost)
                                // Clean up inputs
                                prodName = ""
                                prodSellingPrice = ""
                                prodCostPrice = ""
                                Toast.makeText(context, "Product registered successfully", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, Translations.get("fill_all_fields", currentLang), Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("button_save_product"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(4.dp))
                        Text(Translations.get("add_product_to_stocks", currentLang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Product Catalog Header
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Translations.get("product_inventory", currentLang),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${products.size} " + Translations.get("items_count", currentLang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (products.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ShoppingBag,
                                null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = Translations.get("no_products", currentLang),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(products) { item ->
                ProductInventoryCard(item, viewModel)
            }
        }
    }
}

@Composable
fun ProductInventoryCard(product: Product, viewModel: InvoicingViewModel) {
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val margin = product.sellingPrice - product.costPrice
    val marginPercent = if (product.sellingPrice > 0) (margin / product.sellingPrice) * 100 else 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_item_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = Translations.get("sell", currentLang) + ": $${String.format(Locale.US, "%.2f", product.sellingPrice)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = Translations.get("cost", currentLang) + ": $${String.format(Locale.US, "%.2f", product.costPrice)}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Auto-calculation margin statistics
                Text(
                    text = Translations.get("margin", currentLang) + ": $${String.format(Locale.US, "%.2f", margin)} (${String.format(Locale.US, "%.1f", marginPercent)}%)",
                    fontSize = 12.sp,
                    color = if (margin >= 0) Color(0xFF34A853) else Color(0xFFEA4335),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            IconButton(
                onClick = { viewModel.deleteProduct(product) },
                modifier = Modifier.testTag("delete_product_${product.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete product",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ==========================================
// 3. DEBTS BOOK TAB
// ==========================================
@Composable
fun DebtsTabScreen(viewModel: InvoicingViewModel) {
    val context = LocalContext.current
    val debts by viewModel.customerDebts.collectAsStateWithLifecycle()
    val totalDebt by viewModel.totalDebt.collectAsStateWithLifecycle()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()

    var debtCustomerName by remember { mutableStateOf("") }
    var debtAmountOfText by remember { mutableStateOf("") }
    var debtNotes by remember { mutableStateOf("") }

    // Dialog State
    var showPaymentDialog by remember { mutableStateOf(false) }
    var activeDebtToPay by remember { mutableStateOf<CustomerDebt?>(null) }
    var inputPaymentAmount by remember { mutableStateOf("") }

    if (showPaymentDialog && activeDebtToPay != null) {
        val backingDebtObj = activeDebtToPay!!
        AlertDialog(
            onDismissRequest = {
                showPaymentDialog = false
                activeDebtToPay = null
                inputPaymentAmount = ""
            },
            title = { Text(Translations.get("log_debt_payment", currentLang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(Translations.get("client", currentLang) + ": ${backingDebtObj.customerName}")
                    Text(Translations.get("current_outstanding", currentLang) + ": $${String.format(Locale.US, "%.2f", backingDebtObj.amount)}")
                    OutlinedTextField(
                        value = inputPaymentAmount,
                        onValueChange = { inputPaymentAmount = it },
                        label = { Text(Translations.get("amount_paid", currentLang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_debt_payment_amount")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val payAmt = inputPaymentAmount.toDoubleOrNull()
                        if (payAmt != null && payAmt > 0) {
                            viewModel.payDebt(backingDebtObj, payAmt)
                            showPaymentDialog = false
                            activeDebtToPay = null
                            inputPaymentAmount = ""
                            Toast.makeText(context, "Debt ledger updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Enter a valid reimbursement number", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("dialog_submit_payment")
                ) {
                    Text(Translations.get("apply_payment", currentLang))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPaymentDialog = false
                    activeDebtToPay = null
                    inputPaymentAmount = ""
                }) {
                    Text(Translations.get("cancel", currentLang))
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Total Outstanding Debt Card Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = Translations.get("total_customer_debts", currentLang),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", totalDebt)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // Add Customer Debt Ledger Input Form
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_debt_card"),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = Translations.get("record_active_debt", currentLang),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = debtCustomerName,
                        onValueChange = { debtCustomerName = it },
                        label = { Text(Translations.get("customer_client_name", currentLang)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_debt_customer_name"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, null) }
                    )

                    OutlinedTextField(
                        value = debtAmountOfText,
                        onValueChange = { debtAmountOfText = it },
                        label = { Text(Translations.get("unpaid_balance_amount", currentLang)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_debt_amount"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.AttachMoney, null) }
                    )

                    OutlinedTextField(
                        value = debtNotes,
                        onValueChange = { debtNotes = it },
                        label = { Text(Translations.get("debt_notes_label", currentLang)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_debt_notes"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Notes, null) }
                    )

                    Button(
                        onClick = {
                            val name = debtCustomerName.trim()
                            val amt = debtAmountOfText.toDoubleOrNull()
                            if (name.isNotBlank() && amt != null && amt > 0) {
                                viewModel.recordDebt(name, amt, debtNotes.trim())
                                debtCustomerName = ""
                                debtAmountOfText = ""
                                debtNotes = ""
                                Toast.makeText(context, "Debt logged successfully", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Must provide Name and positive debt amount", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("button_record_debt"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Check, null)
                        Spacer(Modifier.width(4.dp))
                        Text(Translations.get("log_debt_record", currentLang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Debt book rows
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Translations.get("outstanding_ledger", currentLang),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${debts.size} " + Translations.get("records_count", currentLang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (debts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.CloudSync,
                                null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = Translations.get("no_debts", currentLang),
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF34A853)
                            )
                        }
                    }
                }
            }
        } else {
            items(debts) { item ->
                CustomerDebtCard(item, currentLang) {
                    activeDebtToPay = item
                    showPaymentDialog = true
                }
            }
        }
    }
}

@Composable
fun CustomerDebtCard(debt: CustomerDebt, currentLang: AppLanguage, onPaymentRequest: () -> Unit) {
    val dateStr = remember(debt.date) {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        sdf.format(Date(debt.date))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("debt_card_${debt.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.customerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = Translations.get("registered_label", currentLang) + ": $dateStr",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (debt.notes.isNotBlank()) {
                        Text(
                            text = Translations.get("notes_label", currentLang) + ": ${debt.notes}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$${String.format(Locale.US, "%.2f", debt.amount)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = onPaymentRequest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("button_pay_debt_${debt.id}"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(Translations.get("pay_off", currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. REPORTS, DAILY PROFITS & LOCATION MONITOR TAB
// ==========================================
@Composable
fun ReportsTabScreen(viewModel: InvoicingViewModel, hasLocationPermission: Boolean) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val totalDebtsVal by viewModel.totalDebt.collectAsStateWithLifecycle()
    val invoicesList by viewModel.invoices.collectAsStateWithLifecycle()
    val profitStats by viewModel.dailyProfitStats.collectAsStateWithLifecycle()
    val currentLang by viewModel.appLanguage.collectAsStateWithLifecycle()

    // Real-time tracking coordinator state
    var isLocatingDevice by remember { mutableStateOf(false) }
    var currentLatitude by remember { mutableStateOf<Double?>(null) }
    var currentLongitude by remember { mutableStateOf<Double?>(null) }

    val lifetimeSales = remember(invoicesList) { invoicesList.sumOf { it.totalAmount } }
    val lifetimeCost = remember(invoicesList) { invoicesList.sumOf { it.totalCost } }
    val lifetimeProfit = lifetimeSales - lifetimeCost

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytical Overview Grid
        item {
            Text(
                text = Translations.get("analytical_sheets", currentLang),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Total Sales card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(Translations.get("total_sales_label", currentLang), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.height(4.dp))
                            Text("$${String.format(Locale.US, "%.2f", lifetimeSales)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }

                    // Total Cost price card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(Translations.get("product_cost_label", currentLang), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(Modifier.height(4.dp))
                            Text("$${String.format(Locale.US, "%.2f", lifetimeCost)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Net profit card
                    val profitColor = if (lifetimeProfit >= 0) Color(0xFF0F9D58) else Color(0xFFDB4437)
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(Translations.get("net_profit_label", currentLang), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", lifetimeProfit)}",
                                fontSize = 18.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = profitColor
                            )
                        }
                    }

                    // Debts outstanding card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(Translations.get("total_debts_label", currentLang), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(Modifier.height(4.dp))
                            Text("$${String.format(Locale.US, "%.2f", totalDebtsVal)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }
        }

        // Live Location / GPS Tracker Monitor Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_location_monitor_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                Translations.get("live_location", currentLang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (!hasLocationPermission) {
                                    Toast.makeText(context, "Grant location tracking permission first", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                coroutineScope.launch {
                                    isLocatingDevice = true
                                    val loc = LocationTracker.getCurrentLocation(context)
                                    if (loc != null) {
                                        currentLatitude = loc.latitude
                                        currentLongitude = loc.longitude
                                        Toast.makeText(context, "Coordinates updated correctly", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Could not polling GPS, turn on GPS services", Toast.LENGTH_SHORT).show()
                                    }
                                    isLocatingDevice = false
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            if (isLocatingDevice) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            } else {
                                Text(Translations.get("poll_gps", currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (currentLatitude != null && currentLongitude != null) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Latitude: ${String.format(Locale.US, "%.5f", currentLatitude)}", fontSize = 13.sp)
                                Text("Longitude: ${String.format(Locale.US, "%.5f", currentLongitude)}", fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = Translations.get("open_maps", currentLang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        val mapUrl = "https://maps.google.com/?q=$currentLatitude,$currentLongitude"
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapUrl)))
                                    }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (!hasLocationPermission) Translations.get("location_disabled", currentLang) else Translations.get("gps_inactive", currentLang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // AUTOMATIC DAILY PROFITS CALCULATOR TABLE
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Translations.get("daily_profit_sheets", currentLang),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${profitStats.size} " + Translations.get("days_logged", currentLang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (profitStats.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = Translations.get("no_daily_stats", currentLang),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(profitStats) { stats ->
                DailyProfitRecordRow(stats, currentLang)
            }
        }
    }
}

@Composable
fun DailyProfitRecordRow(stats: DailyStats, currentLang: AppLanguage) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_profit_row_${stats.dateString}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stats.dateString, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    text = "${stats.invoiceCount} " + Translations.get("invoices_generated", currentLang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (stats.totalProfit >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = if (stats.totalProfit >= 0) Color(0xFF34A853) else Color(0xFFEA4335),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Translations.get("profit_label", currentLang) + ": $${String.format(Locale.US, "%.2f", stats.totalProfit)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = if (stats.totalProfit >= 0) Color(0xFF34A853) else Color(0xFFEA4335)
                    )
                }

                Text(
                    text = Translations.get("sales_label", currentLang) + ": $${String.format(Locale.US, "%.2f", stats.totalSales)}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
