package com.mission2027.app.domain

data class AppEvent(val packageName: String, val time: Long)

/** The most recently opened app other than our own, or null when there is none. */
fun lastOtherApp(events: List<AppEvent>, ownPackage: String): String? =
    events.filter { it.packageName.isNotBlank() && it.packageName != ownPackage }
        .maxByOrNull { it.time }
        ?.packageName
