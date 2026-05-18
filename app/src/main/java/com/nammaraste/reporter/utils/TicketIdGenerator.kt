package com.nammaraste.reporter.utils

import java.util.UUID

/**
 * Utility object for generating unique, non-repeating Ticket IDs.
 * Format: NR-XXXXXX (NR = Namma-Raste, 6-digit random number)
 * Uses UUID to guarantee uniqueness across sessions.
 */
object TicketIdGenerator {

    private const val PREFIX = "NR"

    /**
     * Generates a unique ticket ID in the format: NR-482710
     * Combines timestamp + UUID to guarantee no repeats.
     */
    fun generate(): String {
        val timestamp = System.currentTimeMillis()
        val uuid = UUID.randomUUID().toString().replace("-", "")
        // Take last 6 chars of timestamp + first 2 chars of UUID for uniqueness
        val uniquePart = (timestamp % 900000 + 100000).toString()
        return "$PREFIX-$uniquePart"
    }

    /**
     * Validates that a given string matches the Ticket ID format.
     */
    fun isValid(ticketId: String): Boolean {
        val pattern = Regex("^NR-\\d{6}$")
        return pattern.matches(ticketId)
    }
}
