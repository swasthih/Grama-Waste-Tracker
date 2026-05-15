package com.gramawaste.data.model

import com.google.firebase.database.IgnoreExtraProperties

// ── Tractor location synced via Firebase Realtime DB ──────────────────────────
@IgnoreExtraProperties
data class TractorLocation(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val speed: Float = 0f,
    val timestamp: Long = 0L, // 🔥 safer for Firebase
    val driverName: String = "",
    val wardNumber: Int = 0,
    val isActive: Boolean = true
)

// ── Blackspot (illegal dumping) report ────────────────────────────────────────
@IgnoreExtraProperties
data class BlackspotReport(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val description: String = "",
    val imageUrl: String = "",   // 🔥 required for admin image
    val reporterName: String = "",
    val reporterPhone: String = "",
    val timestamp: Long = 0L,    // 🔥 safer
    val status: String = STATUS_PENDING,
    val wardNumber: Int = 0
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_RESOLVED = "resolved"
    }
}

// ── Waste Guide item ──────────────────────────────────────────────────────────
data class WasteItem(
    val nameEn: String,
    val nameKn: String,
    val category: WasteCategory,
    val iconRes: Int
)

// ── Waste Categories ──────────────────────────────────────────────────────────
enum class WasteCategory(
    val labelEn: String,
    val labelKn: String,
    val colorHex: String
) {
    DRY("Dry Waste", "ಒಣ ತ್ಯಾಜ್ಯ", "#FF6B35"),
    WET("Wet Waste", "ಆರ್ದ್ರ ತ್ಯಾಜ್ಯ", "#4CAF50"),
    HAZARDOUS("Hazardous", "ಅಪಾಯಕಾರಿ", "#F44336")
}

// ── Collection schedule ───────────────────────────────────────────────────────
@IgnoreExtraProperties
data class CollectionSchedule(
    val wardNumber: Int = 0,
    val days: List<String> = emptyList(),
    val timeSlot: String = "7:00 AM – 9:00 AM"
)