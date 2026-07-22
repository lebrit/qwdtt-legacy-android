package com.wdtt.client

import androidx.compose.runtime.Stable

@Stable
enum class ConnectionStep(val order: Int, val label: String) {
    DNS(1, "DNS"),
    VK(2, "VK"),
    WRAP(3, "WRAP"),
    TURN(4, "TURN"),
    DTLS(5, "DTLS"),
    WORKERS(6, "Потоки"),
    CAPTCHA(7, "Капча"),
    VPN(8, "VPN"),
    DONE(9, "Готово");
}

@Stable
data class ConnectionPipelineState(
    val current: ConnectionStep? = null,
    val completed: Set<ConnectionStep> = emptySet(),
    val visible: Boolean = false,
    val failed: ConnectionStep? = null,
    val timedOut: Boolean = false,
    val captchaRequired: Boolean = false,
    val timeoutSec: Int? = null,
) {
    fun stepsToShow(): List<ConnectionStep> {
        val ordered = mutableListOf<ConnectionStep>()
        for (step in ConnectionStep.entries) {
            if (step == ConnectionStep.DONE) continue
            if (step in completed || step == current || step == failed || (captchaRequired && step == ConnectionStep.CAPTCHA)) {
                ordered += step
            }
        }
        return ordered.distinctBy { it.order }.sortedBy { it.order }
    }
}
