package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val pId: String, // e.g. "0xA93F"
    val name: String,
    val category: String, // e.g. "code_tools", "merch", "cbd_remedies", "experimental_assets"
    val description: String,
    val priceBtc: Double,
    val riskLevel: String, // e.g. "SECURE", "MEDIUM", "PHYSICAL", "EXTREME"
    val usageDesc: String
)
