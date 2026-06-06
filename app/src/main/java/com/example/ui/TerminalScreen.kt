package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TerminalScreen(
    viewModel: TerminalViewModel,
    modifier: Modifier = Modifier
) {
    val history by viewModel.terminalHistory.collectAsState()
    val commandInput by viewModel.commandInput.collectAsState()
    val currentPath by viewModel.currentPath.collectAsState()
    val activeInvoice by viewModel.activeInvoice.collectAsState()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // Auto-scroll to bottom of terminal whenever history updates
    LaunchedEffect(history.size) {
        if (history.isNotEmpty()) {
            listState.animateScrollToItem(history.size - 1)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            // Touch Bar, Grid Navigation, and Solid Status Footer container
            Column(
                modifier = Modifier
                    .background(Color(0xFF070707))
                    .border(1.dp, Color(0xFF1F1F1F))
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Grid Navigation system based on Artistic Flair Design HTML
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF00FF66).copy(alpha = 0.3f)),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabs = listOf(
                        "HOME" to "ls",
                        "SHOP" to "products",
                        "CART" to "cart",
                        "INFO" to "cat manifesto.txt"
                    )
                    
                    tabs.forEachIndexed { index, (label, cmd) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    viewModel.executeTerminalCommand(cmd)
                                }
                                .padding(vertical = 12.dp)
                                .let {
                                    if (index < tabs.size - 1) {
                                        it.drawBehind {
                                            drawLine(
                                                color = Color(0xFF00FF66).copy(alpha = 0.3f),
                                                start = Offset(size.width, 0f),
                                                end = Offset(size.width, size.height),
                                                strokeWidth = 1f
                                            )
                                        }
                                    } else it
                                }
                                .testTag("tab_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color(0xFF00FF66),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Tactical Commands Row
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "SYS COMM-SHORTCUTS (TAP TO RUN):",
                        color = Color(0xFF555555),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val shortcuts = listOf(
                            "ls" to "ls",
                            "products" to "products",
                            "cart" to "cart",
                            "checkout" to "checkout",
                            "wallet" to "wallet",
                            "clear" to "clear"
                        )
                        
                        shortcuts.forEach { (label, cmd) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFF111111), RoundedCornerShape(2.dp))
                                    .border(1.dp, Color(0xFF00FF66).copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                                    .clickable {
                                        viewModel.executeTerminalCommand(cmd)
                                    }
                                    .padding(vertical = 6.dp)
                                    .testTag("shortcut_$label"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = Color(0xFF00FF66),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Custom Command-Line input with Green Prompt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black)
                            .border(1.dp, Color(0xFF00FF66).copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ashcombe@node:$currentPath$ > ",
                            color = Color(0xFF00FF66),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        BasicTextField(
                            value = commandInput,
                            onValueChange = { viewModel.onCommandChange(it) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("terminal_input_field"),
                            textStyle = TextStyle(
                                color = Color(0xFF00FF66),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            ),
                            cursorBrush = SolidColor(Color(0xFF00FF66)),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Send,
                                keyboardType = KeyboardType.Text
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (commandInput.trim().isNotEmpty()) {
                                        viewModel.executeTerminalCommand(commandInput)
                                    }
                                }
                            ),
                            singleLine = true
                        )

                        IconButton(
                            onClick = {
                                if (commandInput.trim().isNotEmpty()) {
                                    viewModel.executeTerminalCommand(commandInput)
                                }
                            },
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("send_command_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Execute Command",
                                tint = Color(0xFF00FF66)
                            )
                        }
                    }
                }

                // Solidarity solid green cyber footer bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF00FF66))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BITCOIN_NETWORK: 100% SECURE",
                        color = Color.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TX_HASH: b48f...9d2e",
                        color = Color.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        // Terminal CRT Display Screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
                .drawBehind {
                    // CRT Horizontal scanline simulation
                    val h = size.height
                    val w = size.width
                    val step = 8f
                    var y = 0f
                    while (y < h) {
                        drawLine(
                            color = Color(0xFF00FF66).copy(alpha = 0.04f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.5f
                        )
                        y += step
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                // Top Header System Stats featuring artistic ASCII banner representation
                val asciiLogo = """
 █████  ███████ ██   ██  ██████  ███    ███ ██████  ███████ 
██   ██ ██      ██   ██ ██      ████  ████ ██   ██ ██      
███████ ███████ ███████ ██      ██ ████ ██ ██████  █████   
██   ██      ██ ██   ██ ██      ██  ██  ██ ██   ██ ██      
██   ██ ███████ ██   ██  ██████ ██      ██ ██████  ███████
                """.trimIndent()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070707))
                        .border(1.dp, Color(0xFF00FF66).copy(alpha = 0.3f))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = asciiLogo,
                        color = Color(0xFF00FF66),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 6.sp,
                        lineHeight = 7.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "v1.0.4-STABLE",
                            color = Color(0xFF00FF66).copy(alpha = 0.8f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            var isPulseVisible by remember { mutableStateOf(true) }
                            LaunchedEffect(Unit) {
                                while (true) {
                                    kotlinx.coroutines.delay(800)
                                    isPulseVisible = !isPulseVisible
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        color = if (isPulseVisible) Color(0xFF00FF66) else Color(0xFF003311),
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                            )
                            Text(
                                text = "NODE ONLINE",
                                color = Color(0xFF00FF66),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable Console Log
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("terminal_history_log"),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(history) { line ->
                        TerminalLineItem(
                            line = line,
                            onExecute = { cmd -> viewModel.executeTerminalCommand(cmd) }
                        )
                    }
                }

                // If checkouting is active, display side-by-side terminal matrix & BTC details in a dedicated panel
                activeInvoice?.let { inv ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .background(Color(0xFF070707))
                            .border(1.dp, Color(0xFF00FF66).copy(alpha = 0.3f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CypherpunkQrCode(
                            modifier = Modifier
                                .size(90.dp)
                                .border(2.dp, Color(0xFF00FF66))
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "ACTIVE INVOICE CHANNELS:",
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        clipboardManager.setText(AnnotatedString(inv.btcAddress))
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Addr: " + inv.btcAddress.take(12) + "..." + inv.btcAddress.takeLast(6),
                                    color = Color(0xFF00FF66),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "[COPY]",
                                    color = Color.Gray,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Amount: ${inv.amountBtc} BTC",
                                color = Color(0xFF00FF66),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mempool: " + when (inv.paymentStatus) {
                                    "PENDING" -> "0/1 - WAITING TRANSFER"
                                    "MINING" -> "0/1 - DETECTED (MINING...)"
                                    else -> "1/1 - PAYMENT VERIFIED"
                                },
                                color = if (inv.paymentStatus == "CONFIRMED") Color(0xFF00FF66) else Color.Yellow,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TerminalLineItem(
    line: TerminalLine,
    onExecute: (String) -> Unit
) {
    val textColor = when (line.lineType) {
        LineType.INPUT -> Color(0xFF88FFB2)
        LineType.SUCCESS -> Color(0xFF00FF66)
        LineType.ERROR -> Color(0xFFFF4141)
        LineType.TITLE -> Color(0xFF00FF66)
        LineType.HIGHLIGHT -> Color(0xFF39FF14)
        LineType.INTERACTIVE -> Color(0xFF00FFFF)
        else -> Color(0xFFCCCCCC)
    }

    val paddingMultiplier = if (line.lineType == LineType.TITLE) 8 else 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
    ) {
        if (line.actionCommand != null) {
            // Interactive Link Style terminal item. Highly touchable!
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D0D0D)),
                border = BorderStroke(1.dp, Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExecute(line.actionCommand) }
                    .testTag("interactive_line_${line.actionCommand.hashCode()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "▶", 
                        color = Color(0xFF00FF66), 
                        fontFamily = FontFamily.Monospace, 
                        fontSize = 11.sp
                    )
                    Text(
                        text = line.text,
                        color = textColor,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            // standard raw terminal text
            Text(
                text = line.text,
                color = textColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = if (line.lineType == LineType.TITLE) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(start = paddingMultiplier.dp)
            )
        }
    }
}

@Composable
fun CypherpunkQrCode(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sizePx = size.width
        val cols = 15
        val cellSize = sizePx / cols

        // Draw deep terminal background grid
        drawRect(Color.Black)

        // Generate 15x15 canvas representation of QR structure
        for (r in 0 until cols) {
            for (c in 0 until cols) {
                // Determine if coordinate falls in finder markers
                val isTopLeftFinder = r < 4 && c < 4
                val isTopRightFinder = r < 4 && c >= cols - 4
                val isBottomLeftFinder = r >= cols - 4 && c < 4

                if (isTopLeftFinder || isTopRightFinder || isBottomLeftFinder) {
                    // Local coords in the 4x4 matrix
                    val localR = if (r >= cols - 4) r - (cols - 4) else r
                    val localC = if (c >= cols - 4) c - (cols - 4) else c

                    // Outer border OR center core of finder pattern is lit green
                    val isOuter = localR == 0 || localR == 3 || localC == 0 || localC == 3
                    val isInner = localR == 1 && localC == 1 // wait, simpler center cell filling

                    if (isOuter || (localR in 1..2 && localC in 1..2)) {
                        drawRect(
                            color = Color(0xFF00FF66),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                        )
                    }
                } else {
                    // Seeded math function to keep random grid contents pixel-invariant
                    val seed = (r * 73 + c * 43) % 13
                    if (seed % 3 == 0) {
                        drawRect(
                            color = Color(0xFF00FF66).copy(alpha = 0.85f),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                        )
                    }
                }
            }
        }
    }
}
