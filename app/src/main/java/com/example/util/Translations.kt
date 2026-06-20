package com.example.util

enum class AppLanguage(val code: String, val displayName: String, val isRtl: Boolean) {
    ENGLISH("en", "English", false),
    ARABIC("ar", "العربية", true),
    FRENCH("fr", "Français", false)
}

object Translations {
    private val strings = mapOf(
        "app_title" to mapOf(
            AppLanguage.ENGLISH to "Sales & Invoicing",
            AppLanguage.ARABIC to "المبيعات والفواتير",
            AppLanguage.FRENCH to "Ventes & Facturation"
        ),
        "tab_sales" to mapOf(
            AppLanguage.ENGLISH to "Sales",
            AppLanguage.ARABIC to "المبيعات",
            AppLanguage.FRENCH to "Ventes"
        ),
        "tab_products" to mapOf(
            AppLanguage.ENGLISH to "Products",
            AppLanguage.ARABIC to "المنتجات",
            AppLanguage.FRENCH to "Produits"
        ),
        "tab_debts" to mapOf(
            AppLanguage.ENGLISH to "Debts",
            AppLanguage.ARABIC to "الديون",
            AppLanguage.FRENCH to "Dettes"
        ),
        "tab_reports" to mapOf(
            AppLanguage.ENGLISH to "Reports",
            AppLanguage.ARABIC to "التقارير",
            AppLanguage.FRENCH to "Rapports"
        ),
        "new_invoice_draft" to mapOf(
            AppLanguage.ENGLISH to "New Invoice Draft",
            AppLanguage.ARABIC to "مسودة فاتورة جديدة",
            AppLanguage.FRENCH to "Nouveau brouillon de facture"
        ),
        "input_customer_name" to mapOf(
            AppLanguage.ENGLISH to "Customer Name",
            AppLanguage.ARABIC to "اسم العميل",
            AppLanguage.FRENCH to "Nom du client"
        ),
        "input_customer_name_opt" to mapOf(
            AppLanguage.ENGLISH to "Customer Name (Optional)",
            AppLanguage.ARABIC to "اسم العميل (اختياري)",
            AppLanguage.FRENCH to "Nom du client (Optionnel)"
        ),
        "select_items" to mapOf(
            AppLanguage.ENGLISH to "Select items to sell:",
            AppLanguage.ARABIC to "اختر السلع للبيع:",
            AppLanguage.FRENCH to "Sélectionnez les articles à vendre :"
        ),
        "tap_to_choose_product" to mapOf(
            AppLanguage.ENGLISH to "Tap to choose a product",
            AppLanguage.ARABIC to "اضغط لاختيار منتج",
            AppLanguage.FRENCH to "Appuyez pour choisir un produit"
        ),
        "no_products_created" to mapOf(
            AppLanguage.ENGLISH to "No products created yet. Add some in the second tab (Products & Cost)!",
            AppLanguage.ARABIC to "لم يتم إنشاء أي منتجات بعد. أضف بعضها في نافذة المنتجات!",
            AppLanguage.FRENCH to "Aucun produit créé. Ajoutez-en dans l'onglet Produits !"
        ),
        "qty" to mapOf(
            AppLanguage.ENGLISH to "Qty",
            AppLanguage.ARABIC to "الكمية",
            AppLanguage.FRENCH to "Qté"
        ),
        "unit_price_label" to mapOf(
            AppLanguage.ENGLISH to "Unit Price ($)",
            AppLanguage.ARABIC to "سعر الوحدة ($)",
            AppLanguage.FRENCH to "Prix unitaire ($)"
        ),
        "add" to mapOf(
            AppLanguage.ENGLISH to "Add",
            AppLanguage.ARABIC to "إضافة",
            AppLanguage.FRENCH to "Ajouter"
        ),
        "draft_cart_details" to mapOf(
            AppLanguage.ENGLISH to "Draft Cart Details:",
            AppLanguage.ARABIC to "تفاصيل عربة المسودة:",
            AppLanguage.FRENCH to "Détails du panier :"
        ),
        "remove_item" to mapOf(
            AppLanguage.ENGLISH to "Remove Item",
            AppLanguage.ARABIC to "إزالة العنصر",
            AppLanguage.FRENCH to "Supprimer"
        ),
        "grand_total" to mapOf(
            AppLanguage.ENGLISH to "Grand Total:",
            AppLanguage.ARABIC to "المجموع الإجمالي:",
            AppLanguage.FRENCH to "Total général :"
        ),
        "gps_untagged" to mapOf(
            AppLanguage.ENGLISH to "GPS locations un-tagged (No permission)",
            AppLanguage.ARABIC to "تحديد الموقع غير مصلح (بدون إذن)",
            AppLanguage.FRENCH to "Coordonnées GPS non obtenues (Sans autorisation)"
        ),
        "grant_tracker" to mapOf(
            AppLanguage.ENGLISH to "Grant Tracker",
            AppLanguage.ARABIC to "منح الإذن",
            AppLanguage.FRENCH to "Autoriser"
        ),
        "geostamp_active" to mapOf(
            AppLanguage.ENGLISH to "Device geostamp active. Invoice will log geographic sale location.",
            AppLanguage.ARABIC to "تحديد الموقع مفعل. سيسجل نظام الفاتورة موقع البيع الجغرافي.",
            AppLanguage.FRENCH to "Géolocalisation active. La facture enregistrera le lieu de vente."
        ),
        "save_print_invoice" to mapOf(
            AppLanguage.ENGLISH to "Save & Print Invoice",
            AppLanguage.ARABIC to "حفظ وطباعة الفاتورة",
            AppLanguage.FRENCH to "Enregistrer & Imprimer"
        ),
        "draft_empty" to mapOf(
            AppLanguage.ENGLISH to "Your draft cart is empty. Add a product above to start compiling your invoice.",
            AppLanguage.ARABIC to "سلة المسودة فارغة. أضف منتجًا أعلاه لبدء إنشاء الفاتورة.",
            AppLanguage.FRENCH to "Votre panier est vide. Ajoutez un produit ci-dessus pour commencer."
        ),
        "invoice_records" to mapOf(
            AppLanguage.ENGLISH to "Invoice Records & History",
            AppLanguage.ARABIC to "سجل الفواتير والمبيعات",
            AppLanguage.FRENCH to "Historique des factures"
        ),
        "invoices_count" to mapOf(
            AppLanguage.ENGLISH to "Invoices",
            AppLanguage.ARABIC to "فواتير",
            AppLanguage.FRENCH to "Factures"
        ),
        "no_invoices" to mapOf(
            AppLanguage.ENGLISH to "No invoices saved yet.",
            AppLanguage.ARABIC to "لا توجد فواتير محفوظة بعد.",
            AppLanguage.FRENCH to "Aucune facture enregistrée pour le moment."
        ),
        "invoice_hash" to mapOf(
            AppLanguage.ENGLISH to "Invoice",
            AppLanguage.ARABIC to "فاتورة",
            AppLanguage.FRENCH to "Facture"
        ),
        "client" to mapOf(
            AppLanguage.ENGLISH to "Client",
            AppLanguage.ARABIC to "العميل",
            AppLanguage.FRENCH to "Client"
        ),
        "walk_in_customer" to mapOf(
            AppLanguage.ENGLISH to "Walk-in Customer",
            AppLanguage.ARABIC to "عميل عابر",
            AppLanguage.FRENCH to "Client occasionnel"
        ),
        "hide_details" to mapOf(
            AppLanguage.ENGLISH to "Hide Details",
            AppLanguage.ARABIC to "إخفاء التفاصيل",
            AppLanguage.FRENCH to "Masquer les détails"
        ),
        "view_details" to mapOf(
            AppLanguage.ENGLISH to "View Details",
            AppLanguage.ARABIC to "عرض التفاصيل",
            AppLanguage.FRENCH to "Voir les détails"
        ),
        "items" to mapOf(
            AppLanguage.ENGLISH to "items",
            AppLanguage.ARABIC to "العناصر",
            AppLanguage.FRENCH to "articles"
        ),
        // Products Tab
        "register_new_product" to mapOf(
            AppLanguage.ENGLISH to "Register New Product",
            AppLanguage.ARABIC to "تسجيل منتج جديد",
            AppLanguage.FRENCH to "Ajouter un nouveau produit"
        ),
        "product_name" to mapOf(
            AppLanguage.ENGLISH to "Product Name",
            AppLanguage.ARABIC to "اسم المنتج",
            AppLanguage.FRENCH to "Nom du produit"
        ),
        "selling_price" to mapOf(
            AppLanguage.ENGLISH to "Selling Price ($)",
            AppLanguage.ARABIC to "سعر البيع ($)",
            AppLanguage.FRENCH to "Prix de vente ($)"
        ),
        "cost_price" to mapOf(
            AppLanguage.ENGLISH to "Wholesale/Cost Price ($)",
            AppLanguage.ARABIC to "سعر الشراء / التكلفة ($)",
            AppLanguage.FRENCH to "Prix d'achat / de revient ($)"
        ),
        "add_product_to_stocks" to mapOf(
            AppLanguage.ENGLISH to "Add Product to Stocks",
            AppLanguage.ARABIC to "إضافة المنتج للمخزون",
            AppLanguage.FRENCH to "Ajouter au stock"
        ),
        "product_inventory" to mapOf(
            AppLanguage.ENGLISH to "Product Inventory Catalog",
            AppLanguage.ARABIC to "دليل السلع والمخزون",
            AppLanguage.FRENCH to "Catalogue d'inventaire"
        ),
        "items_count" to mapOf(
            AppLanguage.ENGLISH to "Items",
            AppLanguage.ARABIC to "عناصر",
            AppLanguage.FRENCH to "Articles"
        ),
        "no_products" to mapOf(
            AppLanguage.ENGLISH to "No products registered in inventories yet.",
            AppLanguage.ARABIC to "لا توجد منتجات مسجلة في المخزون بعد.",
            AppLanguage.FRENCH to "Aucun produit enregistré pour le moment."
        ),
        "sell" to mapOf(
            AppLanguage.ENGLISH to "Sell",
            AppLanguage.ARABIC to "بيع",
            AppLanguage.FRENCH to "Vente"
        ),
        "cost" to mapOf(
            AppLanguage.ENGLISH to "Cost",
            AppLanguage.ARABIC to "تكلفة",
            AppLanguage.FRENCH to "Achat"
        ),
        "margin" to mapOf(
            AppLanguage.ENGLISH to "Margin",
            AppLanguage.ARABIC to "الهامش",
            AppLanguage.FRENCH to "Marge"
        ),
        // Debts Tab
        "total_outstanding" to mapOf(
            AppLanguage.ENGLISH to "Total Outstanding Customer Debts",
            AppLanguage.ARABIC to "إجمالي ديون العملاء المستحقة",
            AppLanguage.FRENCH to "Total des dettes clients en cours"
        ),
        "record_new_debt" to mapOf(
            AppLanguage.ENGLISH to "Record New Customer Debt",
            AppLanguage.ARABIC to "تسجيل دين جديد لعميل",
            AppLanguage.FRENCH to "Enregistrer une nouvelle dette"
        ),
        "debt_amount" to mapOf(
            AppLanguage.ENGLISH to "Debt Amount ($)",
            AppLanguage.ARABIC to "مبلغ الدين ($)",
            AppLanguage.FRENCH to "Montant de la dette ($)"
        ),
        "notes_opt" to mapOf(
            AppLanguage.ENGLISH to "Notes (Optional)",
            AppLanguage.ARABIC to "ملاحظات (اختياري)",
            AppLanguage.FRENCH to "Notes (Optionnel)"
        ),
        "save_debt" to mapOf(
            AppLanguage.ENGLISH to "Save Debt to Ledger",
            AppLanguage.ARABIC to "حفظ الدين في السجل",
            AppLanguage.FRENCH to "Enregistrer la dette"
        ),
        "debt_ledger" to mapOf(
            AppLanguage.ENGLISH to "Active Debt Ledger Book",
            AppLanguage.ARABIC to "دفتر الديون النشط للعملاء",
            AppLanguage.FRENCH to "Registre des dettes actives"
        ),
        "no_debts" to mapOf(
            AppLanguage.ENGLISH to "Excellent! No active customer debts recorded.",
            AppLanguage.ARABIC to "ممتاز! لا توجد ديون مسجلة على أي عميل حالياً.",
            AppLanguage.FRENCH to "Excellent ! Aucune dette client enregistrée."
        ),
        "log_payment" to mapOf(
            AppLanguage.ENGLISH to "Log Payment",
            AppLanguage.ARABIC to "تسجيل دفعة",
            AppLanguage.FRENCH to "Enregistrer un paiement"
        ),
        // Reports
        "reports_stats" to mapOf(
            AppLanguage.ENGLISH to "Sales & Profit Reports",
            AppLanguage.ARABIC to "تقارير المبيعات والأرباح اليومية",
            AppLanguage.FRENCH to "Rapports des ventes & bénéfices"
        ),
        "profit_stats_desc" to mapOf(
            AppLanguage.ENGLISH to "Note: Profit auto-calculations (Selling Price - Cost Price) are strictly confidential and are not revealed on printed customer invoices.",
            AppLanguage.ARABIC to "ملاحظة: حسابات الأرباح التلقائية (سعر البيع - سعر الشراء) سرية تماماً ولا تظهر على فواتير العملاء المطبوعة.",
            AppLanguage.FRENCH to "Note : Les calculs de bénéfice (Prix de Vente - Prix d'Achat) sont confidentiels et ne figurent pas sur les factures imprimées."
        ),
        "metrics_overview" to mapOf(
            AppLanguage.ENGLISH to "Metrics Overview (All-Time)",
            AppLanguage.ARABIC to "نظرة عامة على الإحصائيات (كل الوقت)",
            AppLanguage.FRENCH to "Vue d'ensemble des indicateurs (Global)"
        ),
        "total_revenue" to mapOf(
            AppLanguage.ENGLISH to "Total Sales Revenue",
            AppLanguage.ARABIC to "إجمالي إيرادات المبيعات",
            AppLanguage.FRENCH to "Chiffre d'affaires total"
        ),
        "total_cost" to mapOf(
            AppLanguage.ENGLISH to "Total Wholesale Cost",
            AppLanguage.ARABIC to "إجمالي سعر شراء السلع",
            AppLanguage.FRENCH to "Coût total d'achat"
        ),
        "total_net_profit" to mapOf(
            AppLanguage.ENGLISH to "Total Net Profit Value",
            AppLanguage.ARABIC to "إجمالي قيمة صافي الأرباح",
            AppLanguage.FRENCH to "Bénéfice net total"
        ),
        "daily_sales_stats" to mapOf(
            AppLanguage.ENGLISH to "Daily Sales & Net Profit Statistics",
            AppLanguage.ARABIC to "إحصائيات المبيعات وصافي الأرباح اليومية",
            AppLanguage.FRENCH to "Ventes quotidiennes & statistiques de bénéfice"
        ),
        "no_sales_data" to mapOf(
            AppLanguage.ENGLISH to "No sales transactions recorded yet for profit report generation.",
            AppLanguage.ARABIC to "لم يتم تسجيل أي مبيعات بعد لتوليد تقارير الأرباح.",
            AppLanguage.FRENCH to "Aucune transaction enregistrée pour générer des rapports de bénéfices."
        ),
        "daily_profit_summary" to mapOf(
            AppLanguage.ENGLISH to "Daily Profit Summary",
            AppLanguage.ARABIC to "ملخص الأرباح اليومية",
            AppLanguage.FRENCH to "Résumé quotidien des profits"
        ),
        // Toast and dialogs
        "fill_all_fields" to mapOf(
            AppLanguage.ENGLISH to "Please correctly fill out all fields. Prices must be numbers.",
            AppLanguage.ARABIC to "يرجى ملء جميع الحقول بشكل صحيح. يجب أن تكون الأسعار أرقاماً.",
            AppLanguage.FRENCH to "Veuillez remplir correctement tous les champs. Les prix doivent être des nombres."
        ),
        "fill_customer_amount" to mapOf(
            AppLanguage.ENGLISH to "Fill Customer Name and Debt Amount",
            AppLanguage.ARABIC to "يرجى كتابة اسم العميل وقيمة الدين",
            AppLanguage.FRENCH to "Remplissez le nom du client et le montant"
        ),
        "debt_payment_title" to mapOf(
            AppLanguage.ENGLISH to "Log Debt Refund/Payment",
            AppLanguage.ARABIC to "تسجيل تسديد / دفعة من الدين",
            AppLanguage.FRENCH to "Régler / Rembourser la dette"
        ),
        "outstanding_bal" to mapOf(
            AppLanguage.ENGLISH to "Current Outstanding:",
            AppLanguage.ARABIC to "المستحق الحالي:",
            AppLanguage.FRENCH to "Encours actuel :"
        ),
        "paid_amount" to mapOf(
            AppLanguage.ENGLISH to "Amount Paid ($)",
            AppLanguage.ARABIC to "المبلغ المدفوع ($)",
            AppLanguage.FRENCH to "Montant payé ($)"
        ),
        "apply_payment" to mapOf(
            AppLanguage.ENGLISH to "Apply Payment",
            AppLanguage.ARABIC to "تطبيق الدفع",
            AppLanguage.FRENCH to "Appliquer le paiement"
        ),
        "cancel" to mapOf(
            AppLanguage.ENGLISH to "Cancel",
            AppLanguage.ARABIC to "إلغاء",
            AppLanguage.FRENCH to "Annuler"
        ),
        "select_language" to mapOf(
            AppLanguage.ENGLISH to "Select Language",
            AppLanguage.ARABIC to "اختر اللغة",
            AppLanguage.FRENCH to "Choisir la Langue"
        )
    )

    fun get(key: String, lang: AppLanguage): String {
        return strings[key]?.get(lang) ?: key
    }
}
