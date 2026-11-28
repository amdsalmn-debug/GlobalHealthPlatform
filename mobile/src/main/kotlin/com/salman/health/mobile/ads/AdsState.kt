package com.salman.health.mobile.ads

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** UMP onay akışı tamamlanana kadar reklam gösterilmemesi için uygulama genelinde paylaşılan durum. */
object AdsState {
    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds = _canRequestAds.asStateFlow()

    fun update(value: Boolean) {
        _canRequestAds.value = value
    }
}
