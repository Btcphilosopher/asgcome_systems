package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.random.Random

class ECommerceRepository(private val db: AppDatabase) {
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val invoiceDao = db.invoiceDao()

    val products: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItems()
    val invoices: Flow<List<InvoiceEntity>> = invoiceDao.getAllInvoices()

    suspend fun initDefaultCatalog() {
        if (productDao.countProducts() == 0) {
            val defaults = listOf(
                ProductEntity(
                    pId = "0xA93F",
                    name = "crypt_utility",
                    category = "code_tools",
                    description = "Local symmetric cipher engine implementing hardened AES-256-GCM. Zero logging, standalone binary, zero-analytics.",
                    priceBtc = 0.00045,
                    riskLevel = "SECURE / AUDITED",
                    usageDesc = "crypt_utility --encrypt --file=passwords.txt --key-digest=SHA512"
                ),
                ProductEntity(
                    pId = "0x7B12",
                    name = "mempool_daemon",
                    category = "code_tools",
                    description = "Lightweight decentralized transaction space crawler. Feeds real-time fee estimates via local JSON API over built-in Tor SOCKS5 socks integration.",
                    priceBtc = 0.00085,
                    riskLevel = "MEDIUM / STABLE",
                    usageDesc = "mempool_daemon --tor --socks5=127.0.0.1:9050 --out-stream=/dev/stdout"
                ),
                ProductEntity(
                    pId = "0xE5BC",
                    name = "Faraday Node Hoodie",
                    category = "merch",
                    description = "Heavywear tactical software-themed armor. Sewn-in genuine silver-plated fiber pockets block GPS/NFC/RFID tracking.",
                    priceBtc = 0.00120,
                    riskLevel = "PHYSICAL / SAFE",
                    usageDesc = "Fit your sovereign mobile device or seed card inside the Faraday compartment to block radio frequency tracking instantly."
                ),
                ProductEntity(
                    pId = "0x38D1",
                    name = "Routing Poster (Zine Art)",
                    category = "merch",
                    description = "Silk-screened schema detailing absolute multi-hop onion cryptography structures. High-density monochrome ink.",
                    priceBtc = 0.00030,
                    riskLevel = "PHYSICAL / SAFE",
                    usageDesc = "Mount on server rack walls to remind nodes of routing layers: Entry Node -> Mix-Hop -> Decrypted Exit."
                ),
                ProductEntity(
                    pId = "0xC10E",
                    name = "botanical_stabilizer_15",
                    category = "cbd_remedies",
                    description = "Broad spectrum botanical compound extracted via liquid-CO2. Restores cognitive homeostatic balance under prolonged high-compilation server tasks.",
                    priceBtc = 0.00095,
                    riskLevel = "BOTANICAL / SECURE",
                    usageDesc = "Add 3 drops sublingually during core migrations. Organic non-psychoactive stabilizer."
                ),
                ProductEntity(
                    pId = "0x94AF",
                    name = "Sleep Serum (Terpene Base)",
                    category = "cbd_remedies",
                    description = "Calibrated nocturnal down-regulator designed to suppress intense synaptic loops after high-level cryptographic development cycles.",
                    priceBtc = 0.00075,
                    riskLevel = "BOTANICAL / TESTED",
                    usageDesc = "Calibrate body state prior to shutdown phase. Dosage: 0.5 mL."
                ),
                ProductEntity(
                    pId = "0xD34D",
                    name = "kernel_sandbox.sh",
                    category = "experimental_assets",
                    description = "Active sandbox wrapper initializing ephemeral namespaces and network partitions to execute suspect software binaries.",
                    priceBtc = 0.00150,
                    riskLevel = "EXTREME / EXPERIMENTAL",
                    usageDesc = "./kernel_sandbox.sh --execute [untrusted_binary] --isolation-level=HARDENED"
                )
            )
            productDao.insertProducts(defaults)
        }
    }

    suspend fun getProductById(pId: String): ProductEntity? {
        return productDao.getProductById(pId)
    }

    suspend fun addToCart(pId: String) {
        val existing = cartDao.getCartItem(pId)
        if (existing != null) {
            cartDao.insertCartItem(CartItemEntity(pId, existing.quantity + 1))
        } else {
            cartDao.insertCartItem(CartItemEntity(pId, 1))
        }
    }

    suspend fun removeFromCart(pId: String) {
        cartDao.deleteCartItem(pId)
    }

    suspend fun reduceQuantity(pId: String) {
        val existing = cartDao.getCartItem(pId) ?: return
        if (existing.quantity > 1) {
            cartDao.insertCartItem(CartItemEntity(pId, existing.quantity - 1))
        } else {
            cartDao.deleteCartItem(pId)
        }
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun createInvoice(amountBtc: Double, summary: String): InvoiceEntity {
        val randomHex = List(6) { "0123456789ABCDEF".random() }.joinToString("")
        val invoiceId = "ASH-$randomHex"
        
        // Generate a random mock BTC address
        val btcChars = "qpzry9x8gf2tvdw0s3jn54khce6mua7l" // bech32 chars
        val randomAddressSuffix = List(38) { btcChars.random() }.joinToString("")
        val btcAddress = "bc1qashcombe$randomAddressSuffix"

        // Generate a random mock Lightning Invoice
        val lnbcSuffix = List(32) { "0123456789abcdef".random() }.joinToString("")
        val lightningInvoice = "lnbc${(amountBtc * 100000000).toLong()}u1pashcombe$lnbcSuffix"

        val invoice = InvoiceEntity(
            invoiceId = invoiceId,
            btcAddress = btcAddress,
            lightningInvoice = lightningInvoice,
            amountBtc = amountBtc,
            productInfoSummary = summary,
            paymentStatus = "PENDING",
            txHashVerification = null,
            timestamp = System.currentTimeMillis(),
            confirmationProgress = 0
        )
        invoiceDao.insertInvoice(invoice)
        cartDao.clearCart() // checkout clears the cart
        return invoice
    }

    suspend fun getInvoiceById(id: String): InvoiceEntity? {
        return invoiceDao.getInvoiceById(id)
    }

    suspend fun updateInvoice(invoice: InvoiceEntity) {
        invoiceDao.updateInvoice(invoice)
    }
}
