package com.mtgcompanion.app.data

/**
 * A release's notes (Markdown, as GitHub sends them) as plain words for the update prompt: no #, ** or
 * links, bullets for list lines, and without the list of files to download — the app picks its own.
 */
fun plainNotes(markdown: String): String =
    markdown.replace("\r", "").lines()
        .takeWhile { !it.trimStart('#', ' ').startsWith("Which file to download", ignoreCase = true) }
        .map { line ->
            line.trim()
                .replace(Regex("^#+\\s*"), "")
                .replace(Regex("^[-*]\\s+"), "• ")
                .replace(Regex("\\[([^\\]]+)]\\([^)]*\\)"), "$1")
                .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
                .replace(Regex("\\*(\\S(?:.*?\\S)?)\\*"), "$1")
                .replace("`", "")
        }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
