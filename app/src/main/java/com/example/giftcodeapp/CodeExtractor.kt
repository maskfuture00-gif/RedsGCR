package com.example.giftcodeapp

/** Pulls gift codes out of a pasted announcement (port of extract_codes_from_text). */
object CodeExtractor {

    private val labelled = Regex("""(?:code|cdk)[\s:]*([a-zA-Z0-9_-]{4,25})""", RegexOption.IGNORE_CASE)
    private val wholeLine = Regex("""[a-zA-Z0-9_-]{4,25}""")

    private val ignoreWords = setOf(
        "https", "http", "com", "centurygame", "wos", "wostools", "forwarded",
        "redemption", "until", "august", "valid", "page", "center",
        "discord", "channel", "message", "server", "reward", "rewards", "gift",
        "active", "now", "register", "registered", "giftcodes", "buttons",
        "below", "redeem", "updated", "id", "ids", "processed", "whiteout",
        "survival"
    )

    fun extract(text: String): List<String> {
        // Real codes always have at least one digit; plain words like "Center" never do.
        var codes = labelled.findAll(text)
            .map { it.groupValues[1] }
            .filter { c -> c.any { it.isDigit() } }
            .toList()

        if (codes.isEmpty()) {
            // Unlabelled announcements: one code per line, mixed upper/lower case.
            val candidates = text.lines()
                .map { it.trim().trim('`', '*', '_', '~') }
                .filter { wholeLine.matches(it) }

            codes = candidates.filter { c ->
                c.lowercase() !in ignoreWords &&
                    !c.all { it.isDigit() } &&
                    c.any { it.isUpperCase() } &&
                    c.any { it.isLowerCase() } &&
                    (c.any { it.isDigit() } || c.length >= 7)
            }
        }

        return codes.distinctBy { it.uppercase() }
    }
}
