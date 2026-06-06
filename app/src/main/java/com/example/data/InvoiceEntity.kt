package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val invoiceId: String, // e.g. "INV-172A" or raw SHA256 tx hash
    val btcAddress: String,
    val lightningInvoice: String,
    val amountBtc: Double,
    val productInfoSummary: String, // e.g. "AES-256 CLI Tool x1, Sovereign Node Hoodie x1"
    val paymentStatus: String, // "PENDING", "MINING", "CONFIRMED"
    val txHashVerification: String?, // user supplied tx hash
    val timestamp: Long,
    val confirmationProgress: Int // 0 to 2 confirmations for simulation
)
