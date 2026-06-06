package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItemEntity
import com.example.data.ECommerceRepository
import com.example.data.InvoiceEntity
import com.example.data.ProductEntity
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TerminalViewModel(private val repository: ECommerceRepository) : ViewModel() {

    private val _currentPath = MutableStateFlow("/")
    val currentPath: StateFlow<String> = _currentPath.asStateFlow()

    private val _commandInput = MutableStateFlow("")
    val commandInput: StateFlow<String> = _commandInput.asStateFlow()

    private val _terminalHistory = MutableStateFlow<List<TerminalLine>>(emptyList())
    val terminalHistory: StateFlow<List<TerminalLine>> = _terminalHistory.asStateFlow()

    private val _activeInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val activeInvoice: StateFlow<InvoiceEntity?> = _activeInvoice.asStateFlow()

    private var cachedProducts: List<ProductEntity> = emptyList()

    init {
        viewModelScope.launch {
            // Load and pre-populate db if needed
            repository.initDefaultCatalog()
            
            // Warm cache of products
            repository.products.collect {
                cachedProducts = it
            }
        }

        // Print initial terminal boot sequence
        bootTerminal()
    }

    private fun bootTerminal() {
        viewModelScope.launch {
            val bootSequence = listOf(
                TerminalLine("STARTING ENCRYPTED NODE CONNECTION...", LineType.INFO),
                delayLine(100),
                TerminalLine("PORT 8333 (MAIN-NET P2P) ACCESSED.", LineType.INFO),
                TerminalLine("SOCKS5 PROXY: TUNNELED OVER TOR LAYER", LineType.SUCCESS),
                delayLine(100),
                TerminalLine("==========================================", LineType.TITLE),
                TerminalLine("    ▲▲▲  ASHCOMBE SYSTEMS (v1.0)  ▲▲▲   ", LineType.TITLE),
                TerminalLine("    FOUNDER: SAMUEL ASHCOMBE", LineType.INFO),
                TerminalLine("    SECURE ROOT COM-NODE // CO-LOCATION S2", LineType.HIGHLIGHT),
                TerminalLine("    IDEOLOGY: INDEPENDENT / SOVEREIGN / P2P", LineType.INFO),
                TerminalLine("==========================================", LineType.TITLE),
                TerminalLine("\"THIS NODE DOES NOT REQUEST TRUST. IT VERIFIES.\"", LineType.SUCCESS),
                TerminalLine("Payments: BITCOIN SECURED. Absolutely NO fiat gateways.", LineType.HIGHLIGHT),
                TerminalLine("Type 'help' or tap on active brackets like [ls] to query.", LineType.INFO),
                TerminalLine("------------------------------------------", LineType.INFO),
                TerminalLine("Command routing index loaded. Node is online.", LineType.SUCCESS)
            ).filterNotNull()

            _terminalHistory.value = bootSequence
            executeCommandSilent("ls")
        }
    }

    private suspend fun delayLine(ms: Long): TerminalLine? {
        delay(ms)
        return null
    }

    fun onCommandChange(newValue: String) {
        _commandInput.value = newValue
    }

    fun appendToCommand(text: String) {
        _commandInput.value += text
    }

    fun clearInput() {
        _commandInput.value = ""
    }

    fun executeTerminalCommand(rawCmd: String) {
        val trimmed = rawCmd.trim()
        if (trimmed.isEmpty()) return

        // Push input into history
        appendLine(TerminalLine("ashcombe@node:${_currentPath.value}$ $trimmed", LineType.INPUT))
        
        // Reset inputs
        _commandInput.value = ""

        // Process actual rules
        processCommand(trimmed)
    }

    private fun appendLine(line: TerminalLine) {
        _terminalHistory.value = _terminalHistory.value + line
    }

    private fun appendLines(lines: List<TerminalLine>) {
        _terminalHistory.value = _terminalHistory.value + lines
    }

    fun executeCommandSilent(cmdRaw: String) {
        processCommand(cmdRaw.trim())
    }

    private fun processCommand(cmd: String) {
        viewModelScope.launch {
            val parts = cmd.split("\\s+".toRegex())
            val baseCmd = parts[0].lowercase()

            when (baseCmd) {
                "help", "?" -> showHelp()
                "clear" -> {
                    _terminalHistory.value = emptyList()
                }
                "status" -> showSystemStatus()
                "ls" -> handleLs(parts.getOrNull(1))
                "cd" -> handleCd(parts.getOrNull(1))
                "cat" -> handleCat(parts.getOrNull(1))
                "products", "catalog" -> listProducts()
                "info" -> handleInfo(parts.getOrNull(1))
                "add" -> handleAddToCart(parts.getOrNull(1))
                "remove" -> handleRemoveFromCart(parts.getOrNull(1))
                "cart" -> viewCart()
                "clear-cart" -> {
                    repository.clearCart()
                    appendLine(TerminalLine("SUCCESS: Local cart cache cleared.", LineType.SUCCESS))
                    viewCart()
                }
                "checkout" -> handleCheckout()
                "verify" -> handleVerifyInvoice(parts.getOrNull(1))
                "wallet" -> viewWallet()
                else -> {
                    appendLine(TerminalLine("bash: command not found: $baseCmd. Type 'help' for directory paths.", LineType.ERROR))
                }
            }
        }
    }

    private fun showHelp() {
        appendLines(listOf(
            TerminalLine("=== SYSTEMS COMMAND SHELL ROUTING ===", LineType.TITLE),
            TerminalLine("help / ?              - Display this command index", LineType.INFO),
            TerminalLine("ls [dir]              - List nodes (products/, about.txt, manifesto.txt)", LineType.INFO, "ls"),
            TerminalLine("cd [dir]              - Change active subsystem path", LineType.INFO),
            TerminalLine("cat <file>            - View manifesto, specs or directories", LineType.INFO),
            TerminalLine("products / catalog    - View all items in terminal database", LineType.INFO, "products"),
            TerminalLine("info <id>             - Inspect digital source, risk index and pricing", LineType.INFO),
            TerminalLine("add <id>              - Inject targeted item into local cart buffer", LineType.INFO),
            TerminalLine("cart                  - View current cart status", LineType.INFO, "cart"),
            TerminalLine("remove <id>           - Remove item from cart", LineType.INFO),
            TerminalLine("checkout              - Generate secure BTC transaction matrix", LineType.INFO, "checkout"),
            TerminalLine("verify <txid>         - Query block node to confirm payment", LineType.INFO),
            TerminalLine("wallet                - Open client seed nodes and historical tx list", LineType.INFO, "wallet"),
            TerminalLine("status                - Verify system link and Tor overlay", LineType.INFO, "status"),
            TerminalLine("clear                 - Flush standard terminal screens", LineType.INFO, "clear")
        ))
    }

    private fun showSystemStatus() {
        appendLines(listOf(
            TerminalLine("=== P2P NODE TELEMETRY STATUS ===", LineType.TITLE),
            TerminalLine("NODE LINK: STABLE (Tor v3 Hidden Service)", LineType.SUCCESS),
            TerminalLine("BLOCK HEIGHT: #846102 (100% Synced)", LineType.INFO),
            TerminalLine("PEER STABILITY: 16 Active Nodes Connected", LineType.SUCCESS),
            TerminalLine("ROUTING LAYER: SOCKS5 Loopback Tunneled", LineType.INFO),
            TerminalLine("PAYMENT CHANNELS: Bitcoin Mainnet, Lightning Node active", LineType.HIGHLIGHT),
            TerminalLine("SSL TUNNEL: NONE required (Self-signed cryptographic routing)", LineType.INFO),
            TerminalLine("TRUST STATE: 100% SELF-VERIFYING - TRUST IS AN ATTTACK VECTOR", LineType.ERROR)
        ))
    }

    private fun handleLs(target: String?) {
        val path = target ?: _currentPath.value
        when {
            path == "/" || path == "" -> {
                appendLines(listOf(
                    TerminalLine("Directory listed: /", LineType.INFO),
                    TerminalLine("- about.txt          [text]", LineType.INTERACTIVE, "cat about.txt"),
                    TerminalLine("- manifesto.txt      [text]", LineType.INTERACTIVE, "cat manifesto.txt"),
                    TerminalLine("drwxr-xr-x products/ [catalog]", LineType.INTERACTIVE, "ls products"),
                    TerminalLine("drwxr-xr-x invoices/ [history]", LineType.INTERACTIVE, "ls invoices")
                ))
            }
            path == "products" || path == "/products" || path == "products/" -> {
                appendLine(TerminalLine("Directory listed: /products/", LineType.INFO))
                cachedProducts.forEach { prod ->
                    appendLine(TerminalLine("- pId: ${prod.pId} | name: ${prod.name} [${prod.category}]", LineType.INTERACTIVE, "cat products/${prod.pId}"))
                }
            }
            path == "invoices" || path == "/invoices" || path == "invoices/" -> {
                appendLine(TerminalLine("Directory listed: /invoices/", LineType.INFO))
                viewModelScope.launch {
                    val list = repository.invoices.first()
                    if (list.isEmpty()) {
                        appendLine(TerminalLine("No client invoices found. Trigger a 'checkout' to record one.", LineType.INFO))
                    } else {
                        list.forEach { inv ->
                            appendLine(TerminalLine("- ID: ${inv.invoiceId} | Amount: ${inv.amountBtc} BTC | [Status: ${inv.paymentStatus}]", LineType.INTERACTIVE, "verify ${inv.invoiceId}"))
                        }
                    }
                }
            }
            else -> {
                appendLine(TerminalLine("ls: target not found: $path", LineType.ERROR))
            }
        }
    }

    private fun handleCd(path: String?) {
        if (path == null) return
        val clean = path.trim().replace("/$", "")
        when {
            clean == ".." || clean == "/" -> {
                _currentPath.value = "/"
                appendLine(TerminalLine("Working path updated. Current: /", LineType.INFO))
            }
            clean == "products" || clean == "/products" -> {
                _currentPath.value = "/products"
                appendLine(TerminalLine("Working path updated. Current: /products", LineType.INFO))
            }
            clean == "invoices" || clean == "/invoices" -> {
                _currentPath.value = "/invoices"
                appendLine(TerminalLine("Working path updated. Current: /invoices", LineType.INFO))
            }
            else -> {
                appendLine(TerminalLine("cd: system directory does not exist: $path", LineType.ERROR))
            }
        }
    }

    private fun handleCat(target: String?) {
        if (target == null) {
            appendLine(TerminalLine("Usage: cat <filename> (e.g. cat about.txt)", LineType.ERROR))
            return
        }

        val clean = target.trim()
        when {
            clean == "about.txt" -> {
                appendLines(listOf(
                    TerminalLine("=== [FILE COMPONENT: about.txt] ===", LineType.TITLE),
                    TerminalLine("NODE PROVIDER: ASHCOMBE SYSTEMS S2 CO-LOC", LineType.HIGHLIGHT),
                    TerminalLine("FOUNDER: Samuel Ashcombe", LineType.INFO),
                    TerminalLine("Sovereignty, cryptography, and botanical systems designed to bypass intermediate software trusts.", LineType.INFO),
                    TerminalLine("Samuel Ashcombe launched Ashcombe Systems in response to the massive data-harvesting and monetization vectors governing contemporary networks.", LineType.INFO),
                    TerminalLine("We build hard-coded security utilities, supply high-density protective apparel, and craft full-potency liquid-CO2 botanical restory solutions to balance cognitive load.", LineType.INFO),
                    TerminalLine("NO CLOUDS. NO THIRD PARTY GATEWAYS. WE HOST OUR OWN BARE METAL.", LineType.SUCCESS)
                ))
            }
            clean == "manifesto.txt" -> {
                appendLines(listOf(
                    TerminalLine("=== [MANIFESTO: THE SOVEREIGN WEB ZINE] ===", LineType.TITLE),
                    TerminalLine("1. ON DECENTRALISATION", LineType.HIGHLIGHT),
                    TerminalLine("Corporate servers gather our pathways, mapping human intent for predictive monetization. Ashcombe Systems rejects this fully. Real commerce exists peer-to-peer. Our node runs client-side, self-contained, using cryptography as shields.", LineType.INFO),
                    TerminalLine("2. ON SECURE TRANSACTION", LineType.HIGHLIGHT),
                    TerminalLine("Fiat currency is debt-tracking machinery. Cards represent permission-slips. Bitcoin represents self-evident raw math. By strictly accepting only BTC, we ensure that transactions remain un-seizable, trustless, and absolute.", LineType.INFO),
                    TerminalLine("3. ON COMMERCE IN THE SHADOWS", LineType.HIGHLIGHT),
                    TerminalLine("We have forgotten the absolute dignity of privacy. Encryption is not about hiding crime; it is about preserving individual liberty in an age of automated surveillance. We sell software, armor, and remedies under full user control.", LineType.INFO),
                    TerminalLine("THE PROTOCOLS MUST BE DEFENDED. RUN SECURE NODES. ENCRYPT EVERYTHING.", LineType.SUCCESS)
                ))
            }
            clean.startsWith("products/") || _currentPath.value == "/products" -> {
                val pId = clean.removePrefix("products/").trim()
                handleInfo(pId)
            }
            else -> {
                // Check if target matches product pId directly
                val matchingProd = cachedProducts.find { it.pId.lowercase() == clean.lowercase() }
                if (matchingProd != null) {
                    handleInfo(matchingProd.pId)
                } else {
                    appendLine(TerminalLine("cat: file system object not found: $clean. Enter 'ls' for valid nodes.", LineType.ERROR))
                }
            }
        }
    }

    private fun listProducts() {
        appendLine(TerminalLine("=== ARCH-CATALOG INDEX (BITCOIN PROTOCOL) ===", LineType.TITLE))
        cachedProducts.forEach { p ->
            appendLines(listOf(
                TerminalLine("[$p.pId] - ${p.name.uppercase()}", LineType.HIGHLIGHT),
                TerminalLine("   Price: ${p.priceBtc} BTC", LineType.SUCCESS),
                TerminalLine("   Desc:  ${p.description}", LineType.INFO),
                TerminalLine("   Risk:  ${p.riskLevel}", LineType.ERROR),
                TerminalLine("   [ EXECUTE: info ${p.pId} ]", LineType.INTERACTIVE, "info ${p.pId}"),
                TerminalLine("   --------------------------------------", LineType.INFO)
            ))
        }
    }

    private fun handleInfo(pId: String?) {
        if (pId == null) {
            appendLine(TerminalLine("Usage: info <pId> (e.g. info 0xA93F)", LineType.ERROR))
            return
        }

        val clean = pId.trim().uppercase()
        val product = cachedProducts.find { it.pId.uppercase() == clean }
        if (product == null) {
            appendLine(TerminalLine("SYSTEM ERROR: Product ID '$clean' not registered in database.", LineType.ERROR))
            return
        }

        appendLines(listOf(
            TerminalLine("=== PRODUCT TELEMETRY: ${product.name} ===", LineType.TITLE),
            TerminalLine("PRODUCT ID:  ${product.pId}", LineType.HIGHLIGHT),
            TerminalLine("NAME:        ${product.name}", LineType.INFO),
            TerminalLine("CATEGORY:    ${product.category.uppercase()}", LineType.INFO),
            TerminalLine("PRICE:       ${product.priceBtc} BTC (Main-net secured)", LineType.SUCCESS),
            TerminalLine("TRUST RATIO: ${product.riskLevel}", LineType.ERROR),
            TerminalLine("DESCRIPTION: ${product.description}", LineType.INFO),
            TerminalLine("--- SHELL USAGE SPECIFICATION ---", LineType.HIGHLIGHT),
            TerminalLine("usage: ${product.usageDesc}", LineType.INFO),
            TerminalLine("---------------------------------", LineType.INFO),
            TerminalLine("   [ TAP TO ADD TO LOCAL CART ]", LineType.INTERACTIVE, "add ${product.pId}")
        ))
    }

    private fun handleAddToCart(pId: String?) {
        if (pId == null) {
            appendLine(TerminalLine("Usage: add <pId> (e.g. add 0xA93F)", LineType.ERROR))
            return
        }

        val clean = pId.trim().uppercase()
        val p = cachedProducts.find { it.pId.uppercase() == clean }
        if (p == null) {
            appendLine(TerminalLine("SYSTEM ERROR: Invalid identifier: $clean", LineType.ERROR))
            return
        }

        viewModelScope.launch {
            repository.addToCart(p.pId)
            appendLine(TerminalLine("Cart updated. Injected 1x ${p.name} into offline buffer.", LineType.SUCCESS))
            viewCart()
        }
    }

    private fun handleRemoveFromCart(pId: String?) {
        if (pId == null) {
            appendLine(TerminalLine("Usage: remove <pId>", LineType.ERROR))
            return
        }
        val clean = pId.trim().uppercase()
        viewModelScope.launch {
            repository.removeFromCart(clean)
            appendLine(TerminalLine("Pruned item $clean from buffer.", LineType.SUCCESS))
            viewCart()
        }
    }

    private suspend fun viewCart() {
        val cartList = repository.cartItems.first()
        if (cartList.isEmpty()) {
            appendLines(listOf(
                TerminalLine("=== OFFLINE SHOPPING BUFFER ===", LineType.TITLE),
                TerminalLine("No products added. Browse catalog catalog via 'ls products'.", LineType.INFO),
                TerminalLine("-----------------------------", LineType.INFO)
            ))
            return
        }

        appendLine(TerminalLine("=== OFFLINE SHOPPING BUFFER ===", LineType.TITLE))
        var total = 0.0
        val itemsSummary = mutableListOf<String>()

        cartList.forEach { cart ->
            val p = cachedProducts.find { it.pId == cart.pId }
            if (p != null) {
                val sub = p.priceBtc * cart.quantity
                total += sub
                appendLines(listOf(
                    TerminalLine("${p.name.uppercase()} (ID: ${p.pId})", LineType.HIGHLIGHT),
                    TerminalLine("   Qty: ${cart.quantity} | Total: $sub BTC", LineType.INFO),
                    TerminalLine("   [ ADD 1x ]", LineType.INTERACTIVE, "add ${p.pId}"),
                    TerminalLine("   [ PRUNE 1x ]", LineType.INTERACTIVE, "remove ${p.pId}")
                ))
            }
        }

        appendLines(listOf(
            TerminalLine("---------------------------------------", LineType.INFO),
            TerminalLine("TOTAL FEE ESTIMATION: $total BTC", LineType.SUCCESS),
            TerminalLine("DECENTRALIZATION: No taxes, no credit checking, no platform fee.", LineType.INFO),
            TerminalLine("---------------------------------------", LineType.INFO),
            TerminalLine("   [ BUY: INITIATE CHECKOUT NOW ]", LineType.INTERACTIVE, "checkout"),
            TerminalLine("   [ CLEAR ENTIRE CART BUFFER ]", LineType.INTERACTIVE, "clear-cart")
        ))
    }

    private suspend fun handleCheckout() {
        val cartList = repository.cartItems.first()
        if (cartList.isEmpty()) {
            appendLine(TerminalLine("CHECKOUT ABORTED: Transaction buffer is empty. Use 'add <id>'.", LineType.ERROR))
            return
        }

        var total = 0.0
        val summaryItems = mutableListOf<String>()
        cartList.forEach { item ->
            val p = cachedProducts.find { it.pId == item.pId }
            if (p != null) {
                total += p.priceBtc * item.quantity
                summaryItems.add("${p.name}x${item.quantity}")
            }
        }

        val productSummary = summaryItems.joinToString(", ")
        
        // Create actual invoice in database
        val invoice = repository.createInvoice(total, productSummary)
        _activeInvoice.value = invoice

        appendLines(listOf(
            TerminalLine("=== INVOICE PROTOCOL GENERATED ===", LineType.TITLE),
            TerminalLine("INVOICE ID:      ${invoice.invoiceId}", LineType.HIGHLIGHT),
            TerminalLine("ITEMS DEPLOYED:  ${invoice.productInfoSummary}", LineType.INFO),
            TerminalLine("TOTAL DUE:       ${invoice.amountBtc} BTC", LineType.SUCCESS),
            TerminalLine("STATUS:          PENDING BLOCK VERIFICATION", LineType.ERROR),
            TerminalLine("-------------------------------------------", LineType.INFO),
            TerminalLine("DEPOSIT OR EXPEDITE TO ADDRESS CO-NODE:", LineType.HIGHLIGHT),
            TerminalLine(invoice.btcAddress, LineType.SUCCESS),
            TerminalLine("OR DECODE LIGHTNING PEER-TO-PEER STRING:", LineType.HIGHLIGHT),
            TerminalLine(invoice.lightningInvoice, LineType.INFO),
            TerminalLine("-------------------------------------------", LineType.INFO),
            TerminalLine("SIMULATING BTC LAYER: Once you send payment, copy your transaction hash below or type:", LineType.INFO),
            TerminalLine("verify ${invoice.invoiceId}", LineType.INTERACTIVE, "verify ${invoice.invoiceId}")
        ))
    }

    private fun handleVerifyInvoice(invId: String?) {
        if (invId == null) {
            appendLine(TerminalLine("Usage: verify <invoice_id> (e.g. verify ASH-5A3D7)", LineType.ERROR))
            return
        }

        val clean = invId.trim().uppercase()
        viewModelScope.launch {
            val invoice = repository.getInvoiceById(clean)
            if (invoice == null) {
                appendLine(TerminalLine("EXPLORER EXTRAPOLATION: Hash/Invoice ID '$clean' not located on chain.", LineType.ERROR))
                return@launch
            }

            if (invoice.paymentStatus == "CONFIRMED") {
                appendLines(listOf(
                    TerminalLine("=== TRANSACTION VERIFIED ===", LineType.TITLE),
                    TerminalLine("INVOICE ID: ${invoice.invoiceId}", LineType.INFO),
                    TerminalLine("CONFIRMATION HEIGHT: COMPLETE (6/6 confirmations)", LineType.SUCCESS),
                    TerminalLine("TETHER ADDRESS: Verified in local mempool block.", LineType.INFO),
                    TerminalLine("DELIVERY DEPLOYED:", LineType.SUCCESS),
                    TerminalLine("  Physical items shipped to default hardware safe drop.", LineType.INFO),
                    TerminalLine("  Digital keys/licenses generated: [SUCCESS_HASH_VERIFIED_KEY]", LineType.HIGHLIGHT)
                ))
                return@launch
            }

            // Simulate the blockchain verification progress live in terminal!
            appendLines(listOf(
                TerminalLine("STARTING EXPLORER BLOCK QUERY FOR ID: $clean", LineType.HIGHLIGHT),
                TerminalLine("Connecting to mempool daemon... OK", LineType.INFO)
            ))
            delay(1200)

            appendLines(listOf(
                TerminalLine("TRANSACTION DETECTED IN MEMPOOL STACK.", LineType.HIGHLIGHT),
                TerminalLine("TX Amount verified: ${invoice.amountBtc} BTC", LineType.INFO),
                TerminalLine("Propagated to 98% of Bitcoin node network.", LineType.SUCCESS),
                TerminalLine("Status updated: MINING / 0 OF 1 CONFIRMATIONS...", LineType.ERROR)
            ))
            
            // Update database state to mining
            val updatedMining = invoice.copy(
                paymentStatus = "MINING",
                txHashVerification = "tx_${UUID.randomUUID().toString().take(12)}"
            )
            repository.updateInvoice(updatedMining)
            if (_activeInvoice.value?.invoiceId == clean) _activeInvoice.value = updatedMining

            delay(2000)

            appendLines(listOf(
                TerminalLine("ALERT: BLOCK #846103 SOLVED AND BROADCASTED.", LineType.SUCCESS),
                TerminalLine("Hash matches block root digest successfully.", LineType.INFO),
                TerminalLine("STATUS CHANGED: CONFIRMED (1 of 1 confirmations)", LineType.SUCCESS)
            ))

            val updatedConfirmed = updatedMining.copy(
                paymentStatus = "CONFIRMED",
                confirmationProgress = 1
            )
            repository.updateInvoice(updatedConfirmed)
            if (_activeInvoice.value?.invoiceId == clean) _activeInvoice.value = updatedConfirmed

            appendLines(listOf(
                TerminalLine("=== PROOF-OF-WORK VERIFIED SUCCESSFULLY ===", LineType.TITLE),
                TerminalLine("Payment cleared directly inside peer trust model.", LineType.SUCCESS),
                TerminalLine("Sovereignty preserved. Thank you for utilizing cryptographically absolute systems.", LineType.HIGHLIGHT)
            ))
        }
    }

    private fun viewWallet() {
        viewModelScope.launch {
            val list = repository.invoices.first()
            val totalSaved = list.filter { it.paymentStatus == "CONFIRMED" }.sumOf { it.amountBtc }

            appendLines(listOf(
                TerminalLine("=== SECURE SYSTEM KEYRING && WALLET ===", LineType.TITLE),
                TerminalLine("CLIENT XPUB KEY: xpub6D8v9f1EaMpkQ7rB7pTjFhAw9B5R...", LineType.INFO),
                TerminalLine("LOCAL NETWORK VALUE RESERVES: $totalSaved BTC", LineType.SUCCESS),
                TerminalLine("SEED PHRASE PROTOCOL: [RESTRICTED COLD STORAGE]", LineType.ERROR),
                TerminalLine("---------------------------------------", LineType.INFO),
                TerminalLine("HISTORICAL SECURAL INVOICES ON FILE:", LineType.HIGHLIGHT)
            ))

            if (list.isEmpty()) {
                appendLine(TerminalLine("  No invoice history stored in local Room container.", LineType.INFO))
            } else {
                list.forEach { inv ->
                    appendLines(listOf(
                        TerminalLine("  ID: ${inv.invoiceId} | ${inv.amountBtc} BTC", LineType.INFO),
                        TerminalLine("     Items:  ${inv.productInfoSummary}", LineType.INFO),
                        TerminalLine("     Status: ${inv.paymentStatus} (TX hash: ${inv.txHashVerification ?: "N/A"})", if (inv.paymentStatus == "CONFIRMED") LineType.SUCCESS else LineType.ERROR),
                    ))
                }
            }
        }
    }
}
