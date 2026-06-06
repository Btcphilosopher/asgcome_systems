package com.example.ui

data class TerminalLine(
    val text: String,
    val lineType: LineType = LineType.INFO,
    val actionCommand: String? = null // Command to auto-execute when tapped
)

enum class LineType {
    INPUT,       // Format: user@ashcombe:~$ ls
    INFO,        // Grey/white monospaced telemetry
    SUCCESS,     // Green system logs
    ERROR,       // Amber/red warnings
    TITLE,       // ASCII graphics
    HIGHLIGHT,   // Teal/green labels
    INTERACTIVE  // Clickable command targets
}
