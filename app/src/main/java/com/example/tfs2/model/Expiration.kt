package com.example.tfs2.model

import java.time.LocalDate

internal const val EXPIRING_SOON_DAYS = 2L

internal fun expirationWarningWindow(today: LocalDate): ClosedRange<LocalDate> =
    today..today.plusDays(EXPIRING_SOON_DAYS)
