package com.example.data.model

enum class UserRole(
    val code: String,
    val titleKey: String,
    val descKey: String,
    val badgeIcon: String
) {
    FARMER("farmer", "role_farmer", "farmer_perspective", "🧑‍🌾"),
    TRADER("trader", "role_trader", "trader_perspective", "💼"),
    BUYER("buyer", "role_buyer", "buyer_perspective", "🛒"),
    ADMIN("admin", "role_admin", "admin_perspective", "📊")
}

enum class PaymentSystem(val displayName: String, val colorHex: Long, val shortTag: String) {
    TELEBIRR("Telebirr (ቴሌብር)", 0xFF0083CA, "Telebirr"),
    CBE_BIRR("CBE Birr (የኢትዮጵያ ንግድ ባንክ)", 0xFF6C2D82, "CBE"),
    AWASH_BANK("Awash Bank", 0xFFE65100, "Awash"),
    EBIRR("eBirr", 0xFF1976D2, "eBirr"),
    MPESA("M-Pesa Safaricom", 0xFF00A859, "M-Pesa")
}
