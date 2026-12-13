package com.smartcallid.app.domain

/**
 * Normalizes incoming and stored phone numbers into canonical digit forms
 * so matching works reliably across +91, 0-prefix, spaces, and dashes.
 */
object PhoneNumberNormalizer {

    /**
     * Strips formatting and returns a canonical string:
     * - Preserves leading digits (no '+')
     * - For 12-digit Indian numbers starting with 91, also generates the 10-digit local form
     * - For 11-digit numbers starting with 0, also generates the 10-digit local form
     */
    fun normalize(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            else -> digits
        }
    }

    /**
     * Returns all candidate representations for exact database lookup.
     */
    fun buildLookupCandidates(raw: String): List<String> {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return emptyList()

        val candidates = linkedSetOf<String>()
        val canonical = normalize(raw)
        if (canonical.isNotEmpty()) candidates.add(canonical)
        candidates.add(digits)

        if (canonical.length == 10) {
            candidates.add("91$canonical")
            candidates.add("0$canonical")
        }
        return candidates.toList()
    }
}
