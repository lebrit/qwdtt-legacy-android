package com.wdtt.client

import android.content.Context
import kotlin.math.min

object RunetDirectHelper {
    private const val FULL_IPV4_END = 0xFFFF_FFFFL

    /**
     * Returns compact IPv4 AllowedIPs for the "Runet direct" split-tunnel mode.
     *
     * The upstream release ships the routing data separately; this legacy fork keeps
     * a compact built-in approximation so the app stays buildable and usable on older
     * Android versions even without that resource.
     */
    fun allowedIpsV4(context: Context): String {
        val resourceRoutes = loadRoutesFromResources(context)
        val excluded = (resourceRoutes.ifEmpty { defaultExcludedCidrs() })
            .mapNotNull { parseCidr(it) }
            .sortedBy { it.first }

        val allowed = complement(excluded)
        return allowed.joinToString(", ") { "${longToIpv4(it.first)}/${prefixLength(it.first, it.second)}" }
    }

    private fun loadRoutesFromResources(context: Context): List<String> {
        val assetNames = listOf(
            "runet_direct_ipv4_routes.txt",
            "runet_direct_ipv4.txt",
            "ipv4_routes.txt",
        )
        for (name in assetNames) {
            try {
                context.assets.open(name).bufferedReader(Charsets.UTF_8).use { reader ->
                    return reader.lineSequence()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() && !it.startsWith("#") }
                        .toList()
                }
            } catch (_: Exception) {
                // Keep trying fallbacks.
            }
        }
        return emptyList()
    }

    private fun defaultExcludedCidrs(): List<String> = listOf(
        "5.0.0.0/8",
        "31.128.0.0/9",
        "37.0.0.0/8",
        "46.0.0.0/8",
        "62.0.0.0/8",
        "77.0.0.0/8",
        "78.0.0.0/7",
        "80.64.0.0/10",
        "81.0.0.0/8",
        "82.0.0.0/8",
        "83.0.0.0/8",
        "84.0.0.0/8",
        "85.0.0.0/8",
        "87.0.0.0/8",
        "88.0.0.0/8",
        "89.0.0.0/8",
        "90.0.0.0/8",
        "91.0.0.0/8",
        "92.0.0.0/8",
        "93.0.0.0/8",
        "94.0.0.0/8",
        "95.0.0.0/8",
        "109.0.0.0/8",
        "176.0.0.0/8",
        "178.0.0.0/8",
        "185.0.0.0/8",
        "188.0.0.0/8",
        "193.0.0.0/8",
        "194.0.0.0/8",
        "195.0.0.0/8",
        "217.0.0.0/8",
    )

    private fun complement(excluded: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        var remaining = listOf(0L to FULL_IPV4_END)
        for (block in excluded) {
            val next = mutableListOf<Pair<Long, Long>>()
            for (range in remaining) {
                next += subtract(range, block)
            }
            remaining = next
        }
        return remaining.sortedBy { it.first }
    }

    private fun subtract(range: Pair<Long, Long>, cut: Pair<Long, Long>): List<Pair<Long, Long>> {
        val (start, end) = range
        val (cutStart, cutEnd) = cut
        if (cutEnd < start || cutStart > end) return listOf(range)

        val result = mutableListOf<Pair<Long, Long>>()
        if (cutStart > start) result += start to min(end, cutStart - 1)
        if (cutEnd < end) result += maxOf(start, cutEnd + 1) to end
        return result.filter { it.first <= it.second }
    }

    private fun parseCidr(cidr: String): Pair<Long, Long>? {
        val parts = cidr.split("/")
        if (parts.size != 2) return null
        val prefix = parts[1].toIntOrNull() ?: return null
        if (prefix !in 0..32) return null

        val base = ipv4ToLong(parts[0]) ?: return null
        val mask = if (prefix == 0) 0L else (-1L shl (32 - prefix)) and FULL_IPV4_END
        val start = base and mask
        val size = 1L shl (32 - prefix)
        val end = (start + size - 1).coerceAtMost(FULL_IPV4_END)
        return start to end
    }

    private fun prefixLength(start: Long, end: Long): Int {
        val size = end - start + 1
        return 32 - java.lang.Long.numberOfTrailingZeros(size)
    }

    private fun longToIpv4(value: Long): String {
        return listOf(
            (value shr 24) and 0xFF,
            (value shr 16) and 0xFF,
            (value shr 8) and 0xFF,
            value and 0xFF,
        ).joinToString(".") { it.toString() }
    }

    private fun ipv4ToLong(value: String): Long? {
        val octets = value.split(".")
        if (octets.size != 4) return null
        var result = 0L
        for (octet in octets) {
            val part = octet.toIntOrNull() ?: return null
            if (part !in 0..255) return null
            result = (result shl 8) or part.toLong()
        }
        return result and FULL_IPV4_END
    }

    private fun maxOf(a: Long, b: Long): Long = if (a > b) a else b
}
