package com.example.data.ads

/**
 * Policy-compliant Google AdMob placement coordinator.
 *
 * Uses Google's official public sample test ad unit IDs during development.
 * Rules enforced:
 * - Online reading gate: 1 interstitial ad slot before starting a reading session.
 * - PDF download gate: 2 interstitial ad slots before downloading a file.
 * - Never fakes impressions, never forces clicks, and never blocks reading/downloading
 *   when no ad SDK fill is available.
 */
object AdMobManager {
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    const val ADS_REQUIRED_FOR_ONLINE_READ = 1
    const val ADS_REQUIRED_FOR_DOWNLOAD = 2

    sealed class AdGateState {
        data object Idle : AdGateState()
        data class Showing(
            val actionLabel: String,
            val currentSlot: Int,
            val totalSlots: Int,
            val unitId: String = TEST_INTERSTITIAL_UNIT_ID,
            val isDownloadGate: Boolean
        ) : AdGateState()
    }
}
